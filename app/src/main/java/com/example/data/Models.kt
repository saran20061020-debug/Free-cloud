package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val DEFAULT_QUOTA_BYTES = 10_737_418_240L // 10 GB

enum class EntryKind {
    FILE,
    FOLDER;

    companion object {
        fun fromRaw(raw: String?): EntryKind =
            entries.firstOrNull { it.name == raw } ?: FILE
    }
}

enum class FileCategory(val label: String) {
    DOCUMENT("Documents"),
    PDF("PDFs"),
    IMAGE("Images"),
    EXCEL("Excel"),
    VIDEO("Videos"),
    FOLDER("Folders"),
    OTHER("Others");

    companion object {
        fun fromRaw(raw: String?): FileCategory =
            entries.firstOrNull { it.name == raw } ?: OTHER

        fun detectFromMimeAndName(mimeType: String, fileName: String): FileCategory {
            val mime = mimeType.lowercase(Locale.ROOT)
            val ext = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
            return when {
                mime == "application/pdf" || ext == "pdf" -> PDF
                mime.startsWith("image/") || ext in setOf("png", "jpg", "jpeg", "webp", "gif", "svg") -> IMAGE
                mime.contains("spreadsheet") || mime.contains("excel") || mime.contains("csv") ||
                    ext in setOf("xlsx", "xls", "csv", "ods") -> EXCEL
                mime.startsWith("video/") || ext in setOf("mp4", "mkv", "mov", "webm", "avi") -> VIDEO
                mime.startsWith("text/") || mime.contains("word") || mime.contains("document") ||
                    ext in setOf("doc", "docx", "txt", "md", "rtf", "odt", "pptx", "ppt") -> DOCUMENT
                else -> OTHER
            }
        }
    }
}

enum class ShareAccess(val label: String) {
    PRIVATE("Private"),
    VIEW("Can view"),
    EDIT("Can edit");

    companion object {
        fun fromRaw(raw: String?): ShareAccess =
            entries.firstOrNull { it.name == raw } ?: PRIVATE
    }
}

enum class ActivityAction(val verb: String) {
    UPLOADED("Uploaded"),
    VIEWED("Viewed"),
    EDITED("Edited"),
    SHARED("Shared"),
    STARRED("Starred"),
    UNSTARRED("Unstarred"),
    TRASHED("Moved to trash"),
    RESTORED("Restored"),
    DELETED("Deleted permanently"),
    CREATED_FOLDER("Created folder");

    companion object {
        fun fromRaw(raw: String?): ActivityAction =
            entries.firstOrNull { it.name == raw } ?: VIEWED
    }
}

enum class SortOption(val label: String) {
    RECENT("Recent"),
    NAME("Name"),
    SIZE("Size"),
    TYPE("Type")
}

enum class AppDestination(val route: String, val label: String) {
    DASHBOARD("dashboard", "Home"),
    MY_FILES("my_files", "My Files"),
    SHARED("shared", "Shared"),
    RECENT("recent", "Activity"),
    FAVORITES("favorites", "Favorites"),
    STORAGE("storage", "Storage"),
    TRASH("trash", "Trash"),
    SETTINGS("settings", "Settings")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val bio: String? = null,
    val storageQuotaBytes: Long = DEFAULT_QUOTA_BYTES,
    val planName: String = "Free",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudFile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val entryKind: String = EntryKind.FILE.name,
    val category: String = FileCategory.OTHER.name,
    val mimeType: String = "application/octet-stream",
    val sizeBytes: Long = 0L,
    val parentFolderId: String = "",
    val starred: Boolean = false,
    val trashed: Boolean = false,
    val shared: Boolean = false,
    val sharedWithEmails: List<String> = emptyList(),
    val shareAccess: String = ShareAccess.PRIVATE.name,
    val localUri: String? = null,
    val notes: String? = null,
    val itemCount: Long = 0L,
    val lastViewedAt: Timestamp? = null,
    val trashedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val kindEnum: EntryKind get() = EntryKind.fromRaw(entryKind)
    val categoryEnum: FileCategory get() = FileCategory.fromRaw(category)
    val shareAccessEnum: ShareAccess get() = ShareAccess.fromRaw(shareAccess)
}

@Keep
@IgnoreExtraProperties
data class ActivityEvent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fileId: String? = null,
    val fileName: String = "",
    val category: String = FileCategory.OTHER.name,
    val action: String = ActivityAction.VIEWED.name,
    val detail: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val categoryEnum: FileCategory get() = FileCategory.fromRaw(category)
    val actionEnum: ActivityAction get() = ActivityAction.fromRaw(action)
}

@Keep
@IgnoreExtraProperties
data class SharedFileRecord(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val fileId: String = "",
    val fileName: String = "",
    val category: String = FileCategory.OTHER.name,
    val sizeBytes: Long = 0L,
    val permission: String = ShareAccess.VIEW.name,
    val shareLinkToken: String = "",
    val sharedWithEmails: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: FileCategory get() = FileCategory.fromRaw(category)
    val permissionEnum: ShareAccess get() = ShareAccess.fromRaw(permission)
}

data class StorageCategoryStat(
    val category: FileCategory,
    val bytes: Long,
    val count: Int,
    val fraction: Float
)

data class StorageOverviewStats(
    val usedBytes: Long = 0L,
    val quotaBytes: Long = DEFAULT_QUOTA_BYTES,
    val totalFiles: Int = 0,
    val totalFolders: Int = 0,
    val sharedCount: Int = 0,
    val favoriteCount: Int = 0,
    val trashCount: Int = 0,
    val categoryStats: List<StorageCategoryStat> = emptyList()
) {
    val usedFraction: Float
        get() = if (quotaBytes <= 0L) 0f else (usedBytes.toFloat() / quotaBytes.toFloat()).coerceIn(0f, 1f)
    val usedPercent: Int
        get() = (usedFraction * 100f).toInt().coerceIn(0, 100)
    val freeBytes: Long
        get() = (quotaBytes - usedBytes).coerceAtLeast(0L)
}

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
        .coerceIn(0, units.lastIndex)
    val value = bytes / Math.pow(1024.0, digitGroups.toDouble())
    return if (digitGroups == 0) {
        "${bytes} B"
    } else {
        "${DecimalFormat("#,##0.#").format(value)} ${units[digitGroups]}"
    }
}

fun formatRelativeTime(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return "Just now"
    val diffMs = System.currentTimeMillis() - date.time
    val mins = diffMs / 60_000L
    return when {
        mins < 1L -> "Just now"
        mins < 60L -> "$mins min ago"
        mins < 1440L -> "${mins / 60L}h ago"
        mins < 10_080L -> "${mins / 1440L}d ago"
        else -> SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(date)
    }
}

fun formatFullDate(timestamp: Timestamp?): String {
    val date: Date = timestamp?.toDate() ?: Date()
    return SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(date)
}
