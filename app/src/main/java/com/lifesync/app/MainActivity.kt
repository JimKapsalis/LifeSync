package com.lifesync.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.StickyNote2
import androidx.compose.material.icons.automirrored.rounded.StickyNote2
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lifesync.app.data.PulseDayDatabase
import com.lifesync.app.data.PulseDayRepository
import com.lifesync.app.ui.PulseDayViewModel
import com.lifesync.app.ui.components.FloatingLiquidNavBar
import com.lifesync.app.ui.components.LiquidNavItem
import com.lifesync.app.ui.components.SettingsDialog
import com.lifesync.app.ui.screens.CalendarScreen
import com.lifesync.app.ui.screens.NotesScreen
import com.lifesync.app.ui.screens.SavingsScreen
import com.lifesync.app.ui.screens.TodayScreen
import com.lifesync.app.notifications.ReminderScheduler
import com.lifesync.app.ui.screens.WellnessScreen
import com.lifesync.app.ui.theme.PulseDayTheme
import com.lifesync.app.widget.SavingsWidgetProvider

private data class PulseNavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val PulseDestinations = listOf(
    PulseNavDestination("today", R.string.nav_today, Icons.Rounded.WbSunny, Icons.Outlined.WbSunny),
    PulseNavDestination("calendar", R.string.nav_calendar, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    PulseNavDestination("savings", R.string.nav_savings, Icons.Rounded.Savings, Icons.Outlined.Savings),
    PulseNavDestination("wellness", R.string.nav_wellness, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder),
    PulseNavDestination("notes", R.string.nav_notes, Icons.AutoMirrored.Rounded.StickyNote2, Icons.AutoMirrored.Outlined.StickyNote2)
)

private fun routeIndex(route: String?): Int =
    PulseDestinations.indexOfFirst { it.route == route }.takeIf { it >= 0 } ?: 0

class MainActivity : ComponentActivity() {
    private val pendingTabState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingTabState.value = intent?.getStringExtra(EXTRA_OPEN_TAB)
        enableEdgeToEdge()
        setContent {
            PulseDayTheme {
                PulseDayApp(
                    requestedTab = pendingTabState.value,
                    onConsumeRequestedTab = { pendingTabState.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(EXTRA_OPEN_TAB)?.let { tab ->
            pendingTabState.value = tab
        }
    }

    companion object {
        const val EXTRA_OPEN_TAB = "extra_open_tab"
    }
}

@Composable
fun PulseDayApp(
    requestedTab: String? = null,
    onConsumeRequestedTab: () -> Unit = {}
) {
    val activityContext = LocalContext.current
    val context = activityContext.applicationContext
    val haptic = LocalHapticFeedback.current
    val viewModel: PulseDayViewModel = viewModel(
        factory = remember(context) {
            val db = PulseDayDatabase.getInstance(context)
            PulseDayViewModel.Factory(
                PulseDayRepository(
                    dao = db.pulseDayDao(),
                    onSavingsChanged = { SavingsWidgetProvider.refreshAll(context) }
                )
            )
        }
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.refreshTodayIfNeeded()
        onPauseOrDispose { }
    }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "today"
    val selectedIndex = routeIndex(currentRoute)
    var showSettings by remember { mutableStateOf(false) }

    if (showSettings) {
        SettingsDialog(
            settings = uiState.settings,
            onDismiss = { showSettings = false },
            onSave = { goalSavings, sym, goalWeight, useLbs, waterGoal, dailyRem, remHour, fastRem ->
                viewModel.updateSettings(
                    goalSavings, sym, goalWeight, useLbs, waterGoal, dailyRem, remHour, fastRem
                )
                if (dailyRem) {
                    ReminderScheduler.scheduleDailyReminder(context, remHour)
                } else {
                    ReminderScheduler.cancelDailyReminder(context)
                }
                val active = uiState.activeFast
                if (fastRem && active != null) {
                    val targetAt = active.startTimeMillis + active.targetHours * 3_600_000L
                    ReminderScheduler.scheduleFastingGoalReminder(context, targetAt, active.protocol)
                } else if (!fastRem) {
                    ReminderScheduler.cancelFastingGoalReminder(context)
                }
            }
        )
    }

    val navigateTo: (String) -> Unit = remember(navController) {
        { route ->
            if (navController.currentDestination?.route != route) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    }

    LaunchedEffect(requestedTab) {
        if (requestedTab != null && PulseDestinations.any { it.route == requestedTab }) {
            navigateTo(requestedTab)
            onConsumeRequestedTab()
        }
    }

    val liquidItems = PulseDestinations.map { dest ->
        LiquidNavItem(
            route = dest.route,
            label = stringResource(dest.labelRes),
            selectedIcon = dest.selectedIcon,
            unselectedIcon = dest.unselectedIcon
        )
    }

    val navBarInsetBottom = with(LocalDensity.current) {
        WindowInsets.navigationBars.getBottom(this).toDp()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp
            // Floating dock height (72dp) + vertical margins (24dp) + system gesture bar inset
            val floatingBottomClearance = if (useNavRail) navBarInsetBottom else (96.dp + navBarInsetBottom)

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        PulseDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = "today",
                        enterTransition = {
                            val fromIdx = routeIndex(initialState.destination.route)
                            val toIdx = routeIndex(targetState.destination.route)
                            val dir = if (toIdx >= fromIdx) 1 else -1
                            slideInHorizontally(tween(260)) { it / 8 * dir } +
                                fadeIn(tween(220)) +
                                scaleIn(initialScale = 0.985f, animationSpec = tween(260))
                        },
                        exitTransition = {
                            val fromIdx = routeIndex(initialState.destination.route)
                            val toIdx = routeIndex(targetState.destination.route)
                            val dir = if (toIdx >= fromIdx) 1 else -1
                            slideOutHorizontally(tween(200)) { -it / 10 * dir } +
                                fadeOut(tween(170))
                        },
                        popEnterTransition = {
                            fadeIn(tween(220))
                        },
                        popExitTransition = {
                            fadeOut(tween(170))
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp)
                    ) {
                        composable("today") {
                            TodayScreen(
                                uiState = uiState,
                                fastingNowMillisFlow = viewModel.fastingNowMillis,
                                bottomNavPadding = floatingBottomClearance,
                                onOpenSettings = { showSettings = true },
                                onNavigateToTab = navigateTo,
                                onQuickAddSavings = { amount, note ->
                                    viewModel.addSavings(amount, note, "Daily")
                                },
                                onStartOrEndFast = {
                                    if (uiState.activeFast != null) {
                                        viewModel.endActiveFast()
                                        ReminderScheduler.cancelFastingGoalReminder(context)
                                    } else {
                                        val protocol = uiState.settings.preferredFastProtocol
                                        val hours = uiState.settings.preferredFastHours
                                        viewModel.startFast(protocol, hours)
                                        if (uiState.settings.fastingReminderEnabled) {
                                            ReminderScheduler.scheduleFastingGoalReminder(
                                                context,
                                                System.currentTimeMillis() + hours * 3_600_000L,
                                                protocol
                                            )
                                        }
                                    }
                                },
                                onAdjustWater = viewModel::adjustWater,
                                onAddHabit = viewModel::addHabit,
                                onToggleHabit = viewModel::toggleHabitToday,
                                onDeleteHabit = viewModel::deleteHabit,
                                onToggleEvent = viewModel::toggleEventCompleted
                            )
                        }
                        composable("calendar") {
                            CalendarScreen(
                                uiState = uiState,
                                bottomNavPadding = floatingBottomClearance,
                                onSaveEvent = viewModel::saveEvent,
                                onDeleteEvent = viewModel::deleteEvent,
                                onToggleEvent = viewModel::toggleEventCompleted
                            )
                        }
                        composable("savings") {
                            SavingsScreen(
                                uiState = uiState,
                                bottomNavPadding = floatingBottomClearance,
                                onAddSavings = { amount, note, category, potId ->
                                    viewModel.addSavings(amount, note, category, potId = potId)
                                },
                                onDeleteSavings = viewModel::deleteSavings,
                                onCreatePot = viewModel::createSavingsPot,
                                onContributeToPot = viewModel::contributeToPot,
                                onDeletePot = viewModel::deleteSavingsPot,
                                onOpenSettings = { showSettings = true },
                                onPinSavingsWidget = {
                                    val pinned = SavingsWidgetProvider.requestPinWidget(activityContext)
                                    if (!pinned) {
                                        Toast.makeText(
                                            activityContext,
                                            activityContext.getString(R.string.pin_widget_unsupported),
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            )
                        }
                        composable("wellness") {
                            WellnessScreen(
                                uiState = uiState,
                                fastingNowMillisFlow = viewModel.fastingNowMillis,
                                bottomNavPadding = floatingBottomClearance,
                                onStartFast = { protocol, hours ->
                                    viewModel.startFast(protocol, hours)
                                    if (uiState.settings.fastingReminderEnabled) {
                                        ReminderScheduler.scheduleFastingGoalReminder(
                                            context,
                                            System.currentTimeMillis() + hours * 3_600_000L,
                                            protocol
                                        )
                                    }
                                },
                                onEndFast = {
                                    viewModel.endActiveFast()
                                    ReminderScheduler.cancelFastingGoalReminder(context)
                                },
                                onDeleteFast = viewModel::deleteFastSession,
                                onAddWeight = { value, note ->
                                    viewModel.addWeightEntry(value, uiState.todayKey, note)
                                },
                                onDeleteWeight = viewModel::deleteWeightEntry,
                                onOpenSettings = { showSettings = true }
                            )
                        }
                        composable("notes") {
                            NotesScreen(
                                uiState = uiState,
                                bottomNavPadding = floatingBottomClearance,
                                onSaveNote = viewModel::saveNote,
                                onDeleteNote = viewModel::deleteNote,
                                onTogglePin = viewModel::toggleNotePin
                            )
                        }
                    }

                    // Floating Liquid Glass Dock overlaid smoothly at the bottom
                    if (!useNavRail) {
                        FloatingLiquidNavBar(
                            items = liquidItems,
                            selectedIndex = selectedIndex,
                            onSelect = { idx -> navigateTo(PulseDestinations[idx].route) },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }
}
