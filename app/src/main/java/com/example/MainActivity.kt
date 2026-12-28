package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.Payments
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.CommitteeViewModel
import com.example.ui.MainTab
import com.example.ui.SubScreen
import com.example.ui.UserRole
import com.example.ui.components.AppGradientScaffoldBackground
import com.example.ui.screens.AddEditMemberScreen
import com.example.ui.screens.AuditLogScreen
import com.example.ui.screens.CommitteeScheduleScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InfoHubScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MembersListScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.PaymentsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SlotAssignmentScreen
import com.example.ui.screens.WithdrawnMembersScreen
import com.example.ui.theme.CommitteeTheme
import com.example.ui.theme.DeepEmeraldBg
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.SilverSageText

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CommitteeTheme {
                CommitteeAppRoot()
            }
        }
    }
}

private fun tabIcons(tab: MainTab): Pair<ImageVector, ImageVector> = when (tab) {
    MainTab.DASHBOARD -> Icons.Filled.Dashboard to Icons.Outlined.Dashboard
    MainTab.MEMBERS -> Icons.Filled.Groups to Icons.Outlined.Groups
    MainTab.PAYMENTS -> Icons.Filled.Payments to Icons.Outlined.Payments
    MainTab.INFO -> Icons.Filled.Mosque to Icons.Outlined.Mosque
    MainTab.MORE -> Icons.Filled.Menu to Icons.Outlined.Menu
}

