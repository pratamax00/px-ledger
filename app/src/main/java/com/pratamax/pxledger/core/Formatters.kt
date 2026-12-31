package com.pratamax.pxledger.core

import com.pratamax.pxledger.data.DebtDto
import java.net.URLEncoder
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

enum class DueTone {
    PAID,
    OVERDUE,
    SOON,
    NORMAL,
    NONE
}

data class DueBadge(
    val label: String,
    val tone: DueTone
)

data class PaymentSplit(
    val interestPart: Long,
    val principalPart: Long
)

object Formatters {

    private val monthNamesId = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    fun formatDigitsWithDots(digits: String): String {
        val clean = digits.filter { it.isDigit() }
        if (clean.isEmpty()) return ""
        val sb = StringBuilder(clean.length + clean.length / 3)
        var count = 0
        for (i in clean.length - 1 downTo 0) {
            if (count > 0 && count % 3 == 0) {
                sb.append('.')
            }
            sb.append(clean[i])
            count++
        }
        return sb.reverse().toString()
    }

    fun formatRp(amount: Long): String {
        val sign = if (amount < 0) "-" else ""
        val absDigits = kotlin.math.abs(amount).toString()
        return "Rp $sign${formatDigitsWithDots(absDigits)}"
    }

    fun formatDateId(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "—"
        val clean = isoDate.take(10)
        val parts = clean.split("-")
        if (parts.size != 3) return clean
        val year = parts[0]
        val monthIdx = parts[1].toIntOrNull()?.minus(1) ?: return clean
        val day = parts[2].toIntOrNull() ?: return clean
        val month = monthNamesId.getOrNull(monthIdx) ?: return clean
        return "$day $month $year"
    }

    fun todayIso(): String = LocalDate.now().toString()

    /** "2026-12-31 15:22" → "31 Des 2026 · 15:22" (aman kalau hanya tanggal). */
    fun formatShortDateTime(raw: String?): String {
        if (raw.isNullOrBlank()) return "—"
        val text = raw.trim()
        val datePart = text.take(10)
        val timePart = text.drop(11).take(5).trim()
        val dateLabel = formatDateId(datePart)
        return if (timePart.isBlank()) dateLabel else "$dateLabel · $timePart"
    }

    /** Tanggal ISO (YYYY-MM-DD) → epoch millis UTC, format yang dipakai DatePicker Material 3. */
    fun isoToEpochMillis(iso: String?): Long? {
        if (iso.isNullOrBlank()) return null
        return runCatching {
            LocalDate.parse(iso.take(10))
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        }.getOrNull()
    }

    /** Epoch millis UTC dari DatePicker → tanggal ISO (YYYY-MM-DD). */
    fun epochMillisToIso(millis: Long): String =
        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()

    /** Tanggal ISO untuk `days` hari dari hari ini — dipakai chip cepat jatuh tempo. */
    fun addDaysIso(days: Long, base: LocalDate = LocalDate.now()): String =
        base.plusDays(days).toString()

    /**
     * Bunga flat yang sama dengan `compute_interest` di backend GoBack:
     * `round(principal * (rate / 100) * termCount)`, rate dibatasi 0..200.
     */
    fun computeFlatInterest(principal: Long, ratePercent: Double, termCount: Int = 1): Long {
        if (principal <= 0L || ratePercent <= 0.0) return 0L
        val rate = ratePercent.coerceAtMost(200.0)
        val terms = termCount.coerceAtLeast(1)
        return kotlin.math.round(principal.toDouble() * (rate / 100.0) * terms).toLong().coerceAtLeast(0L)
    }

    /**
     * Gabungkan rate bunga lama dengan rate bunga tambahan saat perpanjang tempo.
     * Dihitung flat dari pokok (bukan berbunga majemuk), lalu dibatasi 0..200 sesuai backend.
     */
    fun combineFlatRates(existingType: String, existingRate: Double, extraRate: Double): Double {
        val base = if (existingType == "flat_percentage" && existingRate > 0.0) existingRate else 0.0
        val extra = extraRate.coerceAtLeast(0.0)
        return (base + extra).coerceIn(0.0, 200.0)
    }

