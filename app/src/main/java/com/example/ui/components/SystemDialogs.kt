package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AutoRechargeState
import com.example.data.AutoRule
import com.example.data.MnoOperator
import com.example.data.RechargeType
import com.example.ui.theme.SysBorder
import com.example.ui.theme.SysPanelSurface
import com.example.ui.theme.SysTextHint
import com.example.ui.theme.SysTextPrimary

@Composable
fun SystemMenuDialog(
    state: AutoRechargeState,
    onDismiss: () -> Unit,
    onAddFunds: (Int) -> Unit,
    onAddRuleClick: () -> Unit,
    onToggleRule: (String) -> Unit,
    onRunRule: (AutoRule) -> Unit,
    onDeleteRule: (String) -> Unit,
    onClearHistory: () -> Unit,
    onResetDemoData: () -> Unit
) {
    var customAddText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "System Menu & Auto-Scheduler",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(SysPanelSurface)
                        .border(1.dp, SysBorder, RoundedCornerShape(6.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Wallet Balance: ${state.walletBalanceTaka} Tk",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = SysTextPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(500, 1000, 2000, 5000).forEach { amt ->
                            OutlinedButton(
                                onClick = { onAddFunds(amt) },
                                modifier = Modifier.testTag("add_taka_$amt")
                            ) {
                                Text("+$amt Tk", fontSize = 12.sp)
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = customAddText,
                            onValueChange = { s -> customAddText = s.filter { it.isDigit() }.take(6) },
                            label = { Text("Custom Tk") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val v = customAddText.toIntOrNull()
                                if (v != null && v > 0) {
                                    onAddFunds(v)
                                    customAddText = ""
                                }
                            }
                        ) {
                            Text("Add")
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Auto-Recharge Rules (${state.autoRules.size})",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    TextButton(onClick = onAddRuleClick) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("New Rule")
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 160.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(state.autoRules, key = { it.id }) { rule ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(SysPanelSurface)
                                .border(1.dp, SysBorder, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${rule.label} · ${rule.amountTaka} Tk",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "${rule.number} (${rule.mno.shortName}) · ${rule.scheduleText}",
                                    fontSize = 11.sp,
                                    color = SysTextHint
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onRunRule(rule) }) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = "Run rule now")
                                }
                                Switch(
                                    checked = rule.isEnabled,
                                    onCheckedChange = { onToggleRule(rule.id) }
                                )
                                IconButton(onClick = { onDeleteRule(rule.id) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete rule")
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onClearHistory,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Clear Table", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onResetDemoData,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Restore Demo", fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
fun CreateAutoRuleDialog(
    onDismiss: () -> Unit,
    onSave: (label: String, number: String, mno: MnoOperator, type: RechargeType, amountTaka: Int, scheduleText: String) -> Unit
) {
    var label by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("50") }
    var selectedMno by remember { mutableStateOf(MnoOperator.AUTO) }
    var selectedSchedule by remember { mutableStateOf("Daily Auto Top-Up") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Auto-Recharge Rule") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Rule Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = number,
                    onValueChange = { s -> number = s.filter { it.isDigit() }.take(11) },
                    label = { Text("Mobile No. (01XXXXXXXXX)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { s -> amountText = s.filter { it.isDigit() }.take(4) },
                    label = { Text("Amount (Taka)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MnoOperator.entries.forEach { op ->
                        FilterChip(
                            selected = selectedMno == op,
                            onClick = { selectedMno = op },
                            label = { Text(op.shortName) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Daily Auto Top-Up", "Weekly Auto Top-Up", "Monthly 1st").forEach { sched ->
                        FilterChip(
                            selected = selectedSchedule == sched,
                            onClick = { selectedSchedule = sched },
                            label = { Text(sched) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toIntOrNull() ?: 0
                    onSave(label, number, selectedMno, RechargeType.PRE_PAID, amt, selectedSchedule)
                    onDismiss()
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun OperatorPrefixGuideDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("MNO Operator Prefixes") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("017 / 013  →  Grameenphone (Grameen)", style = MaterialTheme.typography.bodyMedium)
                Text("018        →  Robi", style = MaterialTheme.typography.bodyMedium)
                Text("019 / 014  →  Banglalink", style = MaterialTheme.typography.bodyMedium)
                Text("016        →  Airtel", style = MaterialTheme.typography.bodyMedium)
                Text("015        →  Teletalk", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tip: Leave Operator on 'Auto Detect' to automatically route by mobile prefix, or tap any table row to load its details.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SysTextHint
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("OK") }
        }
    )
}

@Composable
fun CloseSystemDialog(
    onDismiss: () -> Unit,
    onClearForm: () -> Unit,
    onExitApp: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Close / Reset") },
        text = {
            Text("Clear current Mobile No. and Taka fields, or exit Auto Recharge System 3.0?")
        },
        confirmButton = {
            Button(onClick = {
                onClearForm()
                onDismiss()
            }) {
                Text("Clear Form")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
                OutlinedButton(onClick = onExitApp) {
                    Text("Exit App")
                }
            }
        }
    )
}
