package com.ketabkhaneh.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ketabkhaneh.app.core.PersianDigits
import com.ketabkhaneh.app.database.*
import com.ketabkhaneh.app.designsystem.*
import com.ketabkhaneh.app.settings.AppPreferences

@Composable
fun LibraryScreen(
    books: List<BookEntity>,
    prefs: AppPreferences,
    onAddBook: (title: String, author: String, pages: Int, genre: String, isbn: String, format: BookFormat, coverUri: Uri?) -> Unit,
    onOpenBookDetail: (Long) -> Unit,
    onOpenSearch: () -> Unit,
    showAddDialogInitially: Boolean = false,
    onDismissInitialAdd: () -> Unit = {}
) {
    val c = LocalKetabkhanehColors.current
    var selectedFilter by remember { mutableStateOf("همه") }
    var viewMode by remember { mutableStateOf(LibraryViewMode.GRID) }
    var showAddDialog by remember(showAddDialogInitially) { mutableStateOf(showAddDialogInitially) }

    val filters = listOf("همه", "در حال مطالعه", "تمام شده", "علاقه‌مندی‌ها")
    val filteredBooks = remember(books, selectedFilter) {
        when (selectedFilter) {
            "در حال مطالعه" -> books.filter { it.status == ReadingStatus.CURRENTLY_READING }
            "تمام شده" -> books.filter { it.status == ReadingStatus.COMPLETED }
            "علاقه‌مندی‌ها" -> books.filter { it.isFavorite }
            else -> books
        }
    }

    Scaffold(
        containerColor = c.background,
        floatingActionButton = {
            if (books.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = c.primaryGold,
                    contentColor = c.background,
                    modifier = Modifier.padding(bottom = 72.dp)
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "افزودن کتاب")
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
                    Icon(Icons.Outlined.MenuBook, contentDescription = null, tint = c.primaryGold)
                    Spacer(Modifier.width(10.dp))
                    Text("کتابخانه", style = MaterialTheme.typography.headlineMedium, color = c.primaryText)
                }
                Row {
                    IconButton(onClick = {
                        viewMode = when (viewMode) {
                            LibraryViewMode.GRID -> LibraryViewMode.LIST
                            LibraryViewMode.LIST -> LibraryViewMode.SHELF
                            LibraryViewMode.SHELF -> LibraryViewMode.GRID
                        }
                    }) {
                        Icon(
                            imageVector = when (viewMode) {
                                LibraryViewMode.GRID -> Icons.Outlined.GridView
                                LibraryViewMode.LIST -> Icons.Outlined.ViewList
                                LibraryViewMode.SHELF -> Icons.Outlined.ViewColumn
                            },
                            contentDescription = "نمای کتابخانه",
                            tint = c.primaryGold
                        )
                    }
                    IconButton(onClick = onOpenSearch) {
                        Icon(Icons.Outlined.Search, contentDescription = "جستجو", tint = c.primaryText)
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { filter ->
                    val active = selectedFilter == filter
                    Surface(
                        modifier = Modifier.clickable { selectedFilter = filter },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) c.primaryGold else c.surface,
                        border = BorderStroke(1.dp, if (active) c.primaryGold else c.hairlineBorder)
                    ) {
                        Text(
                            text = filter,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) c.background else c.primaryText,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (filteredBooks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LiteraryEmptyState(
                        icon = Icons.Outlined.LocalLibrary,
                        title = if (books.isEmpty()) "کتابخانه شما خالی است" else "کتابی در این دسته یافت نشد",
                        subtitle = if (books.isEmpty()) "برای شروع، اولین کتاب خود را اضافه کنید." else "فیلتر دیگری را امتحان کنید یا کتاب تازه‌ای بیفزایید.",
                        actionLabel = "+ افزودن کتاب",
                        onAction = { showAddDialog = true }
                    )
                }
            } else when (viewMode) {
                LibraryViewMode.GRID, LibraryViewMode.SHELF -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(filteredBooks, key = { it.id }) { book ->
                            Column(
                                modifier = Modifier.clickable { onOpenBookDetail(book.id) },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                BookCoverView(
                                    coverPath = book.coverPath,
                                    title = book.title,
                                    width = 96.dp,
                                    height = 138.dp
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = book.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.primaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (viewMode == LibraryViewMode.SHELF) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(c.softGold.copy(alpha = 0.45f))
                                    )
                                }
                            }
                        }
                    }
                }
                LibraryViewMode.LIST -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredBooks, key = { it.id }) { book ->
                            EditorialCard(onClick = { onOpenBookDetail(book.id) }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    BookCoverView(book.coverPath, book.title, width = 56.dp, height = 82.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(book.title, style = MaterialTheme.typography.titleMedium, color = c.primaryText)
                                        if (book.author.isNotBlank()) {
                                            Text(book.author, style = MaterialTheme.typography.bodyMedium, color = c.secondaryText)
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "${book.status.labelFa} · ${PersianDigits.formatNumber((book.progressFraction * 100).toInt(), prefs.usePersianDigits)}٪",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = c.primaryGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddBookDialog(
            onDismiss = {
                showAddDialog = false
                onDismissInitialAdd()
            },
            onConfirm = { title, author, pages, genre, isbn, format, uri ->
                onAddBook(title, author, pages, genre, isbn, format, uri)
                showAddDialog = false
                onDismissInitialAdd()
            }
        )
    }
}

@Composable
fun AddBookDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int, String, String, BookFormat, Uri?) -> Unit
) {
    val c = LocalKetabkhanehColors.current
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var pagesText by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("") }
    var isbn by remember { mutableStateOf("") }
    var format by remember { mutableStateOf(BookFormat.PRINTED) }
    var pickedCoverUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedCoverUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        titleContentColor = c.primaryText,
        title = { Text("افزودن کتاب جدید") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان کتاب *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("نویسنده") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pagesText,
                        onValueChange = { pagesText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("تعداد صفحات") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = genre,
                        onValueChange = { genre = it },
                        label = { Text("ژانر") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = isbn,
                    onValueChange = { isbn = it },
                    label = { Text("شابک (ISBN)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BookFormat.entries.forEach { item ->
                        FilterChip(
                            selected = format == item,
                            onClick = { format = item },
                            label = { Text(item.labelFa) }
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Image, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (pickedCoverUri != null) "تصویر جلد انتخاب شد" else "انتخاب تصویر جلد از گالری")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title, author, pagesText.toIntOrNull() ?: 0, genre, isbn, format, pickedCoverUri)
                    }
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = c.primaryGold, contentColor = c.background)
            ) {
                Text("ذخیره کتاب")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف", color = c.secondaryText) }
        }
    )
}
