package com.myfinlet.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.myfinlet.app.model.FinletCard
import com.myfinlet.app.model.FinletTransaction
import com.myfinlet.app.model.TransactionType
import com.myfinlet.app.ui.components.formatFinletAmount
import java.text.NumberFormat
import java.util.Locale

private enum class SearchFilterType(val label: String) {
    SEMUA("Semua"),
    PENGELUARAN("Pengeluaran"),
    PEMASUKAN("Pemasukan"),
    TRANSFER("Transfer")
}

@Composable
fun SearchScreen(
    cards: List<FinletCard>,
    transactions: List<FinletTransaction>,
    hideBalance: Boolean,
    onOpenCardStudio: () -> Unit,
    onOpenTransactionSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(SearchFilterType.SEMUA) }
    val formatter = remember { NumberFormat.getNumberInstance(Locale.US) }

    val trimmedQuery = query.trim()

    val matchingCards = remember(cards, trimmedQuery, selectedFilter) {
        if (selectedFilter != SearchFilterType.SEMUA) {
            emptyList()
        } else if (trimmedQuery.isEmpty()) {
            cards
        } else {
            cards.filter {
                it.bankOrProvider.contains(trimmedQuery, ignoreCase = true) ||
                    it.cardName.contains(trimmedQuery, ignoreCase = true) ||
                    it.category.title.contains(trimmedQuery, ignoreCase = true)
            }
        }
    }

    val matchingTransactions = remember(transactions, trimmedQuery, selectedFilter) {
        transactions.filter { tx ->
            val matchesType = when (selectedFilter) {
                SearchFilterType.SEMUA -> true
                SearchFilterType.PENGELUARAN -> tx.type == TransactionType.PENGELUARAN
                SearchFilterType.PEMASUKAN -> tx.type == TransactionType.PEMASUKAN
                SearchFilterType.TRANSFER -> tx.type == TransactionType.TRANSFER
            }
            val matchesQuery = trimmedQuery.isEmpty() ||
                tx.title.contains(trimmedQuery, ignoreCase = true) ||
                tx.categoryTag.contains(trimmedQuery, ignoreCase = true)
            matchesType && matchesQuery
        }
    }

    val transactionSectionTitle = when (selectedFilter) {
        SearchFilterType.SEMUA -> "Riwayat Transaksi (${matchingTransactions.size})"
        SearchFilterType.PENGELUARAN -> "Daftar Pengeluaran (${matchingTransactions.size})"
        SearchFilterType.PEMASUKAN -> "Daftar Pemasukan (${matchingTransactions.size})"
        SearchFilterType.TRANSFER -> "Daftar Transfer (${matchingTransactions.size})"
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 114.dp,
            bottom = 148.dp,
            start = 18.dp,
            end = 18.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Cari & Riwayat",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111315)
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenTransactionSheet,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF523CE8)),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Transaksi", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onOpenCardStudio,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color(0xFF111315)),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Icon(
                        Icons.Default.AddCard,
                        contentDescription = null,
                        tint = Color(0xFF111315),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Kartu Baru", color = Color(0xFF111315), fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Cari kartu, catatan, atau transfer...", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color(0xFF111315),
                    unfocusedBorderColor = Color(0xFF6B7280)
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SearchFilterType.entries.forEach { filter ->
                    val isSelected = selectedFilter == filter
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                text = filter.label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFECE7FE),
                            selectedLabelColor = Color(0xFF111315),
                            containerColor = Color.White,
                            labelColor = Color(0xFF111315)
                        )
                    )
                }
            }
        }

        if (selectedFilter == SearchFilterType.SEMUA && matchingCards.isNotEmpty()) {
            item {
                Text(
                    text = "Kartu Cocok (${matchingCards.size})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111315)
                )
            }
            items(matchingCards, key = { "search_card_${it.id}" }) { card ->
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${card.bankOrProvider} · ${card.cardName}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(card.category.title, fontSize = 12.sp, color = Color(0xFF6B7280))
                        }
                        Text(
                            text = if (hideBalance) "••••••" else formatFinletAmount(card.availableBalance, card.currency, formatter),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = transactionSectionTitle,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111315)
            )
        }

        if (matchingTransactions.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when (selectedFilter) {
                            SearchFilterType.SEMUA -> "Belum ada transaksi yang cocok."
                            SearchFilterType.PENGELUARAN -> "Belum ada catatan pengeluaran."
                            SearchFilterType.PEMASUKAN -> "Belum ada catatan pemasukan."
                            SearchFilterType.TRANSFER -> "Belum ada catatan transfer."
                        },
                        fontSize = 13.sp,
                        color = Color(0xFF6B7280),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(
                items = matchingTransactions,
                key = { tx -> "search_tx_${selectedFilter.name}_${tx.id}" }
            ) { tx ->
                val cardName = cards.firstOrNull { it.id == tx.sourceCardId }?.bankOrProvider ?: "Akun"
                val prefix = when (tx.type) {
                    TransactionType.PEMASUKAN -> "+"
                    TransactionType.PENGELUARAN -> "-"
                    TransactionType.TRANSFER -> "⇄ "
                }
                val amountColor = when (tx.type) {
                    TransactionType.PEMASUKAN -> Color(0xFF15803D)
                    TransactionType.PENGELUARAN -> Color(0xFFDC2626)
                    TransactionType.TRANSFER -> Color(0xFF523CE8)
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tx.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF111315)
                            )
                            Text(
                                text = "${tx.type.label} · ${tx.categoryTag} · $cardName",
                                fontSize = 12.sp,
                                color = Color(0xFF6B7280)
                            )
                        }
                        Text(
                            text = if (hideBalance) "••••••" else "$prefix${formatFinletAmount(tx.amount, tx.currency, formatter)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = amountColor
                        )
                    }
                }
            }
        }
    }
}
