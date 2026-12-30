package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CloudFile
import com.example.data.formatFileSize
import com.example.data.formatRelativeTime
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FileCategoryBadge
import com.example.ui.components.GlowingCard
import com.example.ui.theme.CoralPdf
import com.example.ui.theme.CosmicCardElevated
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TrashScreen(
    trashedFiles: List<CloudFile>,
    onRestore: (CloudFile) -> Unit,
    onDeleteForever: (CloudFile) -> Unit,
    onEmptyTrash: () -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmEmpty by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        if (trashedFiles.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${trashedFiles.size} item(s) in Trash",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextSecondary
                )
                OutlinedButton(
                    onClick = { confirmEmpty = true },
                    border = BorderStroke(1.dp, CoralPdf.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = CoralPdf, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Empty Trash", color = CoralPdf)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (trashedFiles.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.DeleteOutline,
                title = "Trash is empty",
                subtitle = "Deleted files move here first so you can restore them anytime before permanent removal.",
                accentColor = CoralPdf
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(trashedFiles, key = { it.id }) { file ->
                    GlowingCard(
                        accentColor = CoralPdf.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FileCategoryBadge(category = file.categoryEnum, size = 42.dp, iconSize = 20.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = file.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${formatFileSize(file.sizeBytes)} • Deleted ${formatRelativeTime(file.trashedAt ?: file.updatedAt)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = { onRestore(file) },
                                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.6f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.RestoreFromTrash, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Restore", color = EmeraldAccent)
                                }
                                Button(
                                    onClick = { onDeleteForever(file) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CoralPdf.copy(alpha = 0.22f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = CoralPdf, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Delete", color = CoralPdf)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmEmpty) {
        AlertDialog(
            onDismissRequest = { confirmEmpty = false },
            containerColor = CosmicCardElevated,
            title = { Text("Empty Trash?", color = TextPrimary) },
            text = {
                Text(
                    "All ${trashedFiles.size} item(s) in Trash will be permanently deleted and cannot be recovered.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmEmpty = false
                        onEmptyTrash()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPdf)
                ) {
                    Text("Delete All", color = TextPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmEmpty = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
