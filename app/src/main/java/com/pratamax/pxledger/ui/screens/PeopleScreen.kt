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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxledger.core.Formatters
import com.pratamax.pxledger.data.CustomerDto
import com.pratamax.pxledger.ui.theme.PxColors
import com.pratamax.pxledger.ui.theme.PxStr

@Composable
fun PeopleScreen(
    customers: List<CustomerDto>,
    onEditCustomer: (CustomerDto) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }

    val filtered = remember(customers, query) {
        val q = query.trim().lowercase()
        val list = if (q.isEmpty()) customers else {
            customers.filter {
                it.name.lowercase().contains(q) ||
                    it.phone.lowercase().contains(q) ||
                    it.code.lowercase().contains(q)
            }
        }
        list.sortedWith(
            compareByDescending<CustomerDto> { it.remainingTotal }
                .thenBy { it.name.lowercase() }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "search_people") {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(PxStr.searchPeopleHint, fontSize = 13.sp, color = PxColors.TextMuted) },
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
        }

        if (filtered.isEmpty()) {
            item(key = "empty_people") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(PxStr.emptyPeople, color = PxColors.TextMuted, fontSize = 13.sp)
                }
            }
        } else {
            items(filtered, key = { it.id }) { customer ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEditCustomer(customer) },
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
                                .size(40.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(PxColors.SurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = Formatters.initials(customer.name),
                                color = PxColors.TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = customer.name,
                                color = PxColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = customer.phone.ifBlank { customer.code },
                                color = PxColors.TextMuted,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "${PxStr.activeLabel}: ${customer.activeCount}",
                                    color = if (customer.activeCount > 0L) PxColors.Warning else PxColors.TextMuted,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "${PxStr.filterPaid}: ${customer.paidCount}",
                                    color = PxColors.RunningGreen,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = Formatters.formatRp(customer.remainingTotal),
                                color = if (customer.remainingTotal > 0L) PxColors.TextPrimary else PxColors.RunningGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                tint = PxColors.TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
