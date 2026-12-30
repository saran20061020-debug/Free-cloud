package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CloudFile
import com.example.data.EntryKind
import com.example.data.FileCategory
import com.example.data.LocalFileHelper
import com.example.data.ShareAccess
import com.example.data.UserProfile
import com.example.data.formatFileSize
import com.example.data.formatFullDate
import com.example.ui.theme.AmberFavorite
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.CoralPdf
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.CosmicCardElevated
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File

@Composable
private fun cosmicTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NeonCyan,
    unfocusedBorderColor = CosmicBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedLabelColor = NeonCyan,
    unfocusedLabelColor = TextSecondary,
    cursorColor = NeonCyan,
    focusedContainerColor = CosmicCard,
    unfocusedContainerColor = CosmicCard
)

@Composable
fun CreateFolderDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CosmicCardElevated,
        title = {
            Text("New Folder", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 120) name = it },
                label = { Text("Folder name") },
                placeholder = { Text("e.g., Projects, Study Materials") },
                singleLine = true,
                colors = cosmicTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("folder_name_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name.trim()) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                modifier = Modifier.testTag("confirm_create_folder_button")
            ) {
                Text("Create", color = TextPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
fun RenameDialog(
    initialName: String,
    onDismiss: () -> Unit,
    onRename: (String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CosmicCardElevated,
        title = {
            Text("Rename", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 150) name = it },
                label = { Text("New name") },
                singleLine = true,
                colors = cosmicTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rename_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onRename(name.trim()) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                modifier = Modifier.testTag("confirm_rename_button")
            ) {
                Text("Save", color = TextPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadChoiceSheet(
    onDismiss: () -> Unit,
    onPickDocument: () -> Unit,
    onPickImage: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CosmicCardElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Upload to FreeCloud",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                text = "Pick documents, PDFs, spreadsheets, or images using Android's secure zero-permission picker.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            GlowingCard(
                accentColor = ElectricViolet,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onDismiss()
                        onPickDocument()
                    }
                    .testTag("upload_document_option")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ElectricViolet.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.UploadFile,
                            contentDescription = "Upload file",
                            tint = BrightViolet
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text("Documents, PDFs & Excel", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Browse any file on your device", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
            GlowingCard(
                accentColor = EmeraldAccent,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onDismiss()
                        onPickImage()
                    }
                    .testTag("upload_photo_option")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(EmeraldAccent.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = "Upload photo",
                            tint = EmeraldAccent
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text("Photos & Videos", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Choose from Android Photo Picker", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileDetailSheet(
    file: CloudFile,
    onDismiss: () -> Unit,
    onToggleStar: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onSaveNotes: (String) -> Unit,
    onTrash: () -> Unit,
    onOpenMissingMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var notesText by remember(file.id, file.notes) { mutableStateOf(file.notes.orEmpty()) }
    val localFileExists = remember(file.localUri) {
        !file.localUri.isNullOrBlank() && File(file.localUri).exists()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CosmicCardElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                FileCategoryBadge(category = file.categoryEnum, size = 54.dp, iconSize = 28.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = file.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "${file.categoryEnum.label} • ${if (file.kindEnum == EntryKind.FOLDER) "Folder" else formatFileSize(file.sizeBytes)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                IconButton(onClick = onToggleStar) {
                    Icon(
                        imageVector = if (file.starred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = "Favorite",
                        tint = if (file.starred) AmberFavorite else TextSecondary
                    )
                }
            }

            // Image preview if locally cached
            if (file.categoryEnum == FileCategory.IMAGE && localFileExists && file.localUri != null) {
                AsyncImage(
                    model = File(file.localUri),
                    contentDescription = file.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }

            // Metadata box
            GlowingCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetaLine("MIME Type", file.mimeType)
                    MetaLine("Created", formatFullDate(file.createdAt))
                    MetaLine("Updated", formatFullDate(file.updatedAt ?: file.createdAt))
                    MetaLine(
                        "Sharing",
                        if (file.shared) "${file.shareAccessEnum.label} (${file.sharedWithEmails.size} collaborator(s))"
                        else "Private"
                    )
                }
            }

            // Quick Actions Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (file.kindEnum == EntryKind.FILE) {
                    Button(
                        onClick = {
                            if (localFileExists && file.localUri != null) {
                                val opened = LocalFileHelper.openLocalFile(context, file.localUri, file.mimeType)
                                if (!opened) onOpenMissingMessage("No app available to open this file type.")
                            } else {
                                onOpenMissingMessage("Metadata is synced in cloud; local file copy is not stored on this device.")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open")
                    }
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onShare()
                    },
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share", color = NeonCyan)
                }
            }

            OutlinedTextField(
                value = notesText,
                onValueChange = { if (it.length <= 1000) notesText = it },
                label = { Text("Notes / description") },
                minLines = 2,
                maxLines = 4,
                colors = cosmicTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            if (notesText != file.notes.orEmpty()) {
                Button(
                    onClick = { onSaveNotes(notesText) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Save Notes", color = Color(0xFF062018))
                }
            }

            HorizontalDivider(color = CosmicBorder)

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onRename()
                    },
                    border = BorderStroke(1.dp, CosmicBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Rename", color = TextPrimary)
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onTrash()
                    },
                    border = BorderStroke(1.dp, CoralPdf.copy(alpha = 0.6f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = CoralPdf, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Trash", color = CoralPdf)
                }
            }
        }
    }
}

@Composable
private fun MetaLine(label: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ShareFileSheet(
    file: CloudFile,
    onDismiss: () -> Unit,
    onSaveShare: (emails: List<String>, permission: ShareAccess, onTokenReady: (String) -> Unit) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var emailInput by remember { mutableStateOf("") }
    val emailList = remember(file.id) { mutableStateListOf(*file.sharedWithEmails.toTypedArray()) }
    var permission by remember(file.id) {
        mutableStateOf(if (file.shareAccessEnum == ShareAccess.EDIT) ShareAccess.EDIT else ShareAccess.VIEW)
    }
    var generatedToken by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CosmicCardElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Share \"${file.name}\"",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = "Invite collaborators by Google email (up to 10 people).",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    label = { Text("Collaborator email") },
                    placeholder = { Text("teammate@gmail.com") },
                    singleLine = true,
                    colors = cosmicTextFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_email_input")
                )
                Button(
                    onClick = {
                        val cleaned = emailInput.trim().lowercase()
                        if (cleaned.contains('@') && cleaned !in emailList && emailList.size < 10) {
                            emailList.add(cleaned)
                            emailInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    modifier = Modifier.height(54.dp)
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = "Add email")
                }
            }

            if (emailList.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    emailList.forEach { email ->
                        InputChip(
                            selected = true,
                            onClick = { emailList.remove(email) },
                            label = { Text(email, maxLines = 1) },
                            trailingIcon = {
                                Icon(Icons.Rounded.Close, contentDescription = "Remove $email", modifier = Modifier.size(16.dp))
                            },
                            colors = InputChipDefaults.inputChipColors(
                                selectedContainerColor = ElectricViolet.copy(alpha = 0.25f),
                                selectedLabelColor = TextPrimary,
                                selectedTrailingIconColor = TextSecondary
                            )
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = permission == ShareAccess.VIEW,
                    onClick = { permission = ShareAccess.VIEW },
                    label = { Text("Can View") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                        selectedLabelColor = NeonCyan
                    )
                )
                FilterChip(
                    selected = permission == ShareAccess.EDIT,
                    onClick = { permission = ShareAccess.EDIT },
                    label = { Text("Can Edit") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrightViolet.copy(alpha = 0.25f),
                        selectedLabelColor = BrightViolet
                    )
                )
            }

            Button(
                onClick = {
                    val pendingEmail = emailInput.trim().lowercase()
                    if (pendingEmail.contains('@') && pendingEmail !in emailList && emailList.size < 10) {
                        emailList.add(pendingEmail)
                        emailInput = ""
                    }
                    onSaveShare(emailList.toList(), permission) { token ->
                        generatedToken = token
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_share_button")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Sharing & Generate Link")
            }

            if (generatedToken != null) {
                val shareLink = "https://freecloud.app/s/$generatedToken"
                GlowingCard(accentColor = EmeraldAccent, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = shareLink,
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(shareLink))
                            onNotify("Share link copied!")
                        }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy share link", tint = TextPrimary)
                        }
                        IconButton(onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Check out \"${file.name}\" on FreeCloud: $shareLink")
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share via"))
                        }) {
                            Icon(Icons.Rounded.Share, contentDescription = "Send share link", tint = EmeraldAccent)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSheet(
    profile: UserProfile,
    usedBytes: Long,
    onDismiss: () -> Unit,
    onSaveProfile: (displayName: String, bio: String) -> Unit,
    onSignOut: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var bio by remember(profile.bio) { mutableStateOf(profile.bio.orEmpty()) }
    val quota = profile.storageQuotaBytes.coerceAtLeast(1L)
    val pct = ((usedBytes.toFloat() / quota.toFloat()) * 100f).toInt().coerceIn(0, 100)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CosmicCardElevated
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            UserAvatar(photoUrl = profile.photoUrl, displayName = profile.displayName, size = 76.dp)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(profile.displayName, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(profile.email, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ElectricViolet.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, BrightViolet.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "${profile.planName} Plan • $pct% used",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightViolet,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 80) name = it },
                label = { Text("Display name") },
                singleLine = true,
                colors = cosmicTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { if (it.length <= 240) bio = it },
                label = { Text("Workspace bio") },
                minLines = 2,
                maxLines = 3,
                colors = cosmicTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onSaveProfile(name.trim(), bio.trim())
                    onDismiss()
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Save Profile", color = TextPrimary)
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onSignOut()
                },
                border = BorderStroke(1.dp, CoralPdf.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("profile_sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CoralPdf, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out", color = CoralPdf)
            }
        }
    }
}

@Composable
fun UpgradeProDialog(
    onDismiss: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_upgrade_rocket_1798612691891)
    } else null

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CosmicCardElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.RocketLaunch, contentDescription = null, tint = NeonCyan)
                Text("FreeCloud Pro", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AsyncImage(
                    model = R.drawable.img_upgrade_rocket_1798612691891,
                    contentDescription = "FreeCloud Pro rocket",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Text(
                    text = "You're currently on the 10 GB Free plan. Pro expands your workspace to 100 GB with version history, priority sharing, and extended activity retention.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.horizontalGradient(listOf(ElectricViolet.copy(alpha = 0.25f), NeonCyan.copy(alpha = 0.18f))))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Tip: You can connect Firebase Storage in your Firebase Console for full cross-device binary file hosting.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
            ) {
                Text("Got it", color = TextPrimary)
            }
        }
    )
}
