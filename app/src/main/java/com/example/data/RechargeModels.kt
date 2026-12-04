package com.example.data

enum class TriggerType(val displayName: String) {
    LOW_BALANCE("Low Balance"),
    SCHEDULED("Scheduled")
}

enum class TransactionKind(val label: String) {
    AUTO_RECHARGE("Auto Top-Up"),
    MANUAL_RECHARGE("Quick Top-Up"),
    WALLET_DEPOSIT("Wallet Fund")
}

data class RechargeRule(
    val id: String,
    val label: String,
    val phoneNumber: String,
    val operatorName: String,
    val rechargeAmount: Double,
    val triggerType: TriggerType,
    val thresholdAmount: Double,
    val scheduleFrequency: String,
    val isEnabled: Boolean,
    val lastTriggeredLabel: String
)

data class RechargeTransaction(
    val id: String,
    val title: String,
    val accountNumber: String,
    val operatorName: String,
    val amount: Double,
    val kind: TransactionKind,
    val timestampLabel: String,
    val isCredit: Boolean
)

data class AutoRechargeState(
    val walletBalance: Double = 85.00,
    val monthlyLimit: Double = 200.00,
    val monthlySpent: Double = 45.00,
    val masterAutoPayEnabled: Boolean = true,
    val rules: List<RechargeRule> = emptyList(),
    val transactions: List<RechargeTransaction> = emptyList(),
    val isLoaded: Boolean = false
)
