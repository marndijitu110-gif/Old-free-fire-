package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.OldEraRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TacticalWhite
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_HOME = "home"
const val ROUTE_VAULT = "vault"
const val ROUTE_COMMUNITY = "community"
const val ROUTE_ALERTS = "alerts"
const val ROUTE_PROFILE = "profile"
const val ROUTE_ADMIN = "admin"

private const val BOOTSTRAPPED_ADMIN_EMAIL = "marndijitu110@gmail.com"

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val mainTabs = listOf(
    NavTab(ROUTE_HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    NavTab(ROUTE_VAULT, "Vault", Icons.Filled.CollectionsBookmark, Icons.Outlined.CollectionsBookmark),
    NavTab(ROUTE_COMMUNITY, "Squad", Icons.Filled.Forum, Icons.Outlined.Forum),
    NavTab(ROUTE_ALERTS, "Alerts", Icons.Filled.Notifications, Icons.Outlined.Notifications),
    NavTab(ROUTE_PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var pendingCallsign by remember { mutableStateOf<String?>(null) }
    var pendingEra by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { callsign, era ->
                pendingCallsign = callsign
                pendingEra = era
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        val uid = user.uid
        val isBootstrappedAdmin = user.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
        key(uid) {
            val viewModel: OldEraViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                        val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                        OldEraViewModel(
                            repository = OldEraRepository(db),
                            currentUserId = uid,
                            userEmail = user.email.orEmpty(),
                            displayName = user.displayName.orEmpty(),
                            isBootstrappedAdmin = isBootstrappedAdmin,
                            pendingCallsign = pendingCallsign,
                            pendingEra = pendingEra
                        )
                    }
                }
            )
            AuthenticatedAppShell(
                viewModel = viewModel,
                onSignedOut = {
                    pendingCallsign = null
                    pendingEra = null
                    currentUser = null
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    viewModel: OldEraViewModel,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: ROUTE_HOME
    val unreadCount by viewModel.unreadAlertsCount.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var communityInitialTab by remember { mutableIntStateOf(0) }
    var openUploadFlag by remember { mutableStateOf(false) }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(ROUTE_HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showChrome = currentRoute != ROUTE_ADMIN

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianVoid,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ObsidianCard,
                        contentColor = TacticalWhite,
                        actionColor = CrimsonBright
                    )
                }
            },
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        contentColor = TacticalWhite,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (tab.route == ROUTE_ALERTS && unreadCount > 0) {
                                                Badge(containerColor = CrimsonPrimary, contentColor = TacticalWhite) {
                                                    Text(if (unreadCount > 9) "9+" else unreadCount.toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    }
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TacticalWhite,
                                    selectedTextColor = CrimsonBright,
                                    indicatorColor = CrimsonPrimary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = ObsidianSurface,
                        contentColor = TacticalWhite
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (tab.route == ROUTE_ALERTS && unreadCount > 0) {
                                                Badge(containerColor = CrimsonPrimary, contentColor = TacticalWhite) {
                                                    Text(unreadCount.toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    }
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = TacticalWhite,
                                    selectedTextColor = CrimsonBright,
                                    indicatorColor = CrimsonPrimary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(navController = navController, startDestination = ROUTE_HOME) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                viewModel = viewModel,
                                onNavigateVault = { cat ->
                                    viewModel.selectVaultCategory(cat)
                                    navigateToTab(ROUTE_VAULT)
                                },
                                onNavigateCommunity = { openChat, openUpload ->
                                    communityInitialTab = if (openChat) 1 else 0
                                    openUploadFlag = openUpload
                                    navigateToTab(ROUTE_COMMUNITY)
                                },
                                onNavigateAlerts = { navigateToTab(ROUTE_ALERTS) },
                                onNavigateProfile = { navigateToTab(ROUTE_PROFILE) },
                                onNavigateAdmin = { navController.navigate(ROUTE_ADMIN) }
                            )
                        }
                        composable(ROUTE_VAULT) {
                            VaultScreen(viewModel = viewModel)
                        }
                        composable(ROUTE_COMMUNITY) {
                            CommunityScreen(
                                viewModel = viewModel,
                                initialTab = communityInitialTab,
                                openUploadImmediately = openUploadFlag,
                                onConsumeUploadFlag = { openUploadFlag = false }
                            )
                        }
                        composable(ROUTE_ALERTS) {
                            NotificationsScreen(viewModel = viewModel)
                        }
                        composable(ROUTE_PROFILE) {
                            ProfileScreen(
                                viewModel = viewModel,
                                onOpenAdmin = { navController.navigate(ROUTE_ADMIN) },
                                onSignOut = {
                                    signOut(credentialManager, scope, onSignedOut)
                                }
                            )
                        }
                        composable(ROUTE_ADMIN) {
                            AdminPanelScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
