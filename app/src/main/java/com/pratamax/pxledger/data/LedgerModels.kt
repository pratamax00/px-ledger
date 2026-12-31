package com.pratamax.pxledger.data

import androidx.compose.runtime.Immutable

@Immutable
data class PaymentDto(
    val id: Long,
    val number: String,
    val receivableId: Long,
    val amount: Long,
    val principalAmount: Long,
    val interestAmount: Long,
    val paymentDate: String,
    val paymentMethod: String,
    val reference: String,
    val notes: String
)

@Immutable
data class ActivityFeedItemDto(
    val id: Long,
    val event: String,
    val description: String,
    val createdAt: String,
    val subjectType: String,
    val subjectId: Long,
    val receivableId: Long?,
    val customerName: String
)

@Immutable
data class ActivityItemDto(
    val id: Long,
    val event: String,
    val description: String,
    val createdAt: String
)

@Immutable
data class DebtDto(
    val id: Long,
    val number: String,
    val customerId: Long,
    val customerName: String,
    val customerPhone: String,
    val principalAmount: Long,
    val interestType: String,
    val interestRate: Double,
    val interestAmount: Long,
    val termCount: Int = 1,
    val totalAmount: Long,
    val paidTotal: Long,
    val remainingTotal: Long,
    val status: String,
    val transactionDate: String,
    val dueDate: String?,
    val notes: String,
    val payments: List<PaymentDto>,
    val history: List<ActivityItemDto> = emptyList()
)

@Immutable
data class CustomerDto(
    val id: Long,
    val code: String,
    val name: String,
    val phone: String,
    val notes: String,
    val activeCount: Long,
    val paidCount: Long,
    val remainingTotal: Long,
    val paidTotal: Long
)

@Immutable
data class SummaryDto(
    val totalRemaining: Long,
    val totalPaid: Long,
    val totalLent: Long,
    val principalLent: Long,
    val interestLent: Long,
    val principalPaid: Long,
    val interestPaid: Long,
    val activeCount: Int,
    val paidCount: Int,
    val overdueCount: Int,
    val dueSoonCount: Int,
    val customerCount: Int,
    val dueSoonDays: Int
)

@Immutable
data class DashboardPayload(
    val summary: SummaryDto,
    val debts: List<DebtDto>,
    val customers: List<CustomerDto>
)

@Immutable
data class LoginResult(
    val token: String,
    val username: String,
    val expiresAt: Long
)

@Immutable
data class CreateDebtRequest(
    val customerId: Long? = null,
    val customerName: String,
    val customerPhone: String = "",
    val principalAmount: Long,
    val interestType: String = "none",
    val interestRate: Double = 0.0,
    val interestAmount: Long = 0L,
    val termCount: Int = 1,
    val transactionDate: String? = null,
    val dueDate: String? = null,
    val notes: String = ""
)

@Immutable
data class UpdateDebtRequest(
    val customerName: String? = null,
    val customerPhone: String? = null,
    val principalAmount: Long,
    val interestType: String = "none",
    val interestRate: Double = 0.0,
    val interestAmount: Long = 0L,
    val termCount: Int? = null,
    val transactionDate: String? = null,
    val dueDate: String? = null,
    val notes: String = ""
)

@Immutable
data class TopupDebtRequest(
    val amount: Long,
    val addInterest: Boolean = false,
    val extraRate: Double = 0.0,
    val dueDate: String? = null,
    val notes: String = ""
)

@Immutable
data class ExtendDebtRequest(
    val newDueDate: String? = null,
    val extraPeriods: Int = 1,
    val extraInterestType: String = "none",
    val extraInterestRate: Double = 0.0,
    val extraInterestAmount: Long = 0L,
    val notes: String = ""
)

@Immutable
data class MergeDebtsRequest(
    val sourceIds: List<Long>,
    val dueDate: String? = null,
    val notes: String = ""
)

@Immutable
data class CreatePaymentRequest(
    val amount: Long? = null,
    val payFull: Boolean = false,
    val paymentDate: String? = null,
    val paymentMethod: String = "cash",
    val notes: String = ""
)

@Immutable
data class UpdateCustomerRequest(
    val name: String,
    val phone: String = "",
    val notes: String = ""
)
