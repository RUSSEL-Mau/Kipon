package com.kipon.app.ui

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kipon.app.data.model.ExpenseEntry
import com.kipon.app.ui.components.KiponLogoMark
import com.kipon.app.ui.components.SeasonalBackdrop
import com.kipon.app.ui.components.SeasonalPrimaryButton
import com.kipon.app.ui.components.TopSeasonalAccentRibbon
import com.kipon.app.ui.modals.AuthModalSheet
import com.kipon.app.ui.modals.LocationPickerDialog
import com.kipon.app.ui.modals.QuickLogSheet
import com.kipon.app.ui.screens.ActivityScreen
import com.kipon.app.ui.screens.HomeScreen
import com.kipon.app.ui.screens.KiponAiScreen
import com.kipon.app.ui.screens.SettingsScreen
import com.kipon.app.ui.screens.SettingsTab
import com.kipon.app.ui.screens.SplitsScreen
import com.kipon.app.ui.screens.SpotsScreen
import com.kipon.app.ui.theme.KiponTheme
import com.kipon.app.ui.theme.LocalKiponPalette
import kotlinx.coroutines.delay

enum class KiponDestination(
    val route: String,
    val navLabel: String,
    val topBarTitle: String,
    val icon: ImageVector
) {
    HOME("home", "Home", "Kipon", Icons.Rounded.Home),
    ACTIVITY("activity", "Activity", "Activity Ledger", Icons.AutoMirrored.Rounded.ReceiptLong),
    SPOTS("spots", "Spots", "Saver Spots", Icons.Rounded.Place),
    SPLITS("splits", "Splits", "Group Splits", Icons.Rounded.Groups),
    AI("ai", "Assistant", "Kipon Assistant", Icons.Rounded.Forum),
    SETTINGS("settings", "Settings", "Settings", Icons.Rounded.Tune);

    companion object {
        val bottomNavTabs: List<KiponDestination> = listOf(HOME, ACTIVITY, SPOTS, SPLITS, SETTINGS)
    }
}

