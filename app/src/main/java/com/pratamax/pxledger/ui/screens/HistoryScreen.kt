package com.pratamax.pxledger.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxledger.core.Formatters
import com.pratamax.pxledger.data.DashboardPayload
import com.pratamax.pxledger.data.DebtDto
import com.pratamax.pxledger.data.PaymentDto
import com.pratamax.pxledger.ui.components.PxIcons
import com.pratamax.pxledger.ui.theme.PxColors
import com.pratamax.pxledger.ui.theme.PxFonts
import com.pratamax.pxledger.ui.theme.PxStr

private data class HistoryEntry(
    val debt: DebtDto,
    val payment: PaymentDto
)

@Composable
fun HistoryScreen(
    dashboard: DashboardPayload?,
    onOpenDebt: (DebtDto) -> Unit,
    modifier: Modifier = Modifier
) {
    val entries = remember(dashboard) {
        dashboard?.debts.orEmpty()
            .flatMap { d -> d.payments.map { p -> HistoryEntry(debt = d, payment = p) } }
            .sortedWith(
                compareByDescending<HistoryEntry> { it.payment.paymentDate }
                    .thenByDescending { it.payment.id }
            )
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
                    text = "${entries.size}",
                    color = PxColors.TextMuted,
                    fontSize = 12.5.sp,
                    fontFamily = PxFonts.Mono
                )
            }
        }

        if (entries.isEmpty()) {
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
            items(entries, key = { it.payment.id }) { item ->
                val p = item.payment
                val d = item.debt
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDebt(d) },
                    shape = RoundedCornerShape(14.dp),
                    color = PxColors.Surface,
                    border = BorderStroke(1.dp, PxColors.Border)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PxColors.RunningGreen.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = PxIcons.Wallet,
                                contentDescription = null,
                                tint = PxColors.RunningGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = d.customerName,
                                color = PxColors.TextPrimary,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${Formatters.formatDateId(p.paymentDate)} · ${
                                    if (p.paymentMethod == "bank_transfer") PxStr.methodTransfer else PxStr.methodCash
                                }",
                                color = PxColors.TextMuted,
                                fontSize = 12.sp
                            )
                            if (p.interestAmount > 0L || p.principalAmount > 0L) {
                                Text(
                                    text = "${PxStr.toInterest} ${Formatters.formatRp(p.interestAmount)} · " +
                                        "${PxStr.toPrincipal} ${Formatters.formatRp(p.principalAmount)}",
                                    color = PxColors.TextSecondary,
                                    fontSize = 11.5.sp
                                )
                            }
                            if (p.notes.isNotBlank()) {
                                Text(
                                    text = p.notes,
                                    color = PxColors.TextMuted,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "+${Formatters.formatRp(p.amount)}",
                            color = PxColors.RunningGreen,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = PxFonts.Mono
                        )
                    }
                }
            }
        }
    }
}
