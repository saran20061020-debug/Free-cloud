package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CloudFile
import com.example.data.EntryKind
import com.example.data.FileCategory
import com.example.data.SortOption
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FileItemGridCard
import com.example.ui.components.FileItemListRow
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.CosmicCardElevated
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.FolderBreadcrumb
import com.google.firebase.Timestamp

@Composable
fun MyFilesScreen(
    files: List<CloudFile>,
    folderStack: List<FolderBreadcrumb>,
    searchQuery: String,
    selectedCategory: FileCategory?,
    gridView: Boolean,
    sortOption: SortOption,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (FileCategory?) -> Unit,
    onToggleGridView: () -> Unit,
    onSortChange: (SortOption) -> Unit,
    onJumpBreadcrumb: (Int) -> Unit,
    onUploadClick: () -> Unit,
    onNewFolderClick: () -> Unit,
    onFileClick: (CloudFile) -> Unit,
    onToggleStar: (CloudFile) -> Unit,
    onShare: (CloudFile) -> Unit,
    onRename: (CloudFile) -> Unit,
    onTrash: (CloudFile) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentParentId = folderStack.lastOrNull()?.id.orEmpty()
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val filtered = remember(files, currentParentId, searchQuery, selectedCategory, sortOption) {
        val base = files.filter { file ->
            val matchesQuery = searchQuery.isBlank() || file.name.contains(searchQuery.trim(), ignoreCase = true)
            val matchesFolder = if (searchQuery.isNotBlank() || selectedCategory != null) {
                true
            } else {
                file.parentFolderId == currentParentId
            }
            val matchesCategory = when (selectedCategory) {
                null -> true
                FileCategory.FOLDER -> file.kindEnum == EntryKind.FOLDER
                else -> file.categoryEnum == selectedCategory
            }
            matchesQuery && matchesFolder && matchesCategory
        }
        when (sortOption) {
            SortOption.RECENT -> base.sortedWith(
                compareByDescending<CloudFile> { it.kindEnum == EntryKind.FOLDER }
                    .thenByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            )
            SortOption.NAME -> base.sortedWith(
                compareByDescending<CloudFile> { it.kindEnum == EntryKind.FOLDER }
                    .thenBy { it.name.lowercase() }
            )
            SortOption.SIZE -> base.sortedByDescending { it.sizeBytes }
            SortOption.TYPE -> base.sortedBy { it.category }
        }
    }

    val filterCategories = listOf(
        null to "All",
        FileCategory.FOLDER to "Folders",
        FileCategory.DOCUMENT to "Docs",
        FileCategory.PDF to "PDFs",
        FileCategory.IMAGE to "Images",
        FileCategory.EXCEL to "Excel",
        FileCategory.VIDEO to "Videos"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search files, folders…", color = TextSecondary) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = CosmicBorder,
                focusedContainerColor = CosmicCard,
                unfocusedContainerColor = CosmicCard,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("my_files_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Action Buttons Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = onUploadClick,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("files_upload_button")
            ) {
                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Upload")
            }
            OutlinedButton(
                onClick = onNewFolderClick,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("files_new_folder_button")
            ) {
                Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Folder", color = TextPrimary)
            }
            IconButton(
                onClick = onToggleGridView,
                modifier = Modifier.testTag("toggle_view_mode_button")
            ) {
                Icon(
                    imageVector = if (gridView) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                    contentDescription = if (gridView) "Switch to list view" else "Switch to grid view",
                    tint = BrightViolet
                )
            }
            Box {
                IconButton(
                    onClick = { sortMenuExpanded = true },
                    modifier = Modifier.testTag("sort_files_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = "Sort files", tint = TextSecondary)
                }
                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = { sortMenuExpanded = false },
                    containerColor = CosmicCardElevated
                ) {
                    SortOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (option == sortOption) "✓ ${option.label}" else option.label,
                                    color = if (option == sortOption) NeonCyan else TextPrimary
                                )
                            },
                            onClick = {
                                sortMenuExpanded = false
                                onSortChange(option)
                            }
                        )
                    }
                }
            }
        }

        // Breadcrumbs if inside a folder
        if (folderStack.isNotEmpty() && searchQuery.isBlank() && selectedCategory == null) {
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                item {
                    Text(
                        text = "My Files",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrightViolet,
                        modifier = Modifier
                            .clickable { onJumpBreadcrumb(-1) }
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                    )
                }
                items(folderStack.size) { index ->
                    val crumb = folderStack[index]
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                        Text(
                            text = crumb.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (index == folderStack.lastIndex) TextPrimary else BrightViolet,
                            modifier = Modifier
                                .clickable { onJumpBreadcrumb(index) }
                                .padding(vertical = 6.dp, horizontal = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Category Filter Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filterCategories) { (category, label) ->
                val isSelected = selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { onCategoryChange(category) },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = CosmicCard,
                        labelColor = TextSecondary,
                        selectedContainerColor = ElectricViolet.copy(alpha = 0.28f),
                        selectedLabelColor = TextPrimary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.FolderOpen,
                title = if (searchQuery.isNotBlank()) "No matching files" else "This folder is empty",
                subtitle = if (searchQuery.isNotBlank()) "Try a different keyword or clear your category filter."
                else "Upload documents, PDFs, images, or Excel sheets to organize them here.",
                actionLabel = if (searchQuery.isNotBlank()) "Clear Search" else "Upload Files",
                onAction = {
                    if (searchQuery.isNotBlank()) onSearchChange("") else onUploadClick()
                },
                accentColor = BrightViolet
            )
        } else if (gridView) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.id }) { file ->
                    FileItemGridCard(
                        file = file,
                        onClick = { onFileClick(file) },
                        onToggleStar = { onToggleStar(file) },
                        onShare = { onShare(file) },
                        onRename = { onRename(file) },
                        onTrash = { onTrash(file) }
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.id }) { file ->
                    FileItemListRow(
                        file = file,
                        onClick = { onFileClick(file) },
                        onToggleStar = { onToggleStar(file) },
                        onShare = { onShare(file) },
                        onRename = { onRename(file) },
                        onTrash = { onTrash(file) }
                    )
                }
            }
        }
    }
}
