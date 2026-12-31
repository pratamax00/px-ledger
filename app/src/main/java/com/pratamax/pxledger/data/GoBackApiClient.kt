package com.pratamax.pxledger.data

import com.pratamax.pxledger.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class ApiException(
    val statusCode: Int,
    override val message: String
) : Exception(message)

class GoBackApiClient(
    val baseUrl: String = BuildConfig.GOBACK_BASE_URL.trimEnd('/')
) {
    suspend fun checkAuth(token: String): Result<Pair<Boolean, String>> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = request("GET", "/api/auth/me", token = token)
            val json = JSONObject(raw)
            Pair(
                json.optBoolean("authenticated", false),
                json.optString("username", "")
            )
        }
    }

    suspend fun login(username: String, password: String): Result<LoginResult> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("username", username.trim())
                put("password", password)
            }
            val raw = request("POST", "/api/auth/login", body = payload.toString())
            val json = JSONObject(raw)
            val token = json.optString("token", "").trim()
            if (token.isEmpty()) {
                throw ApiException(500, "Server tidak mengembalikan token sesi.")
            }
            LoginResult(
                token = token,
                username = json.optString("username", username.trim()),
                expiresAt = json.optLong("expires_at", 0L)
            )
        }
    }

    suspend fun logout(token: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            request("POST", "/api/auth/logout", token = token, body = "{}")
            Unit
        }
    }

    suspend fun fetchDashboard(token: String): Result<DashboardPayload> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = request("GET", "/api/dashboard", token = token)
            parseDashboard(JSONObject(raw))
        }
    }

    suspend fun fetchActivity(token: String): Result<List<ActivityFeedItemDto>> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = request("GET", "/api/activity", token = token)
            val arr = JSONObject(raw).optJSONArray("items") ?: JSONArray()
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        ActivityFeedItemDto(
                            id = o.optLong("id", 0L),
                            event = o.optString("event", ""),
                            description = o.optString("description", ""),
                            createdAt = o.optString("created_at", ""),
                            subjectType = o.optString("subject_type", ""),
                            subjectId = o.optLong("subject_id", 0L),
                            receivableId = if (o.isNull("receivable_id")) null else o.optLong("receivable_id", 0L),
                            customerName = o.optString("customer_name", "")
                        )
                    )
                }
            }
        }
    }

    suspend fun createDebt(token: String, req: CreateDebtRequest): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                if (req.customerId != null) put("customer_id", req.customerId)
                put("customer_name", req.customerName.trim())
                if (req.customerPhone.isNotBlank()) put("customer_phone", req.customerPhone.trim())
                put("principal_amount", req.principalAmount)
                put("interest_type", req.interestType)
                put("interest_rate", req.interestRate)
                if (req.interestAmount > 0L) put("interest_amount", req.interestAmount)
                put("term_count", req.termCount)
                if (!req.transactionDate.isNullOrBlank()) put("transaction_date", req.transactionDate.trim())
                if (!req.dueDate.isNullOrBlank()) put("due_date", req.dueDate.trim())
                if (req.notes.isNotBlank()) put("notes", req.notes.trim())
            }
            val raw = request("POST", "/api/debts", token = token, body = payload.toString())
            JSONObject(raw).optLong("id", 0L)
        }
    }

    suspend fun updateDebt(token: String, debtId: Long, req: UpdateDebtRequest): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                if (!req.customerName.isNullOrBlank()) put("customer_name", req.customerName.trim())
                if (req.customerPhone != null) put("customer_phone", req.customerPhone.trim())
                put("principal_amount", req.principalAmount)
                put("interest_type", req.interestType)
                put("interest_rate", req.interestRate)
                if (req.interestAmount > 0L) put("interest_amount", req.interestAmount)
                if (req.termCount != null) put("term_count", req.termCount)
                if (!req.transactionDate.isNullOrBlank()) put("transaction_date", req.transactionDate.trim())
                if (!req.dueDate.isNullOrBlank()) put("due_date", req.dueDate.trim())
                put("notes", req.notes.trim())
            }
            request("PUT", "/api/debts/$debtId", token = token, body = payload.toString())
            Unit
        }
    }


    suspend fun topupDebt(token: String, debtId: Long, req: TopupDebtRequest): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("amount", req.amount)
                put("add_interest", req.addInterest)
                if (req.addInterest) put("extra_rate", req.extraRate)
                if (!req.dueDate.isNullOrBlank()) put("due_date", req.dueDate.trim())
                if (req.notes.isNotBlank()) put("notes", req.notes.trim())
            }
            request("POST", "/api/debts/$debtId/topup", token = token, body = payload.toString())
            Unit
        }
    }

    suspend fun extendDebt(token: String, debtId: Long, req: ExtendDebtRequest): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                if (!req.newDueDate.isNullOrBlank()) {
                    put("new_due_date", req.newDueDate.trim())
                } else {
                    put("new_due_date", JSONObject.NULL)
                }
                put("extra_periods", req.extraPeriods)
                put("extra_interest_type", req.extraInterestType)
                if (req.extraInterestType == "flat_percentage") put("extra_interest_rate", req.extraInterestRate)
                if (req.extraInterestType == "fixed_amount") put("extra_interest_amount", req.extraInterestAmount)
                if (req.notes.isNotBlank()) put("notes", req.notes.trim())
            }
            request("POST", "/api/debts/$debtId/extend", token = token, body = payload.toString())
            Unit
        }
    }

    suspend fun mergeDebts(token: String, req: MergeDebtsRequest): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            val idsArr = org.json.JSONArray().apply { req.sourceIds.forEach { put(it) } }
            val payload = JSONObject().apply {
                put("source_ids", idsArr)
                if (!req.dueDate.isNullOrBlank()) put("due_date", req.dueDate.trim())
                if (req.notes.isNotBlank()) put("notes", req.notes.trim())
            }
            val raw = request("POST", "/api/debts/merge", token = token, body = payload.toString())
            JSONObject(raw).optLong("id", 0L)
        }
    }

    suspend fun toggleArchiveDebt(token: String, debtId: Long): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = request("POST", "/api/debts/$debtId/archive", token = token, body = "{}")
            JSONObject(raw).optString("status", "active")
        }
    }

    suspend fun deleteDebt(token: String, debtId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            request("DELETE", "/api/debts/$debtId", token = token)
            Unit
        }
    }

    suspend fun createPayment(token: String, debtId: Long, req: CreatePaymentRequest): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                if (req.payFull) {
                    put("pay_full", true)
                } else if (req.amount != null) {
                    put("amount", req.amount)
                }
                if (!req.paymentDate.isNullOrBlank()) put("payment_date", req.paymentDate.trim())
                put("payment_method", req.paymentMethod)
                if (req.notes.isNotBlank()) put("notes", req.notes.trim())
            }
            val raw = request("POST", "/api/debts/$debtId/payments", token = token, body = payload.toString())
            JSONObject(raw).optLong("id", 0L)
        }
    }

    suspend fun deletePayment(token: String, paymentId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            request("DELETE", "/api/payments/$paymentId", token = token)
            Unit
        }
    }

    suspend fun updateCustomer(token: String, customerId: Long, req: UpdateCustomerRequest): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("name", req.name.trim())
                put("phone", req.phone.trim())
                put("notes", req.notes.trim())
            }
            request("PUT", "/api/customers/$customerId", token = token, body = payload.toString())
            Unit
        }
    }

    suspend fun updateSettings(token: String, dueSoonDays: Int): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("due_soon_days", dueSoonDays)
            }
            request("PUT", "/api/settings", token = token, body = payload.toString())
            Unit
        }
    }

    suspend fun downloadExportCsv(token: String, targetFile: File): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = openConnection("GET", "/api/export.csv", token)
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    val errText = conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    throw ApiException(code, parseErrorMessage(errText, code))
                }
                targetFile.parentFile?.mkdirs()
                conn.inputStream.use { input ->
                    targetFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                targetFile
            } finally {
                conn.disconnect()
            }
        }
    }

    private fun openConnection(method: String, path: String, token: String?): HttpURLConnection {
        val url = URL("$baseUrl$path")
        return (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 12_000
            readTimeout = 20_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "PX-Ledger/${BuildConfig.VERSION_NAME}")
            if (!token.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $token")
            }
        }
    }

    private fun request(method: String, path: String, token: String? = null, body: String? = null): String {
        val conn = openConnection(method, path, token)
        try {
            if (body != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conn.outputStream.use { out ->
                    out.write(body.toByteArray(Charsets.UTF_8))
                }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw ApiException(code, parseErrorMessage(text, code))
            }
            return text
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        fun parseErrorMessage(body: String, statusCode: Int): String {
            val parsed = runCatching {
                JSONObject(body).optString("error", "").trim()
            }.getOrNull()
            if (!parsed.isNullOrBlank()) return parsed
            return when (statusCode) {
                401 -> "Sesi berakhir. Silakan masuk kembali."
                429 -> "Terlalu banyak percobaan. Tunggu sebentar."
                in 500..599 -> "Server GoBack sedang bermasalah (HTTP $statusCode)."
                else -> "Permintaan gagal (HTTP $statusCode)."
            }
        }

        fun parseDashboard(root: JSONObject): DashboardPayload {
            val s = root.optJSONObject("summary") ?: JSONObject()
            val summary = SummaryDto(
                totalRemaining = s.optLong("total_remaining", 0L),
                totalPaid = s.optLong("total_paid", 0L),
                totalLent = s.optLong("total_lent", 0L),
                principalLent = s.optLong("principal_lent", 0L),
                interestLent = s.optLong("interest_lent", 0L),
                principalPaid = s.optLong("principal_paid", 0L),
                interestPaid = s.optLong("interest_paid", 0L),
                activeCount = s.optInt("active_count", 0),
                paidCount = s.optInt("paid_count", 0),
                overdueCount = s.optInt("overdue_count", 0),
                dueSoonCount = s.optInt("due_soon_count", 0),
                customerCount = s.optInt("customer_count", 0),
                dueSoonDays = s.optInt("due_soon_days", 3)
            )

            val debtsArr = root.optJSONArray("debts") ?: JSONArray()
            val debts = buildList(debtsArr.length()) {
                for (i in 0 until debtsArr.length()) {
                    val d = debtsArr.optJSONObject(i) ?: continue
                    val pArr = d.optJSONArray("payments") ?: JSONArray()
                    val payments = buildList(pArr.length()) {
                        for (j in 0 until pArr.length()) {
                            val p = pArr.optJSONObject(j) ?: continue
                            add(
                                PaymentDto(
                                    id = p.optLong("id", 0L),
                                    number = p.optString("number", ""),
                                    receivableId = p.optLong("receivable_id", 0L),
                                    amount = p.optLong("amount", 0L),
                                    principalAmount = p.optLong("principal_amount", 0L),
                                    interestAmount = p.optLong("interest_amount", 0L),
                                    paymentDate = p.optString("payment_date", ""),
                                    paymentMethod = p.optString("payment_method", "cash"),
                                    reference = p.optString("reference", ""),
                                    notes = p.optString("notes", "")
                                )
                            )
                        }
                    }
                    val hArr = d.optJSONArray("history") ?: JSONArray()
                    val history = buildList(hArr.length()) {
                        for (k in 0 until hArr.length()) {
                            val h = hArr.optJSONObject(k) ?: continue
                            add(
                                ActivityItemDto(
                                    id = h.optLong("id", 0L),
                                    event = h.optString("event", ""),
                                    description = h.optString("description", ""),
                                    createdAt = h.optString("created_at", "")
                                )
                            )
                        }
                    }
                    val dueRaw = if (d.isNull("due_date")) null else d.optString("due_date", "").ifBlank { null }
                    add(
                        DebtDto(
                            id = d.optLong("id", 0L),
                            number = d.optString("number", ""),
                            customerId = d.optLong("customer_id", 0L),
                            customerName = d.optString("customer_name", ""),
                            customerPhone = d.optString("customer_phone", ""),
                            principalAmount = d.optLong("principal_amount", 0L),
                            interestType = d.optString("interest_type", "none"),
                            interestRate = d.optDouble("interest_rate", 0.0),
                            interestAmount = d.optLong("interest_amount", 0L),
                            termCount = d.optInt("term_count", 1).coerceAtLeast(1),
                            totalAmount = d.optLong("total_amount", 0L),
                            paidTotal = d.optLong("paid_total", 0L),
                            remainingTotal = d.optLong("remaining_total", 0L),
                            status = d.optString("status", "active"),
                            transactionDate = d.optString("transaction_date", ""),
                            dueDate = dueRaw,
                            notes = d.optString("notes", ""),
                            payments = payments,
                            history = history
                        )
                    )
                }
            }

            val custArr = root.optJSONArray("customers") ?: JSONArray()
            val customers = buildList(custArr.length()) {
                for (i in 0 until custArr.length()) {
                    val c = custArr.optJSONObject(i) ?: continue
                    add(
                        CustomerDto(
                            id = c.optLong("id", 0L),
                            code = c.optString("code", ""),
                            name = c.optString("name", ""),
                            phone = c.optString("phone", ""),
                            notes = c.optString("notes", ""),
                            activeCount = c.optLong("active_count", 0L),
                            paidCount = c.optLong("paid_count", 0L),
                            remainingTotal = c.optLong("remaining_total", 0L),
                            paidTotal = c.optLong("paid_total", 0L)
                        )
                    )
                }
            }

            return DashboardPayload(summary = summary, debts = debts, customers = customers)
        }
    }
}