package com.pratamax.pxledger.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.pratamax.pxledger.data.UpdateCustomerRequest
import com.pratamax.pxledger.data.UpdateDebtRequest
import com.pratamax.pxledger.ui.theme.PxColors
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
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onPay: () -> Unit,
    onRemindWa: () -> Unit,
    onDeleteDebt: () -> Unit,
    onDeletePayment: (PaymentDto) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PxColors.SheetBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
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
                        fontFamily = FontFamily.Monospace
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = PxStr.editDebt, tint = PxColors.TextSecondary)
                }
                IconButton(onClick = onDeleteDebt) {
                    Icon(Icons.Filled.Delete, contentDescription = PxStr.delete, tint = PxColors.Destructive)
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
                        DetailRow("${PxStr.interestFlat} (${debt.interestRate}%)", Formatters.formatRp(debt.interestAmount))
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                    Button(
                        onClick = onPay,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PxColors.Primary,
                            contentColor = PxColors.OnPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(PxIcons.Wallet, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(PxStr.recordPayment, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                    }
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
                                        fontFamily = FontFamily.Monospace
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
                                        imageVector = Icons.Filled.Delete,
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
            fontFamily = if (value.startsWith("Rp")) FontFamily.Monospace else FontFamily.Default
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
            fontFamily = FontFamily.Monospace
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtFormSheet(
    editing: DebtDto?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onCreate: (CreateDebtRequest) -> Unit,
    onUpdate: (Long, UpdateDebtRequest) -> Unit
) {
    var name by remember(editing) { mutableStateOf(editing?.customerName.orEmpty()) }
    var phone by remember(editing) { mutableStateOf(editing?.customerPhone.orEmpty()) }
    var principal by remember(editing) { mutableStateOf(editing?.principalAmount?.toString().orEmpty()) }
    var interestType by remember(editing) { mutableStateOf(editing?.interestType ?: "none") }
    val initialPreset = remember(editing) {
        when {
            editing == null || editing.interestType != "flat_percentage" -> "10"
            editing.interestRate == 10.0 -> "10"
            editing.interestRate == 20.0 -> "20"
            else -> "custom"
        }
    }
    var interestPreset by remember(editing) { mutableStateOf(initialPreset) }
    var interestDropdownExpanded by remember { mutableStateOf(false) }
    var interestRate by remember(editing) {
        mutableStateOf(
            when {
                editing != null && editing.interestType == "flat_percentage" && editing.interestRate > 0.0 -> {
                    if (editing.interestRate % 1.0 == 0.0) editing.interestRate.toLong().toString()
                    else editing.interestRate.toString()
                }
                else -> "10"
            }
        )
    }
    var txDate by remember(editing) { mutableStateOf(editing?.transactionDate ?: Formatters.todayIso()) }
    var dueDate by remember(editing) { mutableStateOf(editing?.dueDate.orEmpty()) }
    var notes by remember(editing) { mutableStateOf(editing?.notes.orEmpty()) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PxColors.SheetBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (editing == null) PxStr.addDebt else PxStr.editDebt,
                color = PxColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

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
                value = principal,
                onValueChange = { principal = it.filter { ch -> ch.isDigit() } },
                label = { Text(PxStr.principalAmount) },
                singleLine = true,
                visualTransformation = ThousandSeparatorTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = sheetFieldColors(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("none" to PxStr.interestNone, "flat_percentage" to PxStr.interestFlat).forEach { (type, label) ->
                    val selected = interestType == type
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                interestType = type
                                if (type == "flat_percentage" && interestPreset != "custom" && interestRate.isBlank()) {
                                    interestRate = interestPreset
                                }
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) PxColors.Primary else PxColors.SurfaceElevated,
                        border = BorderStroke(1.dp, if (selected) PxColors.Primary else PxColors.Border)
                    ) {
                        Text(
                            text = label,
                            color = if (selected) PxColors.OnPrimary else PxColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            if (interestType == "flat_percentage") {
                val selectedLabel = when (interestPreset) {
                    "10" -> "10%"
                    "20" -> "20%"
                    else -> PxStr.interestCustom
                }
                ExposedDropdownMenuBox(
                    expanded = interestDropdownExpanded,
                    onExpandedChange = { interestDropdownExpanded = !interestDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(PxStr.interestSelect) },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = interestDropdownExpanded)
                        },
                        colors = sheetFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = interestDropdownExpanded,
                        onDismissRequest = { interestDropdownExpanded = false },
                        containerColor = PxColors.SurfaceElevated
                    ) {
                        listOf(
                            "10" to "10%",
                            "20" to "20%",
                            "custom" to PxStr.interestCustom
                        ).forEach { (key, label) ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = label,
                                        color = PxColors.TextPrimary,
                                        fontWeight = if (interestPreset == key) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    interestPreset = key
                                    if (key != "custom") {
                                        interestRate = key
                                    } else if (interestRate == "10" || interestRate == "20") {
                                        interestRate = ""
                                    }
                                    interestDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                if (interestPreset == "custom") {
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
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = txDate,
                    onValueChange = { txDate = it },
                    label = { Text(PxStr.transactionDate.substringBefore(" (")) },
                    singleLine = true,
                    colors = sheetFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text(PxStr.dueDate.substringBefore(" (")) },
                    placeholder = { Text("YYYY-MM-DD", fontSize = 12.sp) },
                    singleLine = true,
                    colors = sheetFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                )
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

            Spacer(modifier = Modifier.height(4.dp))

            val amountVal = Formatters.parsePositiveAmount(principal)
            Button(
                onClick = {
                    val amt = amountVal ?: return@Button
                    val rateVal = if (interestType == "flat_percentage") interestRate.toDoubleOrNull() ?: 0.0 else 0.0
                    if (editing == null) {
                        onCreate(
                            CreateDebtRequest(
                                customerName = name.trim(),
                                customerPhone = phone.trim(),
                                principalAmount = amt,
                                interestType = interestType,
                                interestRate = rateVal,
                                transactionDate = txDate.trim().ifBlank { null },
                                dueDate = dueDate.trim().ifBlank { null },
                                notes = notes.trim()
                            )
                        )
                    } else {
                        onUpdate(
                            editing.id,
                            UpdateDebtRequest(
                                customerName = name.trim(),
                                customerPhone = phone.trim(),
                                principalAmount = amt,
                                interestType = interestType,
                                interestRate = rateVal,
                                transactionDate = txDate.trim().ifBlank { null },
                                dueDate = dueDate.trim().ifBlank { null },
                                notes = notes.trim()
                            )
                        )
                    }
                },
                enabled = !isBusy && name.isNotBlank() && amountVal != null,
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
fun PaySheet(
    debt: DebtDto,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (CreatePaymentRequest) -> Unit
) {
    var amount by remember(debt) { mutableStateOf(debt.remainingTotal.toString()) }
    var method by remember { mutableStateOf("cash") }
    var date by remember { mutableStateOf(Formatters.todayIso()) }
    var notes by remember { mutableStateOf("") }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PxColors.SheetBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = PxStr.recordPayment,
                color = PxColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${debt.customerName} · Sisa ${Formatters.formatRp(debt.remainingTotal)}",
                color = PxColors.TextSecondary,
                fontSize = 12.5.sp
            )

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { ch -> ch.isDigit() } },
                label = { Text(PxStr.paymentAmount) },
                singleLine = true,
                visualTransformation = ThousandSeparatorTransformation,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = sheetFieldColors(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )

            val parsedAmount = Formatters.parsePositiveAmount(amount)
            val remInterest = Formatters.remainingInterest(debt)
            val remPrincipal = Formatters.remainingPrincipal(debt)
            if (parsedAmount != null) {
                val split = Formatters.splitPayment(parsedAmount, remInterest, remPrincipal)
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
                        Text(
                            text = PxStr.payBreakdown,
                            color = PxColors.TextMuted,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        SplitRow(PxStr.toInterest, split.interestPart, PxColors.Warning)
                        SplitRow(PxStr.toPrincipal, split.principalPart, PxColors.Primary)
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
                        Text(
                            text = label,
                            color = if (selected) PxColors.OnPrimary else PxColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text(PxStr.transactionDate.substringBefore(" (")) },
                singleLine = true,
                colors = sheetFieldColors(),
                shape = RoundedCornerShape(10.dp),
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onSubmit(
                            CreatePaymentRequest(
                                payFull = true,
                                paymentDate = date.trim().ifBlank { null },
                                paymentMethod = method,
                                notes = notes.trim()
                            )
                        )
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PxColors.RunningGreen),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Text(PxStr.payFull, color = PxColors.RunningGreen, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = {
                        val amt = parsedAmount ?: return@Button
                        onSubmit(
                            CreatePaymentRequest(
                                amount = amt,
                                payFull = false,
                                paymentDate = date.trim().ifBlank { null },
                                paymentMethod = method,
                                notes = notes.trim()
                            )
                        )
                    },
                    enabled = !isBusy && parsedAmount != null,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PxColors.Primary,
                        contentColor = PxColors.OnPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Text(PxStr.save, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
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

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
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
            Text(
                text = customer.name,
                color = PxColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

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
