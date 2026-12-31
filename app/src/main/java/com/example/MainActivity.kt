package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.StarTokRepository
import com.example.data.configureAppCheck
import com.example.data.signOutUser
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreatorDashboardScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.GuestDiscoverScreen
import com.example.ui.screens.GuestHomeScreen
import com.example.ui.screens.GuestLiveScreen
import com.example.ui.screens.GuestUploadScreen
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.screens.LiveScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.UploadScreen
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlumSurface
import com.example.ui.theme.PlumSurfaceElevated
import com.example.ui.theme.StarTokTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VoidSurface
import com.example.viewmodel.StarTokViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            StarTokTheme {
                StarTokRoot()
            }
        }
    }
}

private enum class StarTokTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    DISCOVER("discover", "Discover", Icons.Filled.Explore, Icons.Outlined.Explore),
    UPLOAD("upload", "Upload", Icons.Filled.AddBox, Icons.Outlined.AddBox),
    LIVE("live", "LIVE", Icons.Filled.LiveTv, Icons.Outlined.LiveTv),
    PROFILE("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person),
}

private enum class SubScreen { NONE, CREATOR_DASHBOARD, ADMIN_PANEL }

@Composable
private fun StarTokRoot() {
    val context = LocalContext.current
    var authRefreshKey by remember { mutableStateOf(0) }
    val auth = remember(context, authRefreshKey) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            runCatching { FirebaseApp.initializeApp(context) }
        }
        if (FirebaseApp.getApps(context).isNotEmpty()) {
            runCatching { Firebase.auth }.getOrNull()
        } else {
            null
        }
    }
    var currentUser by remember(auth) { mutableStateOf(auth?.currentUser) }
    var activeTab by remember { mutableStateOf(StarTokTab.HOME) }

    DisposableEffect(auth) {
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            onDispose { }
        } else {
            currentUser = firebaseAuth.currentUser
            val listener = FirebaseAuth.AuthStateListener { updatedAuth ->
                currentUser = updatedAuth.currentUser
            }
            firebaseAuth.addAuthStateListener(listener)
            onDispose { firebaseAuth.removeAuthStateListener(listener) }
        }
    }

    val user = currentUser
    if (user == null) {
        StarTokGuestShell(
            activeTab = activeTab,
            onTabSelected = { activeTab = it },
            onAuthSuccess = {
                currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
                if (auth == null) {
                    authRefreshKey += 1
                }
            },
        )
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: StarTokViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        StarTokViewModel(
                            repository = StarTokRepository(db),
                            currentUserId = uid,
                            currentUserEmail = user.email.orEmpty(),
                            currentUserDisplayName = user.displayName.orEmpty(),
                            currentUserPhotoUrl = user.photoUrl?.toString().orEmpty(),
                        )
                    }
                },
            )
            StarTokMainShell(
                viewModel = viewModel,
                activeTab = activeTab,
                onTabSelected = { activeTab = it },
            )
        }
    }
}

@Composable
private fun StarTokGuestShell(
    activeTab: StarTokTab,
    onTabSelected: (StarTokTab) -> Unit,
    onAuthSuccess: () -> Unit,
) {
    if (activeTab != StarTokTab.HOME) {
        BackHandler { onTabSelected(StarTokTab.HOME) }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        val isExpanded = maxWidth >= 840.dp

        val guestContent: @Composable (Modifier) -> Unit = { contentModifier ->
            Box(modifier = contentModifier) {
                when (activeTab) {
                    StarTokTab.HOME -> GuestHomeScreen(
                        onOpenProfileLogin = { onTabSelected(StarTokTab.PROFILE) },
                        onNavigateToDiscover = { onTabSelected(StarTokTab.DISCOVER) },
                    )
                    StarTokTab.DISCOVER -> GuestDiscoverScreen(
                        onOpenProfileLogin = { onTabSelected(StarTokTab.PROFILE) },
                    )
                    StarTokTab.UPLOAD -> GuestUploadScreen(
                        onOpenProfileLogin = { onTabSelected(StarTokTab.PROFILE) },
                    )
                    StarTokTab.LIVE -> GuestLiveScreen(
                        onOpenProfileLogin = { onTabSelected(StarTokTab.PROFILE) },
                    )
                    StarTokTab.PROFILE -> AuthScreen(
                        onAuthSuccess = onAuthSuccess,
                        autoAttemptSignIn = false,
                        insideShell = true,
                    )
                }
            }
        }

        Scaffold(
            containerColor = ObsidianBlack,
            contentWindowInsets = if (!isExpanded) WindowInsets.navigationBars else WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!isExpanded) {
                    StarTokBottomBar(
                        activeTab = activeTab,
                        onTabSelected = onTabSelected,
                    )
                }
            },
        ) { innerPadding ->
            if (isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    StarTokNavRail(
                        activeTab = activeTab,
                        onTabSelected = onTabSelected,
                    )
                    guestContent(Modifier.weight(1f).fillMaxSize())
                }
            } else {
                guestContent(
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }
        }
    }
}

