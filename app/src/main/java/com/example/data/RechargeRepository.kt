package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "auto_recharge_store")

class RechargeRepository(private val context: Context) {

    private object Keys {
        val WALLET_BALANCE = doublePreferencesKey("wallet_balance")
        val MONTHLY_LIMIT = doublePreferencesKey("monthly_limit")
        val MONTHLY_SPENT = doublePreferencesKey("monthly_spent")
        val MASTER_ENABLED = booleanPreferencesKey("master_auto_pay_enabled")
        val RULES_JSON = stringPreferencesKey("rules_json")
        val TRANSACTIONS_JSON = stringPreferencesKey("transactions_json")
        val INITIALIZED = booleanPreferencesKey("initialized")
    }

    val stateFlow: Flow<AutoRechargeState> = context.dataStore.data.map { prefs ->
        val initialized = prefs[Keys.INITIALIZED] ?: false
        if (!initialized) {
            defaultInitialState()
        } else {
            AutoRechargeState(
                walletBalance = prefs[Keys.WALLET_BALANCE] ?: 85.0,
                monthlyLimit = prefs[Keys.MONTHLY_LIMIT] ?: 200.0,
                monthlySpent = prefs[Keys.MONTHLY_SPENT] ?: 45.0,
                masterAutoPayEnabled = prefs[Keys.MASTER_ENABLED] ?: true,
                rules = decodeRules(prefs[Keys.RULES_JSON]),
                transactions = decodeTransactions(prefs[Keys.TRANSACTIONS_JSON]),
                isLoaded = true
            )
        }
    }

    suspend fun saveState(state: AutoRechargeState) {
        context.dataStore.edit { prefs ->
            prefs[Keys.INITIALIZED] = true
            prefs[Keys.WALLET_BALANCE] = state.walletBalance
            prefs[Keys.MONTHLY_LIMIT] = state.monthlyLimit
            prefs[Keys.MONTHLY_SPENT] = state.monthlySpent
            prefs[Keys.MASTER_ENABLED] = state.masterAutoPayEnabled
            prefs[Keys.RULES_JSON] = encodeRules(state.rules)
            prefs[Keys.TRANSACTIONS_JSON] = encodeTransactions(state.transactions)
        }
    }

    private fun defaultInitialState(): AutoRechargeState = AutoRechargeState(
        walletBalance = 85.00,
        monthlyLimit = 200.00,
        monthlySpent = 45.00,
        masterAutoPayEnabled = true,
        rules = listOf(
            RechargeRule(
                id = "rule_1",
                label = "Primary Mobile",
                phoneNumber = "+880 1711-004821",
                operatorName = "Grameenphone",
                rechargeAmount = 15.0,
                triggerType = TriggerType.LOW_BALANCE,
                thresholdAmount = 3.0,
                scheduleFrequency = "On Low Balance",
                isEnabled = true,
                lastTriggeredLabel = "2 days ago"
            ),
            RechargeRule(
                id = "rule_2",
                label = "Home Fiber & Data",
                phoneNumber = "+880 1819-442190",
                operatorName = "Robi",
                rechargeAmount = 25.0,
                triggerType = TriggerType.SCHEDULED,
                thresholdAmount = 5.0,
                scheduleFrequency = "Monthly (1st)",
                isEnabled = true,
                lastTriggeredLabel = "Dec 1, 2026"
            )
        ),
        transactions = listOf(
            RechargeTransaction(
                id = "tx_1",
                title = "Primary Mobile",
                accountNumber = "+880 1711-004821",
                operatorName = "Grameenphone",
                amount = 15.0,
                kind = TransactionKind.AUTO_RECHARGE,
                timestampLabel = "Dec 2 · 10:14 AM",
                isCredit = false
            ),
            RechargeTransaction(
                id = "tx_2",
                title = "Home Fiber & Data",
                accountNumber = "+880 1819-442190",
                operatorName = "Robi",
                amount = 25.0,
                kind = TransactionKind.AUTO_RECHARGE,
                timestampLabel = "Dec 1 · 08:00 AM",
                isCredit = false
            ),
            RechargeTransaction(
                id = "tx_3",
                title = "Wallet Deposit",
                accountNumber = "Auto-Pay Wallet",
                operatorName = "Card •• 4242",
                amount = 100.0,
                kind = TransactionKind.WALLET_DEPOSIT,
                timestampLabel = "Nov 28 · 06:45 PM",
                isCredit = true
            )
        ),
        isLoaded = true
    )

    private fun encodeRules(rules: List<RechargeRule>): String {
        val array = JSONArray()
        rules.forEach { rule ->
            array.put(JSONObject().apply {
                put("id", rule.id)
                put("label", rule.label)
                put("phoneNumber", rule.phoneNumber)
                put("operatorName", rule.operatorName)
                put("rechargeAmount", rule.rechargeAmount)
                put("triggerType", rule.triggerType.name)
                put("thresholdAmount", rule.thresholdAmount)
                put("scheduleFrequency", rule.scheduleFrequency)
                put("isEnabled", rule.isEnabled)
                put("lastTriggeredLabel", rule.lastTriggeredLabel)
            })
        }
        return array.toString()
    }

    private fun decodeRules(raw: String?): List<RechargeRule> {
        if (raw.isNullOrBlank()) return emptyList()
        val array = JSONArray(raw)
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    RechargeRule(
                        id = obj.getString("id"),
                        label = obj.getString("label"),
                        phoneNumber = obj.getString("phoneNumber"),
                        operatorName = obj.getString("operatorName"),
                        rechargeAmount = obj.getDouble("rechargeAmount"),
                        triggerType = TriggerType.valueOf(obj.getString("triggerType")),
                        thresholdAmount = obj.getDouble("thresholdAmount"),
                        scheduleFrequency = obj.getString("scheduleFrequency"),
                        isEnabled = obj.getBoolean("isEnabled"),
                        lastTriggeredLabel = obj.getString("lastTriggeredLabel")
                    )
                )
            }
        }
    }

    private fun encodeTransactions(transactions: List<RechargeTransaction>): String {
        val array = JSONArray()
        transactions.forEach { tx ->
            array.put(JSONObject().apply {
                put("id", tx.id)
                put("title", tx.title)
                put("accountNumber", tx.accountNumber)
                put("operatorName", tx.operatorName)
                put("amount", tx.amount)
                put("kind", tx.kind.name)
                put("timestampLabel", tx.timestampLabel)
                put("isCredit", tx.isCredit)
            })
        }
        return array.toString()
    }

    private fun decodeTransactions(raw: String?): List<RechargeTransaction> {
        if (raw.isNullOrBlank()) return emptyList()
        val array = JSONArray(raw)
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    RechargeTransaction(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        accountNumber = obj.getString("accountNumber"),
                        operatorName = obj.getString("operatorName"),
                        amount = obj.getDouble("amount"),
                        kind = TransactionKind.valueOf(obj.getString("kind")),
                        timestampLabel = obj.getString("timestampLabel"),
                        isCredit = obj.getBoolean("isCredit")
                    )
                )
            }
        }
    }
}
