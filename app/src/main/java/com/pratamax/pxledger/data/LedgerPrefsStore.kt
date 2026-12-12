package com.pratamax.pxledger.data

import android.content.Context
import androidx.compose.runtime.Immutable
import org.json.JSONObject
import java.io.File

@Immutable
data class LedgerPrefs(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val themeMode: String = "AMOLED",
    val language: String = "id",
    val sessionToken: String = "",
    val username: String = ""
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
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
                username = json.optString("username", "")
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
