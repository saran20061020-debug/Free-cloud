package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityAction
import com.example.data.ActivityEvent
import com.example.data.AppDestination
import com.example.data.CloudFile
import com.example.data.DEFAULT_QUOTA_BYTES
import com.example.data.EntryKind
import com.example.data.FileCategory
import com.example.data.FreeCloudRepository
import com.example.data.LocalFileHelper
import com.example.data.PreferencesRepository
import com.example.data.ShareAccess
import com.example.data.SharedFileRecord
import com.example.data.SortOption
import com.example.data.StorageCategoryStat
import com.example.data.StorageOverviewStats
import com.example.data.UserPreferences
import com.example.data.UserProfile
import com.example.data.userFriendlyFirestoreMessage
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

data class FolderBreadcrumb(
    val id: String,
    val name: String
)

data class FreeCloudDashboardState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val profile: UserProfile? = null,
    val allFiles: List<CloudFile> = emptyList(),
    val activities: List<ActivityEvent> = emptyList(),
    val sharedByMe: List<SharedFileRecord> = emptyList(),
    val sharedWithMe: List<SharedFileRecord> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val storageStats: StorageOverviewStats = StorageOverviewStats()
) {
    val activeFiles: List<CloudFile> get() = allFiles.filter { !it.trashed }
    val favoriteFiles: List<CloudFile> get() = activeFiles.filter { it.starred }
    val trashedFiles: List<CloudFile> get() = allFiles.filter { it.trashed }
    val recentFiles: List<CloudFile>
        get() = activeFiles
            .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            .take(8)
}

private data class FirestoreBundle(
    val profile: UserProfile? = null,
    val files: List<CloudFile> = emptyList(),
    val activities: List<ActivityEvent> = emptyList(),
    val sharedByMe: List<SharedFileRecord> = emptyList(),
    val sharedWithMe: List<SharedFileRecord> = emptyList()
)

