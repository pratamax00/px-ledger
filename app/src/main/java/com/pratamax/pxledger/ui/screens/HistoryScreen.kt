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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxledger.core.Formatters
import com.pratamax.pxledger.data.ActivityFeedItemDto
import com.pratamax.pxledger.data.DashboardPayload
import com.pratamax.pxledger.data.DebtDto
import com.pratamax.pxledger.ui.components.PxIcons
import com.pratamax.pxledger.ui.theme.PxColors
import com.pratamax.pxledger.ui.theme.PxFonts
import com.pratamax.pxledger.ui.theme.PxStr

/** Kelompok aktivitas yang bisa difilter di layar Riwayat. */
private enum class ActivityGroup(val labelId: String, val labelEn: String) {
    ALL("Semua", "All"),
    PAYMENT("Cicilan", "Payment"),
    DEBT("Hutang", "Debt"),
    CUSTOMER("Pelanggan", "Customer")
}

private fun ActivityFeedItemDto.group(): ActivityGroup = when {
    event.startsWith("payment") -> ActivityGroup.PAYMENT
    event.startsWith("receivable") -> ActivityGroup.DEBT
    event.startsWith("customer") -> ActivityGroup.CUSTOMER
    else -> ActivityGroup.ALL
}

private data class ActivityVisual(val label: String, val color: Color)

@Composable
private fun activityVisual(event: String): ActivityVisual = when (event) {
    "payment_recorded", "payment.created" -> ActivityVisual("Cicilan", PxColors.RunningGreen)
    "payment_deleted", "payment.cancelled" -> ActivityVisual("Batal Bayar", PxColors.Destructive)
    "receivable_created", "receivable.created" -> ActivityVisual("Tambah", PxColors.Primary)
    "receivable_updated", "receivable.updated" -> ActivityVisual("Edit", PxColors.Warning)
    "receivable_extended", "receivable.extended" -> ActivityVisual("Perpanjang", PxColors.Warning)
    "receivable_merged" -> ActivityVisual("Gabung", PxColors.Primary)
    "receivable_archived" -> ActivityVisual("Arsip", PxColors.TextSecondary)
    "receivable_deleted" -> ActivityVisual("Hapus", PxColors.Destructive)
    "receivable_topup", "receivable.topup" -> ActivityVisual("Topup", PxColors.Primary)
    "receivable.activated", "receivable_activated" -> ActivityVisual("Aktif", PxColors.Primary)
    "customer_created", "customer.created" -> ActivityVisual("Pelanggan", PxColors.Primary)
    "customer_updated", "customer.updated" -> ActivityVisual("Edit Pelanggan", PxColors.Warning)
    "customer_deleted", "customer.deleted" -> ActivityVisual("Hapus Pelanggan", PxColors.Destructive)
    else -> ActivityVisual("Aktivitas", PxColors.TextSecondary)
}

@Composable
fun HistoryScreen(
    dashboard: DashboardPayload?,
    activity: List<ActivityFeedItemDto> = emptyList(),
    onOpenDebt: (DebtDto) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeGroup by remember { mutableStateOf(ActivityGroup.ALL) }

    val filtered = remember(activity, activeGroup) {
        val base = activity.sortedWith(
            compareByDescending<ActivityFeedItemDto> { it.createdAt }.thenByDescending { it.id }
        )
        when (activeGroup) {
            ActivityGroup.ALL -> base
            else -> base.filter { it.group() == activeGroup }
        }
    }

    val debtsById = remember(dashboard) {
        dashboard?.debts.orEmpty().associateBy { it.id }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = PxStr.historyTitle,
                    color = PxColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${filtered.size}",
                    color = PxColors.TextMuted,
                    fontSize = 12.5.sp,
                    fontFamily = PxFonts.Mono
                )
            }
        }

        item(key = "groups") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActivityGroup.values().forEach { g ->
                    val selected = g == activeGroup
                    Surface(
                        modifier = Modifier.clickable { activeGroup = g },
                        shape = RoundedCornerShape(99.dp),
                        color = if (selected) PxColors.Primary else PxColors.Surface,
                        border = BorderStroke(1.dp, if (selected) PxColors.Primary else PxColors.Border)
                    ) {
                        Text(
                            text = g.labelId,
                            color = if (selected) PxColors.OnPrimary else PxColors.TextSecondary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "empty") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = PxStr.historyEmpty,
                        color = PxColors.TextMuted,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                val visual = activityVisual(item.event)
                val targetDebt = item.receivableId?.let { debtsById[it] }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (targetDebt != null) Modifier.clickable { onOpenDebt(targetDebt) }
                            else Modifier
                        ),
                    shape = RoundedCornerShape(14.dp),
                    color = PxColors.Surface,
                    border = BorderStroke(1.dp, PxColors.Border)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(visual.color.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = PxIcons.Receipt,
                                contentDescription = null,
                                tint = visual.color,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = visual.label,
                                    color = visual.color,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = Formatters.formatShortDateTime(item.createdAt),
                                    color = PxColors.TextMuted,
                                    fontSize = 11.sp,
                                    fontFamily = PxFonts.Mono
                                )
                            }
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = item.customerName.ifBlank { "-" },
                                color = PxColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.description.isNotBlank()) {
                                Text(
                                    text = item.description,
                                    color = PxColors.TextSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
