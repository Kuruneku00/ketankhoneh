package com.ketabkhaneh.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ketabkhaneh.app.core.*
import com.ketabkhaneh.app.database.*
import com.ketabkhaneh.app.designsystem.*
import com.ketabkhaneh.app.search.SearchResultsBundle
import com.ketabkhaneh.app.settings.AppPreferences

@Composable
fun ProfileScreen(
    activeProfile: UserProfileEntity?,
    allProfiles: List<UserProfileEntity>,
    stats: ReadingStatsSummary,
    unlockedAchievementCount: Int,
    prefs: AppPreferences,
    onCreateProfile: (String, String, ProfilePresentationStyle) -> Unit,
    onSwitchProfile: (Long) -> Unit,
    onOpenGoals: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAurelius: () -> Unit,
    onOpenReadingRoom: () -> Unit,
    onOpenDiary: () -> Unit
) {
    val c = LocalKetabkhanehColors.current
    var showProfileDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Outlined.Settings, contentDescription = "تنظیمات", tint = c.primaryText)
                }
                Text("پروفایل", style = MaterialTheme.typography.headlineMedium, color = c.primaryText)
                IconButton(onClick = { showProfileDialog = true }) {
                    Icon(Icons.Outlined.PersonAdd, contentDescription = "افزودن پروفایل", tint = c.primaryGold)
                }
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(c.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Person, contentDescription = null, tint = c.primaryGold, modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = activeProfile?.displayName ?: "کاربر عزیز",
                    style = MaterialTheme.typography.titleLarge,
                    color = c.primaryText
                )
                Text(
                    text = if (activeProfile != null) activeProfile.presentationStyle.labelFa else "به کتابخانه شخصی خود خوش آمدید",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.secondaryText
                )
                if (activeProfile == null) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = { showProfileDialog = true }) {
                        Text("ساخت پروفایل شخصی", color = c.primaryGold)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatTile("کتاب‌ها", PersianDigits.formatNumber(stats.totalBooks, prefs.usePersianDigits), Icons.Outlined.MenuBook, Modifier.weight(1f))
                ProfileStatTile("دستاوردها", PersianDigits.formatNumber(unlockedAchievementCount, prefs.usePersianDigits), Icons.Outlined.EmojiEvents, Modifier.weight(1f))
                ProfileStatTile("صفحات", PersianDigits.formatNumber(stats.totalPagesRead, prefs.usePersianDigits), Icons.Outlined.AutoStories, Modifier.weight(1f))
            }

            Spacer(Modifier.height(18.dp))
        }

        if (allProfiles.size > 1) {
            item {
                Text("تغییر پروفایل", style = MaterialTheme.typography.titleMedium, color = c.primaryText)
                Spacer(Modifier.height(8.dp))
                allProfiles.forEach { profile ->
                    EditorialCard(
                        modifier = Modifier.padding(bottom = 8.dp),
                        onClick = { onSwitchProfile(profile.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(profile.displayName, color = c.primaryText)
                            if (profile.id == activeProfile?.id) {
                                Text("فعال", color = c.primaryGold, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        item {
            ProfileMenuRow("اهداف و چالش‌ها", Icons.Outlined.TrackChanges, onOpenGoals)
            ProfileMenuRow("آمار و تحلیل‌ها", Icons.Outlined.BarChart, onOpenStats)
            ProfileMenuRow("اورلیوس (همراه مطالعه آفلاین)", Icons.Outlined.AutoAwesome, onOpenAurelius)
            ProfileMenuRow("اتاق مطالعه و فضای صوتی", Icons.Outlined.NightsStay, onOpenReadingRoom)
            ProfileMenuRow("خاطرات و خط زمانی مطالعه", Icons.Outlined.Timeline, onOpenDiary)
            ProfileMenuRow("تنظیمات و پشتیبان‌گیری", Icons.Outlined.Settings, onOpenSettings)
            Spacer(Modifier.height(80.dp))
        }
    }

    if (showProfileDialog) {
        CreateProfileDialog(
            onDismiss = { showProfileDialog = false },
            onCreate = { name, nick, style ->
                onCreateProfile(name, nick, style)
                showProfileDialog = false
            }
        )
    }
}

@Composable
private fun ProfileStatTile(label: String, value: String, icon: ImageVector, modifier: Modifier) {
    val c = LocalKetabkhanehColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = c.surface,
        border = BorderStroke(1.dp, c.hairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = c.primaryGold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = c.primaryText, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = c.secondaryText)
        }
    }
}

@Composable
private fun ProfileMenuRow(title: String, icon: ImageVector, onClick: () -> Unit) {
    val c = LocalKetabkhanehColors.current
    EditorialCard(modifier = Modifier.padding(bottom = 10.dp), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = c.primaryGold)
                Spacer(Modifier.width(12.dp))
                Text(title, style = MaterialTheme.typography.bodyLarge, color = c.primaryText)
            }
            Icon(Icons.Outlined.ChevronLeft, contentDescription = null, tint = c.secondaryText)
        }
    }
}

@Composable
private fun CreateProfileDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, ProfilePresentationStyle) -> Unit
) {
    val c = LocalKetabkhanehColors.current
    var name by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var style by remember { mutableStateOf(ProfilePresentationStyle.MAGICAL) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        title = { Text("ایجاد پروفایل جدید") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("نام نمایشی *") }, singleLine = true)
                OutlinedTextField(value = nickname, onValueChange = { nickname = it }, label = { Text("لقب ادبی (اختیاری)") }, singleLine = true)
                ProfilePresentationStyle.entries.forEach { option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { style = option }
                    ) {
                        RadioButton(selected = style == option, onClick = { style = option })
                        Text(option.labelFa, color = c.primaryText)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onCreate(name, nickname, style) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = c.primaryGold, contentColor = c.background)
            ) { Text("ایجاد") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف", color = c.secondaryText) } }
    )
}

