package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.CloudFile
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FileItemListRow
import com.example.ui.theme.AmberFavorite

@Composable
fun FavoritesScreen(
    favorites: List<CloudFile>,
    onGoToFiles: () -> Unit,
    onFileClick: (CloudFile) -> Unit,
    onToggleStar: (CloudFile) -> Unit,
    onShare: (CloudFile) -> Unit,
    onRename: (CloudFile) -> Unit,
    onTrash: (CloudFile) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        if (favorites.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.Star,
                title = "No favorites yet",
                subtitle = "Star important documents, PDFs, or folders for quick one-tap access here.",
                actionLabel = "Go to My Files",
                onAction = onGoToFiles,
                accentColor = AmberFavorite
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(favorites, key = { it.id }) { file ->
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
