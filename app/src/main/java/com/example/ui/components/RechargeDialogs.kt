package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.TriggerType
import com.example.ui.RechargeViewModel

private val PRESET_OPERATORS = listOf("Grameenphone", "Robi", "Airtel", "Banglalink", "Teletalk")
private val PRESET_FUND_AMOUNTS = listOf(10.0, 25.0, 50.0, 100.0)
private val PRESET_RECHARGE_AMOUNTS = listOf(5.0, 10.0, 15.0, 25.0, 50.0)
private val PRESET_SCHEDULES = listOf("Weekly", "Bi-Weekly", "Monthly (1st)")

@Composable
fun AddFundsDialog(
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var selectedAmount by remember { mutableDoubleStateOf(25.0) }
    var customText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Wallet Funds") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Select an instant top-up amount for your Auto-Pay Wallet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PRESET_FUND_AMOUNTS.forEach { amount ->
                        FilterChip(
                            selected = customText.isEmpty() && selectedAmount == amount,
                            onClick = {
                                customText = ""
                                selectedAmount = amount
                            },
                            label = { Text("$${amount.toInt()}") }
                        )
                    }
                }
                OutlinedTextField(
                    value = customText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() || it == '.' }) {
                            customText = input
                        }
                    },
                    label = { Text("Custom amount ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_funds_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalAmount = customText.toDoubleOrNull() ?: selectedAmount
                    if (finalAmount > 0.0) {
                        onConfirm(finalAmount)
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("confirm_add_funds_button")
            ) {
                Text("Add Funds")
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
fun QuickRechargeDialog(
    onDismiss: () -> Unit,
    onConfirm: (phone: String, operator: String, amount: Double) -> Unit
) {
    var phoneNumber by remember { mutableStateOf("+880 1711-004821") }
    var selectedOperator by remember { mutableStateOf(PRESET_OPERATORS.first()) }
    var selectedAmount by remember { mutableDoubleStateOf(10.0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Quick Top-Up") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Mobile / Account Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_phone_input")
                )
                Text("Operator", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PRESET_OPERATORS.forEach { op ->
                        FilterChip(
                            selected = selectedOperator == op,
                            onClick = { selectedOperator = op },
                            label = { Text(op) }
                        )
                    }
                }
                Text("Amount", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PRESET_RECHARGE_AMOUNTS.forEach { amount ->
                        FilterChip(
                            selected = selectedAmount == amount,
                            onClick = { selectedAmount = amount },
                            label = { Text("$${amount.toInt()}") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(phoneNumber, selectedOperator, selectedAmount)
                    onDismiss()
                },
                modifier = Modifier.testTag("confirm_quick_recharge_button")
            ) {
                Text("Send $${RechargeViewModel.formatMoney(selectedAmount)}")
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
fun CreateRuleDialog(
    onDismiss: () -> Unit,
    onCreate: (
        label: String,
        phone: String,
        operator: String,
        amount: Double,
        triggerType: TriggerType,
        threshold: Double,
        schedule: String
    ) -> Unit
) {
    var label by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var operator by remember { mutableStateOf(PRESET_OPERATORS.first()) }
    var amount by remember { mutableDoubleStateOf(15.0) }
    var triggerType by remember { mutableStateOf(TriggerType.LOW_BALANCE) }
    var threshold by remember { mutableDoubleStateOf(3.0) }
    var schedule by remember { mutableStateOf(PRESET_SCHEDULES.last()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Auto-Recharge Rule") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Rule Name (e.g. Mom's SIM)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rule_label_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone / Account Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rule_phone_input")
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PRESET_OPERATORS.forEach { op ->
                        FilterChip(
                            selected = operator == op,
                            onClick = { operator = op },
                            label = { Text(op) }
                        )
                    }
                }
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    TriggerType.entries.forEachIndexed { index, type ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = TriggerType.entries.size
                            ),
                            onClick = { triggerType = type },
                            selected = triggerType == type
                        ) {
                            Text(type.displayName)
                        }
                    }
                }
                if (triggerType == TriggerType.LOW_BALANCE) {
                    Text("Trigger when balance falls below:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(2.0, 3.0, 5.0, 10.0).forEach { value ->
                            FilterChip(
                                selected = threshold == value,
                                onClick = { threshold = value },
                                label = { Text("< $${value.toInt()}") }
                            )
                        }
                    }
                } else {
                    Text("Repeat frequency:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PRESET_SCHEDULES.forEach { freq ->
                            FilterChip(
                                selected = schedule == freq,
                                onClick = { schedule = freq },
                                label = { Text(freq) }
                            )
                        }
                    }
                }
                Text("Recharge amount:", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PRESET_RECHARGE_AMOUNTS.forEach { value ->
                        FilterChip(
                            selected = amount == value,
                            onClick = { amount = value },
                            label = { Text("$${value.toInt()}") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (phone.isNotBlank()) {
                        onCreate(label, phone, operator, amount, triggerType, threshold, schedule)
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("save_rule_button")
            ) {
                Text("Save Rule")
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
fun MonthlyLimitDialog(
    currentLimit: Double,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var selectedLimit by remember { mutableDoubleStateOf(currentLimit) }
    val presets = listOf(100.0, 150.0, 200.0, 350.0, 500.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Monthly Spend Protection") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Set the maximum total amount Auto-Recharge can spend each month.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = selectedLimit == preset,
                            onClick = { selectedLimit = preset },
                            label = { Text("$${preset.toInt()}") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(selectedLimit)
                    onDismiss()
                },
                modifier = Modifier.testTag("save_monthly_limit_button")
            ) {
                Text("Apply Cap")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