@Composable
fun StatisticsScreen(
    stats: ReadingStatsSummary,
    sessions: List<ReadingSessionEntity>,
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
            Text("آمار و تحلیل‌ها", style = MaterialTheme.typography.headlineMedium, color = c.primaryText)
        }

        Spacer(Modifier.height(16.dp))

        if (sessions.isEmpty() && stats.totalBooks == 0) {
            LiteraryEmptyState(
                icon = Icons.Outlined.BarChart,
                title = "هنوز داده‌ای برای نمایش وجود ندارد",
                subtitle = "با افزودن کتاب و ثبت جلسات مطالعه، آمار واقعی شما اینجا نمایش داده می‌شود."
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileStatTile("کتاب‌ها", PersianDigits.formatNumber(stats.totalBooks, prefs.usePersianDigits), Icons.Outlined.MenuBook, Modifier.weight(1f))
            ProfileStatTile("ساعت مطالعه", PersianDigits.formatNumber(stats.totalReadingMinutes / 60, prefs.usePersianDigits), Icons.Outlined.Schedule, Modifier.weight(1f))
            ProfileStatTile("صفحات", PersianDigits.formatNumber(stats.totalPagesRead, prefs.usePersianDigits), Icons.Outlined.Description, Modifier.weight(1f))
        }
    }
}

