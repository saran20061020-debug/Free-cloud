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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.data.StorageOverviewStats
import com.example.data.UserPreferences
import com.example.data.UserProfile
import com.example.data.formatFileSize
import com.example.ui.components.GlowingCard
import com.example.ui.components.UserAvatar
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.CoralPdf
import com.example.ui.theme.CosmicCardElevated
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    profile: UserProfile?,
    stats: StorageOverviewStats,
    preferences: UserPreferences,
    localCacheBytes: Long,
    onEditProfile: () -> Unit,
    onToggleGridView: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleWifiOnly: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onUpgradeClick: () -> Unit,
    onOpenStorage: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Account Card
        item {
            GlowingCard(
                accentColor = ElectricViolet.copy(alpha = 0.65f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onEditProfile)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(18.dp)
                ) {
                    UserAvatar(
                        photoUrl = profile?.photoUrl,
                        displayName = profile?.displayName ?: "Cloud User",
                        size = 58.dp
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName ?: "Cloud User",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = profile?.email ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${profile?.planName ?: "Free"} Plan • Tap to edit profile",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightViolet
                        )
                    }
                }
            }
        }

        // Storage Summary Card
        item {
            GlowingCard(
                accentColor = NeonCyan.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenStorage)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Storage Management", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text("${stats.usedPercent}%", style = MaterialTheme.typography.titleLarge, color = NeonCyan)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(CosmicCardElevated)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(stats.usedFraction.coerceIn(0f, 1f).let { if (stats.usedBytes > 0L && it < 0.03f) 0.03f else it })
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(5.dp))
                                .background(Brush.horizontalGradient(listOf(ElectricViolet, NeonCyan)))
                        )
                    }
                    Text(
                        text = "${formatFileSize(stats.usedBytes)} used of ${formatFileSize(stats.quotaBytes)} (${formatFileSize(stats.freeBytes)} free)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = onClearCache,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Clear ${formatFileSize(localCacheBytes)}", color = NeonCyan, maxLines = 1)
                        }
                        Button(
                            onClick = onUpgradeClick,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pro Info")
                        }
                    }
                }
            }
        }

        // Workspace Preferences
        item {
            GlowingCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Preferences", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    ToggleSettingRow(
                        icon = Icons.Rounded.GridView,
                        title = "Default Grid View",
                        subtitle = "Show files as visual cards in My Files",
                        checked = preferences.gridView,
                        onCheckedChange = { onToggleGridView() }
                    )
                    ToggleSettingRow(
                        icon = Icons.Rounded.Notifications,
                        title = "Activity Alerts",
                        subtitle = "Highlight recent file actions in top bar",
                        checked = preferences.notificationsEnabled,
                        onCheckedChange = onToggleNotifications
                    )
                    ToggleSettingRow(
                        icon = Icons.Rounded.Wifi,
                        title = "Wi-Fi Only Preference",
                        subtitle = "Recommended for large uploads",
                        checked = preferences.wifiOnlyBackup,
                        onCheckedChange = onToggleWifiOnly
                    )
                }
            }
        }

        // Cloud Architecture Note
        item {
            GlowingCard(accentColor = EmeraldAccent.copy(alpha = 0.4f), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = EmeraldAccent)
                        Text("Security & Cloud Sync", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    Text(
                        text = "Your account, folders, file metadata, favorites, activity feed, and sharing permissions sync securely via Firebase Auth and Firestore. Local file copies remain in app-private storage on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = BrightViolet, modifier = Modifier.size(16.dp))
                        Text(
                            text = "FreeCloud v1.0 • Encrypted account isolation",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightViolet
                        )
                    }
                }
            }
        }

        // Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, CoralPdf.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CoralPdf)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out of FreeCloud", color = CoralPdf, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ToggleSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = title, tint = BrightViolet, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextPrimary,
                checkedTrackColor = ElectricViolet,
                uncheckedTrackColor = CosmicCardElevated
            )
        )
    }
}
