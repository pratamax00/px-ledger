package com.pratamax.pxledger.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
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
import com.pratamax.pxledger.ui.theme.PxFonts
import com.pratamax.pxledger.ui.theme.PxStr

enum class DebtFilter { ACTIVE, OVERDUE, SOON, PAID, ARCHIVED, ALL }
enum class DebtSortField { RECENT, NAME, DUE, AMOUNT }
enum class DebtViewMode { BY_DEBT, BY_PERSON }

@Composable
fun DebtsScreen(
    dashboard: DashboardPayload?,
    onOpenDetail: (DebtDto) -> Unit,
    onQuickPay: (DebtDto) -> Unit,
    onQuickPayFull: (DebtDto) -> Unit,
    onExtendDue: (DebtDto) -> Unit,
    onRemindWa: (DebtDto) -> Unit,
    onAddDebt: () -> Unit,
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf(DebtFilter.ACTIVE) }
    var sortField by remember { mutableStateOf(DebtSortField.RECENT) }
    var sortAsc by remember { mutableStateOf(false) }
    var viewMode by remember { mutableStateOf(DebtViewMode.BY_DEBT) }
    var filtersExpanded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val summary = dashboard?.summary
    val dueSoonDays = summary?.dueSoonDays ?: 3

    val filteredDebts = remember(dashboard, filter, sortField, sortAsc, query, dueSoonDays) {
        val all = dashboard?.debts.orEmpty()
        val q = query.trim().lowercase()
        val byStatus = all.filter { d ->
            when (filter) {
                DebtFilter.ACTIVE -> d.status == "active"
                DebtFilter.OVERDUE -> {
                    if (d.status != "active") false
                    else (Formatters.dueDiffDays(d.dueDate) ?: 0L) < 0L
                }
                DebtFilter.SOON -> {
                    if (d.status != "active") false
                    else {
                        val diff = Formatters.dueDiffDays(d.dueDate)
                        diff != null && diff >= 0L && diff <= dueSoonDays
                    }
                }
                DebtFilter.PAID -> d.status == "paid"
                DebtFilter.ARCHIVED -> d.status == "archived"
                DebtFilter.ALL -> d.status != "archived"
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
        when (sortField) {
            DebtSortField.DUE -> {
                if (sortAsc) {
                    byQuery.sortedWith(
                        compareBy<DebtDto> { it.status == "paid" }
                            .thenBy { Formatters.dueDiffDays(it.dueDate) ?: Long.MAX_VALUE }
                            .thenByDescending { it.remainingTotal }
                    )
                } else {
                    byQuery.sortedWith(
                        compareBy<DebtDto> { it.status == "paid" }
                            .thenByDescending { Formatters.dueDiffDays(it.dueDate) ?: Long.MIN_VALUE }
                            .thenByDescending { it.remainingTotal }
                    )
                }
            }
            DebtSortField.AMOUNT -> if (sortAsc) byQuery.sortedBy { it.remainingTotal } else byQuery.sortedByDescending { it.remainingTotal }
            DebtSortField.RECENT -> if (sortAsc) byQuery.sortedBy { it.id } else byQuery.sortedByDescending { it.id }
            DebtSortField.NAME -> if (sortAsc) byQuery.sortedBy { it.customerName.lowercase() } else byQuery.sortedByDescending { it.customerName.lowercase() }
        }
    }

    val groupedPeople = remember(filteredDebts, sortField, sortAsc) {
        val groups = filteredDebts.groupBy { it.customerId }.values.toList()
        when (sortField) {
            DebtSortField.NAME -> if (sortAsc) groups.sortedBy { it.first().customerName.lowercase() } else groups.sortedByDescending { it.first().customerName.lowercase() }
            DebtSortField.AMOUNT -> if (sortAsc) groups.sortedBy { list -> list.sumOf { it.remainingTotal } } else groups.sortedByDescending { list -> list.sumOf { it.remainingTotal } }
            DebtSortField.DUE -> if (sortAsc) {
                groups.sortedBy { list -> list.minOf { Formatters.dueDiffDays(it.dueDate) ?: Long.MAX_VALUE } }
            } else {
                groups.sortedByDescending { list -> list.maxOf { Formatters.dueDiffDays(it.dueDate) ?: Long.MIN_VALUE } }
            }
            DebtSortField.RECENT -> if (sortAsc) groups.sortedBy { list -> list.minOf { it.id } } else groups.sortedByDescending { list -> list.maxOf { it.id } }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (summary != null) {
            item(key = "summary") {
                SummaryCard(
                    summary = summary,
                    filter = filter,
                    onSelectFilter = { next ->
                        filter = if (filter == next) DebtFilter.ACTIVE else next
                    },
                    onAddDebt = onAddDebt
                )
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
                            imageVector = PxIcons.Search,
                            contentDescription = null,
                            tint = PxColors.TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = PxIcons.Close,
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

                // Baris ringkas: tombol expandable "Filter & Urutkan" + indikator sort aktif
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (filtersExpanded) PxColors.Primary else PxColors.Surface,
                        border = BorderStroke(1.dp, if (filtersExpanded) PxColors.Primary else PxColors.Border),
                        modifier = Modifier.clickable { filtersExpanded = !filtersExpanded }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = PxIcons.Sort,
                                contentDescription = null,
                                tint = if (filtersExpanded) PxColors.OnPrimary else PxColors.TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (filtersExpanded) "${PxStr.filterToggleLabel} · ${PxStr.hideActions}" else PxStr.filterToggleLabel,
                                color = if (filtersExpanded) PxColors.OnPrimary else PxColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    val arrow = if (sortAsc) "↑" else "↓"
                    val activeSortLabel = when (sortField) {
                        DebtSortField.RECENT -> "${PxStr.sortRecent} $arrow"
                        DebtSortField.NAME -> if (sortAsc) PxStr.sortNameAsc else PxStr.sortNameDesc
                        DebtSortField.DUE -> "${PxStr.sortDue} $arrow"
                        DebtSortField.AMOUNT -> "${PxStr.sortAmount} $arrow"
                    }
                    Text(
                        text = activeSortLabel,
                        color = PxColors.TextMuted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                AnimatedVisibility(visible = filtersExpanded) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = PxColors.Surface,
                        border = BorderStroke(1.dp, PxColors.Border)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChipItem(PxStr.filterActive, filter == DebtFilter.ACTIVE) { filter = DebtFilter.ACTIVE }
                                FilterChipItem(PxStr.overdueLabel, filter == DebtFilter.OVERDUE) { filter = DebtFilter.OVERDUE }
                                FilterChipItem(PxStr.dueSoonLabel, filter == DebtFilter.SOON) { filter = DebtFilter.SOON }
                                FilterChipItem(PxStr.filterPaid, filter == DebtFilter.PAID) { filter = DebtFilter.PAID }
                                FilterChipItem(PxStr.filterArchived, filter == DebtFilter.ARCHIVED) { filter = DebtFilter.ARCHIVED }
                                FilterChipItem(PxStr.filterAll, filter == DebtFilter.ALL) { filter = DebtFilter.ALL }
                            }

                            Text(
                                text = PxStr.sortSectionLabel,
                                color = PxColors.TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    DebtSortField.RECENT to PxStr.sortRecent,
                                    DebtSortField.NAME to PxStr.customerName.substringBefore(" "),
                                    DebtSortField.DUE to PxStr.dueDateShort,
                                    DebtSortField.AMOUNT to PxStr.sortAmount
                                ).forEach { (field, baseLabel) ->
                                    val selected = sortField == field
                                    val chipLabel = if (selected) {
                                        if (field == DebtSortField.NAME) {
                                            if (sortAsc) PxStr.sortNameAsc else PxStr.sortNameDesc
                                        } else {
                                            "$baseLabel ${if (sortAsc) "↑" else "↓"}"
                                        }
                                    } else {
                                        if (field == DebtSortField.NAME) PxStr.sortNameAsc else baseLabel
                                    }
                                    FilterChipItem(chipLabel, selected) {
                                        if (sortField == field) {
                                            sortAsc = !sortAsc
                                        } else {
                                            sortField = field
                                            sortAsc = (field == DebtSortField.NAME || field == DebtSortField.DUE)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Segmented mode: Per Hutang | Per Orang
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        DebtViewMode.BY_DEBT to PxStr.viewByDebt,
                        DebtViewMode.BY_PERSON to PxStr.viewByPerson
                    ).forEach { (mode, label) ->
                        val active = viewMode == mode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewMode = mode },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) PxColors.Primary else PxColors.Surface,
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
            }
        }

        if (filteredDebts.isEmpty()) {
            item(key = "empty") {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + scaleIn(initialScale = 0.96f)
                ) {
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
            }
        } else if (viewMode == DebtViewMode.BY_DEBT) {
            items(filteredDebts, key = { it.id }) { debt ->
                DebtCard(
                    debt = debt,
                    dueSoonDays = dueSoonDays,
                    onClick = { onOpenDetail(debt) },
                    onQuickPay = { onQuickPay(debt) },
                    onQuickPayFull = { onQuickPayFull(debt) },
                    onExtendDue = { onExtendDue(debt) },
                    onRemindWa = { onRemindWa(debt) },
                    modifier = Modifier.animateItem()
                )
            }
        } else {
            items(groupedPeople, key = { it.first().customerId }) { debtsOfPerson ->
                PersonDebtGroupCard(
                    debts = debtsOfPerson,
                    dueSoonDays = dueSoonDays,
                    onOpenDetail = onOpenDetail,
                    onQuickPay = onQuickPay,
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

@Composable
private fun SummaryCard(
    summary: SummaryDto,
    filter: DebtFilter,
    onSelectFilter: (DebtFilter) -> Unit,
    onAddDebt: () -> Unit
) {
    val ratioTarget = if (summary.totalLent > 0L) {
        (summary.totalPaid.toFloat() / summary.totalLent.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val ratio by animateFloatAsState(targetValue = ratioTarget, label = "summaryRatio")

    val unpaidPrincipal = (summary.principalLent - summary.principalPaid).coerceAtLeast(0L)
    val unpaidInterest = (summary.interestLent - summary.interestPaid).coerceAtLeast(0L)
    val totalTransactions = summary.activeCount + summary.paidCount

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(18.dp),
        color = PxColors.Surface,
        border = BorderStroke(1.dp, PxColors.Border)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ── HERO: satu titik fokus utama (Total Sisa + jumlah transaksi) ──
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = PxColors.Primary.copy(alpha = 0.06f),
                border = BorderStroke(1.dp, PxColors.Primary.copy(alpha = 0.22f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = PxStr.remainingTitle,
                            color = PxColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = PxColors.Primary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "$totalTransactions ${PxStr.summaryTransactionUnit}",
                                color = PxColors.Primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = Formatters.formatRp(summary.totalRemaining),
                        color = PxColors.TextPrimary,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = PxFonts.Mono,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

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
                            fontFamily = PxFonts.Mono
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${PxStr.summaryAllTransactions}: ${Formatters.formatRp(summary.totalLent)}",
                        color = PxColors.TextMuted,
                        fontSize = 11.5.sp,
                        fontFamily = PxFonts.Mono
                    )
                }
            }

            // ── BENTO ASIMETRIS: Belum Dibayar (lebar) | Sudah Dibayar (sempit) ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryAmountBlock(
                    title = PxStr.summaryUnpaid,
                    total = summary.totalRemaining,
                    principal = unpaidPrincipal,
                    interest = unpaidInterest,
                    accent = PxColors.Destructive,
                    totalColor = PxColors.TextPrimary,
                    modifier = Modifier.weight(1.35f)
                )
                SummaryAmountBlock(
                    title = PxStr.summaryPaid,
                    total = summary.totalPaid,
                    principal = summary.principalPaid,
                    interest = summary.interestPaid,
                    accent = PxColors.RunningGreen,
                    totalColor = PxColors.RunningGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            // ── STATUS BENTO ASIMETRIS: Aktif (lebar) + Telat, lalu Segera + Lunas (lebar) ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatPill(
                    label = PxStr.activeLabel,
                    count = summary.activeCount,
                    valueColor = PxColors.TextPrimary,
                    selected = filter == DebtFilter.ACTIVE,
                    onClick = { onSelectFilter(DebtFilter.ACTIVE) },
                    modifier = Modifier.weight(1.6f)
                )
                StatPill(
                    label = PxStr.overdueLabel,
                    count = summary.overdueCount,
                    valueColor = PxColors.Destructive,
                    selected = filter == DebtFilter.OVERDUE,
                    onClick = { onSelectFilter(DebtFilter.OVERDUE) },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatPill(
                    label = PxStr.dueSoonLabel,
                    count = summary.dueSoonCount,
                    valueColor = PxColors.Warning,
                    selected = filter == DebtFilter.SOON,
                    onClick = { onSelectFilter(DebtFilter.SOON) },
                    modifier = Modifier.weight(1f)
                )
                StatPill(
                    label = PxStr.filterPaid,
                    count = summary.paidCount,
                    valueColor = PxColors.RunningGreen,
                    selected = filter == DebtFilter.PAID,
                    onClick = { onSelectFilter(DebtFilter.PAID) },
                    modifier = Modifier.weight(1.6f)
                )
            }

            Button(
                onClick = onAddDebt,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PxColors.Primary,
                    contentColor = PxColors.OnPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Icon(
                    imageVector = PxIcons.Plus,
                    contentDescription = PxStr.addDebt,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = PxStr.addDebt,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun SummaryAmountBlock(
    title: String,
    total: Long,
    principal: Long,
    interest: Long,
    accent: Color,
    totalColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = PxColors.SurfaceElevated,
        border = BorderStroke(1.dp, PxColors.Border)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = title,
                color = PxColors.TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = Formatters.formatRp(total),
                color = totalColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = PxFonts.Mono,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            HorizontalDivider(color = PxColors.Divider)
            SummaryPartRow(
                label = PxStr.principalShortLabel,
                amount = principal,
                color = accent
            )
            SummaryPartRow(
                label = PxStr.interestLabel,
                amount = interest,
                color = accent
            )
        }
    }
}

@Composable
private fun SummaryPartRow(label: String, amount: Long, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = PxColors.TextMuted,
            fontSize = 10.5.sp
        )
        Text(
            text = Formatters.formatRp(amount),
            color = if (amount > 0L) color else PxColors.TextMuted,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = PxFonts.Mono,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StatPill(
    label: String,
    count: Int,
    valueColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) valueColor.copy(alpha = 0.18f) else PxColors.SurfaceElevated,
        label = "statPillBg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) valueColor.copy(alpha = 0.55f) else PxColors.Border,
        label = "statPillBorder"
    )
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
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
                fontFamily = PxFonts.Mono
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
    val bg by animateColorAsState(
        targetValue = if (selected) PxColors.Primary else PxColors.Surface,
        label = "chipBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) PxColors.OnPrimary else PxColors.TextSecondary,
        label = "chipFg"
    )
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.dp, if (selected) PxColors.Primary else PxColors.Border),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = fg,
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
    onQuickPayFull: () -> Unit,
    onExtendDue: () -> Unit,
    onRemindWa: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badge = Formatters.dueBadge(debt, dueSoonDays)
    val badgeColor = when (badge.tone) {
        DueTone.PAID -> PxColors.RunningGreen
        DueTone.OVERDUE -> PxColors.Destructive
        DueTone.SOON -> PxColors.Warning
        DueTone.NORMAL -> PxColors.TextSecondary
        DueTone.NONE -> PxColors.TextMuted
    }
    val isPaid = debt.status == "paid"
    val progressTarget = if (debt.totalAmount > 0L) {
        (debt.paidTotal.toFloat() / debt.totalAmount.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val progress by animateFloatAsState(
        targetValue = if (isPaid) 1f else progressTarget,
        label = "debtProgress"
    )
    var showMoreActions by remember(debt.id) { mutableStateOf(false) }

    val paidPrincipal = debt.payments.sumOf { it.principalAmount }
    val paidInterest = debt.payments.sumOf { it.interestAmount }
    val remPrincipal = (debt.principalAmount - paidPrincipal).coerceAtLeast(0L)
    val remInterest = (debt.interestAmount - paidInterest).coerceAtLeast(0L)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = PxColors.Surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (badge.tone == DueTone.OVERDUE) PxColors.Destructive.copy(alpha = 0.5f) else PxColors.Border
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Avatar + Nama + Badge Status
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PxColors.SurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = Formatters.initials(debt.customerName),
                        color = PxColors.TextPrimary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = debt.customerName,
                        color = PxColors.TextPrimary,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (debt.notes.isNotBlank()) {
                        Text(
                            text = debt.notes.lineSequence().firstOrNull().orEmpty(),
                            color = PxColors.TextMuted,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = badge.label,
                        color = badgeColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(11.dp))

            // Bento asimetris: Sisa (hero, lebar) | Terbayar (sempit)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1.65f),
                    shape = RoundedCornerShape(11.dp),
                    color = PxColors.Primary.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, PxColors.Primary.copy(alpha = 0.20f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(PxStr.remainingShort, color = PxColors.TextMuted, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (isPaid) PxStr.paidLabel else Formatters.formatRp(debt.remainingTotal),
                            color = if (isPaid) PxColors.RunningGreen else PxColors.TextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = PxFonts.Mono,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!isPaid) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "${PxStr.principalShortLabel} ${Formatters.formatRp(remPrincipal)}",
                                    color = PxColors.TextMuted,
                                    fontSize = 10.sp,
                                    fontFamily = PxFonts.Mono,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${PxStr.interestLabel} ${Formatters.formatRp(remInterest)}",
                                color = PxColors.TextMuted,
                                fontSize = 10.sp,
                                fontFamily = PxFonts.Mono,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(11.dp),
                    color = PxColors.SurfaceElevated
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(PxStr.paidLabel, color = PxColors.TextMuted, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = Formatters.formatRp(debt.paidTotal),
                            color = PxColors.RunningGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = PxFonts.Mono,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            color = PxColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = PxFonts.Mono
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bento asimetris tanggal: Tempo (lebar, fokus) | Pinjam (sempit)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1.35f),
                    shape = RoundedCornerShape(9.dp),
                    color = if (badge.tone == DueTone.OVERDUE) PxColors.Destructive.copy(alpha = 0.09f) else PxColors.SurfaceElevated
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                        Text(PxStr.dueDateShort, color = PxColors.TextMuted, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (debt.dueDate.isNullOrBlank()) PxStr.noDueDate else Formatters.formatDateId(debt.dueDate),
                            color = if (badge.tone == DueTone.OVERDUE) PxColors.Destructive else PxColors.TextPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp),
                    color = PxColors.SurfaceElevated
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                        Text(PxStr.loanDateShort, color = PxColors.TextMuted, fontSize = 10.5.sp)
                        Text(
                            text = Formatters.formatDateId(debt.transactionDate),
                            color = PxColors.TextSecondary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(9.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (isPaid) PxColors.RunningGreen else PxColors.Primary,
                trackColor = PxColors.SurfaceElevated
            )

            if (!isPaid) {
                Spacer(modifier = Modifier.height(12.dp))

                // Baris utama: Catat Cicilan + tombol toggle aksi nyamping (bisa di-hide)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onQuickPay,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PxColors.Primary,
                            contentColor = PxColors.OnPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Icon(
                            imageVector = PxIcons.Wallet,
                            contentDescription = PxStr.recordPayment,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(PxStr.recordPayment, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = { showMoreActions = !showMoreActions },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (showMoreActions) PxColors.Primary else PxColors.Border),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = PxColors.SurfaceElevated,
                            contentColor = if (showMoreActions) PxColors.Primary else PxColors.TextSecondary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(42.dp)
                    ) {
                        Text(
                            text = if (showMoreActions) PxStr.hideActions else PxStr.moreActions,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Panel aksi nyamping (horizontal scroll, tersembunyi secara default)
                AnimatedVisibility(visible = showMoreActions) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onQuickPayFull,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, PxColors.RunningGreen.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = PxColors.RunningGreen.copy(alpha = 0.10f),
                                contentColor = PxColors.RunningGreen
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(38.dp)
                        ) {
                            Text(PxStr.payFull, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = onExtendDue,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, PxColors.Border),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = PxColors.SurfaceElevated,
                                contentColor = PxColors.TextPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(38.dp)
                        ) {
                            Text(PxStr.extendDue, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }

                        if (debt.customerPhone.isNotBlank()) {
                            OutlinedButton(
                                onClick = onRemindWa,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, PxColors.RunningGreen.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = PxColors.SurfaceElevated,
                                    contentColor = PxColors.RunningGreen
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Icon(
                                    imageVector = PxIcons.Chat,
                                    contentDescription = PxStr.remindWa,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("WA", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonDebtGroupCard(
    debts: List<DebtDto>,
    dueSoonDays: Int,
    onOpenDetail: (DebtDto) -> Unit,
    onQuickPay: (DebtDto) -> Unit,
    modifier: Modifier = Modifier
) {
    val first = debts.first()
    val totalRemaining = debts.sumOf { it.remainingTotal }
    val totalPaid = debts.sumOf { it.paidTotal }
    val activeCount = debts.count { it.status != "paid" }
    val latestLoanDate = debts.maxOfOrNull { it.transactionDate }.orEmpty()
    val nearestDueDebt = debts.filter { it.status != "paid" && !it.dueDate.isNullOrBlank() }
        .minByOrNull { Formatters.dueDiffDays(it.dueDate) ?: Long.MAX_VALUE }
    var expanded by remember(first.customerId) { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        color = PxColors.Surface,
        border = BorderStroke(1.dp, PxColors.Border)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PxColors.SurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = Formatters.initials(first.customerName),
                        color = PxColors.TextPrimary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = first.customerName,
                        color = PxColors.TextPrimary,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = PxStr.activeDebtsCount.replace("%d", activeCount.toString()),
                        color = PxColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Formatters.formatRp(totalRemaining),
                        color = if (totalRemaining > 0L) PxColors.TextPrimary else PxColors.RunningGreen,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = PxFonts.Mono
                    )
                    Text(
                        text = "${PxStr.paidLabel}: ${Formatters.formatRp(totalPaid)}",
                        color = PxColors.TextMuted,
                        fontSize = 11.sp,
                        fontFamily = PxFonts.Mono
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tanggal Pinjam & Jatuh Tempo Terdekat selalu terlihat jelas di kartu Per Orang
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp),
                    color = PxColors.SurfaceElevated
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                        Text(PxStr.loanDateShort, color = PxColors.TextMuted, fontSize = 10.5.sp)
                        Text(
                            text = Formatters.formatDateId(latestLoanDate),
                            color = PxColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp),
                    color = PxColors.SurfaceElevated
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                        Text(PxStr.dueDateShort, color = PxColors.TextMuted, fontSize = 10.5.sp)
                        val dueTxt = nearestDueDebt?.dueDate?.let { Formatters.formatDateId(it) } ?: PxStr.noDueDate
                        val isOverdue = nearestDueDebt?.dueDate?.let { (Formatters.dueDiffDays(it) ?: 0L) < 0L } == true
                        Text(
                            text = dueTxt,
                            color = if (isOverdue) PxColors.Destructive else PxColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    debts.forEach { d ->
                        val badge = Formatters.dueBadge(d, dueSoonDays)
                        val badgeColor = when (badge.tone) {
                            DueTone.PAID -> PxColors.RunningGreen
                            DueTone.OVERDUE -> PxColors.Destructive
                            DueTone.SOON -> PxColors.Warning
                            DueTone.NORMAL -> PxColors.TextSecondary
                            DueTone.NONE -> PxColors.TextMuted
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenDetail(d) },
                            shape = RoundedCornerShape(10.dp),
                            color = PxColors.SurfaceElevated,
                            border = BorderStroke(1.dp, PxColors.Border)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = Formatters.formatRp(d.remainingTotal),
                                        color = if (d.status == "paid") PxColors.RunningGreen else PxColors.TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = PxFonts.Mono
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = badgeColor.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = badge.label,
                                            color = badgeColor,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(PxStr.loanDateShort, color = PxColors.TextMuted, fontSize = 10.sp)
                                        Text(
                                            text = Formatters.formatDateId(d.transactionDate),
                                            color = PxColors.TextSecondary,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(PxStr.dueDateShort, color = PxColors.TextMuted, fontSize = 10.sp)
                                        Text(
                                            text = if (d.dueDate.isNullOrBlank()) PxStr.noDueDate else Formatters.formatDateId(d.dueDate),
                                            color = if (badge.tone == DueTone.OVERDUE) PxColors.Destructive else PxColors.TextSecondary,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    if (d.status != "paid") {
                                        OutlinedButton(
                                            onClick = { onQuickPay(d) },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Text(PxStr.recordPayment, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
