package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CloudFile
import com.example.data.EntryKind
import com.example.data.StorageOverviewStats
import com.example.data.formatFileSize
import com.example.ui.components.FileCategoryBadge
import com.example.ui.components.GlowingCard
import com.example.ui.components.SparklineChart
import com.example.ui.components.StorageDonutGauge
import com.example.ui.components.categoryVisualFor
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.CoralPdf
import com.example.ui.theme.CosmicCardElevated
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StorageScreen(
    stats: StorageOverviewStats,
    activeFiles: List<CloudFile>,
    localCacheBytes: Long,
    onFileClick: (CloudFile) -> Unit,
    onGoToTrash: () -> Unit,
    onClearCache: () -> Unit,
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val largestFiles = activeFiles
        .filter { it.kindEnum == EntryKind.FILE }
        .sortedByDescending { it.sizeBytes }
        .take(5)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Main Donut Gauge Card
        item {
            GlowingCard(accentColor = NeonCyan.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    StorageDonutGauge(
                        progress = stats.usedFraction,
                        percentText = "${stats.usedPercent}%",
                        subtitle = "Used",
                        size = 158.dp,
                        strokeWidth = 15.dp
                    )
                    Text(
                        text = "${formatFileSize(stats.usedBytes)} of ${formatFileSize(stats.quotaBytes)} used",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        LegendChip(color = ElectricViolet, label = "Used: ${formatFileSize(stats.usedBytes)}")
                        LegendChip(color = NeonCyan, label = "Free: ${formatFileSize(stats.freeBytes)}")
                    }
                    SparklineChart(
                        points = listOf(0.4f, 0.9f, 1.3f, 1.1f, 1.9f, 2.5f, 2.8f, 3.3f),
                        lineColor = BrightViolet,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = onClearCache,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = NeonCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Clear ${formatFileSize(localCacheBytes)}", color = NeonCyan, maxLines = 1)
                        }
                        Button(
                            onClick = onUpgradeClick,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Upgrade Plan", color = TextPrimary)
                        }
                    }
                }
            }
        }

        // Category Breakdown Card
        item {
            GlowingCard(accentColor = BrightViolet.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Storage by Category", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    stats.categoryStats.forEach { catStat ->
                        val visual = categoryVisualFor(catStat.category)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                FileCategoryBadge(category = catStat.category, size = 34.dp, iconSize = 16.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "${catStat.category.label} (${catStat.count})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = formatFileSize(catStat.bytes),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = visual.primaryColor
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CosmicCardElevated)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(catStat.fraction.coerceIn(0f, 1f).let { if (catStat.bytes > 0L && it < 0.04f) 0.04f else it })
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(visual.primaryColor.copy(alpha = 0.7f), visual.primaryColor)
                                            )
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Cleanup Trash prompt if items exist
        if (stats.trashCount > 0) {
            item {
                GlowingCard(
                    accentColor = CoralPdf.copy(alpha = 0.6f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onGoToTrash)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = CoralPdf)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${stats.trashCount} item(s) in Trash", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Review or permanently delete to free up space.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Text("Open", style = MaterialTheme.typography.labelLarge, color = CoralPdf)
                    }
                }
            }
        }

        // Largest Files
        if (largestFiles.isNotEmpty()) {
            item {
                Text("Largest Files", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }
            items(largestFiles, key = { it.id }) { file ->
                GlowingCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onFileClick(file) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        FileCategoryBadge(category = file.categoryEnum, size = 40.dp, iconSize = 20.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = file.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(file.categoryEnum.label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Text(
                            text = formatFileSize(file.sizeBytes),
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun LegendChip(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .width(10.dp)
                .height(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}
