package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ShareAccess
import com.example.data.SharedFileRecord
import com.example.data.formatFileSize
import com.example.data.formatRelativeTime
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FileCategoryBadge
import com.example.ui.components.GlowingCard
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.CoralPdf
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SharedFilesScreen(
    sharedByMe: List<SharedFileRecord>,
    sharedWithMe: List<SharedFileRecord>,
    onGoToFiles: () -> Unit,
    onTogglePermission: (SharedFileRecord, ShareAccess) -> Unit,
    onRevokeShare: (SharedFileRecord) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var tab by remember { mutableIntStateOf(0) }
    val clipboard = LocalClipboardManager.current
    val itemsToShow = if (tab == 0) sharedByMe else sharedWithMe

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = tab == 0,
                onClick = { tab = 0 },
                label = { Text("Shared by me (${sharedByMe.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = CosmicCard,
                    labelColor = TextSecondary,
                    selectedContainerColor = ElectricViolet.copy(alpha = 0.28f),
                    selectedLabelColor = TextPrimary
                )
            )
            FilterChip(
                selected = tab == 1,
                onClick = { tab = 1 },
                label = { Text("Shared with me (${sharedWithMe.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = CosmicCard,
                    labelColor = TextSecondary,
                    selectedContainerColor = NeonCyan.copy(alpha = 0.22f),
                    selectedLabelColor = NeonCyan
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (itemsToShow.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.Share,
                title = if (tab == 0) "No shared files yet" else "Nothing shared with you yet",
                subtitle = if (tab == 0) "Open any file or folder in My Files and tap Share to invite collaborators."
                else "Files shared with your verified Google email will appear here automatically.",
                actionLabel = if (tab == 0) "Browse My Files" else null,
                onAction = if (tab == 0) onGoToFiles else null,
                accentColor = EmeraldAccent
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(itemsToShow, key = { it.id }) { record ->
                    GlowingCard(
                        accentColor = if (tab == 0) EmeraldAccent.copy(alpha = 0.55f) else NeonCyan.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FileCategoryBadge(category = record.categoryEnum, size = 44.dp, iconSize = 22.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = record.fileName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (tab == 0) {
                                            "${formatFileSize(record.sizeBytes)} • ${formatRelativeTime(record.updatedAt ?: record.createdAt)}"
                                        } else {
                                            "From ${record.ownerName} • ${formatFileSize(record.sizeBytes)}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (record.permissionEnum == ShareAccess.EDIT) BrightViolet.copy(alpha = 0.2f)
                                    else NeonCyan.copy(alpha = 0.16f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (record.permissionEnum == ShareAccess.EDIT) BrightViolet.copy(alpha = 0.45f)
                                        else NeonCyan.copy(alpha = 0.45f)
                                    )
                                ) {
                                    Text(
                                        text = record.permissionEnum.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (record.permissionEnum == ShareAccess.EDIT) BrightViolet else NeonCyan,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (record.sharedWithEmails.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    record.sharedWithEmails.forEach { email ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = CosmicCard
                                        ) {
                                            Text(
                                                text = email,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(onClick = {
                                        val link = "https://freecloud.app/s/${record.shareLinkToken}"
                                        clipboard.setText(AnnotatedString(link))
                                        onNotify("Share link copied!")
                                    }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy share link", tint = NeonCyan, modifier = Modifier.size(20.dp))
                                    }
                                    if (tab == 0) {
                                        FilterChip(
                                            selected = false,
                                            onClick = {
                                                val next = if (record.permissionEnum == ShareAccess.EDIT) ShareAccess.VIEW else ShareAccess.EDIT
                                                onTogglePermission(record, next)
                                            },
                                            label = {
                                                Text(if (record.permissionEnum == ShareAccess.EDIT) "Switch to View" else "Allow Edit")
                                            }
                                        )
                                    }
                                }
                                if (tab == 0) {
                                    IconButton(onClick = { onRevokeShare(record) }) {
                                        Icon(Icons.Rounded.LinkOff, contentDescription = "Revoke share", tint = CoralPdf, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
