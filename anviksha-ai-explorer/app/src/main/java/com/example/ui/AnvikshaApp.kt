package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.screens.AnvikshaTopBar
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.LivePortalWebScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.PortalDetailBottomSheet
import com.example.ui.screens.PortalsScreen
import com.example.ui.screens.StoreScreen

private const val ROUTE_EXPLORE = "explore"
private const val ROUTE_PORTALS = "portals"
private const val ROUTE_NOTICES = "notices"
private const val ROUTE_STORE = "store"
private const val ROUTE_MORE = "more"
private const val ROUTE_WEB_PORTAL = "web_portal"

private data class ExplorerTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val explorerTabs = listOf(
    ExplorerTab(ROUTE_EXPLORE, R.string.nav_explore, Icons.Rounded.Explore, Icons.Outlined.Explore),
    ExplorerTab(ROUTE_PORTALS, R.string.nav_portals, Icons.Rounded.Apps, Icons.Outlined.Apps),
    ExplorerTab(ROUTE_NOTICES, R.string.nav_notices, Icons.Rounded.Notifications, Icons.Outlined.Notifications),
    ExplorerTab(ROUTE_STORE, R.string.nav_store, Icons.Rounded.Storefront, Icons.Outlined.Storefront),
    ExplorerTab(ROUTE_MORE, R.string.nav_more, Icons.Rounded.Info, Icons.Outlined.Info)
)