@Composable
private fun StarTokMainShell(
    viewModel: StarTokViewModel,
    activeTab: StarTokTab,
    onTabSelected: (StarTokTab) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var subScreen by remember { mutableStateOf(SubScreen.NONE) }
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(bannerMessage) {
        bannerMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        val isExpanded = maxWidth >= 840.dp

        val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
            Box(modifier = contentModifier) {
                when (subScreen) {
                    SubScreen.CREATOR_DASHBOARD -> CreatorDashboardScreen(
                        viewModel = viewModel,
                        onBack = { subScreen = SubScreen.NONE },
                    )
                    SubScreen.ADMIN_PANEL -> AdminPanelScreen(
                        viewModel = viewModel,
                        onBack = { subScreen = SubScreen.NONE },
                    )
                    SubScreen.NONE -> when (activeTab) {
                        StarTokTab.HOME -> HomeFeedScreen(
                            viewModel = viewModel,
                            onNavigateToUpload = { onTabSelected(StarTokTab.UPLOAD) },
                            onNavigateToLive = { onTabSelected(StarTokTab.LIVE) },
                        )
                        StarTokTab.DISCOVER -> DiscoverScreen(
                            viewModel = viewModel,
                            onOpenFeed = { onTabSelected(StarTokTab.HOME) },
                        )
                        StarTokTab.UPLOAD -> UploadScreen(
                            viewModel = viewModel,
                            onPublished = { onTabSelected(StarTokTab.HOME) },
                        )
                        StarTokTab.LIVE -> LiveScreen(viewModel = viewModel)
                        StarTokTab.PROFILE -> ProfileScreen(
                            viewModel = viewModel,
                            onOpenCreatorDashboard = { subScreen = SubScreen.CREATOR_DASHBOARD },
                            onOpenAdminPanel = { subScreen = SubScreen.ADMIN_PANEL },
                            onSignOut = {
                                signOutUser(credentialManager, scope)
                                onTabSelected(StarTokTab.HOME)
                            },
                        )
                    }
                }
            }
        }

        Scaffold(
            containerColor = ObsidianBlack,
            contentWindowInsets = if (subScreen == SubScreen.NONE && !isExpanded) WindowInsets.navigationBars else WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = PlumSurfaceElevated,
                        contentColor = TextPrimary,
                        actionColor = NeonCyan,
                        shape = RoundedCornerShape(14.dp),
                    )
                }
            },
            bottomBar = {
                if (!isExpanded && subScreen == SubScreen.NONE) {
                    StarTokBottomBar(
                        activeTab = activeTab,
                        onTabSelected = onTabSelected,
                    )
                }
            },
        ) { innerPadding ->
            if (isExpanded && subScreen == SubScreen.NONE) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    StarTokNavRail(
                        activeTab = activeTab,
                        onTabSelected = onTabSelected,
                    )
                    mainContent(Modifier.weight(1f).fillMaxSize())
                }
            } else {
                mainContent(
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }
        }
    }
}

@Composable
private fun StarTokBottomBar(
    activeTab: StarTokTab,
    onTabSelected: (StarTokTab) -> Unit,
) {
    NavigationBar(
        containerColor = VoidSurface.copy(alpha = 0.96f),
        contentColor = TextPrimary,
        windowInsets = WindowInsets.navigationBars,
    ) {
        StarTokTab.entries.forEach { tab ->
            val selected = activeTab == tab
            val isUpload = tab == StarTokTab.UPLOAD
            NavigationBarItem(
                selected = selected,
                onClick = { onTabSelected(tab) },
                modifier = Modifier.testTag("nav_${tab.route}"),
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                        tint = when {
                            isUpload -> NeonMagenta
                            selected -> NeonCyan
                            else -> TextMuted
                        },
                        modifier = Modifier.size(if (isUpload) 30.dp else 24.dp),
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NeonCyan,
                    selectedTextColor = TextPrimary,
                    indicatorColor = ElectricPurple.copy(alpha = 0.25f),
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted,
                ),
            )
        }
    }
}

@Composable
private fun StarTokNavRail(
    activeTab: StarTokTab,
    onTabSelected: (StarTokTab) -> Unit,
) {
    NavigationRail(
        containerColor = PlumSurface,
        contentColor = TextPrimary,
        modifier = Modifier.clip(RoundedCornerShape(topEnd = 18.dp, bottomEnd = 18.dp)),
    ) {
        StarTokTab.entries.forEach { tab ->
            val selected = activeTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onTabSelected(tab) },
                modifier = Modifier.testTag("rail_${tab.route}"),
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                    )
                },
                label = { Text(tab.label) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = NeonCyan,
                    selectedTextColor = TextPrimary,
                    indicatorColor = ElectricPurple.copy(alpha = 0.3f),
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted,
                ),
            )
        }
    }
}
