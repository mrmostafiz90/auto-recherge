package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AutoRechargeState
import com.example.ui.components.RuleCard

@Composable
fun RulesScreen(
    state: AutoRechargeState,
    onToggleRule: (String) -> Unit,
    onTriggerRule: (String) -> Unit,
    onDeleteRule: (String) -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "rules_page_header") {
                Column(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text(
                        text = stringResource(R.string.active_rules_title),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = if (state.masterAutoPayEnabled) {
                            "${state.rules.count { it.isEnabled }} of ${state.rules.size} rules armed"
                        } else {
                            "Master Auto-Pay is paused — tap Top Up Now to run manually"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (state.rules.isEmpty()) {
                item(key = "rules_empty") {
                    EmptyStateBanner(
                        title = stringResource(R.string.empty_rules_title),
                        subtitle = stringResource(R.string.empty_rules_subtitle)
                    )
                }
            } else {
                items(state.rules, key = { it.id }) { rule ->
                    RuleCard(
                        rule = rule,
                        masterEnabled = state.masterAutoPayEnabled,
                        onToggle = { onToggleRule(rule.id) },
                        onTriggerNow = { onTriggerRule(rule.id) },
                        onDelete = { onDeleteRule(rule.id) }
                    )
                }
            }

            item(key = "rules_bottom_spacer") {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }
}