@Composable
fun GoalsAndChallengesScreen(
    goals: List<GoalEntity>,
    challenges: List<ChallengeEntity>,
    achievements: List<AchievementUnlockEntity>,
    prefs: AppPreferences,
    onCreateGoal: (String, GoalType, Int) -> Unit,
    onBack: () -> Unit
) {
    val c = LocalKetabkhanehColors.current
    var tab by remember { mutableIntStateOf(0) }
    var showCreate by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowForward, contentDescription = "بازگشت", tint = c.primaryText) }
            Text("اهداف، چالش‌ها و دستاوردها", style = MaterialTheme.typography.titleLarge, color = c.primaryText)
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("اهداف", "چالش‌ها", "دستاوردها").forEachIndexed { idx, label ->
                FilterChip(selected = tab == idx, onClick = { tab = idx }, label = { Text(label) })
            }
        }
        Spacer(Modifier.height(16.dp))

        when (tab) {
            0 -> {
                if (goals.isEmpty()) {
                    LiteraryEmptyState(
                        icon = Icons.Outlined.TrackChanges,
                        title = "هنوز هدفی تعریف نکرده‌اید",
                        subtitle = "یک هدف مطالعه روزانه، ماهانه یا سالانه برای خود تعیین کنید.",
                        actionLabel = "+ ساخت هدف جدید",
                        onAction = { showCreate = true }
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(goals, key = { it.id }) { goal ->
                            EditorialCard {
                                Text(goal.title, style = MaterialTheme.typography.titleMedium, color = c.primaryText)
                                Text(
                                    "${goal.type.labelFa} · هدف: ${PersianDigits.formatNumber(goal.targetValue, prefs.usePersianDigits)} ${goal.type.unitFa}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = c.primaryGold
                                )
                            }
                        }
                    }
                }
            }
            1 -> {
                if (challenges.isEmpty()) {
                    LiteraryEmptyState(
                        icon = Icons.Outlined.EmojiEvents,
                        title = "چالش فعالی وجود ندارد",
                        subtitle = "چالش‌های مطالعه به مرور و با انتخاب شما آغاز می‌شوند."
                    )
                }
            }
            2 -> {
                val unlockedKeys = achievements.map { it.achievementKey }.toSet()
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(AchievementCatalog.all.filter { !it.isHidden || unlockedKeys.contains(it.key) }) { item ->
                        val unlocked = unlockedKeys.contains(item.key)
                        EditorialCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleMedium, color = if (unlocked) c.primaryGold else c.primaryText)
                                    Text(item.description, style = MaterialTheme.typography.bodyMedium, color = c.secondaryText)
                                }
                                Icon(
                                    imageVector = if (unlocked) Icons.Outlined.Verified else Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = if (unlocked) c.primaryGold else c.secondaryText
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("20") }
        var type by remember { mutableStateOf(GoalType.DAILY_PAGES) }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            containerColor = c.surface,
            title = { Text("ساخت هدف جدید") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان هدف") })
                    OutlinedTextField(value = target, onValueChange = { target = it.filter { ch -> ch.isDigit() } }, label = { Text("مقدار هدف") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateGoal(title.ifBlank { type.labelFa }, type, target.toIntOrNull() ?: 20)
                        showCreate = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = c.primaryGold, contentColor = c.background)
                ) { Text("ثبت") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("انصراف") } }
        )
    }
}

@Composable
fun SettingsScreen(
    prefs: AppPreferences,
    onToggleTheme: () -> Unit,
    onTogglePersianDigits: (Boolean) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onExportBackup: (String?) -> String,
    onBack: () -> Unit
) {
    val c = LocalKetabkhanehColors.current
    var backupResult by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowForward, contentDescription = "بازگشت", tint = c.primaryText) }
                Text("تنظیمات", style = MaterialTheme.typography.headlineMedium, color = c.primaryText)
            }
        }

        item {
            EditorialCard {
                Text("ظاهر و نما", style = MaterialTheme.typography.titleMedium, color = c.primaryText)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("حالت نمایش: ${prefs.themeMode.labelFa}", color = c.primaryText)
                    Button(
                        onClick = onToggleTheme,
                        colors = ButtonDefaults.buttonColors(containerColor = c.primaryGold, contentColor = c.background)
                    ) { Text("تغییر پوسته") }
                }
                Spacer(Modifier.height(12.dp))
                Text("اندازه فونت: ${(prefs.fontScale * 100).toInt()}٪", color = c.secondaryText)
                Slider(
                    value = prefs.fontScale,
                    onValueChange = onFontScaleChange,
                    valueRange = 0.85f..1.3f
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("استفاده از اعداد فارسی", color = c.primaryText)
                    Switch(checked = prefs.usePersianDigits, onCheckedChange = onTogglePersianDigits)
                }
            }
        }

        item {
            EditorialCard {
                Text("اعلانات و یادآور مطالعه", style = MaterialTheme.typography.titleMedium, color = c.primaryText)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("یادآور روزانه مطالعه (پیش‌فرض خاموش)", color = c.secondaryText)
                    Switch(checked = prefs.dailyReadingReminderEnabled, onCheckedChange = onToggleReminder)
                }
            }
        }

        item {
            EditorialCard {
                Text("پشتیبان‌گیری محلی (JSON)", style = MaterialTheme.typography.titleMedium, color = c.primaryText)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { backupResult = onExportBackup(null) },
                    colors = ButtonDefaults.buttonColors(containerColor = c.primaryGold, contentColor = c.background)
                ) { Text("ایجاد فایل پشتیبان") }
                if (backupResult != null) {
                    Spacer(Modifier.height(6.dp))
                    Text("فایل ذخیره شد: $backupResult", style = MaterialTheme.typography.labelMedium, color = c.primaryGold)
                }
            }
        }
    }
}

