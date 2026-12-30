package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class PickedFileMetadata(
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val category: FileCategory,
    val localPath: String?
)

object LocalFileHelper {
    private const val MAX_LOCAL_COPY_BYTES = 25L * 1024L * 1024L // 25 MB safety cap for local cache copies

    suspend fun inspectAndCacheFile(context: Context, uri: Uri): PickedFileMetadata =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            var name = "Uploaded_File_${System.currentTimeMillis() % 10000}"
            var size = 0L

            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0) {
                            cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { name = it }
                        }
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                            size = cursor.getLong(sizeIdx).coerceAtLeast(0L)
                        }
                    }
                }

            val detectedMime = resolver.getType(uri)
                ?: MimeTypeMap.getSingleton()
                    .getMimeTypeFromExtension(name.substringAfterLast('.', "").lowercase())
                ?: "application/octet-stream"

            val category = FileCategory.detectFromMimeAndName(detectedMime, name)

            // Copy into app-private storage (zero broad storage permissions required)
            var savedPath: String? = null
            if (size <= MAX_LOCAL_COPY_BYTES) {
                try {
                    val uploadDir = File(context.filesDir, "uploads").apply { mkdirs() }
                    val safeExt = name.substringAfterLast('.', "").take(10)
                        .filter { it.isLetterOrDigit() }
                    val destFile = File(
                        uploadDir,
                        if (safeExt.isNotEmpty()) "${UUID.randomUUID()}.$safeExt" else UUID.randomUUID().toString()
                    )
                    resolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(destFile).use { output ->
                            val copied = input.copyTo(output)
                            if (size == 0L) size = copied
                        }
                    }
                    if (destFile.exists() && destFile.length() > 0L) {
                        savedPath = destFile.absolutePath
                    }
                } catch (_: Exception) {
                    savedPath = null
                }
            }

            PickedFileMetadata(
                displayName = name.take(150),
                mimeType = detectedMime.take(110),
                sizeBytes = size,
                category = category,
                localPath = savedPath
            )
        }

    fun getLocalCacheBytes(context: Context): Long {
        val dir = File(context.filesDir, "uploads")
        if (!dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    fun clearLocalCache(context: Context) {
        val dir = File(context.filesDir, "uploads")
        if (dir.exists()) {
            dir.deleteRecursively()
        }
    }

    fun deleteLocalFile(path: String?) {
        if (path.isNullOrBlank()) return
        try {
            val file = File(path)
            if (file.exists()) file.delete()
        } catch (_: Exception) {
            // Ignore cleanup failure
        }
    }

    fun openLocalFile(context: Context, localPath: String, mimeType: String): Boolean {
        return try {
            val file = File(localPath)
            if (!file.exists()) return false
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Open with"))
            true
        } catch (_: Exception) {
            false
        }
    }
}
