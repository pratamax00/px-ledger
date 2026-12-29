package com.pratamax.pxledger.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxledger.core.DueTone
import com.pratamax.pxledger.core.Formatters
import com.pratamax.pxledger.data.DashboardPayload
import com.pratamax.pxledger.data.DebtDto
import com.pratamax.pxledger.data.SummaryDto
import com.pratamax.pxledger.ui.components.PxIcons
import com.pratamax.pxledger.ui.theme.PxColors
import com.pratamax.pxledger.ui.theme.PxStr

enum class DebtFilter { ACTIVE, URGENT, PAID, ALL }
enum class DebtSort { DUE, AMOUNT, RECENT }

@Composable
fun DebtsScreen(
    dashboard: DashboardPayload?,
    onOpenDetail: (DebtDto) -> Unit,
    onQuickPay: (DebtDto) -> Unit,
    onRemindWa: (DebtDto) -> Unit,
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf(DebtFilter.ACTIVE) }
    var sort by remember { mutableStateOf(DebtSort.DUE) }
    var query by remember { mutableStateOf("") }

    val summary = dashboard?.summary
    val dueSoonDays = summary?.dueSoonDays ?: 3

    val filteredDebts = remember(dashboard, filter, sort, query, dueSoonDays) {
        val all = dashboard?.debts.orEmpty()
        val q = query.trim().lowercase()
        val byStatus = all.filter { d ->
            when (filter) {
                DebtFilter.ACTIVE -> d.status != "paid"
                DebtFilter.URGENT -> {
                    if (d.status == "paid") false
                    else {
                        val diff = Formatters.dueDiffDays(d.dueDate)
                        diff != null && diff <= dueSoonDays
                    }
                }
                DebtFilter.PAID -> d.status == "paid"
                DebtFilter.ALL -> true
            }
        }
        val byQuery = if (q.isEmpty()) byStatus else {
            byStatus.filter { d ->
                d.customerName.lowercase().contains(q) ||
                    d.number.lowercase().contains(q) ||
                    d.customerPhone.lowercase().contains(q) ||
                    d.notes.lowercase().contains(q)
            }
        }
        when (sort) {
            DebtSort.DUE -> byQuery.sortedWith(
                compareBy<DebtDto> { it.status == "paid" }
                    .thenBy { Formatters.dueDiffDays(it.dueDate) ?: Long.MAX_VALUE }
                    .thenByDescending { it.remainingTotal }
            )
            DebtSort.AMOUNT -> byQuery.sortedByDescending { it.remainingTotal }
            DebtSort.RECENT -> byQuery.sortedByDescending { it.id }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (summary != null) {
            item(key = "summary") {
                SummaryCard(summary = summary)
            }
        }

        item(key = "controls") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(PxStr.searchDebtsHint, fontSize = 13.sp, color = PxColors.TextMuted) },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = PxColors.TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = null,
                                    tint = PxColors.TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PxColors.Primary,
                        unfocusedBorderColor = PxColors.Border,
                        focusedContainerColor = PxColors.Surface,
                        unfocusedContainerColor = PxColors.Surface,
                        focusedTextColor = PxColors.TextPrimary,
                        unfocusedTextColor = PxColors.TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChipItem(PxStr.filterActive, filter == DebtFilter.ACTIVE) { filter = DebtFilter.ACTIVE }
                        FilterChipItem(PxStr.filterUrgent, filter == DebtFilter.URGENT) { filter = DebtFilter.URGENT }
                        FilterChipItem(PxStr.filterPaid, filter == DebtFilter.PAID) { filter = DebtFilter.PAID }
                        FilterChipItem(PxStr.filterAll, filter == DebtFilter.ALL) { filter = DebtFilter.ALL }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PxColors.SurfaceElevated,
                        border = BorderStroke(1.dp, PxColors.Border),
                        modifier = Modifier.clickable {
                            sort = when (sort) {
                                DebtSort.DUE -> DebtSort.AMOUNT
                                DebtSort.AMOUNT -> DebtSort.RECENT
                                DebtSort.RECENT -> DebtSort.DUE
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = PxIcons.Sort,
                                contentDescription = null,
                                tint = PxColors.TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = when (sort) {
                                    DebtSort.DUE -> "${PxStr.sortDue} \u2191"
                                    DebtSort.AMOUNT -> "${PxStr.sortAmount} \u2193"
                                    DebtSort.RECENT -> "${PxStr.sortRecent} \u2193"
                                },
                                color = PxColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        if (filteredDebts.isEmpty()) {
            item(key = "empty") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = PxStr.emptyDebts,
                        color = PxColors.TextMuted,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(filteredDebts, key = { it.id }) { debt ->
                DebtCard(
                    debt = debt,
                    dueSoonDays = dueSoonDays,
                    onClick = { onOpenDetail(debt) },
                    onQuickPay = { onQuickPay(debt) },
                    onRemindWa = { onRemindWa(debt) }
                )
            }
        }
    }
}

@Composable
private fun SummaryCard(summary: SummaryDto) {
    val ratio = if (summary.totalLent > 0L) {
        (summary.totalPaid.toFloat() / summary.totalLent.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = PxColors.Surface,
        border = BorderStroke(1.dp, PxColors.Border)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = PxStr.remainingTitle,
                color = PxColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = Formatters.formatRp(summary.totalRemaining),
                color = PxColors.TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = PxColors.RunningGreen,
                    trackColor = PxColors.SurfaceElevated
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${(ratio * 100).toInt()}%",
                    color = PxColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(PxStr.paidLabel, color = PxColors.TextMuted, fontSize = 11.sp)
                    Text(
                        text = Formatters.formatRp(summary.totalPaid),
                        color = PxColors.RunningGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(PxStr.lentLabel, color = PxColors.TextMuted, fontSize = 11.sp)
                    Text(
                        text = Formatters.formatRp(summary.totalLent),
                        color = PxColors.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatPill(PxStr.activeLabel, summary.activeCount, PxColors.TextPrimary, Modifier.weight(1f))
                StatPill(PxStr.overdueLabel, summary.overdueCount, PxColors.Destructive, Modifier.weight(1f))
                StatPill(PxStr.dueSoonLabel, summary.dueSoonCount, PxColors.Warning, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatPill(label: String, count: Int, valueColor: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = PxColors.SurfaceElevated
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                color = valueColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = label,
                color = PxColors.TextMuted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun FilterChipItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) PxColors.Primary else PxColors.Surface,
        border = BorderStroke(1.dp, if (selected) PxColors.Primary else PxColors.Border),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) PxColors.OnPrimary else PxColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun DebtCard(
    debt: DebtDto,
    dueSoonDays: Int,
    onClick: () -> Unit,
    onQuickPay: () -> Unit,
    onRemindWa: () -> Unit
) {
    val badge = Formatters.dueBadge(debt, dueSoonDays)
    val badgeColor = when (badge.tone) {
        DueTone.PAID -> PxColors.RunningGreen
        DueTone.OVERDUE -> PxColors.Destructive
        DueTone.SOON -> PxColors.Warning
        DueTone.NORMAL -> PxColors.TextSecondary
        DueTone.NONE -> PxColors.TextMuted
    }
    val progress = if (debt.totalAmount > 0L) {
        (debt.paidTotal.toFloat() / debt.totalAmount.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = PxColors.Surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (badge.tone == DueTone.OVERDUE) PxColors.Destructive.copy(alpha = 0.45f) else PxColors.Border
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(PxColors.SurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = Formatters.initials(debt.customerName),
                        color = PxColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = debt.customerName,
                        color = PxColors.TextPrimary,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${debt.number} · ${Formatters.formatDateId(debt.transactionDate)}",
                        color = PxColors.TextMuted,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = badge.label,
                        color = badgeColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column {
                Text(
                    text = if (debt.status == "paid") PxStr.paidLabel else Formatters.formatRp(debt.remainingTotal),
                    color = if (debt.status == "paid") PxColors.RunningGreen else PxColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "${Formatters.formatRp(debt.paidTotal)} / ${Formatters.formatRp(debt.totalAmount)}",
                    color = PxColors.TextMuted,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            if (debt.status != "paid") {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End)
                ) {
                        if (debt.customerPhone.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = PxColors.SurfaceElevated,
                                border = BorderStroke(1.dp, PxColors.Border),
                                modifier = Modifier.clickable(onClick = onRemindWa)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = PxIcons.Chat,
                                        contentDescription = PxStr.remindWa,
                                        tint = PxColors.RunningGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "WA",
                                        color = PxColors.TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = PxColors.Primary,
                            modifier = Modifier.clickable(onClick = onQuickPay)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = PxIcons.Wallet,
                                    contentDescription = PxStr.recordPayment,
                                    tint = PxColors.OnPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = PxStr.recordPayment,
                                    color = PxColors.OnPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

            if (debt.paidTotal > 0L && debt.status != "paid") {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = PxColors.RunningGreen,
                    trackColor = PxColors.SurfaceElevated
                )
            }
        }
    }
}