package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutFromFreeCloud
import com.example.data.AppDestination
import com.example.data.CloudFile
import com.example.data.EntryKind
import com.example.data.FreeCloudRepository
import com.example.data.PreferencesRepository
import com.example.data.formatFileSize
import com.example.ui.components.CreateFolderDialog
import com.example.ui.components.FileDetailSheet
import com.example.ui.components.FreeCloudTopBar
import com.example.ui.components.ProfileSheet
import com.example.ui.components.RenameDialog
import com.example.ui.components.ShareFileSheet
import com.example.ui.components.UpgradeProDialog
import com.example.ui.components.UploadChoiceSheet
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.MyFilesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SharedFilesScreen
import com.example.ui.screens.StorageScreen
import com.example.ui.screens.TrashScreen
import com.example.ui.theme.BrightViolet
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicCard
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.FreeCloudTheme
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.FreeCloudViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            FreeCloudTheme {
                FreeCloudAppRoot()
            }
        }
    }
}

@Composable
fun FreeCloudAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedFreeCloudShell(user = user)
        }
    }
}

private data class NavTab(
    val destination: AppDestination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val primaryBottomTabs = listOf(
    NavTab(AppDestination.DASHBOARD, Icons.Rounded.Home, Icons.Outlined.Home),
    NavTab(AppDestination.MY_FILES, Icons.Rounded.Folder, Icons.Outlined.Folder),
    NavTab(AppDestination.SHARED, Icons.Rounded.Share, Icons.Outlined.Share),
    NavTab(AppDestination.FAVORITES, Icons.Rounded.Star, Icons.Outlined.StarOutline),
    NavTab(AppDestination.SETTINGS, Icons.Rounded.Settings, Icons.Outlined.Settings)
)

private val railTabs = listOf(
    NavTab(AppDestination.DASHBOARD, Icons.Rounded.Home, Icons.Outlined.Home),
    NavTab(AppDestination.MY_FILES, Icons.Rounded.Folder, Icons.Outlined.Folder),
    NavTab(AppDestination.SHARED, Icons.Rounded.Share, Icons.Outlined.Share),
    NavTab(AppDestination.RECENT, Icons.Rounded.History, Icons.Outlined.History),
    NavTab(AppDestination.FAVORITES, Icons.Rounded.Star, Icons.Outlined.StarOutline),
    NavTab(AppDestination.STORAGE, Icons.Rounded.PieChart, Icons.Outlined.PieChart),
    NavTab(AppDestination.TRASH, Icons.Rounded.Delete, Icons.Outlined.DeleteOutline),
    NavTab(AppDestination.SETTINGS, Icons.Rounded.Settings, Icons.Outlined.Settings)
)

@Composable
fun AuthenticatedFreeCloudShell(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: FreeCloudViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                FreeCloudViewModel(
                    repository = FreeCloudRepository(db),
                    preferencesRepository = PreferencesRepository(app),
                    currentUserId = user.uid,
                    fallbackDisplayName = user.displayName?.takeIf { it.isNotBlank() }
                        ?: user.email?.substringBefore('@')
                        ?: "Cloud User",
                    fallbackEmail = user.email.orEmpty(),
                    fallbackPhotoUrl = user.photoUrl?.toString()
                )
            }
        }
    )

    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentDest by viewModel.currentDestination.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val categoryFilter by viewModel.categoryFilter.collectAsStateWithLifecycle()
    val activityFilter by viewModel.activityFilter.collectAsStateWithLifecycle()
    val folderStack by viewModel.folderStack.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val localCacheBytes by viewModel.localCacheBytes.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.refreshLocalCacheSize(context)
    }
    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Back handler for sub-screens and folder stacks
    BackHandler(enabled = currentDest != AppDestination.DASHBOARD || folderStack.isNotEmpty()) {
        viewModel.navigateBack()
    }

    // Modal UI states
    var showUploadSheet by remember { mutableStateOf(false) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showUpgradeDialog by remember { mutableStateOf(false) }
    var detailFile by remember { mutableStateOf<CloudFile?>(null) }
    var shareFileTarget by remember { mutableStateOf<CloudFile?>(null) }
    var renameFileTarget by remember { mutableStateOf<CloudFile?>(null) }

    // Zero-permission Android pickers
    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.uploadFromUri(context, uri)
    }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.uploadFromUri(context, uri)
    }

    val onFileOpened: (CloudFile) -> Unit = { file ->
        if (file.kindEnum == EntryKind.FOLDER) {
            viewModel.openFolder(file)
        } else {
            viewModel.markFileViewed(file)
            detailFile = file
        }
    }

    val performSignOut: () -> Unit = {
        signOutFromFreeCloud(credentialManager, scope)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useRail = maxWidth >= 680.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    containerColor = MidnightSurface,
                    contentColor = TextSecondary,
                    header = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .padding(top = 12.dp, bottom = 8.dp)
                                .statusBarsPadding()
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(listOf(ElectricViolet, NeonCyan)))
                            ) {
                                Icon(Icons.Rounded.CloudDone, contentDescription = "FreeCloud", tint = TextPrimary)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("FreeCloud", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                    },
                    modifier = Modifier.fillMaxHeight()
                ) {
                    railTabs.forEach { tab ->
                        val selected = currentDest == tab.destination
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.navigateTo(tab.destination) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.destination.label
                                )
                            },
                            label = { Text(tab.destination.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = TextPrimary,
                                selectedTextColor = BrightViolet,
                                indicatorColor = ElectricViolet.copy(alpha = 0.35f),
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "${state.storageStats.usedPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(bottom = 12.dp)
                            .clickable { viewModel.navigateTo(AppDestination.STORAGE) }
                    )
                }
            }

            Scaffold(
                containerColor = ObsidianBg,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    Column {
                        FreeCloudTopBar(
                            title = if (currentDest == AppDestination.DASHBOARD) "FreeCloud" else currentDest.label,
                            displayName = state.profile?.displayName ?: "Cloud User",
                            photoUrl = state.profile?.photoUrl,
                            activityBadgeCount = if (state.preferences.notificationsEnabled) state.activities.size.coerceAtMost(9) else 0,
                            onSearchClick = { viewModel.navigateTo(AppDestination.MY_FILES) },
                            onNotificationsClick = { viewModel.navigateTo(AppDestination.RECENT) },
                            onProfileClick = { showProfileSheet = true }
                        )
                        if (isBusy || state.isLoading) {
                            LinearProgressIndicator(
                                color = NeonCyan,
                                trackColor = CosmicCard,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                            )
                        }
                    }
                },
                floatingActionButton = {
                    if (currentDest == AppDestination.DASHBOARD || currentDest == AppDestination.MY_FILES) {
                        FloatingActionButton(
                            onClick = { showUploadSheet = true },
                            containerColor = ElectricViolet,
                            contentColor = TextPrimary,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("fab_upload")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Upload files")
                        }
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        Surface(
                            color = MidnightSurface,
                            tonalElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            NavigationBar(
                                containerColor = Color.Transparent,
                                contentColor = TextSecondary
                            ) {
                                primaryBottomTabs.forEach { tab ->
                                    val selected = currentDest == tab.destination
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.navigateTo(tab.destination) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.destination.label
                                            )
                                        },
                                        label = {
                                            Text(tab.destination.label, maxLines = 1)
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = TextPrimary,
                                            selectedTextColor = BrightViolet,
                                            indicatorColor = ElectricViolet.copy(alpha = 0.35f),
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag("nav_${tab.destination.route}")
                                    )
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) { innerPadding ->
                AnimatedContent(
                    targetState = currentDest,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "freecloud_screen_transition",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) { dest ->
                    when (dest) {
                        AppDestination.DASHBOARD -> DashboardScreen(
                            state = state,
                            onUploadClick = { showUploadSheet = true },
                            onNewFolderClick = { showCreateFolderDialog = true },
                            onNavigate = { viewModel.navigateTo(it) },
                            onFileClick = onFileOpened,
                            onUpgradeClick = { showUpgradeDialog = true }
                        )
                        AppDestination.MY_FILES -> MyFilesScreen(
                            files = state.activeFiles,
                            folderStack = folderStack,
                            searchQuery = searchQuery,
                            selectedCategory = categoryFilter,
                            gridView = state.preferences.gridView,
                            sortOption = state.preferences.sortOption,
                            onSearchChange = viewModel::updateSearchQuery,
                            onCategoryChange = viewModel::setCategoryFilter,
                            onToggleGridView = viewModel::toggleGridView,
                            onSortChange = viewModel::setSortOption,
                            onJumpBreadcrumb = viewModel::jumpToBreadcrumb,
                            onUploadClick = { showUploadSheet = true },
                            onNewFolderClick = { showCreateFolderDialog = true },
                            onFileClick = onFileOpened,
                            onToggleStar = viewModel::toggleStar,
                            onShare = { shareFileTarget = it },
                            onRename = { renameFileTarget = it },
                            onTrash = viewModel::moveToTrash
                        )
                        AppDestination.SHARED -> SharedFilesScreen(
                            sharedByMe = state.sharedByMe,
                            sharedWithMe = state.sharedWithMe,
                            onGoToFiles = { viewModel.navigateTo(AppDestination.MY_FILES) },
                            onTogglePermission = viewModel::updateSharePermission,
                            onRevokeShare = viewModel::revokeShare,
                            onNotify = viewModel::showMessage
                        )
                        AppDestination.RECENT -> ActivityScreen(
                            activities = state.activities,
                            selectedFilter = activityFilter,
                            onFilterChange = viewModel::setActivityFilter
                        )
                        AppDestination.FAVORITES -> FavoritesScreen(
                            favorites = state.favoriteFiles,
                            onGoToFiles = { viewModel.navigateTo(AppDestination.MY_FILES) },
                            onFileClick = onFileOpened,
                            onToggleStar = viewModel::toggleStar,
                            onShare = { shareFileTarget = it },
                            onRename = { renameFileTarget = it },
                            onTrash = viewModel::moveToTrash
                        )
                        AppDestination.STORAGE -> StorageScreen(
                            stats = state.storageStats,
                            activeFiles = state.activeFiles,
                            localCacheBytes = localCacheBytes,
                            onFileClick = onFileOpened,
                            onGoToTrash = { viewModel.navigateTo(AppDestination.TRASH) },
                            onClearCache = { viewModel.clearLocalCache(context) },
                            onUpgradeClick = { showUpgradeDialog = true }
                        )
                        AppDestination.TRASH -> TrashScreen(
                            trashedFiles = state.trashedFiles,
                            onRestore = viewModel::restoreFromTrash,
                            onDeleteForever = viewModel::deletePermanently,
                            onEmptyTrash = viewModel::emptyTrash
                        )
                        AppDestination.SETTINGS -> SettingsScreen(
                            profile = state.profile,
                            stats = state.storageStats,
                            preferences = state.preferences,
                            localCacheBytes = localCacheBytes,
                            onEditProfile = { showProfileSheet = true },
                            onToggleGridView = viewModel::toggleGridView,
                            onToggleNotifications = viewModel::setNotificationsEnabled,
                            onToggleWifiOnly = viewModel::setWifiOnlyBackup,
                            onClearCache = { viewModel.clearLocalCache(context) },
                            onUpgradeClick = { showUpgradeDialog = true },
                            onOpenStorage = { viewModel.navigateTo(AppDestination.STORAGE) },
                            onSignOut = performSignOut
                        )
                    }
                }
            }
        }
    }

    // Sheets & Dialogs
    if (showUploadSheet) {
        UploadChoiceSheet(
            onDismiss = { showUploadSheet = false },
            onPickDocument = { openDocLauncher.launch(arrayOf("*/*")) },
            onPickImage = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                )
            }
        )
    }

    if (showCreateFolderDialog) {
        CreateFolderDialog(
            onDismiss = { showCreateFolderDialog = false },
            onCreate = { name ->
                showCreateFolderDialog = false
                viewModel.createFolder(name)
            }
        )
    }

    detailFile?.let { file ->
        val latest = state.allFiles.firstOrNull { it.id == file.id } ?: file
        FileDetailSheet(
            file = latest,
            onDismiss = { detailFile = null },
            onToggleStar = { viewModel.toggleStar(latest) },
            onShare = { shareFileTarget = latest },
            onRename = { renameFileTarget = latest },
            onSaveNotes = { notes -> viewModel.updateFileNotes(latest, notes) },
            onTrash = { viewModel.moveToTrash(latest) },
            onOpenMissingMessage = { viewModel.showMessage(it) }
        )
    }

    shareFileTarget?.let { file ->
        ShareFileSheet(
            file = file,
            onDismiss = { shareFileTarget = null },
            onSaveShare = { emails, permission, onToken ->
                viewModel.shareFile(file, emails, permission, onToken)
            },
            onNotify = viewModel::showMessage
        )
    }

    renameFileTarget?.let { file ->
        RenameDialog(
            initialName = file.name,
            onDismiss = { renameFileTarget = null },
            onRename = { newName ->
                renameFileTarget = null
                viewModel.renameItem(file, newName)
            }
        )
    }

    if (showProfileSheet) {
        val currentProfile = state.profile
        if (currentProfile != null) {
            ProfileSheet(
                profile = currentProfile,
                usedBytes = state.storageStats.usedBytes,
                onDismiss = { showProfileSheet = false },
                onSaveProfile = { name, bio -> viewModel.updateProfile(name, bio) },
                onSignOut = performSignOut
            )
        }
    }

    if (showUpgradeDialog) {
        UpgradeProDialog(onDismiss = { showUpgradeDialog = false })
    }
}
