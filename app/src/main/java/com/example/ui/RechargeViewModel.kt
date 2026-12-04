package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AutoRechargeState
import com.example.data.AutoRule
import com.example.data.MnoOperator
import com.example.data.OperatorOffer
import com.example.data.RechargeRecord
import com.example.data.RechargeRepository
import com.example.data.RechargeType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.random.Random

class RechargeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RechargeRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(AutoRechargeState())
    val uiState: StateFlow<AutoRechargeState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    val availableOffers: List<OperatorOffer> = listOf(
        OperatorOffer("of_gp_1", MnoOperator.GRAMEEN, "GP 30GB + 500 Min", "30 Days Combo Pack", "30 Days", 499),
        OperatorOffer("of_gp_2", MnoOperator.GRAMEEN, "GP 1.5GB Social", "Instant Auto-Pack", "7 Days", 79),
        OperatorOffer("of_gp_3", MnoOperator.GRAMEEN, "GP 45 Min Talktime", "24h Voice Bundle", "24 Hours", 33),
        OperatorOffer("of_rb_1", MnoOperator.ROBI, "Robi 25GB Super Net", "High Speed 4.5G", "30 Days", 399),
        OperatorOffer("of_rb_2", MnoOperator.ROBI, "Robi 500MB + 20 Min", "Daily Saver Pack", "3 Days", 29),
        OperatorOffer("of_bl_1", MnoOperator.BANGLALINK, "BL 20GB + 300 Min", "All-Net Combo", "30 Days", 349),
        OperatorOffer("of_bl_2", MnoOperator.BANGLALINK, "BL 1GB Quick Data", "72 Hours Pack", "3 Days", 39),
        OperatorOffer("of_at_1", MnoOperator.AIRTEL, "Airtel 15GB Youth", "Stream & Gaming", "15 Days", 199),
        OperatorOffer("of_at_2", MnoOperator.AIRTEL, "Airtel 100 Min", "Any Local Number", "7 Days", 57),
        OperatorOffer("of_tt_1", MnoOperator.TELETALK, "Teletalk 2GB Bornomala", "Student Special", "7 Days", 30)
    )

    init {
        viewModelScope.launch {
            repository.stateFlow.collect { stored ->
                _uiState.update { current ->
                    current.copy(
                        walletBalanceTaka = stored.walletBalanceTaka,
                        nextIdNo = stored.nextIdNo,
                        lastUpdateText = stored.lastUpdateText,
                        records = stored.records,
                        autoRules = stored.autoRules,
                        isLoaded = true
                    )
                }
            }
        }
    }

    fun onTypeSelected(type: RechargeType) {
        _uiState.update { it.copy(selectedType = type) }
    }

    fun onMobileChanged(input: String) {
        val cleaned = input.filter { it.isDigit() || it == '+' }.take(14)
        _uiState.update { it.copy(mobileInput = cleaned) }
    }

    fun onTakaChanged(input: String) {
        val cleaned = input.filter { it.isDigit() }.take(5)
        _uiState.update { it.copy(takaInput = cleaned) }
    }

    fun onOperatorSelected(operator: MnoOperator) {
        _uiState.update { it.copy(selectedOperator = operator) }
    }

    fun onMultiplierSelected(multiplier: Int) {
        _uiState.update { it.copy(multiplier = multiplier.coerceIn(1, 10)) }
    }

    fun clearInputs() {
        _uiState.update {
            it.copy(
                mobileInput = "",
                takaInput = "",
                multiplier = 1,
                selectedOperator = MnoOperator.AUTO
            )
        }
        emitMessage("Form cleared")
    }

    fun applyOffer(offer: OperatorOffer, sendImmediately: Boolean = false) {
        _uiState.update {
            it.copy(
                selectedOperator = offer.mno,
                selectedType = offer.type,
                takaInput = offer.priceTaka.toString()
            )
        }
        if (sendImmediately) {
            sendRecharge()
        } else {
            emitMessage("Applied ${offer.title} (${offer.priceTaka} Tk)")
        }
    }

    fun fillFromRecord(record: RechargeRecord) {
        _uiState.update {
            it.copy(
                mobileInput = record.number,
                takaInput = record.amount.toString(),
                selectedOperator = MnoOperator.fromString(record.mno),
                selectedType = RechargeType.entries.firstOrNull { t -> t.label == record.type }
                    ?: RechargeType.PRE_PAID
            )
        }
        emitMessage("Loaded ${record.number} · ${record.amount} Tk")
    }

    fun addWalletFunds(amountTaka: Int) {
        if (amountTaka <= 0) return
        val current = _uiState.value
        val newBalance = current.walletBalanceTaka + amountTaka
        val stamp = formatFullStamp()
        _uiState.update { it.copy(walletBalanceTaka = newBalance, lastUpdateText = stamp) }
        persist(
            walletBalanceTaka = newBalance,
            nextIdNo = current.nextIdNo,
            lastUpdateText = stamp,
            records = current.records,
            autoRules = current.autoRules
        )
        emitMessage("Added $amountTaka Tk to wallet")
    }

    fun sendRecharge() {
        val current = _uiState.value
        if (current.isSending) return

        val digits = current.mobileInput.filter { it.isDigit() }
        if (digits.length < 10) {
            emitMessage("Enter a valid 11-digit Mobile No. (e.g. 01711223344)")
            return
        }
        val amount = current.takaInput.toIntOrNull()
        if (amount == null || amount < 10) {
            emitMessage("Enter Taka amount (minimum 10 Tk)")
            return
        }

        val count = current.multiplier.coerceIn(1, 10)
        val totalCost = amount * count
        if (current.walletBalanceTaka < totalCost) {
            emitMessage("Insufficient wallet balance ($totalCost Tk needed). Add funds in Menu.")
            return
        }

        val resolvedMno = if (current.selectedOperator == MnoOperator.AUTO) {
            MnoOperator.detectFromNumber(digits)
        } else {
            current.selectedOperator
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSending = true) }

            var runningBalance = current.walletBalanceTaka
            var runningId = current.nextIdNo
            var runningRecords = current.records
            var stamp = formatFullStamp()

            repeat(count) { step ->
                if (step > 0) delay(280L)
                val nowTime = formatShortTime()
                stamp = formatFullStamp()
                val newRecord = RechargeRecord(
                    idNo = runningId,
                    number = digits,
                    amount = amount,
                    status = "Success",
                    time = nowTime,
                    type = current.selectedType.label,
                    transactionId = generateTxId(resolvedMno),
                    mno = resolvedMno.shortName
                )
                runningId += 1
                runningBalance -= amount
                runningRecords = listOf(newRecord) + runningRecords

                _uiState.update {
                    it.copy(
                        walletBalanceTaka = runningBalance,
                        nextIdNo = runningId,
                        lastUpdateText = stamp,
                        records = runningRecords
                    )
                }
            }

            persist(
                walletBalanceTaka = runningBalance,
                nextIdNo = runningId,
                lastUpdateText = stamp,
                records = runningRecords,
                autoRules = _uiState.value.autoRules
            )
            _uiState.update { it.copy(isSending = false) }
            emitMessage("Sent $amount Tk x $count (${totalCost} Tk) to $digits [${resolvedMno.shortName}]")
        }
    }

    fun addAutoRule(
        label: String,
        number: String,
        mno: MnoOperator,
        type: RechargeType,
        amountTaka: Int,
        scheduleText: String
    ) {
        val digits = number.filter { it.isDigit() }
        if (digits.length < 10 || amountTaka < 10) {
            emitMessage("Valid number & amount (>=10 Tk) required")
            return
        }
        val resolved = if (mno == MnoOperator.AUTO) MnoOperator.detectFromNumber(digits) else mno
        val rule = AutoRule(
            id = "ar_${UUID.randomUUID().toString().take(6)}",
            label = label.trim().ifEmpty { "${resolved.shortName} Auto" },
            number = digits,
            mno = resolved,
            type = type,
            amountTaka = amountTaka,
            scheduleText = scheduleText,
            isEnabled = true
        )
        val current = _uiState.value
        val updatedRules = listOf(rule) + current.autoRules
        _uiState.update { it.copy(autoRules = updatedRules) }
        persist(
            walletBalanceTaka = current.walletBalanceTaka,
            nextIdNo = current.nextIdNo,
            lastUpdateText = current.lastUpdateText,
            records = current.records,
            autoRules = updatedRules
        )
        emitMessage("Auto rule saved")
    }

    fun toggleAutoRule(ruleId: String) {
        val current = _uiState.value
        val updatedRules = current.autoRules.map {
            if (it.id == ruleId) it.copy(isEnabled = !it.isEnabled) else it
        }
        _uiState.update { it.copy(autoRules = updatedRules) }
        persist(
            walletBalanceTaka = current.walletBalanceTaka,
            nextIdNo = current.nextIdNo,
            lastUpdateText = current.lastUpdateText,
            records = current.records,
            autoRules = updatedRules
        )
    }

    fun deleteAutoRule(ruleId: String) {
        val current = _uiState.value
        val updatedRules = current.autoRules.filterNot { it.id == ruleId }
        _uiState.update { it.copy(autoRules = updatedRules) }
        persist(
            walletBalanceTaka = current.walletBalanceTaka,
            nextIdNo = current.nextIdNo,
            lastUpdateText = current.lastUpdateText,
            records = current.records,
            autoRules = updatedRules
        )
    }

    fun runAutoRuleNow(rule: AutoRule) {
        val current = _uiState.value
        if (current.walletBalanceTaka < rule.amountTaka) {
            emitMessage("Insufficient wallet balance for ${rule.label}")
            return
        }
        val stamp = formatFullStamp()
        val record = RechargeRecord(
            idNo = current.nextIdNo,
            number = rule.number,
            amount = rule.amountTaka,
            status = "Success",
            time = formatShortTime(),
            type = rule.type.label,
            transactionId = generateTxId(rule.mno),
            mno = rule.mno.shortName
        )
        val newBalance = current.walletBalanceTaka - rule.amountTaka
        val newNextId = current.nextIdNo + 1
        val newRecords = listOf(record) + current.records
        _uiState.update {
            it.copy(
                walletBalanceTaka = newBalance,
                nextIdNo = newNextId,
                lastUpdateText = stamp,
                records = newRecords
            )
        }
        persist(newBalance, newNextId, stamp, newRecords, current.autoRules)
        emitMessage("Auto-recharged ${rule.amountTaka} Tk to ${rule.number}")
    }

    fun clearHistory() {
        val current = _uiState.value
        val stamp = formatFullStamp()
        _uiState.update { it.copy(records = emptyList(), lastUpdateText = stamp) }
        persist(
            walletBalanceTaka = current.walletBalanceTaka,
            nextIdNo = current.nextIdNo,
            lastUpdateText = stamp,
            records = emptyList(),
            autoRules = current.autoRules
        )
        emitMessage("Transaction history cleared")
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetToDemoDefaults()
            emitMessage("Restored default records")
        }
    }

    private fun persist(
        walletBalanceTaka: Int,
        nextIdNo: Int,
        lastUpdateText: String,
        records: List<RechargeRecord>,
        autoRules: List<AutoRule>
    ) {
        viewModelScope.launch {
            repository.savePersistentData(
                walletBalanceTaka = walletBalanceTaka,
                nextIdNo = nextIdNo,
                lastUpdateText = lastUpdateText,
                records = records,
                autoRules = autoRules
            )
        }
    }

    private fun emitMessage(msg: String) {
        viewModelScope.launch {
            _events.emit(msg)
        }
    }

    private fun formatShortTime(): String =
        SimpleDateFormat("hh:mm:ss a", Locale.US).format(Date())

    private fun formatFullStamp(): String =
        SimpleDateFormat("hh:mm:ss a dd/MM/yy", Locale.US).format(Date())

    private fun generateTxId(mno: MnoOperator): String {
        val ts = SimpleDateFormat("MMdd.HHmm", Locale.US).format(Date())
        val suffix = Random.nextInt(100000, 999999)
        return when (mno) {
            MnoOperator.GRAMEEN -> "BD${SimpleDateFormat("MMddHHmm", Locale.US).format(Date())}$suffix"
            MnoOperator.ROBI -> "R21$ts.${suffix.toString().take(4)}d"
            MnoOperator.BANGLALINK -> "R21$ts.${suffix.toString().take(4)}b"
            MnoOperator.AIRTEL -> "A21$ts.${suffix.toString().take(4)}a"
            MnoOperator.TELETALK, MnoOperator.AUTO -> "${SimpleDateFormat("MMddHHmm", Locale.US).format(Date())}$suffix"
        }
    }
}
