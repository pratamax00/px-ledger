package com.pratamax.pxledger.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.fragment.app.FragmentActivity
import com.pratamax.pxledger.core.AppLockHelper
import com.pratamax.pxledger.data.ExtendDebtRequest
import com.pratamax.pxledger.data.MergeDebtsRequest
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxledger.core.Formatters
import com.pratamax.pxledger.data.CreateDebtRequest
import com.pratamax.pxledger.data.CreatePaymentRequest
import com.pratamax.pxledger.data.CustomerDto
import com.pratamax.pxledger.data.DebtDto
import com.pratamax.pxledger.data.PaymentDto
import com.pratamax.pxledger.data.TopupDebtRequest
import com.pratamax.pxledger.data.UpdateCustomerRequest
import com.pratamax.pxledger.data.UpdateDebtRequest
import com.pratamax.pxledger.ui.theme.PxColors
import com.pratamax.pxledger.ui.theme.PxFonts
import com.pratamax.pxledger.ui.theme.PxStr

private val ThousandSeparatorTransformation = VisualTransformation { text ->
    val digits = text.text
    val formatted = Formatters.formatDigitsWithDots(digits)
    val offsetMapping = object : OffsetMapping {
        override fun originalToTransformed(offset: Int): Int {
            val clamped = offset.coerceIn(0, digits.length)
            if (clamped == 0) return 0
            var seenDigits = 0
            for (i in formatted.indices) {
                if (formatted[i] != '.') {
                    seenDigits++
                    if (seenDigits == clamped) return i + 1
                }
            }
            return formatted.length
        }

        override fun transformedToOriginal(offset: Int): Int {
            val clamped = offset.coerceIn(0, formatted.length)
            var digitsCount = 0
            for (i in 0 until clamped) {
                if (formatted[i] != '.') digitsCount++
            }
            return digitsCount.coerceIn(0, digits.length)
        }
    }
    TransformedText(AnnotatedString(formatted), offsetMapping)
}

