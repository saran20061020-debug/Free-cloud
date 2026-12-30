package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ActivityAction
import com.example.data.ActivityEvent
import com.example.data.formatRelativeTime
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FileCategoryBadge
import com.example.ui.components.GlowingCard
import com.example.ui.theme.AmberFavorite
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.CoralPdf
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ActivityScreen(
    activities: List<ActivityEvent>,
    selectedFilter: ActivityAction?,
    onFilterChange: (ActivityAction?) -> Unit,
    modifier: Modifier = Modifier
) {
    val filters = listOf(
        null to "All",
        ActivityAction.UPLOADED to "Uploaded",
        ActivityAction.VIEWED to "Viewed",
        ActivityAction.EDITED to "Edited",
        ActivityAction.SHARED to "Shared",
        ActivityAction.STARRED to "Starred",
        ActivityAction.TRASHED to "Trash"
    )

    val filtered = remember(activities, selectedFilter) {
        if (selectedFilter == null) activities
        else activities.filter { it.actionEnum == selectedFilter }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { (action, label) ->
                FilterChip(
                    selected = selectedFilter == action,
                    onClick = { onFilterChange(action) },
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
        Spacer(modifier = Modifier.height(12.dp))
        if (filtered.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.History,
                title = "No recent activity",
                subtitle = "Every upload, view, rename, share, and restore event is tracked here in real time.",
                accentColor = NeonCyan
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.id }) { event ->
                    val badgeColor = when (event.actionEnum) {
                        ActivityAction.UPLOADED, ActivityAction.CREATED_FOLDER -> ElectricViolet
                        ActivityAction.SHARED -> EmeraldAccent
                        ActivityAction.STARRED -> AmberFavorite
                        ActivityAction.TRASHED, ActivityAction.DELETED -> CoralPdf
                        else -> NeonCyan
                    }
                    GlowingCard(
                        accentColor = badgeColor.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            FileCategoryBadge(category = event.categoryEnum, size = 44.dp, iconSize = 20.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = event.fileName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = buildString {
                                        append(event.actionEnum.verb)
                                        if (!event.detail.isNullOrBlank()) {
                                            append(" • ")
                                            append(event.detail)
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = badgeColor.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = formatRelativeTime(event.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (badgeColor == ElectricViolet) BrightViolet else badgeColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
