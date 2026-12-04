package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "auto_recharge_v3_store")

class RechargeRepository(private val context: Context) {

    private object Keys {
        val INITIALIZED = booleanPreferencesKey("initialized_v3")
        val WALLET_TAKA = intPreferencesKey("wallet_taka")
        val NEXT_ID = intPreferencesKey("next_id")
        val LAST_UPDATE = stringPreferencesKey("last_update")
        val RECORDS_JSON = stringPreferencesKey("records_json")
        val RULES_JSON = stringPreferencesKey("rules_json")
    }

    val stateFlow: Flow<AutoRechargeState> = context.dataStore.data.map { prefs ->
        val initialized = prefs[Keys.INITIALIZED] ?: false
        if (!initialized) {
            defaultState()
        } else {
            AutoRechargeState(
                walletBalanceTaka = prefs[Keys.WALLET_TAKA] ?: 5000,
                nextIdNo = prefs[Keys.NEXT_ID] ?: 8492,
                lastUpdateText = prefs[Keys.LAST_UPDATE] ?: "07:35:13 PM 17/08/21",
                records = decodeRecords(prefs[Keys.RECORDS_JSON]),
                autoRules = decodeRules(prefs[Keys.RULES_JSON]),
                isLoaded = true
            )
        }
    }

    suspend fun savePersistentData(
        walletBalanceTaka: Int,
        nextIdNo: Int,
        lastUpdateText: String,
        records: List<RechargeRecord>,
        autoRules: List<AutoRule>
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.INITIALIZED] = true
            prefs[Keys.WALLET_TAKA] = walletBalanceTaka
            prefs[Keys.NEXT_ID] = nextIdNo
            prefs[Keys.LAST_UPDATE] = lastUpdateText
            prefs[Keys.RECORDS_JSON] = encodeRecords(records)
            prefs[Keys.RULES_JSON] = encodeRules(autoRules)
        }
    }

    suspend fun resetToDemoDefaults() {
        val defaults = defaultState()
        savePersistentData(
            walletBalanceTaka = defaults.walletBalanceTaka,
            nextIdNo = defaults.nextIdNo,
            lastUpdateText = defaults.lastUpdateText,
            records = defaults.records,
            autoRules = defaults.autoRules
        )
    }

    fun defaultState(): AutoRechargeState = AutoRechargeState(
        walletBalanceTaka = 5000,
        nextIdNo = 8492,
        lastUpdateText = "07:35:13 PM 17/08/21",
        records = defaultRecords(),
        autoRules = defaultRules(),
        isLoaded = true
    )

    private fun defaultRules(): List<AutoRule> = listOf(
        AutoRule(
            id = "ar_1",
            label = "Office Primary SIM",
            number = "01778357422",
            mno = MnoOperator.GRAMEEN,
            type = RechargeType.PRE_PAID,
            amountTaka = 50,
            scheduleText = "Weekly Auto Top-Up",
            isEnabled = true
        ),
        AutoRule(
            id = "ar_2",
            label = "Home Router SIM",
            number = "01810697248",
            mno = MnoOperator.ROBI,
            type = RechargeType.PRE_PAID,
            amountTaka = 99,
            scheduleText = "Monthly Data Pack",
            isEnabled = true
        )
    )

    private fun defaultRecords(): List<RechargeRecord> = listOf(
        RechargeRecord(8491, "01778357422", 33, "Success", "11:00:18 PM", "Pre-Paid", "BD08132259150430", "Grameen"),
        RechargeRecord(8490, "01810697248", 29, "Success", "10:57:27 PM", "Pre-Paid", "R210813.2257.12001d", "Robi"),
        RechargeRecord(8489, "01776882884", 33, "Success", "10:57:02 PM", "Pre-Paid", "BD08132256200277", "Grameen"),
        RechargeRecord(8488, "01947982030", 30, "Success", "10:55:36 PM", "Pre-Paid", "R210813.2255.260029", "Banglalink"),
        RechargeRecord(8487, "01301257120", 99, "Success", "10:45:00 PM", "Pre-Paid", "BD08132244140146", "Grameen"),
        RechargeRecord(8486, "01746777368", 79, "Success", "10:44:24 PM", "Pre-Paid", "BD08132244150024", "Grameen"),
        RechargeRecord(8485, "01712355194", 39, "Success", "10:44:18 PM", "Pre-Paid", "BD08132243190606", "Grameen"),
        RechargeRecord(8484, "01979229204", 39, "Success", "10:39:15 PM", "Pre-Paid", "R210813.2238.2500c5", "Banglalink"),
        RechargeRecord(8483, "01734989326", 49, "Success", "10:32:27 PM", "Pre-Paid", "BD08132232180163", "Grameen"),
        RechargeRecord(8482, "01825618170", 19, "Success", "10:32:13 PM", "Pre-Paid", "R210813.2231.1200ff", "Robi"),
        RechargeRecord(8481, "01939229628", 57, "Success", "10:31:45 PM", "Pre-Paid", "R210813.2231.260024", "Banglalink"),
        RechargeRecord(8480, "01940400520", 79, "Success", "10:30:52 PM", "Pre-Paid", "R210813.2229.28009b", "Banglalink"),
        RechargeRecord(8479, "01580522017", 30, "Success", "10:30:39 PM", "Pre-Paid", "0813222904188322", "Teletalk"),
        RechargeRecord(8478, "01983741651", 29, "Success", "10:20:54 PM", "Pre-Paid", "R210813.2219.26010e", "Banglalink"),
        RechargeRecord(8477, "01709028927", 39, "Success", "10:19:12 PM", "Pre-Paid", "BD08132217110696", "Grameen"),
        RechargeRecord(8476, "01731819300", 57, "Success", "10:18:36 PM", "Pre-Paid", "BD08132217220220", "Grameen"),
        RechargeRecord(8475, "01889142467", 19, "Success", "10:17:09 PM", "Pre-Paid", "R210813.2215.170106", "Robi")
    )

    private fun encodeRecords(records: List<RechargeRecord>): String {
        val arr = JSONArray()
        records.forEach { r ->
            arr.put(JSONObject().apply {
                put("idNo", r.idNo)
                put("number", r.number)
                put("amount", r.amount)
                put("status", r.status)
                put("time", r.time)
                put("type", r.type)
                put("transactionId", r.transactionId)
                put("mno", r.mno)
            })
        }
        return arr.toString()
    }

    private fun decodeRecords(raw: String?): List<RechargeRecord> {
        if (raw.isNullOrBlank()) return defaultRecords()
        val arr = JSONArray(raw)
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    RechargeRecord(
                        idNo = o.getInt("idNo"),
                        number = o.getString("number"),
                        amount = o.getInt("amount"),
                        status = o.getString("status"),
                        time = o.getString("time"),
                        type = o.getString("type"),
                        transactionId = o.getString("transactionId"),
                        mno = o.getString("mno")
                    )
                )
            }
        }
    }

    private fun encodeRules(rules: List<AutoRule>): String {
        val arr = JSONArray()
        rules.forEach { rule ->
            arr.put(JSONObject().apply {
                put("id", rule.id)
                put("label", rule.label)
                put("number", rule.number)
                put("mno", rule.mno.name)
                put("type", rule.type.name)
                put("amountTaka", rule.amountTaka)
                put("scheduleText", rule.scheduleText)
                put("isEnabled", rule.isEnabled)
            })
        }
        return arr.toString()
    }

    private fun decodeRules(raw: String?): List<AutoRule> {
        if (raw.isNullOrBlank()) return defaultRules()
        val arr = JSONArray(raw)
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    AutoRule(
                        id = o.getString("id"),
                        label = o.getString("label"),
                        number = o.getString("number"),
                        mno = MnoOperator.fromString(o.getString("mno")),
                        type = RechargeType.valueOf(o.getString("type")),
                        amountTaka = o.getInt("amountTaka"),
                        scheduleText = o.getString("scheduleText"),
                        isEnabled = o.getBoolean("isEnabled")
                    )
                )
            }
        }
    }
}
