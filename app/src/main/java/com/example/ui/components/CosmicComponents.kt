package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.CloudFile
import com.example.data.EntryKind
import com.example.data.FileCategory
import com.example.data.formatFileSize
import com.example.data.formatRelativeTime
import com.example.ui.theme.AmberFavorite
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.CoralPdf
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.CosmicCardElevated
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.MagentaVideo
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TealExcel
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

data class CategoryVisual(
    val icon: ImageVector,
    val primaryColor: Color,
    val bgColor: Color,
    val shortCode: String
)

fun categoryVisualFor(category: FileCategory): CategoryVisual = when (category) {
    FileCategory.PDF -> CategoryVisual(
        icon = Icons.Rounded.PictureAsPdf,
        primaryColor = CoralPdf,
        bgColor = CoralPdf.copy(alpha = 0.16f),
        shortCode = "PDF"
    )
    FileCategory.DOCUMENT -> CategoryVisual(
        icon = Icons.Rounded.Description,
        primaryColor = ElectricBlue,
        bgColor = ElectricBlue.copy(alpha = 0.16f),
        shortCode = "DOC"
    )
    FileCategory.IMAGE -> CategoryVisual(
        icon = Icons.Rounded.Image,
        primaryColor = EmeraldAccent,
        bgColor = EmeraldAccent.copy(alpha = 0.16f),
        shortCode = "IMG"
    )
    FileCategory.EXCEL -> CategoryVisual(
        icon = Icons.Rounded.GridOn,
        primaryColor = TealExcel,
        bgColor = TealExcel.copy(alpha = 0.16f),
        shortCode = "XLS"
    )
    FileCategory.VIDEO -> CategoryVisual(
        icon = Icons.Rounded.PlayCircle,
        primaryColor = MagentaVideo,
        bgColor = MagentaVideo.copy(alpha = 0.16f),
        shortCode = "VID"
    )
    FileCategory.FOLDER -> CategoryVisual(
        icon = Icons.Rounded.Folder,
        primaryColor = BrightViolet,
        bgColor = ElectricViolet.copy(alpha = 0.22f),
        shortCode = "DIR"
    )
    FileCategory.OTHER -> CategoryVisual(
        icon = Icons.Rounded.InsertDriveFile,
        primaryColor = NeonCyan,
        bgColor = NeonCyan.copy(alpha = 0.15f),
        shortCode = "FILE"
    )
}

@Composable
fun FileCategoryBadge(
    category: FileCategory,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    val visual = categoryVisualFor(category)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(13.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        visual.primaryColor.copy(alpha = 0.28f),
                        visual.bgColor
                    )
                )
            )
            .border(
                width = 1.dp,
                color = visual.primaryColor.copy(alpha = 0.32f),
                shape = RoundedCornerShape(13.dp)
            )
    ) {
        Icon(
            imageVector = visual.icon,
            contentDescription = category.label,
            tint = visual.primaryColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun GlowingCard(
    modifier: Modifier = Modifier,
    accentColor: Color = CosmicBorder,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CosmicCard,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    accentColor.copy(alpha = 0.55f),
                    CosmicBorder,
                    CosmicBorder.copy(alpha = 0.6f)
                )
            )
        ),
        modifier = modifier
    ) {
        content()
    }
}

@Composable
fun SparklineChart(
    points: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val minVal = points.minOrNull() ?: 0f
        val maxVal = points.maxOrNull() ?: 1f
        val range = (maxVal - minVal).takeIf { it > 0.001f } ?: 1f
        val padY = size.height * 0.14f
        val usableH = (size.height - padY * 2f).coerceAtLeast(1f)
        val stepX = size.width / (points.size - 1).toFloat()

        val coords = points.mapIndexed { idx, value ->
            val norm = (value - minVal) / range
            Offset(
                x = idx * stepX,
                y = size.height - padY - norm * usableH
            )
        }

        val strokePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 0 until coords.lastIndex) {
                val p0 = coords[i]
                val p1 = coords[i + 1]
                val cx = (p0.x + p1.x) / 2f
                cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
            }
        }

        val fillPath = Path().apply {
            addPath(strokePath)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                listOf(
                    lineColor.copy(alpha = 0.28f),
                    Color.Transparent
                )
            )
        )
        drawPath(
            path = strokePath,
            color = lineColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun StorageDonutGauge(
    progress: Float,
    percentText: String,
    subtitle: String = "Used",
    size: Dp = 128.dp,
    strokeWidth: Dp = 13.dp,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700),
        label = "storage_donut_progress"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(inset, inset)

            // Track
            drawArc(
                color = CosmicCardElevated,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Glowing sweep
            val sweep = (animatedProgress * 360f).coerceAtLeast(if (progress > 0f) 10f else 0f)
            if (sweep > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(NeonCyan, ElectricViolet, BrightViolet, NeonCyan)
                    ),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = percentText,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun UserAvatar(
    photoUrl: String?,
    displayName: String,
    size: Dp = 38.dp,
    modifier: Modifier = Modifier
) {
    val initial = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "U"
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(ElectricViolet, NeonCyan)))
            .border(1.5.dp, NeonCyan.copy(alpha = 0.55f), CircleShape)
    ) {
        if (!photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = photoUrl,
                contentDescription = "$displayName profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }
    }
}

