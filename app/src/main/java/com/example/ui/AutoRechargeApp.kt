package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.AddFundsDialog
import com.example.ui.components.CreateRuleDialog
import com.example.ui.components.MonthlyLimitDialog
import com.example.ui.components.QuickRechargeDialog
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.RulesScreen

enum class AppTab(
    val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    OVERVIEW(R.string.nav_overview, Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_overview"),
    RULES(R.string.nav_rules, Icons.Filled.Autorenew, Icons.Outlined.Autorenew, "nav_rules"),
    HISTORY(R.string.nav_history, Icons.Filled.History, Icons.Outlined.History, "nav_history")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoRechargeApp(
    viewModel: RechargeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by remember { mutableStateOf(AppTab.OVERVIEW) }
    var showAddFundsDialog by remember { mutableStateOf(false) }
    var showQuickRechargeDialog by remember { mutableStateOf(false) }
    var showCreateRuleDialog by remember { mutableStateOf(false) }
    var showMonthlyLimitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (currentTab != AppTab.OVERVIEW) {
        BackHandler { currentTab = AppTab.OVERVIEW }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (currentTab != AppTab.HISTORY) {
                    ExtendedFloatingActionButton(
                        onClick = { showCreateRuleDialog = true },
                        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.create_rule)) },
                        modifier = Modifier.testTag("create_rule_fab")
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.titleRes)
                                    )
                                },
                                label = { Text(stringResource(tab.titleRes)) },
                                modifier = Modifier.testTag(tab.testTag)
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
                if (useRail) {
                    NavigationRail {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.titleRes)
                                    )
                                },
                                label = { Text(stringResource(tab.titleRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                when (currentTab) {
                    AppTab.OVERVIEW -> OverviewScreen(
                        state = uiState,
                        onToggleMaster = viewModel::toggleMasterAutoPay,
                        onAddFunds = { showAddFundsDialog = true },
                        onQuickRecharge = { showQuickRechargeDialog = true },
                        onEditLimit = { showMonthlyLimitDialog = true },
                        onToggleRule = viewModel::toggleRule,
                        onTriggerRule = viewModel::triggerRuleNow,
                        onDeleteRule = viewModel::deleteRule,
                        onSeeAllRules = { currentTab = AppTab.RULES },
                        onSeeAllHistory = { currentTab = AppTab.HISTORY }
                    )

                    AppTab.RULES -> RulesScreen(
                        state = uiState,
                        onToggleRule = viewModel::toggleRule,
                        onTriggerRule = viewModel::triggerRuleNow,
                        onDeleteRule = viewModel::deleteRule
                    )

                    AppTab.HISTORY -> HistoryScreen(
                        transactions = uiState.transactions
                    )
                }
            }
        }
    }

    if (showAddFundsDialog) {
        AddFundsDialog(
            onDismiss = { showAddFundsDialog = false },
            onConfirm = viewModel::addFunds
        )
    }

    if (showQuickRechargeDialog) {
        QuickRechargeDialog(
            onDismiss = { showQuickRechargeDialog = false },
            onConfirm = viewModel::performQuickRecharge
        )
    }

    if (showCreateRuleDialog) {
        CreateRuleDialog(
            onDismiss = { showCreateRuleDialog = false },
            onCreate = viewModel::addRule
        )
    }

    if (showMonthlyLimitDialog) {
        MonthlyLimitDialog(
            currentLimit = uiState.monthlyLimit,
            onDismiss = { showMonthlyLimitDialog = false },
            onConfirm = viewModel::updateMonthlyLimit
        )
    }
}
