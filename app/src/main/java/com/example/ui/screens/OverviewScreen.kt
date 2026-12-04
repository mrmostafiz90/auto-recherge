package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AutoRechargeState
import com.example.ui.components.RuleCard
import com.example.ui.components.TransactionRow
import com.example.ui.components.WalletHeroCard

@Composable
fun OverviewScreen(
    state: AutoRechargeState,
    onToggleMaster: (Boolean) -> Unit,
    onAddFunds: () -> Unit,
    onQuickRecharge: () -> Unit,
    onEditLimit: () -> Unit,
    onToggleRule: (String) -> Unit,
    onTriggerRule: (String) -> Unit,
    onDeleteRule: (String) -> Unit,
    onSeeAllRules: () -> Unit,
    onSeeAllHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "wallet_hero") {
                WalletHeroCard(
                    walletBalance = state.walletBalance,
                    monthlySpent = state.monthlySpent,
                    monthlyLimit = state.monthlyLimit,
                    masterEnabled = state.masterAutoPayEnabled,
                    onToggleMaster = onToggleMaster,
                    onAddFunds = onAddFunds,
                    onQuickRecharge = onQuickRecharge,
                    onEditLimit = onEditLimit
                )
            }

            item(key = "rules_header") {
                SectionHeader(
                    title = stringResource(R.string.active_rules_title),
                    actionLabel = "Manage (${state.rules.size})",
                    onAction = onSeeAllRules,
                    actionTag = "see_all_rules_button"
                )
            }

            if (state.rules.isEmpty()) {
                item(key = "empty_rules_overview") {
                    EmptyStateBanner(
                        title = stringResource(R.string.empty_rules_title),
                        subtitle = stringResource(R.string.empty_rules_subtitle)
                    )
                }
            } else {
                items(state.rules.take(2), key = { "overview_${it.id}" }) { rule ->
                    RuleCard(
                        rule = rule,
                        masterEnabled = state.masterAutoPayEnabled,
                        onToggle = { onToggleRule(rule.id) },
                        onTriggerNow = { onTriggerRule(rule.id) },
                        onDelete = { onDeleteRule(rule.id) }
                    )
                }
            }

            item(key = "history_header") {
                SectionHeader(
                    title = stringResource(R.string.recent_activity_title),
                    actionLabel = "View All",
                    onAction = onSeeAllHistory,
                    actionTag = "see_all_history_button"
                )
            }

            if (state.transactions.isEmpty()) {
                item(key = "empty_history_overview") {
                    EmptyStateBanner(
                        title = stringResource(R.string.empty_history_title),
                        subtitle = stringResource(R.string.empty_history_subtitle)
                    )
                }
            } else {
                items(state.transactions.take(3), key = { "overview_${it.id}" }) { tx ->
                    TransactionRow(transaction = tx)
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }
}

@Composable
internal fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
    actionTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge
        )
        TextButton(
            onClick = onAction,
            modifier = Modifier.testTag(actionTag)
        ) {
            Text(actionLabel)
        }
    }
}

@Composable
internal fun EmptyStateBanner(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