@Composable
fun KiponApp(
    viewModel: KiponViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val activeToast by viewModel.activeToast.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    val isScanningReceipt by viewModel.isScanningReceipt.collectAsState()
    val lastScanPreview by viewModel.lastScanPreview.collectAsState()
    val smartBrief by viewModel.smartBrief.collectAsState()
    val isBriefLoading by viewModel.isBriefLoading.collectAsState()
    val connectionStatus by viewModel.connectionStatus.collectAsState()
    val isTestingConnection by viewModel.isTestingConnection.collectAsState()

    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: KiponDestination.HOME.route
    val currentDest = KiponDestination.entries.firstOrNull { it.route == currentRoute } ?: KiponDestination.HOME

    var isQuickLogOpen by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<ExpenseEntry?>(null) }
    var isLocationPickerOpen by remember { mutableStateOf(false) }
    var isAuthSheetOpen by remember { mutableStateOf(false) }
    var pendingAfterAuth by remember { mutableStateOf<(() -> Unit)?>(null) }
    var settingsInitialTab by remember { mutableStateOf(SettingsTab.PROFILE) }

    val navigateTo: (KiponDestination) -> Unit = { dest ->
        if (currentRoute != dest.route) {
            navController.navigate(dest.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    LaunchedEffect(activeToast) {
        if (activeToast != null) {
            delay(3600)
            viewModel.clearToast()
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !state.isDark
                controller.isAppearanceLightNavigationBars = !state.isDark
            }
        }
    }

    KiponTheme(seasonId = state.seasonId, isDark = state.isDark) {
        val palette = LocalKiponPalette.current

        Box(modifier = Modifier.fillMaxSize()) {
            // Non-interactive 60fps full-screen seasonal backdrop behind all content
            SeasonalBackdrop(
                seasonId = state.seasonId,
                reducedMotionOverride = state.reducedMotion
            )

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    KiponTopBar(
                        title = currentDest.topBarTitle,
                        isDark = state.isDark,
                        showAiShortcut = currentDest != KiponDestination.AI,
                        onLogoClick = { navigateTo(KiponDestination.HOME) },
                        onAiClick = { navigateTo(KiponDestination.AI) },
                        onToggleDarkClick = viewModel::toggleDarkMode,
                        onLocationClick = { isLocationPickerOpen = true }
                    )
                },
                bottomBar = {
                    KeyboardAwareBottomNavBar(
                        currentDest = currentDest,
                        onSelect = navigateTo
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .imePadding()
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = KiponDestination.HOME.route,
                        enterTransition = { fadeIn(animationSpec = tween(90)) },
                        exitTransition = { ExitTransition.None },
                        popEnterTransition = { fadeIn(animationSpec = tween(90)) },
                        popExitTransition = { ExitTransition.None },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(KiponDestination.HOME.route) {
                            HomeScreen(
                                state = state,
                                onChangeLocationClick = { isLocationPickerOpen = true },
                                onEditPresetsClick = {
                                    settingsInitialTab = SettingsTab.PRESETS
                                    navigateTo(KiponDestination.SETTINGS)
                                },
                                onPresetTap = viewModel::tapPreset,
                                onLogSpendClick = {
                                    editingEntry = null
                                    isQuickLogOpen = true
                                },
                                onOpenSplitsClick = { navigateTo(KiponDestination.SPLITS) },
                                onOpenActivityClick = { navigateTo(KiponDestination.ACTIVITY) },
                                onEditExpense = { entry ->
                                    editingEntry = entry
                                    isQuickLogOpen = true
                                },
                                onDeleteExpense = viewModel::deleteExpense
                            )
                        }

                        composable(KiponDestination.ACTIVITY.route) {
                            ActivityScreen(
                                state = state,
                                onEditExpense = { entry ->
                                    editingEntry = entry
                                    isQuickLogOpen = true
                                },
                                onDeleteExpense = viewModel::deleteExpense,
                                onOpenNewLog = {
                                    editingEntry = null
                                    isQuickLogOpen = true
                                },
                                onBuildCsv = { list ->
                                    viewModel.buildCsvExport(list, state.cycle.currencySymbol)
                                }
                            )
                        }

                        composable(KiponDestination.SPOTS.route) {
                            SpotsScreen(
                                state = state,
                                onRequireAuth = { afterSignIn ->
                                    pendingAfterAuth = afterSignIn
                                    isAuthSheetOpen = true
                                },
                                onOpenAccountAuth = {
                                    pendingAfterAuth = null
                                    isAuthSheetOpen = true
                                },
                                onPostSpot = viewModel::postSaverSpot,
                                onToggleHelpful = viewModel::toggleSpotHelpful,
                                onToggleVerified = viewModel::toggleSpotVerified,
                                onPostComment = viewModel::postSpotComment,
                                onDeleteComment = viewModel::deleteSpotComment,
                                onDeleteSpot = viewModel::deleteSaverSpot,
                                onShowMessage = viewModel::showToast
                            )
                        }

                        composable(KiponDestination.SPLITS.route) {
                            SplitsScreen(
                                state = state,
                                onCreateSplit = viewModel::createSplit,
                                onToggleParticipant = viewModel::toggleSplitParticipant,
                                onDeleteSplit = viewModel::deleteSplit,
                                onCopySummaryToast = viewModel::showToast
                            )
                        }

                        composable(KiponDestination.AI.route) {
                            KiponAiScreen(
                                state = state,
                                isChatLoading = isChatLoading,
                                isScanningReceipt = isScanningReceipt,
                                lastScanPreview = lastScanPreview,
                                smartBrief = smartBrief,
                                isBriefLoading = isBriefLoading,
                                onSendQuestion = viewModel::sendChatQuestion,
                                onResetChat = viewModel::resetChat,
                                onScanReceipt = { uri -> viewModel.scanReceiptImage(uri) },
                                onLogScannedRecord = { rec ->
                                    viewModel.saveExpense(
                                        title = rec.merchantOrTitle,
                                        amount = rec.amount,
                                        category = rec.category,
                                        note = rec.note.ifBlank { "AI Receipt Scan" }
                                    )
                                    viewModel.clearScanPreview()
                                },
                                onGenerateBrief = viewModel::generateSmartCycleBrief,
                                onOpenAiSettings = {
                                    settingsInitialTab = SettingsTab.ACCOUNT_AI
                                    navigateTo(KiponDestination.SETTINGS)
                                }
                            )
                        }

                        composable(KiponDestination.SETTINGS.route) {
                            SettingsScreen(
                                state = state,
                                initialTab = settingsInitialTab,
                                connectionStatus = connectionStatus,
                                isTestingConnection = isTestingConnection,
                                onUpdateCycle = viewModel::updateCycle,
                                onAddPreset = viewModel::addPreset,
                                onDeletePreset = viewModel::deletePreset,
                                onResetDemoData = viewModel::resetDemoData,
                                onSetDarkMode = viewModel::setDarkMode,
                                onSetReducedMotion = viewModel::setReducedMotion,
                                onSetHideBalances = viewModel::setHideBalances,
                                onOpenLocationPicker = { isLocationPickerOpen = true },
                                onSaveApiKey = viewModel::saveApiKey,
                                onSetForceDemoMode = viewModel::setForceDemoMode,
                                onTestGeminiConnection = { key -> viewModel.testGeminiConnection(key) },
                                onOpenAccountAuth = {
                                    pendingAfterAuth = null
                                    isAuthSheetOpen = true
                                },
                                onLogout = viewModel::logoutUser,
                                onUpdateProfile = viewModel::updateUserProfile,
                                onChangePassword = viewModel::changePassword,
                                onUpdateSecurityQuestion = viewModel::updateSecurityQuestion,
                                onToggleSpotVerified = viewModel::toggleSpotVerified,
                                onDeleteSpot = viewModel::deleteSaverSpot,
                                onExportCsv = {
                                    viewModel.buildCsvExport(state.expenses, state.cycle.currencySymbol)
                                },
                                onClearChat = viewModel::resetChat
                            )
                        }
                    }

                    // Floating Frosted Toast Notification
                    AnimatedVisibility(
                        visible = activeToast != null,
                        enter = fadeIn() + slideInVertically { -it / 2 },
                        exit = fadeOut() + slideOutVertically { -it / 2 },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        activeToast?.let { msg ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.cardEnd.copy(alpha = 0.96f))
                                    .border(1.dp, palette.heroBorder, RoundedCornerShape(14.dp))
                                    .clickable { viewModel.clearToast() }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.heading,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Log / Edit Expense Sheet
            if (isQuickLogOpen) {
                QuickLogSheet(
                    currencySymbol = state.cycle.currencySymbol,
                    presets = state.presets,
                    editingEntry = editingEntry,
                    isScanningReceipt = isScanningReceipt,
                    onScanImage = { uri, callback -> viewModel.scanReceiptImage(uri, callback) },
                    onDismiss = {
                        isQuickLogOpen = false
                        editingEntry = null
                    },
                    onSave = { title, amt, cat, note, id ->
                        viewModel.saveExpense(title, amt, cat, note, id)
                    }
                )
            }

            // Worldwide Location Picker Dialog
            if (isLocationPickerOpen) {
                LocationPickerDialog(
                    currentLocation = state.location,
                    liveDate = state.liveDate,
                    onDismiss = { isLocationPickerOpen = false },
                    onApplyLocation = viewModel::updateLocation,
                    onAutoTimezone = viewModel::resetLocationAuto
                )
            }

            // Account Login / Sign Up / Forgot Password Sheet
            if (isAuthSheetOpen) {
                AuthModalSheet(
                    onDismiss = {
                        isAuthSheetOpen = false
                        pendingAfterAuth = null
                    },
                    onAuthenticated = {
                        val callback = pendingAfterAuth
                        pendingAfterAuth = null
                        callback?.invoke()
                    },
                    onLogin = viewModel::loginUser,
                    onRegister = viewModel::registerUser,
                    onLookupRecovery = viewModel::lookupRecoveryAccount,
                    onVerifyAnswer = viewModel::verifyRecoveryAnswer,
                    onResetPassword = viewModel::resetPassword
                )
            }
        }
    }
}

/**
 * Top App Bar: 54.dp + status bar inset + 3.dp top seasonal ribbon.
 * Left: Kipon logo mark + screen title.
 * Right: Primary seasonal AI pill button, Light/Dark toggle 36.dp square, Location 36.dp square.
 */
@Composable
private fun KiponTopBar(
    title: String,
    isDark: Boolean,
    showAiShortcut: Boolean,
    onLogoClick: () -> Unit,
    onAiClick: () -> Unit,
    onToggleDarkClick: () -> Unit,
    onLocationClick: () -> Unit
) {
    val palette = LocalKiponPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.topBarBg)
            .statusBarsPadding()
    ) {
        TopSeasonalAccentRibbon()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button, onClick = onLogoClick)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                KiponLogoMark(modifier = Modifier.size(28.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.heading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showAiShortcut) {
                    SeasonalPrimaryButton(
                        onClick = onAiClick,
                        shape = CircleShape,
                        minHeight = 36.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubbleOutline,
                            contentDescription = "Open Assistant",
                            tint = palette.primaryText,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Ask",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.primaryText
                        )
                    }
                }

                // Light/Dark toggle 36.dp circle
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(palette.cardSubtle)
                        .border(0.8.dp, palette.border, CircleShape)
                        .clickable(role = Role.Button, onClick = onToggleDarkClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = if (isDark) "Switch to Light Mode" else "Switch to Dark Mode",
                        tint = if (isDark) Color(0xFFFCD34D) else palette.primary,
                        modifier = Modifier.size(17.dp)
                    )
                }

                // Location 36.dp circle
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(palette.cardSubtle)
                        .border(0.8.dp, palette.border, CircleShape)
                        .clickable(role = Role.Button, onClick = onLocationClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = "Change Location",
                        tint = palette.primary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = palette.divider, thickness = 0.8.dp)
    }
}

