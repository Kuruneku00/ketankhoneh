package com.ketabkhaneh.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ketabkhaneh.app.aurelius.AureliusOfflineEngine
import com.ketabkhaneh.app.backup.*
import com.ketabkhaneh.app.core.*
import com.ketabkhaneh.app.database.*
import com.ketabkhaneh.app.library.CoverImageStorage
import com.ketabkhaneh.app.search.OfflineSearchEngine
import com.ketabkhaneh.app.search.SearchResultsBundle
import com.ketabkhaneh.app.settings.AppPreferences
import com.ketabkhaneh.app.settings.AppPreferencesDataStore
import com.ketabkhaneh.app.worker.ReadingReminderWorker
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class TimerUiState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val isPomodoro: Boolean = false,
    val pomodoroTargetSeconds: Long = 25 * 60L,
    val selectedBookId: Long? = null,
    val pendingSessionConfirmation: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = KetabkhanehDatabase.getInstance(application)
    private val repository = KetabkhanehRepository(db)
    val prefsStore = AppPreferencesDataStore(application)
    val coverStorage = CoverImageStorage(application)
    val backupManager = BackupManager(application)

    val preferences: StateFlow<AppPreferences> = prefsStore.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    val profiles: StateFlow<List<UserProfileEntity>> = repository.observeProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeProfile: StateFlow<UserProfileEntity?> = combine(profiles, preferences) { list, prefs ->
        list.firstOrNull { it.id == prefs.activeProfileId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val activeProfileId: Flow<Long?> = activeProfile.map { it?.id }.distinctUntilChanged()

    val libraries: StateFlow<List<LibraryEntity>> = activeProfileId.flatMapLatest { pid ->
        if (pid == null) flowOf(emptyList()) else repository.observeLibraries(pid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val books: StateFlow<List<BookEntity>> = activeProfileId.flatMapLatest { pid ->
        if (pid == null) flowOf(emptyList()) else repository.observeBooks(pid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sessions: StateFlow<List<ReadingSessionEntity>> = activeProfileId.flatMapLatest { pid ->
        if (pid == null) flowOf(emptyList()) else repository.observeSessions(pid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteEntity>> = activeProfileId.flatMapLatest { pid ->
        if (pid == null) flowOf(emptyList()) else repository.observeNotes(pid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trashedNotes: StateFlow<List<NoteEntity>> = activeProfileId.flatMapLatest { pid ->
        if (pid == null) flowOf(emptyList()) else repository.observeTrashedNotes(pid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val goals: StateFlow<List<GoalEntity>> = activeProfileId.flatMapLatest { pid ->
        if (pid == null) flowOf(emptyList()) else repository.observeGoals(pid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val challenges: StateFlow<List<ChallengeEntity>> = activeProfileId.flatMapLatest { pid ->
        if (pid == null) flowOf(emptyList()) else repository.observeChallenges(pid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<AchievementUnlockEntity>> = activeProfileId.flatMapLatest { pid ->
        if (pid == null) flowOf(emptyList()) else repository.observeAchievements(pid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val diaryEntries: StateFlow<List<ReadingDiaryEntity>> = activeProfileId.flatMapLatest { pid ->
        if (pid == null) flowOf(emptyList()) else repository.observeDiary(pid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aureliusMemories: StateFlow<List<AureliusMemoryEntity>> = activeProfileId.flatMapLatest { pid ->
        if (pid == null) flowOf(emptyList()) else repository.observeAureliusMemories(pid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stats: StateFlow<ReadingStatsSummary> = combine(books, sessions) { b, s ->
        StatisticsCalculator.compute(b, s)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReadingStatsSummary())

    private val _timerState = MutableStateFlow(TimerUiState())
    val timerState: StateFlow<TimerUiState> = _timerState.asStateFlow()
    private var timerJob: Job? = null

    fun toggleTheme() {
        viewModelScope.launch {
            val next = if (preferences.value.themeMode == AppThemeMode.DARK) AppThemeMode.LIGHT else AppThemeMode.DARK
            prefsStore.setThemeMode(next)
        }
    }

    fun setPersianDigits(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setPersianDigits(enabled) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { prefsStore.setFontScale(scale) }
    }

    fun setDailyReminder(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.setDailyReminder(enabled)
            ReadingReminderWorker.scheduleDaily(getApplication(), enabled)
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch { prefsStore.setOnboardingCompleted(true) }
    }

    fun createProfile(name: String, nickname: String, style: ProfilePresentationStyle) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val id = repository.createProfile(name, nickname, style)
            prefsStore.setActiveProfile(id)
        }
    }

    fun switchProfile(profileId: Long) {
        viewModelScope.launch { prefsStore.setActiveProfile(profileId) }
    }

    private suspend fun requireOrCreateProfileAndLibrary(): Pair<Long, Long> {
        var profile = activeProfile.value
        val pid = profile?.id ?: repository.ensureDefaultProfileForAction("خواننده").also {
            prefsStore.setActiveProfile(it)
        }
        val libs = libraries.value
        val lid = libs.firstOrNull()?.id ?: repository.createLibrary(
            LibraryEntity(profileId = pid, name = "کتابخانه شخصی")
        )
        return pid to lid
    }

    fun addBook(
        title: String,
        author: String,
        totalPages: Int,
        genre: String,
        isbn: String,
        format: BookFormat,
        coverUri: Uri?
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val (pid, lid) = requireOrCreateProfileAndLibrary()
            val savedCover = coverUri?.let { coverStorage.saveCompressedCover(it) }
            repository.addBook(
                BookEntity(
                    profileId = pid,
                    libraryId = lid,
                    title = title.trim(),
                    author = author.trim(),
                    totalPages = totalPages.coerceAtLeast(0),
                    genre = genre.trim(),
                    isbn = isbn.trim(),
                    format = format,
                    coverPath = savedCover,
                    status = ReadingStatus.CURRENTLY_READING
                )
            )
        }
    }

    fun updateBookStatus(book: BookEntity, status: ReadingStatus) {
        viewModelScope.launch {
            repository.updateBook(
                book.copy(
                    status = status,
                    pausedAt = if (status == ReadingStatus.PAUSED) System.currentTimeMillis() else book.pausedAt,
                    completedAt = if (status == ReadingStatus.COMPLETED) System.currentTimeMillis() else book.completedAt
                )
            )
        }
    }

    fun deleteBook(book: BookEntity) {
        viewModelScope.launch {
            coverStorage.deleteCover(book.coverPath)
            repository.deleteBook(book)
        }
    }

    fun saveNote(
        type: NoteType,
        content: String,
        bookTitle: String,
        authorName: String,
        pageNumber: Int?,
        tagsCsv: String
    ) {
        if (content.isBlank()) return
        viewModelScope.launch {
            val (pid, _) = requireOrCreateProfileAndLibrary()
            repository.saveNote(
                NoteEntity(
                    profileId = pid,
                    type = type,
                    content = content.trim(),
                    bookTitle = bookTitle.trim(),
                    authorName = authorName.trim(),
                    pageNumber = pageNumber,
                    tagsCsv = tagsCsv.trim()
                )
            )
        }
    }

    fun trashNote(note: NoteEntity) = viewModelScope.launch { repository.trashNote(note) }
    fun restoreNote(note: NoteEntity) = viewModelScope.launch { repository.restoreNote(note) }
    fun deleteNotePermanently(note: NoteEntity) = viewModelScope.launch { repository.deleteNotePermanently(note) }

    fun createGoal(title: String, type: GoalType, target: Int) {
        if (title.isBlank() || target <= 0) return
        viewModelScope.launch {
            val (pid, _) = requireOrCreateProfileAndLibrary()
            repository.insertGoal(GoalEntity(profileId = pid, title = title.trim(), type = type, targetValue = target))
        }
    }

    fun toggleTimerPlayPause() {
        val current = _timerState.value
        if (current.isRunning && !current.isPaused) {
            timerJob?.cancel()
            _timerState.value = current.copy(isPaused = true)
        } else {
            _timerState.value = current.copy(isRunning = true, isPaused = false)
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    _timerState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1L) }
                }
            }
        }
    }

    fun togglePomodoroMode(enabled: Boolean) {
        _timerState.update { it.copy(isPomodoro = enabled) }
    }

    fun selectTimerBook(bookId: Long?) {
        _timerState.update { it.copy(selectedBookId = bookId) }
    }

    fun requestStopTimer() {
        timerJob?.cancel()
        if (_timerState.value.elapsedSeconds > 0L) {
            _timerState.update { it.copy(isRunning = false, isPaused = false, pendingSessionConfirmation = true) }
        } else {
            resetTimer()
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        _timerState.update {
            TimerUiState(isPomodoro = it.isPomodoro, selectedBookId = it.selectedBookId)
        }
    }

    fun confirmSaveReadingSession(pagesRead: Int, note: String) {
        val snapshot = _timerState.value
        viewModelScope.launch {
            val (pid, _) = requireOrCreateProfileAndLibrary()
            val book = books.value.firstOrNull { it.id == snapshot.selectedBookId }
            repository.recordReadingSession(
                profileId = pid,
                book = book,
                pagesRead = pagesRead,
                durationSeconds = snapshot.elapsedSeconds,
                wasPomodoro = snapshot.isPomodoro,
                note = note
            )
            resetTimer()
        }
    }

    fun searchAll(query: String): SearchResultsBundle {
        return OfflineSearchEngine.search(
            query = query,
            books = books.value,
            notes = notes.value,
            goals = goals.value,
            challenges = challenges.value
        )
    }

    fun askAurelius(prompt: String): String {
        return AureliusOfflineEngine.respond(
            prompt = prompt,
            personality = preferences.value.aureliusPersonality,
            books = books.value,
            stats = stats.value,
            notes = notes.value,
            usePersianDigits = preferences.value.usePersianDigits
        )
    }

    fun exportProfileBackup(password: String?): String {
        val profile = activeProfile.value
        val bundle = BackupBundle(
            profileName = profile?.displayName ?: "پروفایل اصلی",
            books = books.value.map {
                BackupBookDto(it.title, it.author, it.isbn, it.totalPages, it.currentPage, it.genre, it.status.name, it.personalRating)
            },
            notes = notes.value.map {
                BackupNoteDto(it.type.name, it.content, it.bookTitle, it.authorName, it.pageNumber, it.tagsCsv)
            },
            sessions = sessions.value.map {
                BackupSessionDto(it.bookTitleSnapshot, it.pagesRead, it.durationMinutes, it.startedAt)
            }
        )
        val file = backupManager.exportBackup(bundle, password)
        viewModelScope.launch { prefsStore.setLastBackupAt(System.currentTimeMillis()) }
        return file.name
    }
}
