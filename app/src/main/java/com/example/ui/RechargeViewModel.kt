package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AutoRechargeState
import com.example.data.RechargeRepository
import com.example.data.RechargeRule
import com.example.data.RechargeTransaction
import com.example.data.TransactionKind
import com.example.data.TriggerType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class RechargeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RechargeRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(AutoRechargeState())
    val uiState: StateFlow<AutoRechargeState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.stateFlow.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun toggleMasterAutoPay(enabled: Boolean) {
        val updated = _uiState.value.copy(masterAutoPayEnabled = enabled)
        persist(updated)
        emitMessage(
            if (enabled) "Auto-Recharge engine resumed" else "All Auto-Recharge rules paused"
        )
    }

    fun addFunds(amount: Double) {
        if (amount <= 0.0) return
        val current = _uiState.value
        val tx = RechargeTransaction(
            id = "tx_${UUID.randomUUID().toString().take(8)}",
            title = "Wallet Deposit",
            accountNumber = "Auto-Pay Wallet",
            operatorName = "Instant Funding",
            amount = amount,
            kind = TransactionKind.WALLET_DEPOSIT,
            timestampLabel = currentTimeLabel(),
            isCredit = true
        )
        val updated = current.copy(
            walletBalance = current.walletBalance + amount,
            transactions = listOf(tx) + current.transactions
        )
        persist(updated)
        emitMessage("Added $${formatMoney(amount)} to wallet")
    }

    fun performQuickRecharge(
        phoneNumber: String,
        operatorName: String,
        amount: Double
    ) {
        val trimmedPhone = phoneNumber.trim()
        if (trimmedPhone.isEmpty()) {
            emitMessage("Enter a valid phone or account number")
            return
        }
        val current = _uiState.value
        if (current.walletBalance < amount) {
            emitMessage("Insufficient wallet balance. Add funds first.")
            return
        }
        val tx = RechargeTransaction(
            id = "tx_${UUID.randomUUID().toString().take(8)}",
            title = "$operatorName Top-Up",
            accountNumber = trimmedPhone,
            operatorName = operatorName,
            amount = amount,
            kind = TransactionKind.MANUAL_RECHARGE,
            timestampLabel = currentTimeLabel(),
            isCredit = false
        )
        val updated = current.copy(
            walletBalance = current.walletBalance - amount,
            monthlySpent = current.monthlySpent + amount,
            transactions = listOf(tx) + current.transactions
        )
        persist(updated)
        emitMessage("Recharged $${formatMoney(amount)} to $trimmedPhone")
    }

    fun addRule(
        label: String,
        phoneNumber: String,
        operatorName: String,
        amount: Double,
        triggerType: TriggerType,
        thresholdAmount: Double,
        scheduleFrequency: String
    ) {
        val cleanLabel = label.trim().ifEmpty { "$operatorName Line" }
        val cleanPhone = phoneNumber.trim()
        if (cleanPhone.isEmpty()) {
            emitMessage("Phone or account number is required")
            return
        }
        val current = _uiState.value
        val newRule = RechargeRule(
            id = "rule_${UUID.randomUUID().toString().take(8)}",
            label = cleanLabel,
            phoneNumber = cleanPhone,
            operatorName = operatorName,
            rechargeAmount = amount,
            triggerType = triggerType,
            thresholdAmount = thresholdAmount,
            scheduleFrequency = if (triggerType == TriggerType.LOW_BALANCE) {
                "Below $${formatMoney(thresholdAmount)}"
            } else {
                scheduleFrequency
            },
            isEnabled = true,
            lastTriggeredLabel = "Not triggered yet"
        )
        persist(current.copy(rules = listOf(newRule) + current.rules))
        emitMessage("Auto rule \"$cleanLabel\" saved")
    }

    fun toggleRule(ruleId: String) {
        val current = _uiState.value
        val updatedRules = current.rules.map { rule ->
            if (rule.id == ruleId) rule.copy(isEnabled = !rule.isEnabled) else rule
        }
        persist(current.copy(rules = updatedRules))
    }

    fun triggerRuleNow(ruleId: String) {
        val current = _uiState.value
        val target = current.rules.find { it.id == ruleId } ?: return
        if (current.walletBalance < target.rechargeAmount) {
            emitMessage("Insufficient wallet balance for ${target.label}")
            return
        }
        if (current.monthlySpent + target.rechargeAmount > current.monthlyLimit) {
            emitMessage("Monthly spend cap ($${formatMoney(current.monthlyLimit)}) reached")
            return
        }

        val tx = RechargeTransaction(
            id = "tx_${UUID.randomUUID().toString().take(8)}",
            title = target.label,
            accountNumber = target.phoneNumber,
            operatorName = target.operatorName,
            amount = target.rechargeAmount,
            kind = TransactionKind.AUTO_RECHARGE,
            timestampLabel = currentTimeLabel(),
            isCredit = false
        )
        val updatedRules = current.rules.map { rule ->
            if (rule.id == ruleId) rule.copy(lastTriggeredLabel = "Just now") else rule
        }
        val updated = current.copy(
            walletBalance = current.walletBalance - target.rechargeAmount,
            monthlySpent = current.monthlySpent + target.rechargeAmount,
            rules = updatedRules,
            transactions = listOf(tx) + current.transactions
        )
        persist(updated)
        emitMessage("Auto-recharged $${formatMoney(target.rechargeAmount)} for ${target.label}")
    }

    fun deleteRule(ruleId: String) {
        val current = _uiState.value
        persist(current.copy(rules = current.rules.filterNot { it.id == ruleId }))
        emitMessage("Rule removed")
    }

    fun updateMonthlyLimit(limit: Double) {
        if (limit < 20.0) return
        persist(_uiState.value.copy(monthlyLimit = limit))
        emitMessage("Monthly cap updated to $${formatMoney(limit)}")
    }

    private fun persist(state: AutoRechargeState) {
        _uiState.value = state
        viewModelScope.launch {
            repository.saveState(state)
        }
    }

    private fun emitMessage(msg: String) {
        viewModelScope.launch {
            _events.emit(msg)
        }
    }

    private fun currentTimeLabel(): String {
        val formatter = SimpleDateFormat("MMM d · h:mm a", Locale.US)
        return formatter.format(Date())
    }

    companion object {
        fun formatMoney(value: Double): String = String.format(Locale.US, "%.2f", value)
    }
}
