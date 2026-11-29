package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DocumentRepository
import com.example.model.DocumentCategory
import com.example.model.ScannedDocument
import com.example.ui.components.CategoryChipsBar
import com.example.ui.components.DocumentGridCard
import com.example.ui.components.DocumentListRow
import com.example.ui.components.TopSyncBanner
import com.example.ui.theme.CamScannerEmerald
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onScanClick: () -> Unit,
    onDocumentClick: (ScannedDocument) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenOcr: (ScannedDocument) -> Unit,
    onShareDocument: (ScannedDocument) -> Unit,
    onExportPdf: (ScannedDocument) -> Unit,
    modifier: Modifier = Modifier
) {
    val documents by DocumentRepository.documents.collectAsState()
    val settings by DocumentRepository.settings.collectAsState()

    var isGridView by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(DocumentCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val categoryCounts = remember(documents) {
        val map = mutableMapOf<DocumentCategory, Int>()
        map[DocumentCategory.ALL] = documents.size
        DocumentCategory.values().filter { it != DocumentCategory.ALL }.forEach { cat ->
            map[cat] = documents.count { it.category == cat }
        }
        map
    }

    val filteredDocs = remember(documents, selectedCategory, searchQuery) {
        documents.filter { doc ->
            val matchesCategory = (selectedCategory == DocumentCategory.ALL) || (doc.category == selectedCategory)
            val matchesSearch = searchQuery.isBlank() ||
                    doc.title.contains(searchQuery, ignoreCase = true) ||
                    doc.pages.any { it.extractedBanglaText.contains(searchQuery, ignoreCase = true) }
            matchesCategory && matchesSearch
        }
    }

    val syncedCount = documents.count { it.isSynced }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground),
        containerColor = DarkBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // App Header matching user's Flutter UI design
            PaddingRowHeader(
                isSearchActive = isSearchActive,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onToggleSearch = {
                    isSearchActive = !isSearchActive
                    if (!isSearchActive) searchQuery = ""
                },
                isGridView = isGridView,
                onToggleGridView = { isGridView = !isGridView },
                onOpenSettings = onOpenSettings
            )

            // Cloud Auto-Sync Banner
            TopSyncBanner(
                syncedCount = syncedCount,
                totalCount = documents.size,
                usedMb = settings.storageUsedMb,
                totalMb = settings.storageTotalMb,
                onSyncNow = {
                    DocumentRepository.triggerSync()
                    scope.launch {
                        snackbarHostState.showSnackbar("All documents backed up to Banglivo Cloud.")
                    }
                }
            )

            // Filter Chips
            CategoryChipsBar(
                selectedCategory = selectedCategory,
                onCategorySelected = { selectedCategory = it },
                categoryCounts = categoryCounts
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Document List / Grid
            if (filteredDocs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = DarkSurface,
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = CamScannerEmerald,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (searchQuery.isNotBlank()) "No matching documents" else "No documents found",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap the camera FAB below to scan a document.",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                }
            } else {
                if (isGridView) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 90.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize().testTag("documents_grid")
                    ) {
                        items(filteredDocs, key = { it.id }) { doc ->
                            DocumentGridCard(
                                document = doc,
                                onClick = { onDocumentClick(doc) },
                                onDelete = {
                                    DocumentRepository.deleteDocument(doc.id)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Deleted \"${doc.title}\"")
                                    }
                                },
                                onShare = { onShareDocument(doc) },
                                onExportPdf = { onExportPdf(doc) },
                                onOcrExtract = { onOpenOcr(doc) },
                                onToggleFavorite = { DocumentRepository.toggleFavorite(doc.id) }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 90.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize().testTag("documents_list")
                    ) {
                        items(filteredDocs, key = { it.id }) { doc ->
                            DocumentListRow(
                                document = doc,
                                onClick = { onDocumentClick(doc) },
                                onDelete = {
                                    DocumentRepository.deleteDocument(doc.id)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Deleted \"${doc.title}\"")
                                    }
                                },
                                onShare = { onShareDocument(doc) },
                                onExportPdf = { onExportPdf(doc) },
                                onOcrExtract = { onOpenOcr(doc) },
                                onToggleFavorite = { DocumentRepository.toggleFavorite(doc.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaddingRowHeader(
    isSearchActive: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onToggleSearch: () -> Unit,
    isGridView: Boolean,
    onToggleGridView: () -> Unit,
    onOpenSettings: () -> Unit
) {
    PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isSearchActive) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search scanned files or Bangla text...", fontSize = 13.sp, color = TextMuted) },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("search_text_field"),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedBorderColor = CamScannerEmerald,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f)
                ),
                trailingIcon = {
                    IconButton(onClick = onToggleSearch) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextWhite, modifier = Modifier.size(18.dp))
                    }
                }
            )
        } else {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Banglivo Scanner",
                    color = TextWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Mobile Document & Bangla OCR",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleSearch, modifier = Modifier.size(36.dp).testTag("toggle_search_button")) {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = TextWhite, modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onToggleGridView, modifier = Modifier.size(36.dp).testTag("toggle_view_mode_button")) {
                    Icon(
                        imageVector = if (isGridView) Icons.Default.ViewList else Icons.Default.GridView,
                        contentDescription = "View Toggle",
                        tint = TextWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onOpenSettings, modifier = Modifier.size(36.dp).testTag("home_settings_button")) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = TextWhite, modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}