@Composable
private fun sheetFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PxColors.Primary,
    unfocusedBorderColor = PxColors.Border,
    focusedContainerColor = PxColors.SurfaceElevated,
    unfocusedContainerColor = PxColors.SurfaceElevated,
    focusedTextColor = PxColors.TextPrimary,
    unfocusedTextColor = PxColors.TextPrimary,
    focusedLabelColor = PxColors.TextSecondary,
    unfocusedLabelColor = PxColors.TextMuted,
    cursorColor = PxColors.Primary
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtDetailSheet(
    debt: DebtDto,
    canMergeWithPeers: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onPay: () -> Unit,
    onTopup: () -> Unit,
    onExtendDue: () -> Unit,
    onMerge: () -> Unit,
    onToggleArchive: () -> Unit,
    onRemindWa: () -> Unit,
    onDeleteDebt: () -> Unit,
    onDeletePayment: (PaymentDto) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden }
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = PxColors.SheetBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = debt.customerName,
                        color = PxColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${debt.number} · ${debt.customerPhone.ifBlank { "—" }}",
                        color = PxColors.TextMuted,
                        fontSize = 12.sp,
                        fontFamily = PxFonts.Mono
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(PxIcons.Edit, contentDescription = PxStr.editDebt, tint = PxColors.TextSecondary)
                }
                IconButton(onClick = onDeleteDebt) {
                    Icon(PxIcons.Trash, contentDescription = PxStr.delete, tint = PxColors.Destructive)
                }
                IconButton(onClick = onDismiss) {
                    Icon(PxIcons.Close, contentDescription = PxStr.cancel, tint = PxColors.TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = PxColors.Surface,
                border = BorderStroke(1.dp, PxColors.Border)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DetailRow(PxStr.principalAmount, Formatters.formatRp(debt.principalAmount))
                    if (debt.interestAmount > 0L) {
                        val termNote = if (debt.termCount > 1) " × ${debt.termCount} ${PxStr.periodUnitShort}" else ""
                        val intLabel = if (debt.interestType == "fixed_amount") {
                            "${PxStr.interestLabel} (${PxStr.interestFixedChoice}$termNote)"
                        } else {
                            "${PxStr.interestLabel} (${debt.interestRate}%$termNote)"
                        }
                        DetailRow(intLabel, Formatters.formatRp(debt.interestAmount))
                    }
                    DetailRow("Total", Formatters.formatRp(debt.totalAmount))
                    DetailRow(PxStr.paidLabel, Formatters.formatRp(debt.paidTotal))
                    HorizontalDivider(color = PxColors.Divider)
                    DetailRow(
                        label = PxStr.remainingTitle,
                        value = Formatters.formatRp(debt.remainingTotal),
                        bold = true
                    )
                    if (debt.status != "paid") {
                        if (debt.interestAmount > 0L) {
                            DetailRow(
                                PxStr.remainingInterestLabel,
                                Formatters.formatRp(Formatters.remainingInterest(debt))
                            )
                        }
                        DetailRow(
                            PxStr.remainingPrincipalLabel,
                            Formatters.formatRp(Formatters.remainingPrincipal(debt))
                        )
                    }
                    DetailRow(PxStr.transactionDate.substringBefore(" ("), Formatters.formatDateId(debt.transactionDate))
                    DetailRow(PxStr.dueDate.substringBefore(" ("), Formatters.formatDateId(debt.dueDate))
                    if (debt.notes.isNotBlank()) {
                        DetailRow(PxStr.notes, debt.notes)
                    }
                }
            }

            if (debt.status != "paid") {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onPay,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PxColors.Primary,
                        contentColor = PxColors.OnPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(PxIcons.Wallet, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(PxStr.recordPayment, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onTopup,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, PxColors.Primary.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(PxStr.topupDebt, color = PxColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onExtendDue,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, PxColors.Border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(PxStr.extendDue, color = PxColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    if (debt.customerPhone.isNotBlank()) {
                        OutlinedButton(
                            onClick = onRemindWa,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, PxColors.Border),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(PxIcons.Chat, null, tint = PxColors.RunningGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(PxStr.remindWa, color = PxColors.TextPrimary, fontSize = 12.5.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (canMergeWithPeers && debt.status == "active") {
                    OutlinedButton(
                        onClick = onMerge,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, PxColors.Primary.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(PxStr.mergeDebtsLabel, color = PxColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                OutlinedButton(
                    onClick = onToggleArchive,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PxColors.Border),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (debt.status == "archived") PxStr.unarchiveDebt else PxStr.archiveDebt,
                        color = PxColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "${PxStr.paymentHistory} (${debt.payments.size})",
                color = PxColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (debt.payments.isEmpty()) {
                Text(PxStr.noPaymentsYet, color = PxColors.TextMuted, fontSize = 12.5.sp)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    debt.payments.forEach { payment ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = PxColors.Surface,
                            border = BorderStroke(1.dp, PxColors.Border)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = Formatters.formatRp(payment.amount),
                                        color = PxColors.RunningGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        fontFamily = PxFonts.Mono
                                    )
                                    Text(
                                        text = "${Formatters.formatDateId(payment.paymentDate)} · ${
                                            if (payment.paymentMethod == "bank_transfer") PxStr.methodTransfer else PxStr.methodCash
                                        }",
                                        color = PxColors.TextMuted,
                                        fontSize = 11.5.sp
                                    )
                                    if (payment.interestAmount > 0L || payment.principalAmount > 0L) {
                                        Text(
                                            text = "${PxStr.toInterest} ${Formatters.formatRp(payment.interestAmount)} · " +
                                                "${PxStr.toPrincipal} ${Formatters.formatRp(payment.principalAmount)}",
                                            color = PxColors.TextSecondary,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                    if (payment.notes.isNotBlank()) {
                                        Text(payment.notes, color = PxColors.TextSecondary, fontSize = 11.5.sp)
                                    }
                                }
                                IconButton(onClick = { onDeletePayment(payment) }) {
                                    Icon(
                                        imageVector = PxIcons.Trash,
                                        contentDescription = PxStr.delete,
                                        tint = PxColors.Destructive,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = PxStr.activityHistoryTitle,
                color = PxColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (debt.history.isEmpty()) {
                Text(
                    text = PxStr.noActivityYet,
                    color = PxColors.TextMuted,
                    fontSize = 12.5.sp
                )
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = PxColors.Surface,
                    border = BorderStroke(1.dp, PxColors.Border)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        debt.history.forEachIndexed { idx, item ->
                            if (idx > 0) HorizontalDivider(color = PxColors.Divider)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = item.description.ifBlank { item.event },
                                    color = PxColors.TextPrimary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = item.createdAt,
                                    color = PxColors.TextMuted,
                                    fontSize = 11.sp,
                                    fontFamily = PxFonts.Mono
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = PxColors.TextMuted, fontSize = 12.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            color = PxColors.TextPrimary,
            fontSize = if (bold) 13.5.sp else 12.5.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            fontFamily = if (value.startsWith("Rp")) PxFonts.Mono else FontFamily.Default
        )
    }
}

/** Satu baris rincian alokasi pembayaran: label di kiri, nominal berwarna di kanan. */
@Composable
private fun SplitRow(label: String, amount: Long, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = PxColors.TextSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = Formatters.formatRp(amount),
            color = if (amount > 0L) color else PxColors.TextMuted,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = PxFonts.Mono
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtFormSheet(
    editing: DebtDto?,
    customers: List<CustomerDto>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onCreate: (CreateDebtRequest) -> Unit,
    onUpdate: (Long, UpdateDebtRequest) -> Unit
) {
    var customerId by remember(editing) { mutableStateOf(editing?.customerId?.takeIf { it > 0L }) }
    var name by remember(editing) { mutableStateOf(editing?.customerName.orEmpty()) }
    var phone by remember(editing) { mutableStateOf(editing?.customerPhone.orEmpty()) }
    var principal by remember(editing) { mutableStateOf(editing?.principalAmount?.toString().orEmpty()) }
    var interestChoice by remember(editing) {
        mutableStateOf(
            when {
                editing == null || editing.interestType == "none" -> "none"
                editing.interestType == "fixed_amount" -> "fixed"
                editing.interestType == "flat_percentage" && editing.interestRate == 10.0 -> "10"
                editing.interestType == "flat_percentage" && editing.interestRate == 20.0 -> "20"
                editing.interestType == "flat_percentage" -> "custom"
                else -> "none"
            }
        )
    }
    var interestRate by remember(editing) {
        mutableStateOf(
            if (editing != null && editing.interestType == "flat_percentage" && editing.interestRate > 0.0) {
                if (editing.interestRate % 1.0 == 0.0) editing.interestRate.toLong().toString()
                else editing.interestRate.toString()
            } else ""
        )
    }
    var fixedInterestStr by remember(editing) {
        mutableStateOf(
            if (editing != null && editing.interestType == "fixed_amount" && editing.interestAmount > 0L) {
                val perPeriod = editing.interestAmount / editing.termCount.coerceAtLeast(1)
                perPeriod.toString()
            } else ""
        )
    }
    var termChoice by remember(editing) {
        mutableStateOf(
            when (val tc = editing?.termCount ?: 1) {
                1 -> "1"
                2 -> "2"
                3 -> "3"
                6 -> "6"
                else -> "custom"
            }
        )
    }
    var customTerm by remember(editing) {
        val tc = editing?.termCount ?: 1
        mutableStateOf(if (tc in listOf(1, 2, 3, 6)) "" else tc.toString())
    }
    var periodMode by remember(editing) { mutableStateOf("30") }
    var customDaysStr by remember(editing) { mutableStateOf("14") }
    var txDate by remember(editing) { mutableStateOf(editing?.transactionDate?.takeIf { it.isNotBlank() } ?: Formatters.todayIso()) }
    var dueDate by remember(editing) {
        mutableStateOf(
            editing?.dueDate ?: Formatters.addDaysIso(
                30L * (editing?.termCount ?: 1),
                runCatching { java.time.LocalDate.parse((editing?.transactionDate ?: Formatters.todayIso()).take(10)) }
                    .getOrElse { java.time.LocalDate.now() }
            )
        )
    }
    var notes by remember(editing) { mutableStateOf(editing?.notes.orEmpty()) }
    var extraSchedules by remember(editing) { mutableStateOf(listOf<String>()) }
    var showTxPicker by remember { mutableStateOf(false) }
    var showDuePicker by remember { mutableStateOf(false) }
    var editingScheduleIdx by remember(editing) { mutableStateOf<Int?>(null) }
    var confirmSave by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden }
    )

    if (showTxPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.isoToEpochMillis(txDate) ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showTxPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { txDate = Formatters.epochMillisToIso(it) }
                    showTxPicker = false
                }) { Text(PxStr.save) }
            },
            dismissButton = {
                TextButton(onClick = { showTxPicker = false }) { Text(PxStr.cancel) }
            }
        ) { DatePicker(state = pickerState) }
    }

    if (showDuePicker) {
        val targetIso = editingScheduleIdx?.let { extraSchedules.getOrNull(it) } ?: dueDate
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.isoToEpochMillis(targetIso) ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = {
                showDuePicker = false
                editingScheduleIdx = null
            },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val picked = Formatters.epochMillisToIso(millis)
                        val idx = editingScheduleIdx
                        if (idx != null) {
                            extraSchedules = extraSchedules.toMutableList().also { list ->
                                if (idx in list.indices) list[idx] = picked
                            }
                        } else {
                            dueDate = picked
                        }
                    }
                    showDuePicker = false
                    editingScheduleIdx = null
                }) { Text(PxStr.save) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDuePicker = false
                    editingScheduleIdx = null
                }) { Text(PxStr.cancel) }
            }
        ) { DatePicker(state = pickerState) }
    }

    val termCountVal = when (termChoice) {
        "1" -> 1
        "2" -> 2
        "3" -> 3
        "6" -> 6
        else -> (customTerm.toIntOrNull() ?: 1).coerceIn(1, 120)
    }
    val amountVal = Formatters.parsePositiveAmount(principal)
    val fixedPerPeriod = if (interestChoice == "fixed") Formatters.parsePositiveAmount(fixedInterestStr) ?: 0L else 0L
    val rateVal = if (interestChoice in listOf("none", "fixed")) 0.0 else interestRate.toDoubleOrNull() ?: 0.0
    val interestVal = if (interestChoice == "fixed") {
        fixedPerPeriod * termCountVal
    } else {
        Formatters.computeFlatInterest(amountVal ?: 0L, rateVal, termCountVal)
    }
    val totalVal = (amountVal ?: 0L) + interestVal
    val disabledReason = when {
        name.isBlank() -> PxStr.errNameRequired
        amountVal == null -> PxStr.errAmountRequired
        else -> null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = PxColors.SheetBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editing == null) PxStr.addDebt else PxStr.editDebt,
                    color = PxColors.TextPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(PxIcons.Close, contentDescription = PxStr.cancel, tint = PxColors.TextSecondary)
                }
            }

            // Seksi 1: Peminjam
            SheetSectionCard(title = PxStr.sectionBorrower) {
                if (customers.isNotEmpty()) {
                    val orderedCustomers = remember(customers) {
                        val top2 = customers.sortedByDescending { it.id }.take(2)
                        val top2Ids = top2.map { it.id }.toSet()
                        val restAZ = customers.filter { it.id !in top2Ids }.sortedBy { it.name.lowercase() }
                        top2 + restAZ
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        orderedCustomers.forEach { customer ->
                            val selected = customerId == customer.id && name == customer.name
                            SheetChoiceChip(
                                label = customer.name,
                                selected = selected,
                                onClick = {
                                    customerId = customer.id
                                    name = customer.name
                                    phone = customer.phone
                                }
                            )
                        }
                        SheetChoiceChip(
                            label = PxStr.newCustomer,
                            selected = customerId == null,
                            onClick = {
                                customerId = null
                                name = ""
                                phone = ""
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        customerId = null
                    },
                    label = { Text(PxStr.customerName) },
                    singleLine = true,
                    colors = sheetFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(PxStr.customerPhone) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = sheetFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Seksi 2: Pinjaman & Bunga
            SheetSectionCard(title = PxStr.sectionAmountInterest) {
                OutlinedTextField(
                    value = principal,
                    onValueChange = { principal = it.filter { ch -> ch.isDigit() } },
                    label = { Text(PxStr.principalAmount) },
                    placeholder = { Text("0", fontSize = 14.sp, color = PxColors.TextMuted) },
                    singleLine = true,
                    visualTransformation = ThousandSeparatorTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = sheetFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "none" to PxStr.interestNone,
                        "10" to "10%",
                        "20" to "20%",
                        "fixed" to PxStr.interestFixedChoice,
                        "custom" to PxStr.interestCustom
                    ).forEach { (key, label) ->
                        val selected = interestChoice == key
                        Surface(
                            modifier = Modifier
                                .weight(if (key == "none") 1.4f else 1f)
                                .clickable {
                                    interestChoice = key
                                    interestRate = when (key) {
                                        "10" -> "10"
                                        "20" -> "20"
                                        "custom" -> if (interestRate == "10" || interestRate == "20") "" else interestRate
                                        else -> ""
                                    }
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) PxColors.Primary else PxColors.SurfaceElevated,
                            border = BorderStroke(1.dp, if (selected) PxColors.Primary else PxColors.Border)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) PxColors.OnPrimary else PxColors.TextSecondary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (interestChoice == "custom") {
                    OutlinedTextField(
                        value = interestRate,
                        onValueChange = { interestRate = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text(PxStr.interestRate) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = sheetFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (interestChoice == "fixed") {
                    OutlinedTextField(
                        value = fixedInterestStr,
                        onValueChange = { fixedInterestStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text(PxStr.interestFixedAmountLabel) },
                        placeholder = { Text("0", fontSize = 14.sp, color = PxColors.TextMuted) },
                        singleLine = true,
                        visualTransformation = ThousandSeparatorTransformation,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = sheetFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (amountVal != null) {
                    val dueDiff = Formatters.dueDiffDays(dueDate)
                    val dueCountdown = when {
                        dueDiff == null -> null
                        dueDiff == 0L -> PxStr.dueToday
                        dueDiff > 0L -> PxStr.dueInDays.replace("%d", dueDiff.toString())
                        else -> PxStr.dueOverdue.replace("%d", (-dueDiff).toString())
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = PxColors.SurfaceElevated,
                        border = BorderStroke(1.dp, PxColors.Border)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (interestVal > 0L) {
                                val rateLabel = if (rateVal % 1.0 == 0.0) rateVal.toLong().toString() else rateVal.toString()
                                val termTag = if (termCountVal > 1) " × $termCountVal ${PxStr.periodUnitShort}" else ""
                                SplitRow("${PxStr.interestLabel} ($rateLabel%$termTag)", interestVal, PxColors.Warning)
                            }
                            DetailRow(
                                label = PxStr.totalReturn,
                                value = Formatters.formatRp(totalVal),
                                bold = true
                            )
                            if (dueCountdown != null) {
                                HorizontalDivider(color = PxColors.Divider)
                                DetailRow(
                                    label = PxStr.dueDate,
                                    value = "${Formatters.formatDateId(dueDate)} · $dueCountdown"
                                )
                            }
                        }
                    }
                }
            }

            // Seksi 3: Jadwal & Catatan
            SheetSectionCard(title = PxStr.sectionSchedule) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "30" to PxStr.periodMode30,
                        "days" to PxStr.periodModeDaily,
                        "date" to PxStr.periodModeByDate
                    ).forEach { (m, lbl) ->
                        val active = periodMode == m
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    periodMode = m
                                    if (m == "date") {
                                        showDuePicker = true
                                    } else {
                                        val n = when (termChoice) {
                                            "1" -> 1; "2" -> 2; "3" -> 3; "6" -> 6
                                            else -> (customTerm.toIntOrNull() ?: 1).coerceIn(1, 120)
                                        }
                                        val step = if (m == "30") 30L else (customDaysStr.toLongOrNull() ?: 14L).coerceIn(1L, 365L)
                                        val baseTx = runCatching { java.time.LocalDate.parse(txDate.take(10)) }
                                            .getOrElse { java.time.LocalDate.now() }
                                        dueDate = Formatters.addDaysIso(step * n, baseTx)
                                    }
                                },
                            shape = RoundedCornerShape(9.dp),
                            color = if (active) PxColors.Primary else PxColors.SurfaceElevated,
                            border = BorderStroke(1.dp, if (active) PxColors.Primary else PxColors.Border)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lbl,
                                    color = if (active) PxColors.OnPrimary else PxColors.TextSecondary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
                if (periodMode == "days") {
                    OutlinedTextField(
                        value = customDaysStr,
                        onValueChange = { raw ->
                            val clean = raw.filter { it.isDigit() }
                            customDaysStr = clean
                            val step = (clean.toLongOrNull() ?: 1L).coerceIn(1L, 365L)
                            val n = when (termChoice) {
                                "1" -> 1; "2" -> 2; "3" -> 3; "6" -> 6
                                else -> (customTerm.toIntOrNull() ?: 1).coerceIn(1, 120)
                            }
                            val baseTx = runCatching { java.time.LocalDate.parse(txDate.take(10)) }
                                .getOrElse { java.time.LocalDate.now() }
                            dueDate = Formatters.addDaysIso(step * n, baseTx)
                        },
                        label = { Text(PxStr.customDaysLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = sheetFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text(
                    text = PxStr.periodLabel,
                    color = PxColors.TextMuted,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "1" to "1",
                        "2" to "2",
                        "3" to "3",
                        "6" to "6",
                        "custom" to PxStr.interestCustom
                    ).forEach { (key, label) ->
                        val active = termChoice == key
                        Surface(
                            modifier = Modifier
                                .weight(if (key == "custom") 1.5f else 1f)
                                .clickable {
                                    termChoice = key
                                    val n = when (key) {
                                        "1" -> 1
                                        "2" -> 2
                                        "3" -> 3
                                        "6" -> 6
                                        else -> (customTerm.toIntOrNull() ?: 1).coerceIn(1, 120)
                                    }
                                    val step = if (periodMode == "days") (customDaysStr.toLongOrNull() ?: 14L).coerceIn(1L, 365L) else 30L
                                    val baseTx = runCatching { java.time.LocalDate.parse(txDate.take(10)) }
                                        .getOrElse { java.time.LocalDate.now() }
                                    dueDate = Formatters.addDaysIso(step * n, baseTx)
                                },
                            shape = RoundedCornerShape(9.dp),
                            color = if (active) PxColors.Primary else PxColors.SurfaceElevated,
                            border = BorderStroke(1.dp, if (active) PxColors.Primary else PxColors.Border)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) PxColors.OnPrimary else PxColors.TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                if (termChoice == "custom") {
                    OutlinedTextField(
                        value = customTerm,
                        onValueChange = { raw ->
                            val clean = raw.filter { it.isDigit() }
                            customTerm = clean
                            val n = (clean.toIntOrNull() ?: 1).coerceIn(1, 120)
                            val baseTx = runCatching { java.time.LocalDate.parse(txDate.take(10)) }
                                .getOrElse { java.time.LocalDate.now() }
                            dueDate = Formatters.addDaysIso(30L * n, baseTx)
                        },
                        label = { Text(PxStr.periodLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = sheetFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PxDateField(
                        label = PxStr.transactionDate,
                        value = txDate,
                        onClick = { showTxPicker = true },
                        modifier = Modifier.weight(1f)
                    )
                    PxDateField(
                        label = PxStr.dueDate,
                        value = dueDate,
                        onClick = { showDuePicker = true },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        PxStr.quickToday to Formatters.todayIso(),
                        PxStr.quickDays7 to Formatters.addDaysIso(7),
                        PxStr.quickDays14 to Formatters.addDaysIso(14),
                        PxStr.quickDays30 to Formatters.addDaysIso(30)
                    ).forEach { (label, targetIso) ->
                        val active = dueDate == targetIso
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { dueDate = targetIso },
                            shape = RoundedCornerShape(9.dp),
                            color = if (active) PxColors.Primary else PxColors.SurfaceElevated,
                            border = BorderStroke(1.dp, if (active) PxColors.Primary else PxColors.Border)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) PxColors.OnPrimary else PxColors.TextSecondary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val noDueActive = dueDate.isBlank()
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                dueDate = ""
                                extraSchedules = emptyList()
                            },
                        shape = RoundedCornerShape(9.dp),
                        color = if (noDueActive) PxColors.Primary else PxColors.SurfaceElevated,
                        border = BorderStroke(1.dp, if (noDueActive) PxColors.Primary else PxColors.Border)
                    ) {
                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = PxStr.noDueDate,
                                color = if (noDueActive) PxColors.OnPrimary else PxColors.TextSecondary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                val nextBase = extraSchedules.lastOrNull() ?: dueDate.ifBlank { Formatters.todayIso() }
                                val nextDate = Formatters.addDaysIso(14, runCatching {
                                    java.time.LocalDate.parse(nextBase.take(10))
                                }.getOrElse { java.time.LocalDate.now() })
                                extraSchedules = extraSchedules + nextDate
                            },
                        shape = RoundedCornerShape(9.dp),
                        color = PxColors.SurfaceElevated,
                        border = BorderStroke(1.dp, PxColors.Primary.copy(alpha = 0.5f))
                    ) {
                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = PxStr.addSchedule,
                                color = PxColors.Primary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (extraSchedules.isNotEmpty()) {
                    extraSchedules.forEachIndexed { idx, schedIso ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PxDateField(
                                label = "${PxStr.extraDatesLabel} #${idx + 2}",
                                value = schedIso,
                                onClick = {
                                    editingScheduleIdx = idx
                                    showDuePicker = true
                                },
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    extraSchedules = extraSchedules.toMutableList().also { it.removeAt(idx) }
                                }
                            ) {
                                Icon(PxIcons.Close, contentDescription = PxStr.delete, tint = PxColors.Destructive)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(PxStr.notes) },
                    maxLines = 3,
                    colors = sheetFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (confirmSave && amountVal != null) {
                AlertDialog(
                    onDismissRequest = { confirmSave = false },
                    containerColor = PxColors.Surface,
                    title = { Text(PxStr.confirmSaveDebtTitle, color = PxColors.TextPrimary, fontWeight = FontWeight.Bold) },
                    text = {
                        Text(
                            text = "${name.trim()} · ${Formatters.formatRp(totalVal)}",
                            color = PxColors.TextSecondary,
                            fontSize = 13.5.sp
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                confirmSave = false
                                val fixedAmt = if (interestChoice == "fixed") (Formatters.parsePositiveAmount(fixedInterestStr) ?: 0L) else 0L
                                val rate = if (interestChoice in listOf("none", "fixed")) 0.0 else interestRate.toDoubleOrNull() ?: 0.0
                                val type = when {
                                    fixedAmt > 0L -> "fixed_amount"
                                    rate > 0.0 -> "flat_percentage"
                                    else -> "none"
                                }
                                if (editing == null) {
                                    onCreate(
                                        CreateDebtRequest(
                                            customerId = customerId,
                                            customerName = name.trim(),
                                            customerPhone = phone.trim(),
                                            principalAmount = amountVal,
                                            interestType = type,
                                            interestRate = rate,
                                            interestAmount = fixedAmt,
                                            termCount = termCountVal,
                                            transactionDate = txDate.trim().ifBlank { null },
                                            dueDate = dueDate.trim().ifBlank { null },
                                            notes = buildString {
                                                append(notes.trim())
                                                if (extraSchedules.isNotEmpty()) {
                                                    if (isNotEmpty()) append("\n")
                                                    append("[Jadwal: ")
                                                    append(extraSchedules.joinToString(", ") { Formatters.formatDateId(it) })
                                                    append("]")
                                                }
                                            }
                                        )
                                    )
                                } else {
                                    onUpdate(
                                        editing.id,
                                        UpdateDebtRequest(
                                            customerName = name.trim(),
                                            customerPhone = phone.trim(),
                                            principalAmount = amountVal,
                                            interestType = type,
                                            interestRate = rate,
                                            interestAmount = fixedAmt,
                                            termCount = termCountVal,
                                            transactionDate = txDate.trim().ifBlank { null },
                                            dueDate = dueDate.trim().ifBlank { null },
                                            notes = buildString {
                                                append(notes.trim())
                                                if (extraSchedules.isNotEmpty()) {
                                                    if (isNotEmpty()) append("\n")
                                                    append("[Jadwal: ")
                                                    append(extraSchedules.joinToString(", ") { Formatters.formatDateId(it) })
                                                    append("]")
                                                }
                                            }
                                        )
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PxColors.Primary,
                                contentColor = PxColors.OnPrimary
                            )
                        ) { Text(PxStr.confirmProceed) }
                    },
                    dismissButton = {
                        TextButton(onClick = { confirmSave = false }) { Text(PxStr.cancel, color = PxColors.TextSecondary) }
                    }
                )
            }

            Button(
                onClick = { confirmSave = true },
                enabled = !isBusy && disabledReason == null,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PxColors.Primary,
                    contentColor = PxColors.OnPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(PxStr.save, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
            }

            if (disabledReason != null) {
                Text(
                    text = disabledReason,
                    color = PxColors.TextMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun SheetSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = PxColors.Surface,
        border = BorderStroke(1.dp, PxColors.Border)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                color = PxColors.TextMuted,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            content()
        }
    }
}

@Composable
private fun SheetChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) PxColors.Primary else PxColors.SurfaceElevated,
        border = BorderStroke(1.dp, if (selected) PxColors.Primary else PxColors.Border)
    ) {
        Text(
            text = label,
            color = if (selected) PxColors.OnPrimary else PxColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

/** Field tanggal read-only: tap untuk membuka DatePicker Material 3. */
@Composable
private fun PxDateField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = PxColors.SurfaceElevated,
        border = BorderStroke(1.dp, PxColors.Border)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(label, color = PxColors.TextMuted, fontSize = 11.sp)
            Text(
                text = if (value.isBlank()) "—" else Formatters.formatDateId(value),
                color = PxColors.TextPrimary,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/** Chip tanggal cepat untuk jatuh tempo. */
@Composable
private fun QuickChip(label: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = PxColors.SurfaceElevated,
        border = BorderStroke(1.dp, PxColors.Border)
    ) {
        Text(
            text = label,
            color = PxColors.TextSecondary,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaySheet(
    debt: DebtDto,
    banks: List<String>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onAddBank: (String) -> Unit,
    onSubmit: (CreatePaymentRequest, Uri?) -> Unit
) {
    var amount by remember(debt) { mutableStateOf("") }
    var method by remember { mutableStateOf("cash") }
    var bank by remember(banks) { mutableStateOf(banks.firstOrNull().orEmpty()) }
    var showAddBank by remember { mutableStateOf(false) }
    var newBank by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(Formatters.todayIso()) }
    var notes by remember { mutableStateOf("") }
    var proofUri by remember { mutableStateOf<Uri?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var confirmAction by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val proofPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) proofUri = uri }

    val proofBitmap = remember(proofUri) {
        proofUri?.let { uri ->
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()
        }
    }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden }
    )

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.isoToEpochMillis(date) ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { date = Formatters.epochMillisToIso(it) }
                    showDatePicker = false
                }) { Text(PxStr.save) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(PxStr.cancel) }
            }
        ) { DatePicker(state = pickerState) }
    }

    fun composedNotes(): String {
        val base = notes.trim()
        return if (method == "bank_transfer" && bank.isNotBlank()) {
            if (base.isEmpty()) bank else "$bank · $base"
        } else base
    }

    val remInterest = Formatters.remainingInterest(debt)
    val remPrincipal = Formatters.remainingPrincipal(debt)
    val parsedAmount = Formatters.parsePositiveAmount(amount)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = PxColors.SheetBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = PxStr.recordPayment,
                        color = PxColors.TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = debt.customerName,
                        color = PxColors.TextSecondary,
                        fontSize = 13.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(PxIcons.Close, contentDescription = PxStr.cancel, tint = PxColors.TextSecondary)
                }
            }

            // Kartu Ringkasan Sisa (2 atau 3 kolom ringkas, tidak menumpuk)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = PxColors.Surface,
                border = BorderStroke(1.dp, PxColors.Border)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = PxStr.remainingShort,
                        color = PxColors.TextMuted,
                        fontSize = 11.5.sp
                    )
                    Text(
                        text = Formatters.formatRp(debt.remainingTotal),
                        color = PxColors.TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = PxFonts.Mono
                    )
                    HorizontalDivider(color = PxColors.Divider)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(PxStr.remainingPrincipalLabel, color = PxColors.TextMuted, fontSize = 11.sp)
                            Text(
                                text = Formatters.formatRp(remPrincipal),
                                color = PxColors.TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = PxFonts.Mono
                            )
                        }
                        if (remInterest > 0L) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(PxStr.remainingInterestLabel, color = PxColors.TextMuted, fontSize = 11.sp)
                                Text(
                                    text = Formatters.formatRp(remInterest),
                                    color = PxColors.Warning,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = PxFonts.Mono
                                )
                            }
                        }
                    }
                }
            }

            // Seksi 1: Nominal & Chip Cepat + Rincian Alokasi
            SheetSectionCard(title = PxStr.paymentAmount) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() } },
                    placeholder = { Text("0", fontSize = 15.sp, color = PxColors.TextMuted) },
                    singleLine = true,
                    visualTransformation = ThousandSeparatorTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = sheetFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(25 to "25%", 50 to "50%", 75 to "75%", 100 to "100%").forEach { (pct, label) ->
                        val target = (debt.remainingTotal * pct / 100L).coerceAtLeast(1L)
                        val active = parsedAmount == target
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { amount = target.toString() },
                            shape = RoundedCornerShape(9.dp),
                            color = if (active) PxColors.Primary else PxColors.SurfaceElevated,
                            border = BorderStroke(1.dp, if (active) PxColors.Primary else PxColors.Border)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) PxColors.OnPrimary else PxColors.TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                if (remInterest > 0L) {
                    val activeInt = parsedAmount == remInterest
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { amount = remInterest.toString() },
                        shape = RoundedCornerShape(10.dp),
                        color = if (activeInt) PxColors.Warning.copy(alpha = 0.22f) else PxColors.SurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (activeInt) PxColors.Warning else PxColors.Warning.copy(alpha = 0.45f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = PxStr.payInterestOnly,
                                color = PxColors.Warning,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = Formatters.formatRp(remInterest),
                                color = PxColors.Warning,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = PxFonts.Mono
                            )
                        }
                    }
                }

                if (parsedAmount != null) {
                    val split = Formatters.splitPayment(parsedAmount, remInterest, remPrincipal)
                    val leftAfter = (debt.remainingTotal - parsedAmount).coerceAtLeast(0L)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = PxColors.SurfaceElevated,
                        border = BorderStroke(1.dp, PxColors.Border)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SplitRow(PxStr.toInterest, split.interestPart, PxColors.Warning)
                            SplitRow(PxStr.toPrincipal, split.principalPart, PxColors.Primary)
                            HorizontalDivider(color = PxColors.Divider)
                            if (leftAfter <= 0L) {
                                Text(
                                    text = PxStr.willBePaidOff,
                                    color = PxColors.RunningGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                val remIntAfter = (remInterest - split.interestPart).coerceAtLeast(0L)
                                val remPrinAfter = (remPrincipal - split.principalPart).coerceAtLeast(0L)
                                if (remIntAfter > 0L) {
                                    DetailRow(
                                        label = PxStr.remainingInterestLabel,
                                        value = Formatters.formatRp(remIntAfter)
                                    )
                                }
                                DetailRow(
                                    label = PxStr.remainingPrincipalLabel,
                                    value = Formatters.formatRp(remPrinAfter)
                                )
                                DetailRow(
                                    label = PxStr.afterPayLeft,
                                    value = Formatters.formatRp(leftAfter),
                                    bold = true
                                )
                            }
                            if (remInterest > 0L) {
                                Text(
                                    text = PxStr.interestFirstNote,
                                    color = PxColors.TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // Seksi 2: Metode Pembayaran & Bank
            SheetSectionCard(title = PxStr.sectionMethod) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("cash" to PxStr.methodCash, "bank_transfer" to PxStr.methodTransfer).forEach { (m, label) ->
                        val selected = method == m
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { method = m },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) PxColors.Primary else PxColors.SurfaceElevated,
                            border = BorderStroke(1.dp, if (selected) PxColors.Primary else PxColors.Border)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) PxColors.OnPrimary else PxColors.TextSecondary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                if (method == "bank_transfer") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        banks.forEach { name ->
                            SheetChoiceChip(
                                label = name,
                                selected = bank == name,
                                onClick = { bank = name }
                            )
                        }
                        SheetChoiceChip(
                            label = "+ ${PxStr.addBank}",
                            selected = showAddBank,
                            onClick = { showAddBank = !showAddBank }
                        )
                    }

                    if (showAddBank) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newBank,
                                onValueChange = { newBank = it },
                                label = { Text(PxStr.bankNameHint) },
                                singleLine = true,
                                colors = sheetFieldColors(),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val name = newBank.trim()
                                    if (name.isNotEmpty()) {
                                        onAddBank(name)
                                        bank = name
                                        newBank = ""
                                        showAddBank = false
                                    }
                                },
                                enabled = newBank.isNotBlank(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PxColors.Primary,
                                    contentColor = PxColors.OnPrimary
                                ),
                                modifier = Modifier.height(50.dp)
                            ) {
                                Text(PxStr.save, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Seksi 3: Tanggal, Catatan & Bukti Transfer
            SheetSectionCard(title = PxStr.sectionOther) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PxDateField(
                        label = PxStr.paymentDate,
                        value = date,
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1.4f)
                    )
                    val isToday = date == Formatters.todayIso()
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clickable { date = Formatters.todayIso() },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isToday) PxColors.Primary else PxColors.SurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (isToday) PxColors.Primary else PxColors.Border
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = PxStr.quickToday,
                                color = if (isToday) PxColors.OnPrimary else PxColors.TextSecondary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(PxStr.notes) },
                    singleLine = true,
                    colors = sheetFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            proofPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, PxColors.Border),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text(
                            text = if (proofUri == null) "${PxStr.proofLabel} · ${PxStr.pickProof}" else PxStr.changeProof,
                            color = PxColors.TextPrimary,
                            fontSize = 12.5.sp
                        )
                    }
                    if (proofUri != null) {
                        OutlinedButton(
                            onClick = { proofUri = null },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, PxColors.Destructive.copy(alpha = 0.5f)),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text(PxStr.delete, color = PxColors.Destructive, fontSize = 12.5.sp)
                        }
                    }
                }
                if (proofBitmap != null) {
                    Image(
                        bitmap = proofBitmap.asImageBitmap(),
                        contentDescription = PxStr.proofLabel,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
            }

            if (confirmAction != null) {
                val isFull = confirmAction == "full"
                val shownAmt = if (isFull) debt.remainingTotal else (parsedAmount ?: 0L)
                AlertDialog(
                    onDismissRequest = { confirmAction = null },
                    containerColor = PxColors.Surface,
                    title = {
                        Text(
                            text = if (isFull) PxStr.confirmPayFullTitle else PxStr.confirmPayTitle,
                            color = PxColors.TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            text = "${debt.customerName} · ${Formatters.formatRp(shownAmt)}",
                            color = PxColors.TextSecondary,
                            fontSize = 13.5.sp
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                confirmAction = null
                                onSubmit(
                                    CreatePaymentRequest(
                                        amount = if (isFull) null else parsedAmount,
                                        payFull = isFull,
                                        paymentDate = date.trim().ifBlank { null },
                                        paymentMethod = method,
                                        notes = composedNotes()
                                    ),
                                    proofUri
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFull) PxColors.RunningGreen else PxColors.Primary,
                                contentColor = PxColors.OnPrimary
                            )
                        ) { Text(PxStr.confirmProceed) }
                    },
                    dismissButton = {
                        TextButton(onClick = { confirmAction = null }) {
                            Text(PxStr.cancel, color = PxColors.TextSecondary)
                        }
                    }
                )
            }

            // Aksi utama: Simpan (penuh), lalu di bawahnya Lunasi Semua terpisah
            Button(
                onClick = { confirmAction = "partial" },
                enabled = !isBusy && parsedAmount != null,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PxColors.Primary,
                    contentColor = PxColors.OnPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(PxStr.save, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
            }

            if (parsedAmount == null) {
                Text(
                    text = PxStr.errAmountRequired,
                    color = PxColors.TextMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }

            HorizontalDivider(color = PxColors.Divider)

            OutlinedButton(
                onClick = { confirmAction = "full" },
                enabled = !isBusy,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, PxColors.RunningGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "${PxStr.payFull} · ${Formatters.formatRp(debt.remainingTotal)}",
                    color = PxColors.RunningGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerEditSheet(
    customer: CustomerDto,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Long, UpdateCustomerRequest) -> Unit
) {
    var name by remember(customer) { mutableStateOf(customer.name) }
    var phone by remember(customer) { mutableStateOf(customer.phone) }
    var notes by remember(customer) { mutableStateOf(customer.notes) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden }
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = PxColors.SheetBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = customer.name,
                    color = PxColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(PxIcons.Close, contentDescription = PxStr.cancel, tint = PxColors.TextSecondary)
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(PxStr.customerName) },
                singleLine = true,
                colors = sheetFieldColors(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text(PxStr.customerPhone) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = sheetFieldColors(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(PxStr.notes) },
                maxLines = 3,
                colors = sheetFieldColors(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onSubmit(
                        customer.id,
                        UpdateCustomerRequest(name = name.trim(), phone = phone.trim(), notes = notes.trim())
                    )
                },
                enabled = !isBusy && name.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PxColors.Primary,
                    contentColor = PxColors.OnPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(PxStr.save, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtendDueSheet(
    debt: DebtDto,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (ExtendDebtRequest) -> Unit
) {
    // Basis tanggal perpanjangan: pakai jatuh tempo sebelumnya; kalau sebelumnya tanpa tempo, pakai tanggal pinjam.
    val baseDate = runCatching {
        val raw = debt.dueDate?.takeIf { it.isNotBlank() } ?: debt.transactionDate
        java.time.LocalDate.parse(raw.take(10))
    }.getOrElse { java.time.LocalDate.now() }

    var periodMode by remember(debt) { mutableStateOf("30") }
    var customDaysStr by remember(debt) { mutableStateOf("14") }
    var periodChoice by remember(debt) { mutableStateOf("1") }
    var customPeriod by remember(debt) { mutableStateOf("") }
    var newDue by remember(debt) { mutableStateOf(Formatters.addDaysIso(30, baseDate)) }
    var extraSchedules by remember(debt) { mutableStateOf(listOf<String>()) }

    var interestChoice by remember(debt) { mutableStateOf("none") }
    var interestRateStr by remember(debt) { mutableStateOf("") }
    var fixedInterestStr by remember(debt) { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var showPicker by remember { mutableStateOf(false) }
    var editingScheduleIdx by remember(debt) { mutableStateOf<Int?>(null) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden }
    )

    if (showPicker) {
        val targetIso = editingScheduleIdx?.let { extraSchedules.getOrNull(it) } ?: newDue
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.isoToEpochMillis(targetIso) ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = {
                showPicker = false
                editingScheduleIdx = null
            },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val picked = Formatters.epochMillisToIso(millis)
                        val idx = editingScheduleIdx
                        if (idx != null) {
                            extraSchedules = extraSchedules.toMutableList().also { list ->
                                if (idx in list.indices) list[idx] = picked
                            }
                        } else {
                            newDue = picked
                        }
                    }
                    showPicker = false
                    editingScheduleIdx = null
                }) { Text(PxStr.save) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPicker = false
                    editingScheduleIdx = null
                }) { Text(PxStr.cancel) }
            }
        ) { DatePicker(state = pickerState) }
    }

    val extraPeriods = when (periodChoice) {
        "1" -> 1
        "2" -> 2
        "3" -> 3
        "6" -> 6
        else -> (customPeriod.toIntOrNull() ?: 1).coerceIn(1, 120)
    }

    val extraInterestType = when (interestChoice) {
        "10", "20", "custom" -> "flat_percentage"
        "fixed" -> "fixed_amount"
        else -> "none"
    }
    val extraRate = when (interestChoice) {
        "10" -> 10.0
        "20" -> 20.0
        "custom" -> interestRateStr.toDoubleOrNull()?.coerceIn(0.0, 200.0) ?: 0.0
        else -> 0.0
    }
    val fixedPerPeriod = if (interestChoice == "fixed") (Formatters.parsePositiveAmount(fixedInterestStr) ?: 0L) else 0L
    val extraInterestRp = when (extraInterestType) {
        "fixed_amount" -> fixedPerPeriod * extraPeriods
        "flat_percentage" -> Formatters.computeFlatInterest(debt.principalAmount, extraRate, extraPeriods)
        else -> 0L
    }
    val newTotalInterest = debt.interestAmount + extraInterestRp
    val newRemaining = debt.remainingTotal + extraInterestRp

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = PxColors.SheetBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = PxStr.extendDueTitle,
                        color = PxColors.TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${debt.customerName} · ${debt.number}",
                        color = PxColors.TextSecondary,
                        fontSize = 12.5.sp,
                        fontFamily = PxFonts.Mono
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(PxIcons.Close, contentDescription = PxStr.cancel, tint = PxColors.TextSecondary)
                }
            }

            // Kartu Posisi Saat Ini: Pokok, Bunga, Sisa Sekarang
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = PxColors.Surface,
                border = BorderStroke(1.dp, PxColors.Border)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    DetailRow(PxStr.principalAmount, Formatters.formatRp(debt.principalAmount))
                    DetailRow(PxStr.interestLabel, Formatters.formatRp(debt.interestAmount))
                    HorizontalDivider(color = PxColors.Divider)
                    DetailRow(PxStr.remainingShort, Formatters.formatRp(debt.remainingTotal), bold = true)
                    DetailRow(PxStr.loanDateShort, Formatters.formatDateId(debt.transactionDate))
                    DetailRow(PxStr.currentDueLabel, Formatters.formatDateId(debt.dueDate))
                }
            }

            SheetSectionCard(title = PxStr.sectionSchedule) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "30" to PxStr.periodMode30,
                        "days" to PxStr.periodModeDaily,
                        "date" to PxStr.periodModeByDate,
                        "none" to PxStr.noDueDate
                    ).forEach { (m, lbl) ->
                        val active = periodMode == m
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    periodMode = m
                                    when (m) {
                                        "none" -> {
                                            newDue = ""
                                            extraSchedules = emptyList()
                                        }
                                        "date" -> showPicker = true
                                        else -> {
                                            val step = if (m == "30") 30L else (customDaysStr.toLongOrNull() ?: 14L).coerceIn(1L, 365L)
                                            newDue = Formatters.addDaysIso(step * extraPeriods, baseDate)
                                        }
                                    }
                                },
                            shape = RoundedCornerShape(9.dp),
                            color = if (active) PxColors.Primary else PxColors.SurfaceElevated,
                            border = BorderStroke(1.dp, if (active) PxColors.Primary else PxColors.Border)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lbl,
                                    color = if (active) PxColors.OnPrimary else PxColors.TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (periodMode == "days") {
                    OutlinedTextField(
                        value = customDaysStr,
                        onValueChange = { raw ->
                            val clean = raw.filter { it.isDigit() }
                            customDaysStr = clean
                            val step = (clean.toLongOrNull() ?: 1L).coerceIn(1L, 365L)
                            newDue = Formatters.addDaysIso(step * extraPeriods, baseDate)
                        },
                        label = { Text(PxStr.customDaysLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = sheetFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (periodMode != "none") {
                    Text(
                        text = PxStr.extraPeriodsLabel,
                        color = PxColors.TextMuted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "1" to "1",
                            "2" to "2",
                            "3" to "3",
                            "6" to "6",
                            "custom" to PxStr.interestCustom
                        ).forEach { (key, label) ->
                            val active = periodChoice == key
                            Surface(
                                modifier = Modifier
                                    .weight(if (key == "custom") 1.5f else 1f)
                                    .clickable {
                                        periodChoice = key
                                        val n = when (key) {
                                            "1" -> 1; "2" -> 2; "3" -> 3; "6" -> 6
                                            else -> (customPeriod.toIntOrNull() ?: 1).coerceIn(1, 120)
                                        }
                                        val step = if (periodMode == "days") (customDaysStr.toLongOrNull() ?: 14L).coerceIn(1L, 365L) else 30L
                                        newDue = Formatters.addDaysIso(step * n, baseDate)
                                    },
                                shape = RoundedCornerShape(9.dp),
                                color = if (active) PxColors.Primary else PxColors.SurfaceElevated,
                                border = BorderStroke(1.dp, if (active) PxColors.Primary else PxColors.Border)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (active) PxColors.OnPrimary else PxColors.TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    if (periodChoice == "custom") {
                        OutlinedTextField(
                            value = customPeriod,
                            onValueChange = { raw ->
                                val clean = raw.filter { it.isDigit() }
                                customPeriod = clean
                                val n = (clean.toIntOrNull() ?: 1).coerceIn(1, 120)
                                val step = if (periodMode == "days") (customDaysStr.toLongOrNull() ?: 14L).coerceIn(1L, 365L) else 30L
                                newDue = Formatters.addDaysIso(step * n, baseDate)
                            },
                            label = { Text(PxStr.extraPeriodsLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = sheetFieldColors(),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PxDateField(
                            label = PxStr.newDueLabel,
                            value = newDue,
                            onClick = {
                                editingScheduleIdx = null
                                showPicker = true
                            },
                            modifier = Modifier.weight(1.4f)
                        )
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .clickable {
                                    val nextBase = extraSchedules.lastOrNull() ?: newDue.ifBlank { Formatters.todayIso() }
                                    val nextDate = Formatters.addDaysIso(14, runCatching {
                                        java.time.LocalDate.parse(nextBase.take(10))
                                    }.getOrElse { java.time.LocalDate.now() })
                                    extraSchedules = extraSchedules + nextDate
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = PxColors.SurfaceElevated,
                            border = BorderStroke(1.dp, PxColors.Primary.copy(alpha = 0.5f))
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                Text(
                                    text = PxStr.addSchedule,
                                    color = PxColors.Primary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    extraSchedules.forEachIndexed { idx, schedIso ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PxDateField(
                                label = "${PxStr.extraDatesLabel} #${idx + 2}",
                                value = schedIso,
                                onClick = {
                                    editingScheduleIdx = idx
                                    showPicker = true
                                },
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    extraSchedules = extraSchedules.toMutableList().also { it.removeAt(idx) }
                                }
                            ) {
                                Icon(PxIcons.Close, contentDescription = PxStr.delete, tint = PxColors.Destructive)
                            }
                        }
                    }
                }
            }

            SheetSectionCard(title = PxStr.extendAddInterestLabel) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "none" to PxStr.interestNone,
                        "10" to "10%",
                        "20" to "20%",
                        "fixed" to PxStr.interestFixedChoice,
                        "custom" to PxStr.interestCustom
                    ).forEach { (key, label) ->
                        val active = interestChoice == key
                        Surface(
                            modifier = Modifier
                                .weight(if (key == "none" || key == "fixed") 1.3f else 1f)
                                .clickable { interestChoice = key },
                            shape = RoundedCornerShape(9.dp),
                            color = if (active) PxColors.Primary else PxColors.SurfaceElevated,
                            border = BorderStroke(1.dp, if (active) PxColors.Primary else PxColors.Border)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) PxColors.OnPrimary else PxColors.TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (interestChoice == "custom") {
                    OutlinedTextField(
                        value = interestRateStr,
                        onValueChange = { interestRateStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text(PxStr.interestRate) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = sheetFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (interestChoice == "fixed") {
                    OutlinedTextField(
                        value = fixedInterestStr,
                        onValueChange = { fixedInterestStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text(PxStr.interestFixedAmountLabel) },
                        placeholder = { Text("0", fontSize = 14.sp, color = PxColors.TextMuted) },
                        singleLine = true,
                        visualTransformation = ThousandSeparatorTransformation,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = sheetFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text(PxStr.extendReasonHint) },
                    singleLine = true,
                    colors = sheetFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Ringkasan Hasil Setelah Perpanjangan
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = PxColors.Surface,
                border = BorderStroke(1.dp, PxColors.Border)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = PxStr.resultAfterExtendLabel,
                        color = PxColors.TextMuted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    DetailRow(PxStr.principalAmount, Formatters.formatRp(debt.principalAmount))
                    if (extraInterestRp > 0L) {
                        SplitRow(PxStr.extraInterestPreview, extraInterestRp, PxColors.Warning)
                    }
                    DetailRow(PxStr.newTotalInterestLabel, Formatters.formatRp(newTotalInterest))
                    HorizontalDivider(color = PxColors.Divider)
                    DetailRow(PxStr.newRemainingTotalLabel, Formatters.formatRp(newRemaining), bold = true)
                    DetailRow(
                        PxStr.newDueLabel,
                        if (periodMode == "none" || newDue.isBlank()) PxStr.noDueDate else Formatters.formatDateId(newDue)
                    )
                }
            }

            Button(
                onClick = {
                    val combinedNote = buildString {
                        append(reason.trim())
                        if (extraSchedules.isNotEmpty()) {
                            if (isNotEmpty()) append(" ")
                            append("[Jadwal: ")
                            append(extraSchedules.joinToString(", ") { Formatters.formatDateId(it) })
                            append("]")
                        }
                    }
                    onSubmit(
                        ExtendDebtRequest(
                            newDueDate = if (periodMode == "none" || newDue.isBlank()) null else newDue,
                            extraPeriods = extraPeriods,
                            extraInterestType = extraInterestType,
                            extraInterestRate = extraRate,
                            extraInterestAmount = fixedPerPeriod,
                            notes = combinedNote
                        )
                    )
                },
                enabled = !isBusy && (periodMode == "none" || newDue.isNotBlank()),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PxColors.Primary,
                    contentColor = PxColors.OnPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(PxStr.save, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutAppSheet(
    versionName: String,
    versionCode: Int,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden }
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = PxColors.SheetBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PxCompactLogo()
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = PxStr.aboutAppTitle,
                        color = PxColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${PxStr.versionLabel} $versionName ($versionCode)",
                        color = PxColors.TextSecondary,
                        fontSize = 12.5.sp,
                        fontFamily = PxFonts.Mono
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(PxIcons.Close, contentDescription = PxStr.cancel, tint = PxColors.TextSecondary)
                }
            }

            SheetSectionCard(title = PxStr.changelogTitle) {
                ChangelogItem("v0.8.0", "Perpanjangan tempo + opsi bunga pokok, kartu + tombol tambah & perpanjang tempo, menu cepat FAB, dialog tentang app.")
                HorizontalDivider(color = PxColors.Divider)
                ChangelogItem("v0.7.0", "Kartu bento 2-kolom tanpa nomor transaksi, kontras sheet/form, tombol bayar bunga saja, perpanjang jatuh tempo.")
                HorizontalDivider(color = PxColors.Divider)
                ChangelogItem("v0.6.0 - v0.6.1", "Nominal cicilan mulai 0, pilihan bank SeaBank & DANA (+ tambah bank), bukti transfer lokal, urut default terbaru.")
                HorizontalDivider(color = PxColors.Divider)
                ChangelogItem("v0.4.0 - v0.5.0", "Font Plus Jakarta Sans & JetBrains Mono, ikon stroke seragam, animasi, rincian sisa bunga & pokok.")
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun ChangelogItem(version: String, summary: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = version,
            color = PxColors.TextPrimary,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = PxFonts.Mono
        )
        Text(
            text = summary,
            color = PxColors.TextSecondary,
            fontSize = 12.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopupDebtSheet(
    debt: DebtDto,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (TopupDebtRequest) -> Unit
) {
    var amount by remember(debt) { mutableStateOf("") }
    var addInterest by remember(debt) { mutableStateOf(debt.interestType == "flat_percentage" && debt.interestRate > 0.0) }
    var rateStr by remember(debt) {
        mutableStateOf(
            if (debt.interestRate > 0.0) {
                if (debt.interestRate % 1.0 == 0.0) debt.interestRate.toLong().toString()
                else debt.interestRate.toString()
            } else "10"
        )
    }
    var notes by remember { mutableStateOf("") }
    var confirmTopup by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden }
    )
    val parsedAmt = Formatters.parsePositiveAmount(amount)
    val rateVal = if (addInterest) rateStr.toDoubleOrNull()?.coerceIn(0.0, 200.0) ?: 0.0 else 0.0
    val extraInt = Formatters.computeFlatInterest(parsedAmt ?: 0L, rateVal, 1)

    if (confirmTopup && parsedAmt != null) {
        AlertDialog(
            onDismissRequest = { confirmTopup = false },
            containerColor = PxColors.Surface,
            title = { Text(PxStr.topupDebt, color = PxColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "${debt.customerName} · +${Formatters.formatRp(parsedAmt + extraInt)}",
                    color = PxColors.TextSecondary,
                    fontSize = 13.5.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmTopup = false
                        onSubmit(
                            TopupDebtRequest(
                                amount = parsedAmt,
                                addInterest = addInterest,
                                extraRate = rateVal,
                                notes = notes.trim()
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PxColors.Primary,
                        contentColor = PxColors.OnPrimary
                    )
                ) { Text(PxStr.confirmProceed) }
            },
            dismissButton = {
                TextButton(onClick = { confirmTopup = false }) { Text(PxStr.cancel, color = PxColors.TextSecondary) }
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = PxColors.SheetBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = PxStr.topupDebt,
                        color = PxColors.TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${debt.customerName} · ${debt.number}",
                        color = PxColors.TextSecondary,
                        fontSize = 12.5.sp,
                        fontFamily = PxFonts.Mono
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(PxIcons.Close, contentDescription = PxStr.cancel, tint = PxColors.TextSecondary)
                }
            }

            SheetSectionCard(title = PxStr.sectionAmountInterest) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() } },
                    label = { Text(PxStr.topupAmountLabel) },
                    placeholder = { Text("0", fontSize = 14.sp, color = PxColors.TextMuted) },
                    singleLine = true,
                    visualTransformation = ThousandSeparatorTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = sheetFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = PxStr.topupApplyInterest,
                        color = PxColors.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Switch(
                        checked = addInterest,
                        onCheckedChange = { addInterest = it }
                    )
                }

                if (addInterest) {
                    OutlinedTextField(
                        value = rateStr,
                        onValueChange = { rateStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text(PxStr.interestRate) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = sheetFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (parsedAmt != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = PxColors.SurfaceElevated,
                        border = BorderStroke(1.dp, PxColors.Border)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            DetailRow(PxStr.topupAmountLabel, Formatters.formatRp(parsedAmt))
                            if (extraInt > 0L) {
                                SplitRow(PxStr.extraInterestPreview, extraInt, PxColors.Warning)
                            }
                            HorizontalDivider(color = PxColors.Divider)
                            DetailRow(
                                PxStr.totalReturn,
                                Formatters.formatRp(debt.remainingTotal + parsedAmt + extraInt),
                                bold = true
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(PxStr.notes) },
                    singleLine = true,
                    colors = sheetFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                onClick = { confirmTopup = true },
                enabled = !isBusy && parsedAmt != null,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PxColors.Primary,
                    contentColor = PxColors.OnPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(PxStr.save, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MergeDebtsSheet(
    anchorDebt: DebtDto,
    candidateDebts: List<DebtDto>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (MergeDebtsRequest) -> Unit
) {
    var selectedIds by remember(anchorDebt, candidateDebts) {
        val initial = candidateDebts.take(2).map { it.id }.toSet()
        mutableStateOf(initial)
    }
    var dueDate by remember(anchorDebt) { mutableStateOf(anchorDebt.dueDate.orEmpty()) }
    var notes by remember { mutableStateOf("") }
    var showDuePicker by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { it != SheetValue.Hidden }
    )

    if (showDuePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.isoToEpochMillis(dueDate) ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDuePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { dueDate = Formatters.epochMillisToIso(it) }
                    showDuePicker = false
                }) { Text(PxStr.save) }
            },
            dismissButton = {
                TextButton(onClick = { showDuePicker = false }) { Text(PxStr.cancel) }
            }
        ) { DatePicker(state = pickerState) }
    }

    val picked = candidateDebts.filter { it.id in selectedIds }
    val sumPrincipal = picked.sumOf { it.principalAmount }
    val sumInterest = picked.sumOf { it.interestAmount }
    val sumTotal = sumPrincipal + sumInterest

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = PxColors.SheetBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = PxStr.mergeDebtsTitle,
                        color = PxColors.TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = anchorDebt.customerName,
                        color = PxColors.TextSecondary,
                        fontSize = 13.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(PxIcons.Close, contentDescription = PxStr.cancel, tint = PxColors.TextSecondary)
                }
            }

            SheetSectionCard(title = PxStr.mergePickHint) {
                candidateDebts.forEach { d ->
                    val checked = d.id in selectedIds
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedIds = if (checked) selectedIds - d.id else selectedIds + d.id
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = PxColors.SurfaceElevated,
                        border = BorderStroke(1.dp, if (checked) PxColors.Primary else PxColors.Border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    selectedIds = if (checked) selectedIds - d.id else selectedIds + d.id
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${d.number} · ${Formatters.formatDateId(d.transactionDate)}",
                                    color = PxColors.TextPrimary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = PxFonts.Mono
                                )
                                Text(
                                    text = "Pokok ${Formatters.formatRp(d.principalAmount)} · Bunga ${Formatters.formatRp(d.interestAmount)}",
                                    color = PxColors.TextMuted,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                }
            }

            SheetSectionCard(title = PxStr.sectionSchedule) {
                PxDateField(
                    label = PxStr.dueDate,
                    value = dueDate,
                    onClick = { showDuePicker = true },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(PxStr.notes) },
                    singleLine = true,
                    colors = sheetFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = PxColors.Surface,
                border = BorderStroke(1.dp, PxColors.Border)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = PxStr.mergeResultLabel,
                        color = PxColors.TextMuted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    DetailRow(PxStr.principalAmount, Formatters.formatRp(sumPrincipal))
                    DetailRow(PxStr.interestLabel, Formatters.formatRp(sumInterest))
                    HorizontalDivider(color = PxColors.Divider)
                    DetailRow("Total", Formatters.formatRp(sumTotal), bold = true)
                }
            }

            Button(
                onClick = {
                    onSubmit(
                        MergeDebtsRequest(
                            sourceIds = selectedIds.toList(),
                            dueDate = dueDate.trim().ifBlank { null },
                            notes = notes.trim()
                        )
                    )
                },
                enabled = !isBusy && selectedIds.size >= 2,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PxColors.Primary,
                    contentColor = PxColors.OnPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(PxStr.mergeDebtsLabel, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
