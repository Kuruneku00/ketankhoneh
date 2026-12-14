package com.ketabkhaneh.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ketabkhaneh.app.core.PersianDigits
import com.ketabkhaneh.app.database.BookEntity
import com.ketabkhaneh.app.designsystem.EditorialCard
import com.ketabkhaneh.app.designsystem.LocalKetabkhanehColors
import com.ketabkhaneh.app.designsystem.LocalReadingWorldConfig
import com.ketabkhaneh.app.settings.AppPreferences
import com.ketabkhaneh.app.ui.TimerUiState

@Composable
fun TimerScreen(
    timerState: TimerUiState,
    books: List<BookEntity>,
    prefs: AppPreferences,
    onTogglePlayPause: () -> Unit,
    onReset: () -> Unit,
    onStopAndSave: () -> Unit,
    onTogglePomodoro: (Boolean) -> Unit,
    onSelectBook: (Long?) -> Unit,
    onConfirmSaveSession: (pagesRead: Int, note: String) -> Unit,
    onDismissConfirmation: () -> Unit
) {
    val c = LocalKetabkhanehColors.current
    val worldConfig = LocalReadingWorldConfig.current
    val selectedBook = books.firstOrNull { it.id == timerState.selectedBookId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 20.dp)
            .padding(bottom = 84.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Timer, contentDescription = null, tint = c.primaryGold)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("تایمر مطالعه", style = MaterialTheme.typography.headlineMedium, color = c.primaryText)
                Text(
                    worldConfig.world?.let { "${it.titleFa} · ${worldConfig.effectiveTimeLabelFa}" }
                        ?: worldConfig.effectiveTimeLabelFa,
                    style = MaterialTheme.typography.labelMedium,
                    color = c.secondaryText
                )
            }
            IconButton(onClick = { onTogglePomodoro(!timerState.isPomodoro) }) {
                Icon(Icons.Outlined.Tune, contentDescription = "حالت پومودورو", tint = c.secondaryText)
            }
        }

        Spacer(Modifier.weight(0.5f))

        // Circular Timer Dial with world-coordinated radial aura
        Box(
            modifier = Modifier
                .size(238.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(worldConfig.ambientGlowColor.copy(alpha = 0.22f), Color.Transparent)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(226.dp)
                    .clip(CircleShape)
                    .background(c.surface)
                    .border(4.dp, c.primaryGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Outlined.AutoStories,
                    contentDescription = null,
                    tint = c.primaryGold,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = PersianDigits.formatTimerClock(timerState.elapsedSeconds, prefs.usePersianDigits),
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    color = c.primaryText
                )
                    Text(
                        text = if (timerState.isPomodoro) "پومودورو ۲۵ دقیقه‌ای" else "دقیقه : ثانیه",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.secondaryText
                    )
                }
            }
        }

        Spacer(Modifier.height(28.dp))

        // Controls: Reset | Play-Pause | Stop
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedIconButton(
                onClick = onReset,
                modifier = Modifier.size(52.dp),
                border = BorderStroke(1.dp, c.hairlineBorder)
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = "بازنشانی", tint = c.primaryText)
            }

            Button(
                onClick = onTogglePlayPause,
                modifier = Modifier.size(72.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = c.primaryGold, contentColor = c.background)
            ) {
                Icon(
                    imageVector = if (timerState.isRunning && !timerState.isPaused) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                    contentDescription = if (timerState.isRunning && !timerState.isPaused) "توقف موقت" else "شروع",
                    modifier = Modifier.size(36.dp)
                )
            }

            OutlinedIconButton(
                onClick = onStopAndSave,
                modifier = Modifier.size(52.dp),
                border = BorderStroke(1.dp, c.hairlineBorder)
            ) {
                Icon(Icons.Outlined.Stop, contentDescription = "پایان جلسه", tint = c.primaryText)
            }
        }

        Spacer(Modifier.height(22.dp))

        // Pomodoro Switch Pill
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = c.surface,
            border = BorderStroke(1.dp, c.hairlineBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("حالت پومودورو", style = MaterialTheme.typography.bodyMedium, color = c.primaryText)
                Switch(
                    checked = timerState.isPomodoro,
                    onCheckedChange = onTogglePomodoro
                )
            }
        }

        Spacer(Modifier.weight(0.6f))

        // Active Session Card
        EditorialCard {
            Text(
                text = selectedBook?.title ?: "جلسه مطالعه جدید",
                style = MaterialTheme.typography.titleMedium,
                color = c.primaryText
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (selectedBook != null) "در حال ثبت پیشرفت برای این کتاب"
                else "شروع کنید و لذت ببرید! پس از پایان می‌توانید صفحات خوانده‌شده را ثبت کنید.",
                style = MaterialTheme.typography.bodyMedium,
                color = c.secondaryText
            )
            if (books.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                var menuOpen by remember { mutableStateOf(false) }
                Box {
                    OutlinedButton(onClick = { menuOpen = true }) {
                        Text(selectedBook?.title ?: "انتخاب کتاب از کتابخانه")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("مطالعه آزاد (بدون کتاب)") },
                            onClick = { onSelectBook(null); menuOpen = false }
                        )
                        books.forEach { book ->
                            DropdownMenuItem(
                                text = { Text(book.title) },
                                onClick = { onSelectBook(book.id); menuOpen = false }
                            )
                        }
                    }
                }
            }
        }
    }

    if (timerState.pendingSessionConfirmation) {
        SessionConfirmationDialog(
            elapsedSeconds = timerState.elapsedSeconds,
            bookTitle = selectedBook?.title,
            usePersianDigits = prefs.usePersianDigits,
            onDismiss = onDismissConfirmation,
            onSave = onConfirmSaveSession
        )
    }
}

@Composable
private fun SessionConfirmationDialog(
    elapsedSeconds: Long,
    bookTitle: String?,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onSave: (Int, String) -> Unit
) {
    val c = LocalKetabkhanehColors.current
    var pages by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        titleContentColor = c.primaryText,
        textContentColor = c.secondaryText,
        tonalElevation = 0.dp,
        title = { Text("تایید و ذخیره جلسه مطالعه") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "مدت زمان ثبت‌شده: ${PersianDigits.formatTimerClock(elapsedSeconds, usePersianDigits)}" +
                        (if (bookTitle != null) "\nکتاب: $bookTitle" else ""),
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.secondaryText
                )
                OutlinedTextField(
                    value = pages,
                    onValueChange = { pages = it.filter { ch -> ch.isDigit() } },
                    label = { Text("تعداد صفحات خوانده‌شده") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("یادداشت کوتاه جلسه (اختیاری)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(pages.toIntOrNull() ?: 0, note) },
                colors = ButtonDefaults.buttonColors(containerColor = c.primaryGold, contentColor = c.background)
            ) {
                Text("ثبت نهایی")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("لغو", color = c.secondaryText) }
        }
    )
}
