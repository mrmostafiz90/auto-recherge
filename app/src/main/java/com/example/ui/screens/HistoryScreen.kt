package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.RechargeTransaction
import com.example.data.TransactionKind
import com.example.ui.components.TransactionRow

@Composable
fun HistoryScreen(
    transactions: List<RechargeTransaction>,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf<TransactionKind?>(null) }
    val filtered = remember(transactions, selectedFilter) {
        if (selectedFilter == null) transactions else transactions.filter { it.kind == selectedFilter }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "history_page_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.recent_activity_title),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedFilter == null,
                            onClick = { selectedFilter = null },
                            label = { Text("All") }
                        )
                        TransactionKind.entries.forEach { kind ->
                            FilterChip(
                                selected = selectedFilter == kind,
                                onClick = { selectedFilter = kind },
                                label = { Text(kind.label) }
                            )
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item(key = "history_empty") {
                    EmptyStateBanner(
                        title = stringResource(R.string.empty_history_title),
                        subtitle = stringResource(R.string.empty_history_subtitle)
                    )
                }
            } else {
                items(filtered, key = { it.id }) { tx ->
                    TransactionRow(transaction = tx)
                }
            }

            item(key = "history_bottom_spacer") {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }
}