@Composable
private fun KeyboardAwareBottomNavBar(
    currentDest: KiponDestination,
    onSelect: (KiponDestination) -> Unit
) {
    val density = LocalDensity.current
    val isKeyboardOpen = WindowInsets.ime.getBottom(density) > 0
    if (!isKeyboardOpen) {
        KiponBottomNavBar(currentDest = currentDest, onSelect = onSelect)
    }
}

/**
 * Bottom Navigation Bar: 64.dp + navigation bar inset.
 * 5 evenly spaced tabs (Home, Activity, Splits, AI, Settings) with 28.dp x 2.dp
 * seasonal active indicator bar at top edge of selected tab.
 */
@Composable
private fun KiponBottomNavBar(
    currentDest: KiponDestination,
    onSelect: (KiponDestination) -> Unit
) {
    val palette = LocalKiponPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.bottomNavBg)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = palette.border, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KiponDestination.bottomNavTabs.forEach { dest ->
                val selected = currentDest == dest
                val tint = if (selected) palette.primary else palette.muted
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                        .clickable(role = Role.Tab) { onSelect(dest) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Top
                ) {
                    // 28.dp x 2.dp seasonal active indicator bar at top edge
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(2.dp)
                            .clip(CircleShape)
                            .background(if (selected) palette.primary else Color.Transparent)
                    )
                    Spacer(Modifier.weight(1f))
                    Icon(
                        imageVector = dest.icon,
                        contentDescription = dest.navLabel,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = dest.navLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = tint,
                        maxLines = 1
                    )
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
