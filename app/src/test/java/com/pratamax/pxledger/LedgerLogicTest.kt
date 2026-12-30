package com.pratamax.pxledger

import com.pratamax.pxledger.core.DueTone
import com.pratamax.pxledger.core.Formatters
import com.pratamax.pxledger.core.updater.GitHubUpdater
import com.pratamax.pxledger.data.DebtDto
import com.pratamax.pxledger.data.GoBackApiClient
import com.pratamax.pxledger.data.PaymentDto
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LedgerLogicTest {

    @Test
    fun normalizeIndonesianPhone() {
        assertEquals("628123456789", Formatters.normalizeIdPhone("0812-3456-789"))
        assertEquals("628123456789", Formatters.normalizeIdPhone("+62 812 3456 789"))
        assertEquals("628123456789", Formatters.normalizeIdPhone("8123456789"))
        assertEquals("", Formatters.normalizeIdPhone("   "))
    }

    @Test
    fun parsePositiveAmountFiltersNonDigits() {
        assertEquals(250000L, Formatters.parsePositiveAmount("Rp 250.000"))
        assertNull(Formatters.parsePositiveAmount("0"))
        assertNull(Formatters.parsePositiveAmount(""))
    }

    @Test
    fun formatDigitsWithDotsAndRupiah() {
        assertEquals("", Formatters.formatDigitsWithDots(""))
        assertEquals("500", Formatters.formatDigitsWithDots("500"))
        assertEquals("1.000", Formatters.formatDigitsWithDots("1000"))
        assertEquals("1.234.567", Formatters.formatDigitsWithDots("1234567"))
        assertEquals("Rp 250.000", Formatters.formatRp(250000L))
        assertEquals("Rp 0", Formatters.formatRp(0L))
    }

    @Test
    fun dueBadgeClassification() {
        val today = LocalDate.of(2026, 12, 12)
        val base = DebtDto(
            id = 1L,
            number = "HT-001",
            customerId = 1L,
            customerName = "Budi",
            customerPhone = "08123456789",
            principalAmount = 100000L,
            interestType = "none",
            interestRate = 0.0,
            interestAmount = 0L,
            totalAmount = 100000L,
            paidTotal = 0L,
            remainingTotal = 100000L,
            status = "active",
            transactionDate = "2026-12-01",
            dueDate = "2026-12-10",
            notes = "",
            payments = emptyList()
        )

        assertEquals(DueTone.OVERDUE, Formatters.dueBadge(base, 3, today).tone)
        assertEquals(DueTone.SOON, Formatters.dueBadge(base.copy(dueDate = "2026-12-14"), 3, today).tone)
        assertEquals(DueTone.NORMAL, Formatters.dueBadge(base.copy(dueDate = "2026-12-25"), 3, today).tone)
        assertEquals(DueTone.PAID, Formatters.dueBadge(base.copy(status = "paid"), 3, today).tone)
        assertEquals(DueTone.NONE, Formatters.dueBadge(base.copy(dueDate = null), 3, today).tone)
    }

    @Test
    fun parseDashboardPayloadSafely() {
        val sample = JSONObject(
            """
            {
              "summary": {
                "total_remaining": 500000,
                "total_paid": 200000,
                "total_lent": 700000,
                "active_count": 1,
                "paid_count": 0,
                "overdue_count": 0,
                "due_soon_count": 1,
                "customer_count": 1,
                "due_soon_days": 5
              },
              "debts": [
                {
                  "id": 10,
                  "number": "HT-010",
                  "customer_id": 2,
                  "customer_name": "Andi",
                  "customer_phone": "08123",
                  "principal_amount": 700000,
                  "interest_type": "none",
                  "interest_rate": 0,
                  "interest_amount": 0,
                  "total_amount": 700000,
                  "paid_total": 200000,
                  "remaining_total": 500000,
                  "status": "active",
                  "transaction_date": "2026-12-01",
                  "due_date": "2026-12-15",
                  "notes": "Cicilan 1",
                  "payments": [
                    {
                      "id": 99,
                      "number": "BYR-099",
                      "receivable_id": 10,
                      "amount": 200000,
                      "principal_amount": 200000,
                      "interest_amount": 0,
                      "payment_date": "2026-12-05",
                      "payment_method": "bank_transfer",
                      "reference": "",
                      "notes": "Transfer BCA"
                    }
                  ]
                }
              ],
              "customers": [
                {
                  "id": 2,
                  "code": "PLG-002",
                  "name": "Andi",
                  "phone": "08123",
                  "notes": "",
                  "active_count": 1,
                  "paid_count": 0,
                  "remaining_total": 500000,
                  "paid_total": 200000
                }
              ]
            }
            """.trimIndent()
        )

        val payload = GoBackApiClient.parseDashboard(sample)
        assertEquals(500000L, payload.summary.totalRemaining)
        assertEquals(5, payload.summary.dueSoonDays)
        assertEquals(1, payload.debts.size)
        assertEquals(1, payload.debts.first().payments.size)
        assertEquals("bank_transfer", payload.debts.first().payments.first().paymentMethod)
        assertEquals(1, payload.customers.size)
    }

    @Test
    fun versionComparisonForUpdater() {
        assertTrue(GitHubUpdater.isVersionNewer("v0.2.0", "0.1.0"))
        assertFalse(GitHubUpdater.isVersionNewer("v0.1.0", "0.1.0"))
        assertFalse(GitHubUpdater.isVersionNewer("v0.0.9", "0.1.0"))
    }

    @Test
    fun paymentAllocationPaysInterestFirst() {
        // Cicilan 150.000 belum menutup bunga 200.000 → seluruhnya ke bunga.
        val belowInterest = Formatters.splitPayment(150000L, 200000L, 1000000L)
        assertEquals(150000L, belowInterest.interestPart)
        assertEquals(0L, belowInterest.principalPart)

        // Cicilan 500.000 melebihi bunga → bunga lunas, sisanya mengurangi pokok.
        val aboveInterest = Formatters.splitPayment(500000L, 200000L, 1000000L)
        assertEquals(200000L, aboveInterest.interestPart)
        assertEquals(300000L, aboveInterest.principalPart)

        // Nominal di atas sisa total dipangkas supaya tidak over-alokasi.
        val overpay = Formatters.splitPayment(5000000L, 200000L, 1000000L)
        assertEquals(200000L, overpay.interestPart)
        assertEquals(1000000L, overpay.principalPart)

        // Tanpa bunga → seluruh cicilan langsung mengurangi pokok.
        val noInterest = Formatters.splitPayment(400000L, 0L, 1000000L)
        assertEquals(0L, noInterest.interestPart)
        assertEquals(400000L, noInterest.principalPart)
    }

    @Test
    fun datePickerConversionRoundTrips() {
        val iso = "2026-12-30"
        val millis = Formatters.isoToEpochMillis(iso)
        assertTrue(millis != null)
        assertEquals(iso, Formatters.epochMillisToIso(millis!!))
        assertNull(Formatters.isoToEpochMillis(""))
        assertNull(Formatters.isoToEpochMillis("bukan-tanggal"))
    }

    @Test
    fun quickDueDateChipsAddDays() {
        val base = LocalDate.of(2026, 12, 30)
        assertEquals("2026-12-30", Formatters.addDaysIso(0, base))
        assertEquals("2027-01-06", Formatters.addDaysIso(7, base))
        assertEquals("2027-01-13", Formatters.addDaysIso(14, base))
        assertEquals("2027-01-29", Formatters.addDaysIso(30, base))
    }

    @Test
    fun flatInterestMatchesBackendFormula() {
        assertEquals(0L, Formatters.computeFlatInterest(1000000L, 0.0))
        assertEquals(100000L, Formatters.computeFlatInterest(1000000L, 10.0))
        assertEquals(200000L, Formatters.computeFlatInterest(1000000L, 20.0))
        assertEquals(150000L, Formatters.computeFlatInterest(1000000L, 15.0))
        assertEquals(300000L, Formatters.computeFlatInterest(1000000L, 10.0, termCount = 3))
        assertEquals(0L, Formatters.computeFlatInterest(0L, 10.0))
    }

    @Test
    fun extendDueExtraInterestUsesPrincipalOnly() {
        // Awal 10% dari pokok 1.000.000 (= 100.000). Perpanjang +5% dari pokok → total rate 15% (= 150.000), bukan berbunga majemuk.
        val combined = Formatters.combineFlatRates("flat_percentage", 10.0, 5.0)
        assertEquals(15.0, combined, 0.001)
        assertEquals(150000L, Formatters.computeFlatInterest(1000000L, combined))

        // Tanpa bunga awal + 10% tambahan → 10% dari pokok.
        val fromZero = Formatters.combineFlatRates("none", 0.0, 10.0)
        assertEquals(10.0, fromZero, 0.001)
    }

    @Test
    fun remainingPortionsFollowPaymentSplit() {
        val debt = DebtDto(
            id = 2L,
            number = "HT-002",
            customerId = 1L,
            customerName = "Budi",
            customerPhone = "",
            principalAmount = 1000000L,
            interestType = "flat_percentage",
            interestRate = 20.0,
            interestAmount = 200000L,
            totalAmount = 1200000L,
            paidTotal = 500000L,
            remainingTotal = 700000L,
            status = "active",
            transactionDate = "2026-12-01",
            dueDate = null,
            notes = "",
            payments = listOf(
                PaymentDto(
                    id = 5L,
                    number = "PAY-005",
                    receivableId = 2L,
                    amount = 500000L,
                    principalAmount = 300000L,
                    interestAmount = 200000L,
                    paymentDate = "2026-12-05",
                    paymentMethod = "cash",
                    reference = "",
                    notes = ""
                )
            )
        )

        assertEquals(0L, Formatters.remainingInterest(debt))
        assertEquals(700000L, Formatters.remainingPrincipal(debt))
    }
}
