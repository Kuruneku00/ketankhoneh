package com.ketabkhaneh.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ketabkhaneh.app.core.JalaliCalendar
import com.ketabkhaneh.app.core.PersianDigits
import com.ketabkhaneh.app.database.*
import com.ketabkhaneh.app.designsystem.*
import com.ketabkhaneh.app.settings.AppPreferences

@Composable
fun BookDetailScreen(
    book: BookEntity?,
    sessions: List<ReadingSessionEntity>,
    prefs: AppPreferences,
    onUpdateStatus: (BookEntity, ReadingStatus) -> Unit,
    onDeleteBook: (BookEntity) -> Unit,
    onStartTimerForBook: (Long) -> Unit,
    onBack: () -> Unit
) {
    val c = LocalKetabkhanehColors.current
    if (book == null) {
        Box(Modifier.fillMaxSize().background(c.background), contentAlignment = Alignment.Center) {
            Text("کتاب یافت نشد", color = c.primaryText)
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowForward, contentDescription = "بازگشت", tint = c.primaryText) }
                Text("جزئیات کتاب", style = MaterialTheme.typography.titleLarge, color = c.primaryText)
                IconButton(onClick = { onDeleteBook(book); onBack() }) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "حذف کتاب", tint = c.danger)
                }
            }
        }

        item {
            EditorialCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BookCoverView(book.coverPath, book.title, width = 96.dp, height = 140.dp)
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(book.title, style = MaterialTheme.typography.titleLarge, color = c.primaryText)
                        if (book.author.isNotBlank()) {
                            Text(book.author, style = MaterialTheme.typography.bodyMedium, color = c.secondaryText)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${book.format.labelFa} · ${book.status.labelFa}",
                            style = MaterialTheme.typography.labelMedium,
                            color = c.primaryGold
                        )
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { book.progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = c.primaryGold,
                            trackColor = c.elevatedSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "صفحه ${PersianDigits.formatNumber(book.currentPage, prefs.usePersianDigits)} از ${PersianDigits.formatNumber(book.totalPages, prefs.usePersianDigits)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = c.secondaryText
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onStartTimerForBook(book.id) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = c.primaryGold, contentColor = c.background)
                    ) {
                        Text("ادامه مطالعه با تایمر", fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = {
                            val next = if (book.status == ReadingStatus.COMPLETED) ReadingStatus.CURRENTLY_READING else ReadingStatus.COMPLETED
                            onUpdateStatus(book, next)
                        }
                    ) {
                        Text(if (book.status == ReadingStatus.COMPLETED) "مطالعه مجدد" else "تکمیل کتاب")
                    }
                }
            }
        }

        item {
            Text("تاریخچه جلسات این کتاب", style = MaterialTheme.typography.titleMedium, color = c.primaryText)
        }

        if (sessions.isEmpty()) {
            item {
                EditorialCard {
                    Text("هنوز جلسه‌ای برای این کتاب ثبت نشده است.", color = c.secondaryText)
                }
            }
        } else {
            items(sessions, key = { it.id }) { session ->
                EditorialCard {
                    Text(
                        text = "${PersianDigits.formatNumber(session.pagesRead, prefs.usePersianDigits)} صفحه · ${PersianDigits.formatDuration(session.durationMinutes, prefs.usePersianDigits)}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = c.primaryText
                    )
                    Text(
                        text = JalaliCalendar.fromEpochMillis(session.startedAt).formatFull(prefs.usePersianDigits),
                        style = MaterialTheme.typography.labelMedium,
                        color = c.secondaryText
                    )
                }
            }
        }
    }
}

@Composable
fun ReadingRoomScreen(onBack: () -> Unit) {
    val c = LocalKetabkhanehColors.current
    var selectedSpace by remember { mutableStateOf("کتابخانه جادویی") }
    var rainVolume by remember { mutableFloatStateOf(0.4f) }
    var fireplaceVolume by remember { mutableFloatStateOf(0.25f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowForward, contentDescription = "بازگشت", tint = c.primaryText) }
            Text("اتاق مطالعه و فضای صوتی", style = MaterialTheme.typography.titleLarge, color = c.primaryText)
        }

        EditorialCard {
            Text("انتخاب فضای مطالعه", style = MaterialTheme.typography.titleMedium, color = c.primaryText)
            Spacer(Modifier.height(10.dp))
            listOf("کتابخانه جادویی", "اتاق مطالعه بارانی", "مطالعه‌گاه کلاسیک", "رصدخانه شب").forEach { space ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selectedSpace == space, onClick = { selectedSpace = space })
                    Text(space, color = c.primaryText)
                }
            }
        }

        EditorialCard {
            Text("ترکیب صداهای آرامش‌بخش آفلاین", style = MaterialTheme.typography.titleMedium, color = c.primaryText)
            Spacer(Modifier.height(10.dp))
            Text("صدای باران: ${(rainVolume * 100).toInt()}٪", color = c.secondaryText)
            Slider(value = rainVolume, onValueChange = { rainVolume = it })
            Text("صدای شومینه: ${(fireplaceVolume * 100).toInt()}٪", color = c.secondaryText)
            Slider(value = fireplaceVolume, onValueChange = { fireplaceVolume = it })
        }
    }
}

@Composable
fun DiaryScreen(
    entries: List<ReadingDiaryEntity>,
    prefs: AppPreferences,
    onBack: () -> Unit
) {
    val c = LocalKetabkhanehColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowForward, contentDescription = "بازگشت", tint = c.primaryText) }
            Text("خاطرات و خط زمانی مطالعه", style = MaterialTheme.typography.titleLarge, color = c.primaryText)
        }
        Spacer(Modifier.height(16.dp))
        if (entries.isEmpty()) {
            LiteraryEmptyState(
                icon = Icons.Outlined.Timeline,
                title = "خط زمانی مطالعه شما خالی است",
                subtitle = "رویدادهای واقعی مانند شروع کتاب، ثبت نقل‌قول و اتمام مطالعه به صورت خودکار اینجا ثبت می‌شوند."
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(entries, key = { it.id }) { item ->
                    EditorialCard {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, color = c.primaryText)
                        Text(
                            JalaliCalendar.fromEpochMillis(item.createdAt).formatFull(prefs.usePersianDigits),
                            style = MaterialTheme.typography.labelMedium,
                            color = c.primaryGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    onToggleTheme: () -> Unit,
    onComplete: () -> Unit
) {
    val c = LocalKetabkhanehColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Outlined.AutoStories, contentDescription = null, tint = c.primaryGold, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(20.dp))
        Text("به کتابخانه شخصی خود خوش آمدید", style = MaterialTheme.typography.headlineMedium, color = c.primaryText)
        Spacer(Modifier.height(10.dp))
        Text(
            "فضایی آرام، آفلاین و امن برای مدیریت کتاب‌ها، ثبت جلسات مطالعه، یادداشت‌برداری و همراهی با اورلیوس.",
            style = MaterialTheme.typography.bodyLarge,
            color = c.secondaryText
        )
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onToggleTheme) {
            Text(if (c.isDark) "پیش‌نمایش پوسته روشن" else "پیش‌نمایش پوسته تاریک", color = c.primaryGold)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onComplete,
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = c.primaryGold, contentColor = c.background),
            contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp)
        ) {
            Text("ورود به کتابخانه", fontWeight = FontWeight.Bold)
        }
    }
}
