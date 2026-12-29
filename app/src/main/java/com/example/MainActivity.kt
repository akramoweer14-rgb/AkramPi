package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.AdsAndPayScreen
import com.example.ui.screens.ChecklistScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.PiBrowserScreen
import com.example.ui.theme.PiNexusTheme
import com.example.ui.viewmodel.PiNexusViewModel
import kotlinx.coroutines.launch

private enum class PiRoute(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HUB("hub", R.string.nav_hub, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    BROWSER("browser", R.string.nav_browser, Icons.Filled.Language, Icons.Outlined.Language),
    ADS_PAY("ads_pay", R.string.nav_ads_pay, Icons.Filled.Campaign, Icons.Outlined.Campaign),
    CHECKLIST("checklist", R.string.nav_checklist, Icons.Filled.Checklist, Icons.Outlined.Checklist)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PiNexusTheme {
                PiNexusApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PiNexusApp(
    viewModel: PiNexusViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val textToolbar = LocalTextToolbar.current

    LaunchedEffect(uiState.statusBannerMessage) {
        val message = uiState.statusBannerMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearBannerMessage()
        }
    }

    fun navigateToTab(route: String) {
        if (textToolbar.status == TextToolbarStatus.Shown) {
            textToolbar.hide()
        }
        focusManager.clearFocus(force = true)
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_launcher_art_1797182356691),
                                contentDescription = stringResource(R.string.cd_pi_emblem),
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                            )
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    },
                    actions = {
                        Surface(
                            shape = CircleShape,
                            color = if (uiState.preferences.isSandboxMode) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.tertiaryContainer
                            },
                            modifier = Modifier.padding(end = 14.dp)
                        ) {
                            Text(
                                text = if (uiState.preferences.isSandboxMode) "SANDBOX" else "MAINNET",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (uiState.preferences.isSandboxMode) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar {
                        PiRoute.entries.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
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
                if (useNavigationRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.weight(0.1f))
                        PiRoute.entries.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag("rail_tab_${tab.route}")
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = PiRoute.HUB.route
                    ) {
                        composable(PiRoute.HUB.route) {
                            HubScreen(
                                uiState = uiState,
                                piDeepLink = viewModel.buildPiBrowserDeepLink(),
                                exportBundleText = viewModel.buildExportKitText(),
                                onToggleSandbox = viewModel::toggleSandboxMode,
                                onOpenSandboxBrowser = {
                                    viewModel.loadBundledSandbox()
                                    navigateToTab(PiRoute.BROWSER.route)
                                },
                                onOpenAdsAndPay = { navigateToTab(PiRoute.ADS_PAY.route) },
                                onOpenChecklist = { navigateToTab(PiRoute.CHECKLIST.route) },
                                onShowMessage = { msg ->
                                    coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )
                        }
                        composable(PiRoute.BROWSER.route) {
                            PiBrowserScreen(
                                uiState = uiState,
                                onUrlInputChange = viewModel::updateBrowserUrlInput,
                                onLoadUrl = viewModel::loadBrowserUrl,
                                onLoadBundledSandbox = viewModel::loadBundledSandbox,
                                onToggleSandbox = viewModel::toggleSandboxMode,
                                onToggleConsole = viewModel::toggleConsoleExpanded,
                                onClearLogs = viewModel::clearSdkEvents,
                                onRecordEvent = viewModel::recordSdkEvent
                            )
                        }
                        composable(PiRoute.ADS_PAY.route) {
                            AdsAndPayScreen(
                                uiState = uiState,
                                onSelectAdFormat = viewModel::selectAdFormat,
                                onOpenInSandbox = {
                                    viewModel.loadBundledSandbox()
                                    navigateToTab(PiRoute.BROWSER.route)
                                },
                                onServerApiKeyChange = viewModel::updateServerApiKey,
                                onAccessTokenChange = viewModel::updateAccessToken,
                                onPaymentIdChange = viewModel::updatePaymentId,
                                onTxidChange = viewModel::updateTxid,
                                onAdIdChange = viewModel::updateAdId,
                                onVerifyUserToken = viewModel::verifyUserToken,
                                onFetchPaymentStatus = viewModel::fetchPaymentStatus,
                                onApprovePayment = viewModel::approvePayment,
                                onCompletePayment = viewModel::completePayment,
                                onVerifyRewardedAd = viewModel::verifyRewardedAdStatus
                            )
                        }
                        composable(PiRoute.CHECKLIST.route) {
                            ChecklistScreen(
                                uiState = uiState,
                                exportBundleText = viewModel.buildExportKitText(),
                                onToggleItem = viewModel::toggleChecklistItem,
                                onSaveAppConfig = viewModel::saveAppConfiguration,
                                onCheckDomainValidation = viewModel::checkDomainValidation
                            )
                        }
                    }
                }
            }
        }
    }
}
