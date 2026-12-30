package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ActivityEvent
import com.example.data.AppDestination
import com.example.data.CloudFile
import com.example.data.EntryKind
import com.example.data.formatFileSize
import com.example.data.formatRelativeTime
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FileCategoryBadge
import com.example.ui.components.GlowingCard
import com.example.ui.components.SparklineChart
import com.example.ui.components.StorageDonutGauge
import com.example.ui.theme.AmberFavorite
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.CoralPdf
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicCardElevated
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.FreeCloudDashboardState

@Composable
fun DashboardScreen(
    state: FreeCloudDashboardState,
    onUploadClick: () -> Unit,
    onNewFolderClick: () -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onFileClick: (CloudFile) -> Unit,
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val firstName = (state.profile?.displayName?.trim()?.substringBefore(' ') ?: "Creator")
        .ifBlank { "Creator" }
    val stats = state.storageStats

    val heroPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_cloud_1798612692545)
    } else null
    val rocketPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_upgrade_rocket_1798612691891)
    } else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Welcome Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(CosmicCardElevated)
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_cloud_1798612692545,
                    contentDescription = "Glowing cosmic cloud hero artwork",
                    placeholder = heroPreview,
                    error = heroPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(224.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to ObsidianBg.copy(alpha = 0.94f),
                                0.56f to ObsidianBg.copy(alpha = 0.78f),
                                1.0f to ObsidianBg.copy(alpha = 0.25f)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ElectricViolet.copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, BrightViolet.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "FREECLOUD WORKSPACE",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightViolet,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = buildAnnotatedString {
                            append("Hello, ")
                            withStyle(SpanStyle(color = BrightViolet)) {
                                append(firstName)
                            }
                            append(" \uD83D\uDC4B")
                        },
                        style = MaterialTheme.typography.displayMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Your files, your cloud, always with you.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = onUploadClick,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("hero_upload_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(listOf(ElectricViolet, Color(0xFF6366F1))),
                                        RoundedCornerShape(14.dp)
                                    )
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp), tint = TextPrimary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Upload Files", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = onNewFolderClick,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CosmicBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = ObsidianBg.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("hero_new_folder_button")
                        ) {
                            Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Folder", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // 2. KPI 2x2 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    KpiStatCard(
                        title = "Total Files",
                        value = stats.totalFiles.toString(),
                        subtitle = "${stats.totalFolders} folders",
                        icon = Icons.Rounded.Folder,
                        accentColor = ElectricBlue,
                        sparkPoints = listOf(1f, 2f, 1.8f, 3f, 2.7f, (stats.totalFiles.coerceAtLeast(1) % 6 + 3).toFloat()),
                        onClick = { onNavigate(AppDestination.MY_FILES) },
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "Used Storage",
                        value = "${stats.usedPercent}%",
                        subtitle = formatFileSize(stats.usedBytes),
                        icon = Icons.Rounded.CloudUpload,
                        accentColor = NeonCyan,
                        sparkPoints = listOf(0.5f, 1.1f, 1.4f, 1.9f, 2.4f, 2.8f),
                        onClick = { onNavigate(AppDestination.STORAGE) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    KpiStatCard(
                        title = "Shared Files",
                        value = stats.sharedCount.toString(),
                        subtitle = "${state.sharedWithMe.size} incoming",
                        icon = Icons.Rounded.Share,
                        accentColor = EmeraldAccent,
                        sparkPoints = listOf(1f, 1.2f, 1.8f, 1.6f, 2.5f, 3.1f),
                        onClick = { onNavigate(AppDestination.SHARED) },
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = "Favorites",
                        value = stats.favoriteCount.toString(),
                        subtitle = "Starred items",
                        icon = Icons.Rounded.Star,
                        accentColor = AmberFavorite,
                        sparkPoints = listOf(0.8f, 1.4f, 1.1f, 2.2f, 2.0f, 3.0f),
                        onClick = { onNavigate(AppDestination.FAVORITES) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. My Files Preview Strip
        item {
            SectionHeader(
                title = "My Files",
                actionText = "View All",
                onAction = { onNavigate(AppDestination.MY_FILES) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (state.recentFiles.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.Folder,
                    title = "Your cloud is ready",
                    subtitle = "Upload documents, PDFs, photos, or Excel sheets to see them here.",
                    actionLabel = "Upload First File",
                    onAction = onUploadClick,
                    accentColor = NeonCyan
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.recentFiles, key = { it.id }) { file ->
                        GlowingCard(
                            accentColor = if (file.starred) AmberFavorite else CosmicBorder,
                            modifier = Modifier
                                .width(148.dp)
                                .clickable { onFileClick(file) }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                FileCategoryBadge(category = file.categoryEnum, size = 44.dp, iconSize = 22.dp)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = file.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (file.kindEnum == EntryKind.FOLDER) "Folder" else formatFileSize(file.sizeBytes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Quick Actions 2x2 Card
        item {
            GlowingCard(accentColor = BrightViolet.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Quick Actions", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        QuickActionTile(
                            icon = Icons.Rounded.CreateNewFolder,
                            label = "New Folder",
                            tint = ElectricBlue,
                            onClick = onNewFolderClick,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            icon = Icons.Rounded.Share,
                            label = "Share Files",
                            tint = BrightViolet,
                            onClick = { onNavigate(AppDestination.SHARED) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        QuickActionTile(
                            icon = Icons.Rounded.DeleteOutline,
                            label = if (stats.trashCount > 0) "Trash (${stats.trashCount})" else "View Trash",
                            tint = CoralPdf,
                            onClick = { onNavigate(AppDestination.TRASH) },
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            icon = Icons.Rounded.Settings,
                            label = "Settings",
                            tint = NeonCyan,
                            onClick = { onNavigate(AppDestination.SETTINGS) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 5. Storage Overview Mini Card
        item {
            GlowingCard(
                accentColor = NeonCyan.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(AppDestination.STORAGE) }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(18.dp)
                ) {
                    StorageDonutGauge(
                        progress = stats.usedFraction,
                        percentText = "${stats.usedPercent}%",
                        subtitle = "Used",
                        size = 112.dp,
                        strokeWidth = 11.dp
                    )
                    Spacer(modifier = Modifier.width(18.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Storage Overview", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text(
                            text = "${formatFileSize(stats.usedBytes)} / ${formatFileSize(stats.quotaBytes)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonCyan
                        )
                        Text(
                            text = "${formatFileSize(stats.freeBytes)} available",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        SparklineChart(
                            points = listOf(0.8f, 1.4f, 1.2f, 2.1f, 2.4f, 3.2f, 3.0f, 3.8f),
                            lineColor = BrightViolet,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                        )
                    }
                }
            }
        }

        // 6. Recent Activity Card
        item {
            GlowingCard(accentColor = ElectricViolet.copy(alpha = 0.45f), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Recent Activity",
                        actionText = "View All",
                        onAction = { onNavigate(AppDestination.RECENT) }
                    )
                    if (state.activities.isEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.History, contentDescription = null, tint = TextSecondary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                "Uploads, views, edits, and shares will appear here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        state.activities.take(4).forEach { event ->
                            ActivityPreviewRow(event)
                        }
                    }
                }
            }
        }

        // 7. Upgrade Storage Promo Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF1D1548), Color(0xFF13224A))
                        )
                    )
                    .clickable(onClick = onUpgradeClick)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(18.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Upgrade Your Storage Today!",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Expand up to 100 GB and unlock premium workspace tools.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ElectricViolet,
                            modifier = Modifier.height(40.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Icon(Icons.Rounded.RocketLaunch, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Explore Pro", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    AsyncImage(
                        model = R.drawable.img_upgrade_rocket_1798612691891,
                        contentDescription = "Upgrade rocket illustration",
                        placeholder = rocketPreview,
                        error = rocketPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun KpiStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    sparkPoints: List<Float>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlowingCard(
        accentColor = accentColor.copy(alpha = 0.65f),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(accentColor.copy(alpha = 0.16f))
                ) {
                    Icon(icon, contentDescription = title, tint = accentColor, modifier = Modifier.size(20.dp))
                }
                SparklineChart(
                    points = sparkPoints,
                    lineColor = accentColor,
                    modifier = Modifier
                        .width(64.dp)
                        .height(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CosmicCardElevated,
        border = BorderStroke(1.dp, CosmicBorder),
        modifier = modifier
            .height(58.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ActivityPreviewRow(event: ActivityEvent) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        FileCategoryBadge(category = event.categoryEnum, size = 38.dp, iconSize = 18.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = event.fileName,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${event.actionEnum.verb} • ${formatRelativeTime(event.createdAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        if (actionText != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionText, style = MaterialTheme.typography.labelLarge, color = BrightViolet)
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = actionText,
                    tint = BrightViolet,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
