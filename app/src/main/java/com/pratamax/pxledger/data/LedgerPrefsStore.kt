package com.pratamax.pxledger.data

import android.content.Context
import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

@Immutable
data class LedgerPrefs(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val themeMode: String = "AMOLED",
    val language: String = "id",
    val sessionToken: String = "",
    val username: String = "",
    val banks: List<String> = DEFAULT_BANKS,
    val lockEnabled: Boolean = false,
    val lockPinHash: String = "",
    val biometricEnabled: Boolean = false,
    val lockPromptDismissed: Boolean = false,
    val recoveryWaPhone: String = DEFAULT_RECOVERY_WA
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
        const val DEFAULT_RECOVERY_WA = "6285156586407"
        val DEFAULT_BANKS = listOf("SeaBank", "DANA")
    }
}

class LedgerPrefsStore(context: Context) {

    private val prefsFile = File(context.filesDir, "px_ledger_prefs.json")

    @Synchronized
    fun load(): LedgerPrefs {
        if (!prefsFile.exists()) return LedgerPrefs()
        return runCatching {
            val json = JSONObject(prefsFile.readText(Charsets.UTF_8))
            LedgerPrefs(
                schemaVersion = json.optInt("schemaVersion", LedgerPrefs.CURRENT_SCHEMA_VERSION),
                themeMode = json.optString("themeMode", "AMOLED").ifBlank { "AMOLED" },
                language = json.optString("language", "id").ifBlank { "id" },
                sessionToken = json.optString("sessionToken", ""),
                username = json.optString("username", ""),
                banks = json.optJSONArray("banks")?.let { arr ->
                    buildList {
                        for (i in 0 until arr.length()) {
                            val name = arr.optString(i, "").trim()
                            if (name.isNotEmpty()) add(name)
                        }
                    }
                }?.takeIf { it.isNotEmpty() } ?: LedgerPrefs.DEFAULT_BANKS,
                lockEnabled = json.optBoolean("lockEnabled", false),
                lockPinHash = json.optString("lockPinHash", ""),
                biometricEnabled = json.optBoolean("biometricEnabled", false),
                lockPromptDismissed = json.optBoolean("lockPromptDismissed", false),
                recoveryWaPhone = json.optString("recoveryWaPhone", LedgerPrefs.DEFAULT_RECOVERY_WA)
                    .ifBlank { LedgerPrefs.DEFAULT_RECOVERY_WA }
            )
        }.getOrElse { LedgerPrefs() }
    }

    @Synchronized
    fun save(prefs: LedgerPrefs) {
        val json = JSONObject().apply {
            put("schemaVersion", LedgerPrefs.CURRENT_SCHEMA_VERSION)
            put("themeMode", prefs.themeMode)
            put("language", prefs.language)
            put("sessionToken", prefs.sessionToken)
            put("username", prefs.username)
            put("banks", JSONArray(prefs.banks))
            put("lockEnabled", prefs.lockEnabled)
            put("lockPinHash", prefs.lockPinHash)
            put("biometricEnabled", prefs.biometricEnabled)
            put("lockPromptDismissed", prefs.lockPromptDismissed)
            put("recoveryWaPhone", prefs.recoveryWaPhone)
        }
        val tmp = File(prefsFile.parentFile, "${prefsFile.name}.tmp")
        tmp.writeText(json.toString(), Charsets.UTF_8)
        if (!tmp.renameTo(prefsFile)) {
            prefsFile.writeText(json.toString(), Charsets.UTF_8)
            tmp.delete()
        }
    }

    @Synchronized
    fun clearSession(): LedgerPrefs {
        val next = load().copy(sessionToken = "", username = "")
        save(next)
        return next
    }
}