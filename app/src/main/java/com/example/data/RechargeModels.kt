package com.example.data

enum class RechargeType(val label: String) {
    PRE_PAID("Pre-Paid"),
    POST_PAID("Post-Paid"),
    SKITTO("Skitto")
}

enum class MnoOperator(val displayName: String, val shortName: String, val prefixes: List<String>) {
    AUTO("Auto Detect", "Auto", emptyList()),
    GRAMEEN("Grameenphone", "Grameen", listOf("017", "013")),
    ROBI("Robi", "Robi", listOf("018")),
    BANGLALINK("Banglalink", "Banglalink", listOf("019", "014")),
    AIRTEL("Airtel", "Airtel", listOf("016")),
    TELETALK("Teletalk", "Teletalk", listOf("015"));

    companion object {
        fun detectFromNumber(number: String): MnoOperator {
            val digits = number.filter { it.isDigit() }
            val normalized = when {
                digits.startsWith("880") && digits.length >= 6 -> "0" + digits.drop(3)
                else -> digits
            }
            val prefix = normalized.take(3)
            return entries.firstOrNull { it != AUTO && prefix in it.prefixes } ?: GRAMEEN
        }

        fun fromString(raw: String): MnoOperator =
            entries.firstOrNull {
                it.name.equals(raw, ignoreCase = true) ||
                    it.shortName.equals(raw, ignoreCase = true) ||
                    it.displayName.equals(raw, ignoreCase = true)
            } ?: GRAMEEN
    }
}

data class RechargeRecord(
    val idNo: Int,
    val number: String,
    val amount: Int,
    val status: String,
    val time: String,
    val type: String,
    val transactionId: String,
    val mno: String
)

data class OperatorOffer(
    val id: String,
    val mno: MnoOperator,
    val title: String,
    val details: String,
    val validity: String,
    val priceTaka: Int,
    val type: RechargeType = RechargeType.PRE_PAID
)

data class AutoRule(
    val id: String,
    val label: String,
    val number: String,
    val mno: MnoOperator,
    val type: RechargeType,
    val amountTaka: Int,
    val scheduleText: String,
    val isEnabled: Boolean
)

data class AutoRechargeState(
    val walletBalanceTaka: Int = 5000,
    val selectedType: RechargeType = RechargeType.PRE_PAID,
    val mobileInput: String = "",
    val takaInput: String = "",
    val selectedOperator: MnoOperator = MnoOperator.AUTO,
    val multiplier: Int = 1,
    val lastUpdateText: String = "07:35:13 PM 17/08/21",
    val nextIdNo: Int = 8492,
    val records: List<RechargeRecord> = emptyList(),
    val autoRules: List<AutoRule> = emptyList(),
    val isSending: Boolean = false,
    val isLoaded: Boolean = false
)