@Composable
fun SearchScreen(
    onSearch: (String) -> SearchResultsBundle,
    onOpenBook: (Long) -> Unit,
    onBack: () -> Unit
) {
    val c = LocalKetabkhanehColors.current
    var query by remember { mutableStateOf("") }
    val results = remember(query) { onSearch(query) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowForward, contentDescription = "بازگشت", tint = c.primaryText) }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("مثلاً: کتاب‌های فانتزی که هنوز نخوانده‌ام") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(14.dp))
        results.naturalLanguageSummary?.let {
            Text(it, style = MaterialTheme.typography.labelMedium, color = c.primaryGold)
            Spacer(Modifier.height(8.dp))
        }
        if (query.isBlank()) {
            LiteraryEmptyState(
                icon = Icons.Outlined.Search,
                title = "جستجوی سراسری و هوشمند آفلاین",
                subtitle = "در کتاب‌ها، نویسندگان، یادداشت‌ها، نقل‌قول‌ها و برچسب‌ها جستجو کنید."
            )
        } else if (results.isEmpty) {
            LiteraryEmptyState(
                icon = Icons.Outlined.SearchOff,
                title = "نتیجه‌ای یافت نشد",
                subtitle = "عبارت دیگری را امتحان کنید."
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(results.books, key = { "b_${it.id}" }) { book ->
                    EditorialCard(onClick = { onOpenBook(book.id) }) {
                        Text(book.title, style = MaterialTheme.typography.titleMedium, color = c.primaryText)
                        Text(book.author, style = MaterialTheme.typography.bodyMedium, color = c.secondaryText)
                    }
                }
                items(results.notes, key = { "n_${it.id}" }) { note ->
                    EditorialCard {
                        Text(note.type.labelFa, style = MaterialTheme.typography.labelMedium, color = c.primaryGold)
                        Text(note.content, style = MaterialTheme.typography.bodyMedium, color = c.primaryText)
                    }
                }
            }
        }
    }
}

@Composable
fun AureliusScreen(
    onAsk: (String) -> String,
    onBack: () -> Unit
) {
    val c = LocalKetabkhanehColors.current
    var input by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(
            listOf("اورلیوس" to "درود! من اورلیوس، کتابدار و همراه آفلاین مطالعه شما هستم. درباره آمار، کتاب‌های نیمه‌تمام یا پیشنهاد مطالعه از من بپرسید.")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowForward, contentDescription = "بازگشت", tint = c.primaryText) }
            Text("اورلیوس — همراه مطالعه", style = MaterialTheme.typography.titleLarge, color = c.primaryText)
        }
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { (sender, text) ->
                EditorialCard {
                    Text(sender, style = MaterialTheme.typography.labelMedium, color = c.primaryGold)
                    Spacer(Modifier.height(4.dp))
                    Text(text, style = MaterialTheme.typography.bodyLarge, color = c.primaryText)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("پرسش خود را بنویسید...") },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    if (input.isNotBlank()) {
                        val q = input.trim()
                        val a = onAsk(q)
                        messages = messages + ("شما" to q) + ("اورلیوس" to a)
                        input = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = c.primaryGold, contentColor = c.background)
            ) { Text("ارسال") }
        }
    }
}