@Composable
fun FreeCloudTopBar(
    title: String,
    displayName: String,
    photoUrl: String?,
    activityBadgeCount: Int,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(ElectricViolet, NeonCyan)))
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudDone,
                contentDescription = "FreeCloud",
                tint = TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onSearchClick,
            modifier = Modifier.testTag("top_search_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search files",
                tint = TextSecondary
            )
        }
        Box {
            IconButton(
                onClick = onNotificationsClick,
                modifier = Modifier.testTag("top_activity_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = "Recent activity",
                    tint = TextSecondary
                )
            }
            if (activityBadgeCount > 0) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 6.dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(CoralPdf)
                ) {
                    Text(
                        text = if (activityBadgeCount > 9) "9+" else activityBadgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1
                    )
                }
            }
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onProfileClick)
                .testTag("top_profile_button")
        ) {
            UserAvatar(
                photoUrl = photoUrl,
                displayName = displayName,
                size = 34.dp
            )
        }
    }
}

@Composable
fun FileItemGridCard(
    file: CloudFile,
    onClick: () -> Unit,
    onToggleStar: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onTrash: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val visual = categoryVisualFor(file.categoryEnum)
    val subtitle = if (file.kindEnum == EntryKind.FOLDER) {
        "Folder • ${formatRelativeTime(file.updatedAt ?: file.createdAt)}"
    } else {
        formatFileSize(file.sizeBytes)
    }

    GlowingCard(
        accentColor = if (file.starred) AmberFavorite else visual.primaryColor.copy(alpha = 0.6f),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("file_card_${file.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                FileCategoryBadge(
                    category = file.categoryEnum,
                    size = 46.dp,
                    iconSize = 24.dp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (file.shared) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Shared",
                            tint = EmeraldAccent,
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .size(16.dp)
                        )
                    }
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "More options for ${file.name}",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = CosmicCardElevated
                        ) {
                            DropdownMenuItem(
                                text = { Text(if (file.starred) "Remove favorite" else "Add to favorites", color = TextPrimary) },
                                onClick = {
                                    menuExpanded = false
                                    onToggleStar()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Share", color = TextPrimary) },
                                onClick = {
                                    menuExpanded = false
                                    onShare()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Rename", color = TextPrimary) },
                                onClick = {
                                    menuExpanded = false
                                    onRename()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Move to Trash", color = CoralPdf) },
                                onClick = {
                                    menuExpanded = false
                                    onTrash()
                                }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = file.name,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onToggleStar,
                    modifier = Modifier.testTag("star_btn_${file.id}")
                ) {
                    Icon(
                        imageVector = if (file.starred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = if (file.starred) "Unstar ${file.name}" else "Star ${file.name}",
                        tint = if (file.starred) AmberFavorite else TextTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FileItemListRow(
    file: CloudFile,
    onClick: () -> Unit,
    onToggleStar: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onTrash: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val subtitle = if (file.kindEnum == EntryKind.FOLDER) {
        "Folder • ${formatRelativeTime(file.updatedAt ?: file.createdAt)}"
    } else {
        "${formatFileSize(file.sizeBytes)} • ${formatRelativeTime(file.updatedAt ?: file.createdAt)}"
    }

    GlowingCard(
        accentColor = if (file.starred) AmberFavorite else CosmicBorder,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("file_row_${file.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            FileCategoryBadge(
                category = file.categoryEnum,
                size = 44.dp,
                iconSize = 22.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (file.shared) {
                        Text(
                            text = "• Shared",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldAccent
                        )
                    }
                }
            }
            IconButton(onClick = onToggleStar) {
                Icon(
                    imageVector = if (file.starred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = if (file.starred) "Remove favorite" else "Add favorite",
                    tint = if (file.starred) AmberFavorite else TextTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "More actions",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = CosmicCardElevated
                ) {
                    DropdownMenuItem(
                        text = { Text("Share", color = TextPrimary) },
                        onClick = {
                            menuExpanded = false
                            onShare()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Rename", color = TextPrimary) },
                        onClick = {
                            menuExpanded = false
                            onRename()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Move to Trash", color = CoralPdf) },
                        onClick = {
                            menuExpanded = false
                            onTrash()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    accentColor: Color = BrightViolet,
    modifier: Modifier = Modifier
) {
    GlowingCard(
        accentColor = accentColor.copy(alpha = 0.5f),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(accentColor.copy(alpha = 0.14f))
                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(18.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ElectricViolet,
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onAction)
                        .testTag("empty_state_action")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 22.dp)
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}