class FreeCloudViewModel(
    private val repository: FreeCloudRepository,
    private val preferencesRepository: PreferencesRepository,
    private val currentUserId: String,
    private val fallbackDisplayName: String,
    private val fallbackEmail: String,
    private val fallbackPhotoUrl: String?
) : ViewModel() {

    private val _currentDestination = MutableStateFlow(AppDestination.DASHBOARD)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _destinationStack = MutableStateFlow<List<AppDestination>>(emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _categoryFilter = MutableStateFlow<FileCategory?>(null)
    val categoryFilter: StateFlow<FileCategory?> = _categoryFilter.asStateFlow()

    private val _activityFilter = MutableStateFlow<ActivityAction?>(null)
    val activityFilter: StateFlow<ActivityAction?> = _activityFilter.asStateFlow()

    private val _folderStack = MutableStateFlow<List<FolderBreadcrumb>>(emptyList())
    val folderStack: StateFlow<List<FolderBreadcrumb>> = _folderStack.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _localCacheBytes = MutableStateFlow(0L)
    val localCacheBytes: StateFlow<Long> = _localCacheBytes.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile()
        }
    }

    private fun <T> FlowWrapper(flow: kotlinx.coroutines.flow.Flow<T>, label: String, defaultValue: T) =
        flow.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Stream error on $label", firestoreError ?: error)
            _snackbarMessage.value = userFriendlyFirestoreMessage(
                firestoreError ?: error,
                "Could not refresh $label."
            )
            emit(defaultValue)
        }

    private val profileFlow = FlowWrapper(
        repository.observeProfile(currentUserId),
        "profile",
        null
    )
    private val filesFlow = FlowWrapper(
        repository.observeFiles(currentUserId),
        "files",
        emptyList()
    )
    private val activitiesFlow = FlowWrapper(
        repository.observeActivities(currentUserId),
        "activity",
        emptyList()
    )
    private val sharedByMeFlow = FlowWrapper(
        repository.observeSharedByMe(currentUserId),
        "shared files",
        emptyList()
    )
    private val sharedWithMeFlow = FlowWrapper(
        repository.observeSharedWithMe(currentUserId),
        "incoming shares",
        emptyList()
    )

    private val bundleFlow = combine(
        profileFlow,
        filesFlow,
        activitiesFlow,
        sharedByMeFlow,
        sharedWithMeFlow
    ) { profile, files, activities, sharedByMe, sharedWithMe ->
        FirestoreBundle(profile, files, activities, sharedByMe, sharedWithMe)
    }

    val state: StateFlow<FreeCloudDashboardState> = combine(
        bundleFlow,
        preferencesRepository.preferencesFlow
    ) { bundle, prefs ->
        val resolvedProfile = bundle.profile ?: UserProfile(
            userId = currentUserId,
            displayName = fallbackDisplayName,
            email = fallbackEmail,
            photoUrl = fallbackPhotoUrl,
            storageQuotaBytes = DEFAULT_QUOTA_BYTES,
            planName = "Free"
        )
        val stats = computeStorageStats(
            allFiles = bundle.files,
            sharedByMeCount = bundle.sharedByMe.size,
            quotaBytes = resolvedProfile.storageQuotaBytes.coerceAtLeast(1L)
        )
        FreeCloudDashboardState(
            isLoading = false,
            profile = resolvedProfile,
            allFiles = bundle.files,
            activities = bundle.activities,
            sharedByMe = bundle.sharedByMe,
            sharedWithMe = bundle.sharedWithMe,
            preferences = prefs,
            storageStats = stats
        )
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w(TAG, "Combined state error", root)
        emit(
            FreeCloudDashboardState(
                isLoading = false,
                errorMessage = userFriendlyFirestoreMessage(root, "Unable to load FreeCloud workspace.")
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = FreeCloudDashboardState(
            isLoading = true,
            profile = UserProfile(
                userId = currentUserId,
                displayName = fallbackDisplayName,
                email = fallbackEmail,
                photoUrl = fallbackPhotoUrl,
                storageQuotaBytes = DEFAULT_QUOTA_BYTES,
                planName = "Free"
            )
        )
    )

    private fun computeStorageStats(
        allFiles: List<CloudFile>,
        sharedByMeCount: Int,
        quotaBytes: Long
    ): StorageOverviewStats {
        val active = allFiles.filter { !it.trashed }
        val filesOnly = active.filter { it.kindEnum == EntryKind.FILE }
        val foldersOnly = active.filter { it.kindEnum == EntryKind.FOLDER }
        val usedBytes = filesOnly.sumOf { it.sizeBytes.coerceAtLeast(0L) }
        val trashCount = allFiles.count { it.trashed }
        val favoriteCount = active.count { it.starred }

        val categories = listOf(
            FileCategory.DOCUMENT,
            FileCategory.PDF,
            FileCategory.IMAGE,
            FileCategory.EXCEL,
            FileCategory.VIDEO,
            FileCategory.OTHER
        )
        val catStats = categories.map { cat ->
            val matching = filesOnly.filter { it.categoryEnum == cat }
            val bytes = matching.sumOf { it.sizeBytes.coerceAtLeast(0L) }
            StorageCategoryStat(
                category = cat,
                bytes = bytes,
                count = matching.size,
                fraction = if (usedBytes > 0L) bytes.toFloat() / usedBytes.toFloat() else 0f
            )
        }

        return StorageOverviewStats(
            usedBytes = usedBytes,
            quotaBytes = quotaBytes,
            totalFiles = filesOnly.size,
            totalFolders = foldersOnly.size,
            sharedCount = sharedByMeCount,
            favoriteCount = favoriteCount,
            trashCount = trashCount,
            categoryStats = catStats
        )
    }

    // --- Navigation & Filtering ---

    fun navigateTo(destination: AppDestination, resetFolder: Boolean = false) {
        if (_currentDestination.value != destination) {
            _destinationStack.update { (it + _currentDestination.value).takeLast(12) }
            _currentDestination.value = destination
        }
        if (resetFolder) {
            _folderStack.value = emptyList()
        }
    }

    fun navigateBack(): Boolean {
        if (_currentDestination.value == AppDestination.MY_FILES && _folderStack.value.isNotEmpty()) {
            _folderStack.update { it.dropLast(1) }
            return true
        }
        val prev = _destinationStack.value.lastOrNull()
        return if (prev != null) {
            _destinationStack.update { it.dropLast(1) }
            _currentDestination.value = prev
            true
        } else if (_currentDestination.value != AppDestination.DASHBOARD) {
            _currentDestination.value = AppDestination.DASHBOARD
            true
        } else {
            false
        }
    }

    fun openFolder(folder: CloudFile) {
        if (folder.kindEnum != EntryKind.FOLDER) return
        _folderStack.update { it + FolderBreadcrumb(folder.id, folder.name) }
        if (_currentDestination.value != AppDestination.MY_FILES) {
            navigateTo(AppDestination.MY_FILES, resetFolder = false)
        }
    }

    fun jumpToBreadcrumb(index: Int) {
        _folderStack.update { stack ->
            if (index < 0) emptyList() else stack.take(index + 1)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: FileCategory?) {
        _categoryFilter.value = category
    }

    fun setActivityFilter(action: ActivityAction?) {
        _activityFilter.value = action
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun refreshLocalCacheSize(context: Context) {
        _localCacheBytes.value = LocalFileHelper.getLocalCacheBytes(context)
    }

    fun clearLocalCache(context: Context) {
        LocalFileHelper.clearLocalCache(context)
        _localCacheBytes.value = 0L
        _snackbarMessage.value = "Local preview cache cleared."
    }

    // --- Preferences ---

    fun toggleGridView() {
        viewModelScope.launch {
            preferencesRepository.setGridView(!state.value.preferences.gridView)
        }
    }

    fun setSortOption(option: SortOption) {
        viewModelScope.launch {
            preferencesRepository.setSortOption(option)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationsEnabled(enabled)
        }
    }

    fun setWifiOnlyBackup(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setWifiOnlyBackup(enabled)
        }
    }

    // --- File & Folder Actions ---

    fun uploadFromUri(context: Context, uri: Uri, notes: String? = null) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val meta = LocalFileHelper.inspectAndCacheFile(context, uri)
                val parentId = _folderStack.value.lastOrNull()?.id.orEmpty()
                val result = repository.uploadFileRecord(meta, parentId, notes)
                result.onSuccess {
                    _localCacheBytes.value = LocalFileHelper.getLocalCacheBytes(context)
                    _snackbarMessage.value = "Uploaded \"${meta.displayName}\""
                }.onFailure { err ->
                    _snackbarMessage.value = userFriendlyFirestoreMessage(err, "Upload failed.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _snackbarMessage.value = "Could not read selected file."
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun createFolder(name: String) {
        if (name.isBlank()) {
            _snackbarMessage.value = "Enter a folder name."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val parentId = _folderStack.value.lastOrNull()?.id.orEmpty()
            repository.createFolder(name, parentId)
                .onSuccess { _snackbarMessage.value = "Folder \"$name\" created." }
                .onFailure { _snackbarMessage.value = userFriendlyFirestoreMessage(it, "Could not create folder.") }
            _isBusy.value = false
        }
    }

    fun renameItem(file: CloudFile, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.renameItem(file, newName)
                .onSuccess { _snackbarMessage.value = "Renamed to \"$newName\"" }
                .onFailure { _snackbarMessage.value = userFriendlyFirestoreMessage(it, "Rename failed.") }
        }
    }

    fun updateFileNotes(file: CloudFile, notes: String) {
        viewModelScope.launch {
            repository.updateNotes(file, notes)
                .onSuccess { _snackbarMessage.value = "Notes saved." }
                .onFailure { _snackbarMessage.value = userFriendlyFirestoreMessage(it, "Could not save notes.") }
        }
    }

    fun toggleStar(file: CloudFile) {
        viewModelScope.launch {
            repository.toggleStar(file)
                .onSuccess {
                    _snackbarMessage.value = if (!file.starred) "Added to Favorites" else "Removed from Favorites"
                }
                .onFailure { _snackbarMessage.value = userFriendlyFirestoreMessage(it, "Update failed.") }
        }
    }

    fun markFileViewed(file: CloudFile) {
        viewModelScope.launch {
            repository.markViewed(file)
        }
    }

    fun moveToTrash(file: CloudFile) {
        viewModelScope.launch {
            repository.moveToTrash(file)
                .onSuccess { _snackbarMessage.value = "Moved \"${file.name}\" to Trash." }
                .onFailure { _snackbarMessage.value = userFriendlyFirestoreMessage(it, "Could not move to Trash.") }
        }
    }

    fun restoreFromTrash(file: CloudFile) {
        viewModelScope.launch {
            repository.restoreFromTrash(file)
                .onSuccess { _snackbarMessage.value = "Restored \"${file.name}\"." }
                .onFailure { _snackbarMessage.value = userFriendlyFirestoreMessage(it, "Restore failed.") }
        }
    }

    fun deletePermanently(file: CloudFile) {
        viewModelScope.launch {
            repository.permanentlyDelete(file)
                .onSuccess { _snackbarMessage.value = "Deleted \"${file.name}\" permanently." }
                .onFailure { _snackbarMessage.value = userFriendlyFirestoreMessage(it, "Delete failed.") }
        }
    }

    fun emptyTrash() {
        val trashed = state.value.trashedFiles
        if (trashed.isEmpty()) return
        viewModelScope.launch {
            _isBusy.value = true
            repository.emptyTrash(trashed)
                .onSuccess { count ->
                    _snackbarMessage.value = "Cleared $count item(s) from Trash."
                }
                .onFailure {
                    _snackbarMessage.value = "Could not empty Trash."
                }
            _isBusy.value = false
        }
    }

    fun shareFile(
        file: CloudFile,
        emails: List<String>,
        permission: ShareAccess,
        onTokenReady: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val ownerName = state.value.profile?.displayName?.ifBlank { fallbackDisplayName } ?: fallbackDisplayName
            repository.shareFile(file, ownerName, emails, permission)
                .onSuccess { token ->
                    _snackbarMessage.value = "Sharing settings updated."
                    onTokenReady(token)
                }
                .onFailure {
                    _snackbarMessage.value = userFriendlyFirestoreMessage(it, "Could not update sharing.")
                }
            _isBusy.value = false
        }
    }

    fun revokeShare(record: SharedFileRecord) {
        viewModelScope.launch {
            repository.revokeShare(record)
                .onSuccess { _snackbarMessage.value = "Stopped sharing \"${record.fileName}\"." }
                .onFailure { _snackbarMessage.value = userFriendlyFirestoreMessage(it, "Could not revoke share.") }
        }
    }

    fun updateSharePermission(record: SharedFileRecord, permission: ShareAccess) {
        viewModelScope.launch {
            repository.updateSharePermission(record, permission)
                .onSuccess { _snackbarMessage.value = "Permission updated to ${permission.label}." }
                .onFailure { _snackbarMessage.value = userFriendlyFirestoreMessage(it, "Could not update permission.") }
        }
    }

    fun updateProfile(displayName: String, bio: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateProfile(displayName, bio)
                .onSuccess { _snackbarMessage.value = "Profile updated." }
                .onFailure { _snackbarMessage.value = userFriendlyFirestoreMessage(it, "Could not update profile.") }
            _isBusy.value = false
        }
    }

    companion object {
        private const val TAG = "FreeCloudVM"
    }
}
