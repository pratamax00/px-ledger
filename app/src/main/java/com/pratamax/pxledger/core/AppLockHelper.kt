package com.pratamax.pxledger.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.net.URLEncoder
import java.security.MessageDigest

/**
 * Helper keamanan aplikasi: hash PIN SHA-256, verifikasi biometrik Android,
 * serta tautan pemulihan PIN lewat WhatsApp biasa.
 */
object AppLockHelper {

    fun hashPin(pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest("pxledger:$pin".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verifyPin(pin: String, storedHash: String): Boolean =
        storedHash.isNotBlank() && hashPin(pin) == storedHash

    fun canUseBiometric(context: Context): Boolean {
        val mgr = BiometricManager.from(context)
        val res = mgr.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK
        )
        return res == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun promptBiometric(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        cancelText: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                        errorCode != BiometricPrompt.ERROR_USER_CANCELED
                    ) {
                        onError(errString.toString())
                    }
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText(cancelText)
            .build()
        prompt.authenticate(info)
    }

    /**
     * Buat kode reset 6 digit deterministik/acak dan buka WhatsApp ke nomor pemulihan
     * untuk konfirmasi reset PIN tanpa API resmi.
     */
    fun openResetPinWa(context: Context, waPhone: String, username: String, resetCode: String): Boolean {
        val phone = Formatters.normalizeIdPhone(waPhone)
        if (phone.isEmpty()) return false
        val msg = "Halo, saya lupa PIN PX-Ledger untuk akun \"$username\".\n" +
            "Kode reset PIN: $resetCode\nMohon bantuannya untuk verifikasi."
        val url = "https://wa.me/$phone?text=${URLEncoder.encode(msg, "UTF-8")}"
        return runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            true
        }.getOrDefault(false)
    }
}
