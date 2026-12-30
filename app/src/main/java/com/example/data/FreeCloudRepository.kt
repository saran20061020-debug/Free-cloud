package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale
import java.util.UUID

class FreeCloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to access FreeCloud.")

    private fun cleanOptional(value: String?, maxLen: Int): String? =
        value?.trim()?.take(maxLen)?.takeIf { it.isNotEmpty() }

    private fun handleStreamError(error: Throwable, operation: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operation, path)
        }
        throw error
    }

    // --- User Profile ---

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        if (uid != userId) return@flow
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, OperationType.GET, path, uid) }
        )
    }

    suspend fun ensureUserProfile(): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = (user.displayName?.takeIf { it.isNotBlank() }
                    ?: user.email?.substringBefore('@')
                    ?: "Cloud User").trim().take(80)
                val safeEmail = user.email.orEmpty().trim().take(120)
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    put("email", safeEmail)
                    put("storageQuotaBytes", DEFAULT_QUOTA_BYTES)
                    put("planName", "Free")
                    cleanOptional(user.photoUrl?.toString(), 500)?.let { put("photoUrl", it) }
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(displayName: String, bio: String): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty." }
            path = "users/$uid"
            val updates = buildMap<String, Any> {
                put("displayName", cleanName)
                put("bio", bio.trim().take(240))
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Files & Folders ---

    fun observeFiles(userId: String): Flow<List<CloudFile>> = flow {
        val uid = requireUserId()
        if (uid != userId) return@flow
        val path = "users/$uid/files"
        emitAll(
            db.collection("users").document(uid).collection("files")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CloudFile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun createFolder(name: String, parentFolderId: String): Result<String> {
        var path = "users/unauthenticated/files"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(160)
            require(cleanName.isNotEmpty()) { "Folder name is required." }
            val docRef = db.collection("users").document(uid).collection("files").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "name" to cleanName,
                "entryKind" to EntryKind.FOLDER.name,
                "category" to FileCategory.FOLDER.name,
                "mimeType" to "inode/directory",
                "sizeBytes" to 0L,
                "parentFolderId" to parentFolderId.take(128),
                "starred" to false,
                "trashed" to false,
                "shared" to false,
                "sharedWithEmails" to emptyList<String>(),
                "shareAccess" to ShareAccess.PRIVATE.name,
                "itemCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            logActivityInternal(
                uid = uid,
                fileId = docRef.id,
                fileName = cleanName,
                category = FileCategory.FOLDER,
                action = ActivityAction.CREATED_FOLDER,
                detail = "New folder created"
            )
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun uploadFileRecord(
        metadata: PickedFileMetadata,
        parentFolderId: String,
        notes: String? = null
    ): Result<String> {
        var path = "users/unauthenticated/files"
        return try {
            val uid = requireUserId()
            val cleanName = metadata.displayName.trim().take(160).ifEmpty { "Untitled File" }
            val docRef = db.collection("users").document(uid).collection("files").document()
            path = docRef.path
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("name", cleanName)
                put("entryKind", EntryKind.FILE.name)
                put("category", metadata.category.name)
                put("mimeType", metadata.mimeType.take(120).ifEmpty { "application/octet-stream" })
                put("sizeBytes", metadata.sizeBytes.coerceIn(0L, 107_374_182_400L))
                put("parentFolderId", parentFolderId.take(128))
                put("starred", false)
                put("trashed", false)
                put("shared", false)
                put("sharedWithEmails", emptyList<String>())
                put("shareAccess", ShareAccess.PRIVATE.name)
                cleanOptional(metadata.localPath, 600)?.let { put("localUri", it) }
                cleanOptional(notes, 1000)?.let { put("notes", it) }
                put("itemCount", 0L)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            logActivityInternal(
                uid = uid,
                fileId = docRef.id,
                fileName = cleanName,
                category = metadata.category,
                action = ActivityAction.UPLOADED,
                detail = "${formatFileSize(metadata.sizeBytes)} • ${metadata.category.label}"
            )
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun renameItem(file: CloudFile, newName: String): Result<Unit> {
        var path = "users/unauthenticated/files/${file.id}"
        return try {
            val uid = requireUserId()
            val cleanName = newName.trim().take(160)
            require(cleanName.isNotEmpty()) { "Name cannot be empty." }
            require(file.id.isNotBlank()) { "Missing file identifier." }
            path = "users/$uid/files/${file.id}"
            db.collection("users").document(uid).collection("files").document(file.id)
                .update(
                    mapOf(
                        "name" to cleanName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            logActivityInternal(
                uid = uid,
                fileId = file.id,
                fileName = cleanName,
                category = file.categoryEnum,
                action = ActivityAction.EDITED,
                detail = "Renamed from ${file.name}"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateNotes(file: CloudFile, notes: String): Result<Unit> {
        var path = "users/unauthenticated/files/${file.id}"
        return try {
            val uid = requireUserId()
            require(file.id.isNotBlank()) { "Missing file identifier." }
            path = "users/$uid/files/${file.id}"
            db.collection("users").document(uid).collection("files").document(file.id)
                .update(
                    mapOf(
                        "notes" to notes.trim().take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            logActivityInternal(
                uid = uid,
                fileId = file.id,
                fileName = file.name,
                category = file.categoryEnum,
                action = ActivityAction.EDITED,
                detail = "Updated notes"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleStar(file: CloudFile): Result<Unit> {
        var path = "users/unauthenticated/files/${file.id}"
        return try {
            val uid = requireUserId()
            require(file.id.isNotBlank()) { "Missing file identifier." }
            val nextStarred = !file.starred
            path = "users/$uid/files/${file.id}"
            db.collection("users").document(uid).collection("files").document(file.id)
                .update(
                    mapOf(
                        "starred" to nextStarred,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            logActivityInternal(
                uid = uid,
                fileId = file.id,
                fileName = file.name,
                category = file.categoryEnum,
                action = if (nextStarred) ActivityAction.STARRED else ActivityAction.UNSTARRED,
                detail = if (nextStarred) "Added to favorites" else "Removed from favorites"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markViewed(file: CloudFile): Result<Unit> {
        var path = "users/unauthenticated/files/${file.id}"
        return try {
            val uid = requireUserId()
            if (file.id.isBlank()) return Result.success(Unit)
            path = "users/$uid/files/${file.id}"
            db.collection("users").document(uid).collection("files").document(file.id)
                .update(
                    mapOf(
                        "lastViewedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            logActivityInternal(
                uid = uid,
                fileId = file.id,
                fileName = file.name,
                category = file.categoryEnum,
                action = ActivityAction.VIEWED,
                detail = formatFileSize(file.sizeBytes)
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun moveToTrash(file: CloudFile): Result<Unit> {
        var path = "users/unauthenticated/files/${file.id}"
        return try {
            val uid = requireUserId()
            require(file.id.isNotBlank()) { "Missing file identifier." }
            path = "users/$uid/files/${file.id}"
            db.collection("users").document(uid).collection("files").document(file.id)
                .update(
                    mapOf(
                        "trashed" to true,
                        "trashedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            logActivityInternal(
                uid = uid,
                fileId = file.id,
                fileName = file.name,
                category = file.categoryEnum,
                action = ActivityAction.TRASHED,
                detail = "Moved to trash"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun restoreFromTrash(file: CloudFile): Result<Unit> {
        var path = "users/unauthenticated/files/${file.id}"
        return try {
            val uid = requireUserId()
            require(file.id.isNotBlank()) { "Missing file identifier." }
            path = "users/$uid/files/${file.id}"
            db.collection("users").document(uid).collection("files").document(file.id)
                .update(
                    mapOf(
                        "trashed" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            logActivityInternal(
                uid = uid,
                fileId = file.id,
                fileName = file.name,
                category = file.categoryEnum,
                action = ActivityAction.RESTORED,
                detail = "Restored to My Files"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun permanentlyDelete(file: CloudFile): Result<Unit> {
        var path = "users/unauthenticated/files/${file.id}"
        return try {
            val uid = requireUserId()
            require(file.id.isNotBlank()) { "Missing file identifier." }
            path = "users/$uid/files/${file.id}"
            db.collection("users").document(uid).collection("files").document(file.id)
                .delete().await()
            // Remove any shared records pointing to this file
            val shares = db.collection("shared_files")
                .whereEqualTo("ownerId", uid)
                .get()
                .await()
            shares.documents.filter { it.getString("fileId") == file.id }.forEach {
                it.reference.delete().await()
            }
            LocalFileHelper.deleteLocalFile(file.localUri)
            logActivityInternal(
                uid = uid,
                fileId = file.id,
                fileName = file.name,
                category = file.categoryEnum,
                action = ActivityAction.DELETED,
                detail = "Removed permanently"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun emptyTrash(trashedFiles: List<CloudFile>): Result<Int> {
        var deletedCount = 0
        for (file in trashedFiles) {
            val res = permanentlyDelete(file)
            if (res.isSuccess) deletedCount++
        }
        return Result.success(deletedCount)
    }

    // --- Recent Activity ---

    fun observeActivities(userId: String): Flow<List<ActivityEvent>> = flow {
        val uid = requireUserId()
        if (uid != userId) return@flow
        val path = "users/$uid/activities"
        emitAll(
            db.collection("users").document(uid).collection("activities")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ActivityEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }

    private suspend fun logActivityInternal(
        uid: String,
        fileId: String?,
        fileName: String,
        category: FileCategory,
        action: ActivityAction,
        detail: String?
    ) {
        try {
            val docRef = db.collection("users").document(uid).collection("activities").document()
            val payload = buildMap<String, Any> {
                put("userId", uid)
                cleanOptional(fileId, 128)?.let { put("fileId", it) }
                put("fileName", fileName.trim().take(160).ifEmpty { "Item" })
                put("category", category.name)
                put("action", action.name)
                cleanOptional(detail, 240)?.let { put("detail", it) }
                put("createdAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/$uid/activities")
        }
    }

    // --- Shared Files ---

    fun observeSharedByMe(userId: String): Flow<List<SharedFileRecord>> = flow {
        val uid = requireUserId()
        if (uid != userId) return@flow
        val path = "shared_files"
        emitAll(
            db.collection("shared_files")
                .whereEqualTo("ownerId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SharedFileRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeSharedWithMe(userId: String): Flow<List<SharedFileRecord>> {
        val user = auth.currentUser ?: return flowOf(emptyList())
        val email = user.email?.trim()?.lowercase(Locale.ROOT)
        if (user.uid != userId || !user.isEmailVerified || email.isNullOrBlank()) {
            return flowOf(emptyList())
        }
        val uid = user.uid
        val path = "shared_files"
        return db.collection("shared_files")
            .whereArrayContains("sharedWithEmails", email)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(SharedFileRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .filter { it.ownerId != uid }
                    .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error -> handleStreamError(error, OperationType.LIST, path, uid) }
    }

    suspend fun shareFile(
        file: CloudFile,
        ownerName: String,
        emails: List<String>,
        permission: ShareAccess
    ): Result<String> {
        var path = "shared_files"
        return try {
            val uid = requireUserId()
            require(file.id.isNotBlank()) { "Missing file identifier." }
            val normalizedEmails = emails
                .map { it.trim().lowercase(Locale.ROOT) }
                .filter { it.contains('@') && it.length <= 120 }
                .distinct()
                .take(10)
            val effectiveAccess = if (permission == ShareAccess.PRIVATE) ShareAccess.VIEW else permission
            val shareDocId = "sh_${file.id}".take(128).filter { it.isLetterOrDigit() || it == '_' || it == '-' }
            val shareRef = db.collection("shared_files").document(shareDocId)
            path = shareRef.path
            val existing = shareRef.get().await()
            val token = existing.getString("shareLinkToken")
                ?.takeIf { it.length >= 4 }
                ?: "fc_${UUID.randomUUID().toString().replace("-", "").take(16)}"

            if (existing.exists()) {
                shareRef.update(
                    mapOf(
                        "fileName" to file.name.take(160),
                        "category" to file.category,
                        "sizeBytes" to file.sizeBytes.coerceAtLeast(0L),
                        "permission" to effectiveAccess.name,
                        "sharedWithEmails" to normalizedEmails,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "ownerId" to uid,
                    "ownerName" to ownerName.trim().take(80).ifEmpty { "FreeCloud User" },
                    "fileId" to file.id,
                    "fileName" to file.name.take(160),
                    "category" to file.category,
                    "sizeBytes" to file.sizeBytes.coerceAtLeast(0L),
                    "permission" to effectiveAccess.name,
                    "shareLinkToken" to token,
                    "sharedWithEmails" to normalizedEmails,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                shareRef.set(payload).await()
            }

            // Mirror sharing status on owner's file document
            db.collection("users").document(uid).collection("files").document(file.id)
                .update(
                    mapOf(
                        "shared" to true,
                        "sharedWithEmails" to normalizedEmails,
                        "shareAccess" to effectiveAccess.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

            logActivityInternal(
                uid = uid,
                fileId = file.id,
                fileName = file.name,
                category = file.categoryEnum,
                action = ActivityAction.SHARED,
                detail = if (normalizedEmails.isEmpty()) "Share link created"
                else "Shared with ${normalizedEmails.size} collaborator(s)"
            )
            Result.success(token)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun revokeShare(record: SharedFileRecord): Result<Unit> {
        var path = "shared_files/${record.id}"
        return try {
            val uid = requireUserId()
            require(record.id.isNotBlank()) { "Missing share record ID." }
            db.collection("shared_files").document(record.id).delete().await()
            if (record.fileId.isNotBlank()) {
                val fileRef = db.collection("users").document(uid).collection("files").document(record.fileId)
                val snap = fileRef.get().await()
                if (snap.exists()) {
                    fileRef.update(
                        mapOf(
                            "shared" to false,
                            "sharedWithEmails" to emptyList<String>(),
                            "shareAccess" to ShareAccess.PRIVATE.name,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSharePermission(record: SharedFileRecord, permission: ShareAccess): Result<Unit> {
        var path = "shared_files/${record.id}"
        return try {
            val uid = requireUserId()
            val effective = if (permission == ShareAccess.PRIVATE) ShareAccess.VIEW else permission
            db.collection("shared_files").document(record.id)
                .update(
                    mapOf(
                        "permission" to effective.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            if (record.fileId.isNotBlank()) {
                val fileRef = db.collection("users").document(uid).collection("files").document(record.fileId)
                if (fileRef.get().await().exists()) {
                    fileRef.update(
                        mapOf(
                            "shareAccess" to effective.name,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
