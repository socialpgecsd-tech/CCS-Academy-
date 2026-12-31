package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AcademyRepository
import com.example.data.LocalAccessStore
import com.example.data.MainTab
import com.example.data.UiState
import com.example.data.performSignOut
import com.example.ui.screens.AcademyStickyHeader
import com.example.ui.screens.AdminGoogleLoginDialog
import com.example.ui.screens.AdminPanelFullDialog
import com.example.ui.screens.AdminPinGateDialog
import com.example.ui.screens.BkashPaymentDialog
import com.example.ui.screens.FileViewerDialog
import com.example.ui.screens.HomeSuggestionsScreen
import com.example.ui.screens.MyFilesScreen
import com.example.ui.theme.CcsAcademyTheme
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NavyPrimary
import com.example.viewmodel.AcademyViewModel
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CcsAcademyTheme {
                CcsAcademyApp()
            }
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

@Composable
private fun CcsAcademyApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: AcademyViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AcademyViewModel(
                    repository = AcademyRepository(db),
                    localAccessStore = LocalAccessStore(app),
                )
            }
        },
    )

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedClass by viewModel.selectedClass.collectAsStateWithLifecycle()
    val isAdminAuthenticated by viewModel.isAdminAuthenticated.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val suggestionsState by viewModel.suggestionsState.collectAsStateWithLifecycle()
    val unlockedItems by viewModel.unlockedItems.collectAsStateWithLifecycle()
    val activePaymentItem by viewModel.activePaymentItem.collectAsStateWithLifecycle()
    val activeViewerItem by viewModel.activeViewerItem.collectAsStateWithLifecycle()
    val showAdminLoginDialog by viewModel.showAdminLoginDialog.collectAsStateWithLifecycle()
    val showAdminPinDialog by viewModel.showAdminPinDialog.collectAsStateWithLifecycle()
    val showAdminPanel by viewModel.showAdminPanel.collectAsStateWithLifecycle()
    val adminTab by viewModel.adminTab.collectAsStateWithLifecycle()
    val adminPinConfig by viewModel.adminPinConfig.collectAsStateWithLifecycle()
    val allPaymentsForAdmin by viewModel.allPaymentsForAdmin.collectAsStateWithLifecycle()
    val allSuggestionsForAdmin by viewModel.allSuggestionsForAdmin.collectAsStateWithLifecycle()
    val pinError by viewModel.pinError.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val unlockedIds = remember(unlockedItems) { unlockedItems.map { it.suggestionId }.toSet() }
    val allPublished = (suggestionsState as? UiState.Success)?.data.orEmpty()

    val destinations = remember {
        listOf(
            NavDestination(MainTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
            NavDestination(MainTab.MY_FILES, R.string.nav_my_files, Icons.Rounded.FolderOpen, Icons.Outlined.FolderOpen),
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                AcademyStickyHeader(
                    appSettings = appSettings,
                    onAdminClick = viewModel::onAdminButtonClicked,
                )
            },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        destinations.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NavyPrimary,
                                    selectedTextColor = NavyPrimary,
                                    indicatorColor = ElectricCyan.copy(alpha = 0.22f),
                                ),
                                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isExpanded) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        destinations.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NavyPrimary,
                                    selectedTextColor = NavyPrimary,
                                    indicatorColor = ElectricCyan.copy(alpha = 0.22f),
                                ),
                                modifier = Modifier.testTag("rail_${dest.tab.name.lowercase()}"),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        MainTab.HOME -> HomeSuggestionsScreen(
                            appSettings = appSettings,
                            suggestionsState = suggestionsState,
                            unlockedIds = unlockedIds,
                            searchQuery = searchQuery,
                            selectedClass = selectedClass,
                            isAdminAuthenticated = isAdminAuthenticated,
                            onSearchChange = viewModel::updateSearchQuery,
                            onClassSelect = viewModel::selectClass,
                            onSuggestionAction = { sug ->
                                viewModel.onSuggestionPrimaryAction(sug, unlockedIds)
                            },
                            onSeedSampleSuggestions = viewModel::seedSampleSuggestions,
                        )
                        MainTab.MY_FILES -> MyFilesScreen(
                            unlockedItems = unlockedItems,
                            freeSuggestions = allPublished,
                            onOpenUnlocked = { item -> viewModel.openUnlockedItem(item, allPublished) },
                            onOpenFree = { sug -> viewModel.onSuggestionPrimaryAction(sug, unlockedIds) },
                            onBrowseHome = { viewModel.selectTab(MainTab.HOME) },
                        )
                    }
                }
            }
        }
    }

    // bKash Payment Modal (instant auto-unlock upon submit!)
    activePaymentItem?.let { sug ->
        BkashPaymentDialog(
            suggestion = sug,
            appSettings = appSettings,
            defaultStudentName = "",
            isBusy = isBusy,
            onDismiss = viewModel::dismissPaymentModal,
            onSubmit = viewModel::submitPaymentAndUnlock,
            onCopiedToast = viewModel::emitToast,
        )
    }

    // File Viewer Modal
    activeViewerItem?.let { sug ->
        FileViewerDialog(
            suggestion = sug,
            onDismiss = viewModel::dismissViewerModal,
            onToast = viewModel::emitToast,
        )
    }

    // Discreet Admin Google Login Dialog (ONLY opened when admin icon is tapped)
    if (showAdminLoginDialog) {
        AdminGoogleLoginDialog(
            onDismiss = viewModel::dismissAdminLoginDialog,
            onSignInSuccess = viewModel::onAdminGoogleSignInSucceeded,
            onError = viewModel::emitToast,
        )
    }

    // Admin PIN Gate (no hardcoded/demo PIN!)
    if (isAdminAuthenticated && showAdminPinDialog) {
        AdminPinGateDialog(
            pinConfigState = adminPinConfig,
            pinError = pinError,
            isBusy = isBusy,
            onDismiss = viewModel::dismissAdminPinDialog,
            onSetupPin = viewModel::setupInitialAdminPin,
            onVerifyPin = viewModel::verifyAdminPin,
        )
    }

    // Full Admin Panel
    if (isAdminAuthenticated && showAdminPanel) {
        AdminPanelFullDialog(
            selectedTab = adminTab,
            payments = allPaymentsForAdmin,
            suggestions = allSuggestionsForAdmin,
            appSettings = appSettings,
            isBusy = isBusy,
            onSelectTab = viewModel::selectAdminTab,
            onDismiss = viewModel::closeAdminPanel,
            onSignOutAdmin = {
                performSignOut(
                    credentialManager = credentialManager,
                    scope = scope,
                    onSignOutComplete = viewModel::onAdminSignedOut,
                )
            },
            onAuditPayment = viewModel::auditPayment,
            onAddSuggestion = viewModel::addSuggestion,
            onTogglePublished = viewModel::togglePublished,
            onDeleteSuggestion = viewModel::deleteSuggestion,
            onSeedSamples = viewModel::seedSampleSuggestions,
            onUpdateSettings = viewModel::updateSettings,
            onChangePin = viewModel::changeAdminPin,
            onToast = viewModel::emitToast,
        )
    }
}
