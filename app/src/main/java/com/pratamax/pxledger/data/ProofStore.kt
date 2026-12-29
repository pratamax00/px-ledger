package com.pratamax.pxledger.data

import android.content.Context
import android.net.Uri
import java.io.File

/**
 * Penyimpanan bukti pembayaran (screenshot transfer) di perangkat.
 *
 * Sementara lokal saja: file disimpan di `filesDir/proofs/pay-<paymentId>.jpg` dan belum
 * diunggah ke server GoBack — backend belum punya endpoint lampiran.
 */
class ProofStore(context: Context) {

    private val appContext = context.applicationContext
    private val dir = File(appContext.filesDir, "proofs")

    fun save(paymentId: Long, uri: Uri): File? = runCatching {
        if (!dir.exists()) dir.mkdirs()
        val target = File(dir, "pay-$paymentId.jpg")
        appContext.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        } ?: return null
        target.takeIf { it.length() > 0L }
    }.getOrNull()

    fun fileFor(paymentId: Long): File? =
        File(dir, "pay-$paymentId.jpg").takeIf { it.exists() && it.length() > 0L }

    fun delete(paymentId: Long) {
        runCatching { File(dir, "pay-$paymentId.jpg").delete() }
    }
}
