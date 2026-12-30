package com.pratamax.pxledger

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.pratamax.pxledger.core.updater.GitHubUpdater
import com.pratamax.pxledger.data.GoBackApiClient
import com.pratamax.pxledger.data.LedgerPrefsStore
import com.pratamax.pxledger.ui.PxLedgerApp

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        enableHighestRefreshRate()

        val appCtx = applicationContext
        val prefsStore = LedgerPrefsStore(appCtx)
        val apiClient = GoBackApiClient()
        val updater = GitHubUpdater(appCtx)
        Thread { updater.cleanupCachedUpdates() }.start()

        setContent {
            PxLedgerApp(
                prefsStore = prefsStore,
                apiClient = apiClient,
                updater = updater
            )
        }
    }

    private fun enableHighestRefreshRate() {
        runCatching {
            val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            }
            val bestMode = display?.supportedModes?.maxByOrNull { it.refreshRate }
            if (bestMode != null) {
                val attrs = window.attributes
                attrs.preferredDisplayModeId = bestMode.modeId
                window.attributes = attrs
            }
        }
    }
}
