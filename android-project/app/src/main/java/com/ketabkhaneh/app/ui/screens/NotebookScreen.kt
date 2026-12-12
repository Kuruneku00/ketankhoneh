package com.ketabkhaneh.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ketabkhaneh.app.core.JalaliCalendar
import com.ketabkhaneh.app.database.NoteEntity
import com.ketabkhaneh.app.database.NoteType
import com.ketabkhaneh.app.designsystem.*
import com.ketabkhaneh.app.settings.AppPreferences

@Composable
fun NotebookScreen(
    notes: List<NoteEntity>,
    prefs: AppPreferences,
    onSaveNote: (NoteType, String, String, String, Int?, String) -> Unit,
    onTrashNote: (NoteEntity) -> Unit,
    onOpenSearch: () -> Unit
) {
    val c = LocalKetabkhanehColors.current
    var selectedTab by remember { mutableStateOf<NoteType?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filtered = remember(notes, selectedTab) {
        if (selectedTab == null) notes else notes.filter { it.type == selectedTab }
    }

    Scaffold(
        containerColor = c.background,
        floatingActionButton = {
            if (notes.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = c.primaryGold,
                    contentColor = c.background,
                    modifier = Modifier.padding(bottom = 72.dp)
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = "ثبت یادداشت")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(bottom = 72.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.HistoryEdu, contentDescription = null, tint = c.primaryGold)
                    Spacer(Modifier.width(10.dp))
                    Text("دفترچه", style = MaterialTheme.typography.headlineMedium, color = c.primaryText)
                }
                IconButton(onClick = onOpenSearch) {
                    Icon(Icons.Outlined.Search, contentDescription = "جستجو", tint = c.primaryText)
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    NoteTabChip("همه", selectedTab == null) { selectedTab = null }
                }
                items(NoteType.entries) { type ->
                    NoteTabChip(type.labelFa, selectedTab == type) { selectedTab = type }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LiteraryEmptyState(
                        icon = Icons.Outlined.HistoryEdu,
                        title = "دفترچه شما خالی است",
                        subtitle = "اولین یادداشت یا نقل‌قول محبوب خود را ثبت کنید.",
                        actionLabel = "+ ثبت یادداشت",
                        onAction = { showCreateDialog = true }
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { note ->
                        EditorialCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = note.type.labelFa,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.primaryGold,
                                    fontWeight = FontWeight.SemiBold
                                )
                                IconButton(onClick = { onTrashNote(note) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "انتقال به سطل زباله", tint = c.secondaryText)
                                }
                            }
                            Text(
                                text = note.content,
                                style = MaterialTheme.typography.bodyLarge,
                                color = c.primaryText
                            )
                            if (note.bookTitle.isNotBlank() || note.authorName.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = listOf(note.bookTitle, note.authorName).filter { it.isNotBlank() }.joinToString(" · "),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.secondaryText
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = JalaliCalendar.fromEpochMillis(note.createdAt).formatShort(prefs.usePersianDigits),
                                style = MaterialTheme.typography.labelMedium,
                                color = c.secondaryText
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateNoteDialog(
            onDismiss = { showCreateDialog = false },
            onSave = { type, content, bookTitle, author, page, tags ->
                onSaveNote(type, content, bookTitle, author, page, tags)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun NoteTabChip(label: String, active: Boolean, onClick: () -> Unit) {
    val c = LocalKetabkhanehColors.current
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (active) c.primaryGold else c.surface,
        border = BorderStroke(1.dp, if (active) c.primaryGold else c.hairlineBorder)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium,
            color = if (active) c.background else c.primaryText
        )
    }
}

@Composable
private fun CreateNoteDialog(
    onDismiss: () -> Unit,
    onSave: (NoteType, String, String, String, Int?, String) -> Unit
) {
    val c = LocalKetabkhanehColors.current
    var type by remember { mutableStateOf(NoteType.PERSONAL_NOTE) }
    var content by remember { mutableStateOf("") }
    var bookTitle by remember { mutableStateOf("") }
    var authorName by remember { mutableStateOf("") }
    var pageText by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        title = { Text("ثبت در دفترچه") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(NoteType.entries) { item ->
                        FilterChip(
                            selected = type == item,
                            onClick = { type = item },
                            label = { Text(item.labelFa) }
                        )
                    }
                }
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text(if (type == NoteType.FAVORITE_QUOTATION) "متن نقل‌قول *" else "متن یادداشت *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bookTitle,
                    onValueChange = { bookTitle = it },
                    label = { Text("نام کتاب (اختیاری)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = authorName,
                        onValueChange = { authorName = it },
                        label = { Text("نویسنده") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = pageText,
                        onValueChange = { pageText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("صفحه") },
                        singleLine = true,
                        modifier = Modifier.weight(0.6f)
                    )
                }
                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("برچسب‌ها (با ویرگول جدا کنید)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (content.isNotBlank()) {
                        onSave(type, content, bookTitle, authorName, pageText.toIntOrNull(), tags)
                    }
                },
                enabled = content.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = c.primaryGold, contentColor = c.background)
            ) {
                Text("ذخیره")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف", color = c.secondaryText) }
        }
    )
}