    fun dueDiffDays(dueDate: String?, today: LocalDate = LocalDate.now()): Long? {
        if (dueDate.isNullOrBlank()) return null
        return runCatching {
            val target = LocalDate.parse(dueDate.take(10))
            ChronoUnit.DAYS.between(today, target)
        }.getOrNull()
    }

    fun dueBadge(debt: DebtDto, dueSoonDays: Int, today: LocalDate = LocalDate.now()): DueBadge {
        if (debt.status == "paid") {
            return DueBadge("Lunas", DueTone.PAID)
        }
        val diff = dueDiffDays(debt.dueDate, today) ?: return DueBadge("Tanpa tempo", DueTone.NONE)
        return when {
            diff < 0 -> DueBadge("Telat ${-diff} hr", DueTone.OVERDUE)
            diff == 0L -> DueBadge("Hari ini", DueTone.OVERDUE)
            diff <= dueSoonDays -> DueBadge("$diff hr lagi", DueTone.SOON)
            else -> DueBadge(formatDateId(debt.dueDate), DueTone.NORMAL)
        }
    }

    fun initials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "${parts[0].first()}${parts[1].first()}".uppercase()
        }
    }

    fun normalizeIdPhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        if (digits.isEmpty()) return ""
        return when {
            digits.startsWith("0") -> "62${digits.drop(1)}"
            digits.startsWith("62") -> digits
            digits.startsWith("8") -> "62$digits"
            else -> digits
        }
    }

    fun buildWaReminderUrl(debt: DebtDto): String? {
        val phone = normalizeIdPhone(debt.customerPhone)
        if (phone.isEmpty()) return null
        val dueLine = if (!debt.dueDate.isNullOrBlank()) {
            "\nJatuh tempo: ${formatDateId(debt.dueDate)}"
        } else ""
        val message = buildString {
            append("Halo ${debt.customerName}, izin mengingatkan catatan hutang (${debt.number}).\n")
            append("Sisa tagihan: ${formatRp(debt.remainingTotal)}")
            append(dueLine)
            append("\nTerima kasih.")
        }
        val encoded = URLEncoder.encode(message, "UTF-8")
        return "https://wa.me/$phone?text=$encoded"
    }

    fun parsePositiveAmount(raw: String): Long? {
        val digits = raw.filter { it.isDigit() }
        if (digits.isEmpty()) return null
        return digits.toLongOrNull()?.takeIf { it > 0L }
    }

    /** Sisa bunga yang belum terbayar — dihitung dari rincian tiap cicilan. */
    fun remainingInterest(debt: DebtDto): Long =
        (debt.interestAmount - debt.payments.sumOf { it.interestAmount }).coerceAtLeast(0L)

    /** Sisa pokok yang belum terbayar — dihitung dari rincian tiap cicilan. */
    fun remainingPrincipal(debt: DebtDto): Long =
        (debt.principalAmount - debt.payments.sumOf { it.principalAmount }).coerceAtLeast(0L)

    /**
     * Aturan bayar GoBack: bunga dilunasi lebih dulu, sisanya baru mengurangi pokok.
     * Nominal di atas sisa total dipangkas supaya tidak pernah over-alokasi.
     */
    fun splitPayment(amount: Long, remainingInterest: Long, remainingPrincipal: Long): PaymentSplit {
        val intLeft = remainingInterest.coerceAtLeast(0L)
        val prinLeft = remainingPrincipal.coerceAtLeast(0L)
        val effective = amount.coerceAtLeast(0L).coerceAtMost(intLeft + prinLeft)
        val interestPart = effective.coerceAtMost(intLeft)
        return PaymentSplit(interestPart = interestPart, principalPart = effective - interestPart)
    }
}