@Composable
fun AnvikshaApp(
    viewModel: AnvikshaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val context = LocalContext.current

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isWebRoute = currentRoute == ROUTE_WEB_PORTAL

    fun openWebPortal(url: String, title: String) {
        viewModel.setActiveWebTarget(url = url, title = title)
        if (currentRoute != ROUTE_WEB_PORTAL) {
            navController.navigate(ROUTE_WEB_PORTAL) {
                launchSingleTop = true
            }
        }
    }

    fun openExternalBrowser(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun switchTab(route: String) {
        navController.navigate(route) {
            popUpTo(ROUTE_EXPLORE) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    uiState.selectedPortalForSheet?.let { portal ->
        val portalUrl = viewModel.portalUrl(portal.portalQueryParam)
        PortalDetailBottomSheet(
            portal = portal,
            portalUrl = portalUrl,
            onDismiss = { viewModel.selectPortalSheet(null) },
            onOpenInApp = { selected ->
                viewModel.selectPortalSheet(null)
                openWebPortal(viewModel.portalUrl(selected.portalQueryParam), selected.title)
            },
            onOpenExternal = { externalUrl ->
                viewModel.selectPortalSheet(null)
                openExternalBrowser(externalUrl)
            }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (!isWebRoute) {
                    AnvikshaTopBar(
                        connectionStatus = uiState.connectionStatus,
                        isRefreshing = uiState.isRefreshing,
                        onStatusClick = { viewModel.refreshFromWebsite() },
                        onSignInClick = {
                            openWebPortal(
                                url = viewModel.pathUrl("?source=mobile"),
                                title = "Sign in — ANVIKSHA AI"
                            )
                        }
                    )
                }
            },
            bottomBar = {
                if (!isWebRoute && !useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        explorerTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { switchTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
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
                if (!isWebRoute && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        explorerTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { switchTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("rail_tab_${tab.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_EXPLORE
                    ) {
                        composable(ROUTE_EXPLORE) {
                            ExploreScreen(
                                uiState = uiState,
                                onRetrySync = { viewModel.refreshFromWebsite() },
                                onOpenLiveHome = {
                                    openWebPortal(
                                        url = viewModel.pathUrl("?source=mobile"),
                                        title = "ANVIKSHA AI (SchoolOS-AI)"
                                    )
                                },
                                onOpenPortal = { portal ->
                                    openWebPortal(
                                        url = viewModel.portalUrl(portal.portalQueryParam),
                                        title = portal.title
                                    )
                                },
                                onSelectPortalInfo = { portal ->
                                    viewModel.selectPortalSheet(portal)
                                },
                                onOpenRegisterSchool = {
                                    openWebPortal(
                                        url = viewModel.pathUrl("?source=mobile#register"),
                                        title = "Register a School"
                                    )
                                },
                                onViewAllPortals = { switchTab(ROUTE_PORTALS) },
                                onViewAllNotices = { switchTab(ROUTE_NOTICES) },
                                onOpenWebNotices = {
                                    openWebPortal(
                                        url = viewModel.pathUrl("?source=mobile#notices"),
                                        title = "Live Notice Board"
                                    )
                                }
                            )
                        }

                        composable(ROUTE_PORTALS) {
                            PortalsScreen(
                                serverUrl = uiState.serverUrl,
                                onOpenPortal = { portal ->
                                    openWebPortal(
                                        url = viewModel.portalUrl(portal.portalQueryParam),
                                        title = portal.title
                                    )
                                },
                                onSelectPortalInfo = { portal ->
                                    viewModel.selectPortalSheet(portal)
                                },
                                onOpenQuickLink = { link ->
                                    openWebPortal(
                                        url = viewModel.pathUrl(link.path),
                                        title = link.title
                                    )
                                }
                            )
                        }

                        composable(ROUTE_NOTICES) {
                            NoticesScreen(
                                uiState = uiState,
                                onSearchChange = { viewModel.setNoticeSearchQuery(it) },
                                onCategoryChange = { viewModel.setNoticeCategory(it) },
                                onRefresh = { viewModel.refreshFromWebsite() },
                                onOpenWebNotices = {
                                    openWebPortal(
                                        url = viewModel.pathUrl("?source=mobile#notices"),
                                        title = "Notice Board"
                                    )
                                }
                            )
                        }

                        composable(ROUTE_STORE) {
                            StoreScreen(
                                uiState = uiState,
                                onCategorySelected = { viewModel.setStoreCategory(it) },
                                onOpenStoreWeb = {
                                    openWebPortal(
                                        url = viewModel.pathUrl("?source=mobile#store"),
                                        title = "School Store"
                                    )
                                },
                                onOpenStoreOpsWeb = {
                                    openWebPortal(
                                        url = viewModel.pathUrl("storeweb"),
                                        title = "Official Store Operations"
                                    )
                                }
                            )
                        }

                        composable(ROUTE_MORE) {
                            MoreScreen(
                                uiState = uiState,
                                onRetrySync = { viewModel.refreshFromWebsite() },
                                onUpdateServerUrl = { viewModel.updateServerUrl(it) },
                                onResetServerUrl = { viewModel.resetServerUrl() },
                                onOpenRegisterSchool = {
                                    openWebPortal(
                                        url = viewModel.pathUrl("?source=mobile#register"),
                                        title = "Register a School"
                                    )
                                },
                                onOpenPublicForms = {
                                    openWebPortal(
                                        url = viewModel.pathUrl("?source=mobile#contact"),
                                        title = "Contact & Public Forms"
                                    )
                                },
                                onOpenUserGuide = {
                                    openWebPortal(
                                        url = viewModel.pathUrl("user-guide.html"),
                                        title = "User Guide"
                                    )
                                },
                                onOpenExternalBrowser = ::openExternalBrowser
                            )
                        }

                        composable(ROUTE_WEB_PORTAL) {
                            val target = uiState.activeWebTarget ?: WebPortalTarget(
                                url = viewModel.pathUrl("?source=mobile"),
                                title = "ANVIKSHA AI"
                            )
                            LivePortalWebScreen(
                                initialUrl = target.url,
                                portalTitle = target.title,
                                serverBaseUrl = uiState.serverUrl,
                                portalUrlResolver = { param -> viewModel.portalUrl(param) },
                                pathUrlResolver = { path -> viewModel.pathUrl(path) },
                                onUpdateServerUrl = { newUrl -> viewModel.updateServerUrl(newUrl) },
                                onClose = {
                                    viewModel.clearActiveWebTarget()
                                    navController.popBackStack()
                                },
                                onOpenExternal = ::openExternalBrowser
                            )
                        }
                    }
                }
            }
        }
    }
}