@Composable
private fun CommitteeAppRoot(vm: CommitteeViewModel = viewModel()) {
    val role by vm.userRole.collectAsStateWithLifecycle()
    val isPasswordConfigured by vm.isPasswordConfigured.collectAsStateWithLifecycle()
    val authError by vm.authError.collectAsStateWithLifecycle()
    val activeTab by vm.activeTab.collectAsStateWithLifecycle()
    val subScreen by vm.subScreen.collectAsStateWithLifecycle()
    val editingMember by vm.editingMember.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()

    val members by vm.members.collectAsStateWithLifecycle()
    val slots by vm.slots.collectAsStateWithLifecycle()
    val payments by vm.payments.collectAsStateWithLifecycle()
    val withdrawals by vm.withdrawals.collectAsStateWithLifecycle()
    val rules by vm.rules.collectAsStateWithLifecycle()
    val auditLogs by vm.auditLogs.collectAsStateWithLifecycle()
    val config by vm.config.collectAsStateWithLifecycle()
    val metrics by vm.dashboardMetrics.collectAsStateWithLifecycle()

    val selectedMonth by vm.selectedMonth.collectAsStateWithLifecycle()
    val selectedYear by vm.selectedYear.collectAsStateWithLifecycle()
    val currentTimePkt by vm.currentTimePkt.collectAsStateWithLifecycle()
    val currentDateUrdu by vm.currentDateUrdu.collectAsStateWithLifecycle()
    val prayerBundle by vm.prayerBundle.collectAsStateWithLifecycle()
    val weatherMap by vm.weatherMap.collectAsStateWithLifecycle()
    val selectedCity by vm.selectedWeatherCity.collectAsStateWithLifecycle()
    val businessInfo by vm.businessInfo.collectAsStateWithLifecycle()
    val isRefreshing by vm.isRefreshingExternal.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(message) {
        val msg = message
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearMessage()
        }
    }

    val isAdmin = role == UserRole.ADMIN

    if (role == UserRole.LOCKED) {
        LoginScreen(
            isPasswordConfigured = isPasswordConfigured,
            authError = authError,
            currentTimePkt = currentTimePkt,
            currentDateUrdu = currentDateUrdu,
            prayerBundle = prayerBundle,
            onSetupAdmin = vm::setupAdminPassword,
            onLoginAdmin = vm::loginAsAdmin,
            onEnterViewOnly = vm::enterViewOnlyMode
        )
        return
    }

    AppGradientScaffoldBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = GoldContainer,
                        contentColor = GoldLight,
                        shape = MaterialTheme.shapes.medium
                    )
                }
            }
        ) { _ ->
            if (subScreen != SubScreen.NONE) {
                AnimatedContent(
                    targetState = subScreen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "subscreen"
                ) { screen ->
                    when (screen) {
                        SubScreen.ADD_MEMBER -> AddEditMemberScreen(
                            existingMember = editingMember,
                            hasAdminAlready = members.any { it.isAdmin },
                            isAdmin = isAdmin,
                            onBack = vm::closeSubScreen,
                            onSave = vm::saveMember
                        )
                        SubScreen.SLOT_ASSIGNMENT -> SlotAssignmentScreen(
                            isAdmin = isAdmin,
                            slots = slots,
                            onBack = vm::closeSubScreen,
                            onSwapSlots = vm::swapSlots
                        )
                        SubScreen.WITHDRAWN_MEMBERS -> WithdrawnMembersScreen(
                            isAdmin = isAdmin,
                            withdrawals = withdrawals,
                            slots = slots,
                            activeMembers = members.filter { it.isActive },
                            onBack = vm::closeSubScreen,
                            onMarkRefunded = vm::markRefunded,
                            onAssignVacantSlot = vm::assignVacantSlot
                        )
                        SubScreen.COMMITTEE_SCHEDULE -> CommitteeScheduleScreen(
                            isAdmin = isAdmin,
                            config = config,
                            slots = slots,
                            onBack = vm::closeSubScreen,
                            onUpdateSlot = vm::updateSlot
                        )
                        SubScreen.RULES -> RulesScreen(
                            isAdmin = isAdmin,
                            rules = rules,
                            onBack = vm::closeSubScreen,
                            onSaveRule = vm::saveRule,
                            onDeleteRule = vm::deleteRule
                        )
                        SubScreen.PRAYER_TIMES -> InfoHubScreen(
                            isAdmin = isAdmin,
                            initialSection = 0,
                            prayerBundle = prayerBundle,
                            weatherMap = weatherMap,
                            selectedCity = selectedCity,
                            businessInfo = businessInfo,
                            currentTimePkt = currentTimePkt,
                            currentDateUrdu = currentDateUrdu,
                            isRefreshing = isRefreshing,
                            onSelectCity = vm::selectWeatherCity,
                            onRefresh = { vm.refreshExternalData(false) },
                            onSaveManualRates = vm::saveManualBusinessRates,
                            onBack = vm::closeSubScreen
                        )
                        SubScreen.WEATHER -> InfoHubScreen(
                            isAdmin = isAdmin,
                            initialSection = 1,
                            prayerBundle = prayerBundle,
                            weatherMap = weatherMap,
                            selectedCity = selectedCity,
                            businessInfo = businessInfo,
                            currentTimePkt = currentTimePkt,
                            currentDateUrdu = currentDateUrdu,
                            isRefreshing = isRefreshing,
                            onSelectCity = vm::selectWeatherCity,
                            onRefresh = { vm.refreshExternalData(false) },
                            onSaveManualRates = vm::saveManualBusinessRates,
                            onBack = vm::closeSubScreen
                        )
                        SubScreen.BUSINESS_INFO -> InfoHubScreen(
                            isAdmin = isAdmin,
                            initialSection = 2,
                            prayerBundle = prayerBundle,
                            weatherMap = weatherMap,
                            selectedCity = selectedCity,
                            businessInfo = businessInfo,
                            currentTimePkt = currentTimePkt,
                            currentDateUrdu = currentDateUrdu,
                            isRefreshing = isRefreshing,
                            onSelectCity = vm::selectWeatherCity,
                            onRefresh = { vm.refreshExternalData(false) },
                            onSaveManualRates = vm::saveManualBusinessRates,
                            onBack = vm::closeSubScreen
                        )
                        SubScreen.REPORTS -> ReportsScreen(
                            isAdmin = isAdmin,
                            config = config,
                            members = members,
                            slots = slots,
                            payments = payments,
                            withdrawals = withdrawals,
                            selectedMonth = selectedMonth,
                            selectedYear = selectedYear,
                            onBack = vm::closeSubScreen
                        )
                        SubScreen.SETTINGS -> SettingsScreen(
                            isAdmin = isAdmin,
                            config = config,
                            onBack = vm::closeSubScreen,
                            onSaveFinancials = vm::updateFinancialSettings,
                            onSaveSchedule = vm::updateScheduleSettings,
                            onToggleReminders = vm::setRemindersEnabled,
                            onTestNotification = vm::sendTestReminderNotification,
                            onChangePassword = vm::changeAdminPassword,
                            onLogout = vm::lockAndGoToLogin
                        )
                        SubScreen.AUDIT_LOG -> AuditLogScreen(
                            isAdmin = isAdmin,
                            logs = auditLogs,
                            onBack = vm::closeSubScreen
                        )
                        SubScreen.NONE -> Unit
                    }
                }
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    val tabContent: @Composable (Modifier) -> Unit = { mod ->
                        Box(modifier = mod.statusBarsPadding()) {
                            AnimatedContent(
                                targetState = activeTab,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "mainTab"
                            ) { tab ->
                                when (tab) {
                                    MainTab.DASHBOARD -> DashboardScreen(
                                        isAdmin = isAdmin,
                                        config = config,
                                        metrics = metrics,
                                        recentLogs = auditLogs,
                                        prayerBundle = prayerBundle,
                                        weatherMap = weatherMap,
                                        businessInfo = businessInfo,
                                        currentTimePkt = currentTimePkt,
                                        currentDateUrdu = currentDateUrdu,
                                        isRefreshingExternal = isRefreshing,
                                        onRefreshExternal = { vm.refreshExternalData(false) },
                                        onOpenSubScreen = vm::openSubScreen,
                                        onOpenMembersTab = { vm.selectTab(MainTab.MEMBERS) },
                                        onOpenPaymentsTab = { vm.selectTab(MainTab.PAYMENTS) },
                                        onSwitchRole = vm::lockAndGoToLogin
                                    )
                                    MainTab.MEMBERS -> MembersListScreen(
                                        isAdmin = isAdmin,
                                        members = members,
                                        slots = slots,
                                        onAddMember = { vm.openAddMember(null) },
                                        onEditMember = { vm.openAddMember(it) },
                                        onDeleteMember = vm::deleteMember,
                                        onWithdrawSlot = vm::withdrawMember,
                                        onOpenSubScreen = vm::openSubScreen
                                    )
                                    MainTab.PAYMENTS -> PaymentsScreen(
                                        isAdmin = isAdmin,
                                        config = config,
                                        slots = slots,
                                        payments = payments,
                                        selectedMonth = selectedMonth,
                                        selectedYear = selectedYear,
                                        onShiftMonth = vm::shiftSelectedMonth,
                                        onRecordPayment = vm::recordPayment,
                                        onOpenSchedule = { vm.openSubScreen(SubScreen.COMMITTEE_SCHEDULE) }
                                    )
                                    MainTab.INFO -> InfoHubScreen(
                                        isAdmin = isAdmin,
                                        initialSection = 0,
                                        prayerBundle = prayerBundle,
                                        weatherMap = weatherMap,
                                        selectedCity = selectedCity,
                                        businessInfo = businessInfo,
                                        currentTimePkt = currentTimePkt,
                                        currentDateUrdu = currentDateUrdu,
                                        isRefreshing = isRefreshing,
                                        onSelectCity = vm::selectWeatherCity,
                                        onRefresh = { vm.refreshExternalData(false) },
                                        onSaveManualRates = vm::saveManualBusinessRates,
                                        onBack = null
                                    )
                                    MainTab.MORE -> MoreHubScreen(
                                        isAdmin = isAdmin,
                                        onOpenSubScreen = vm::openSubScreen,
                                        onLogout = vm::lockAndGoToLogin
                                    )
                                }
                            }
                        }
                    }

                    if (useRail) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            NavigationRail(
                                containerColor = DeepNavySurface,
                                contentColor = IvoryText,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val (selectedIcon, unselectedIcon) = tabIcons(tab)
                                    val isSelected = activeTab == tab
                                    NavigationRailItem(
                                        selected = isSelected,
                                        onClick = { vm.selectTab(tab) },
                                        icon = {
                                            Icon(if (isSelected) selectedIcon else unselectedIcon, tab.titleUrdu)
                                        },
                                        label = {
                                            Text(tab.titleUrdu, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = DeepEmeraldBg,
                                            selectedTextColor = GoldLight,
                                            indicatorColor = GoldPrimary,
                                            unselectedIconColor = SilverSageText,
                                            unselectedTextColor = SilverSageText
                                        )
                                    )
                                }
                            }
                            tabContent(Modifier.weight(1f).fillMaxHeight())
                        }
                    } else {
                        Scaffold(
                            containerColor = Color.Transparent,
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            bottomBar = {
                                Surface(
                                    color = DeepNavySurface.copy(alpha = 0.98f),
                                    border = BorderStroke(0.5.dp, GoldBorder.copy(alpha = 0.4f))
                                ) {
                                    NavigationBar(
                                        containerColor = Color.Transparent,
                                        windowInsets = WindowInsets.navigationBars
                                    ) {
                                        MainTab.entries.forEach { tab ->
                                            val (selectedIcon, unselectedIcon) = tabIcons(tab)
                                            val isSelected = activeTab == tab
                                            NavigationBarItem(
                                                selected = isSelected,
                                                onClick = { vm.selectTab(tab) },
                                                icon = {
                                                    Icon(if (isSelected) selectedIcon else unselectedIcon, tab.titleUrdu)
                                                },
                                                label = {
                                                    Text(
                                                        tab.titleUrdu,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = DeepEmeraldBg,
                                                    selectedTextColor = GoldLight,
                                                    indicatorColor = GoldPrimary,
                                                    unselectedIconColor = SilverSageText,
                                                    unselectedTextColor = SilverSageText
                                                ),
                                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            tabContent(Modifier.fillMaxSize().padding(innerPadding))
                        }
                    }
                }
            }
        }
    }
}
