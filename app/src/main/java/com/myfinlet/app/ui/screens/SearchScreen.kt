package com.myfinlet.app.ui.screens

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
    var typeFilter by remember { mutableStateOf<TransactionType?>(null) }
    val formatter = remember { NumberFormat.getNumberInstance(Locale.US) }

    val matchingCards = remember(query, cards) {
        if (query.isBlank()) cards
        else cards.filter {
            it.bankOrProvider.contains(query, ignoreCase = true) ||
                it.cardName.contains(query, ignoreCase = true)
        }
    }

    val matchingTransactions = remember(query, typeFilter, transactions) {
        transactions.filter { tx ->
            val matchType = typeFilter == null || tx.type == typeFilter
            val matchQuery = query.isBlank() ||
                tx.title.contains(query, ignoreCase = true) ||
                tx.sourceCardLabel.contains(query, ignoreCase = true) ||
                (tx.targetCardLabel?.contains(query, ignoreCase = true) == true) ||
                tx.categoryTag.contains(query, ignoreCase = true)
            matchType && matchQuery
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 114.dp,
            bottom = 124.dp,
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
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onOpenTransactionSheet,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF523CE8)),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Transaksi", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onOpenCardStudio,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.AddCard, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Kartu Baru", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Cari kartu, catatan, atau transfer...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = typeFilter == null,
                    onClick = { typeFilter = null },
                    label = { Text("Semua", fontSize = 11.sp) }
                )
                TransactionType.entries.forEach { t ->
                    FilterChip(
                        selected = typeFilter == t,
                        onClick = { typeFilter = t },
                        label = { Text(t.label, fontSize = 11.sp) }
                    )
                }
            }
        }

        item {
            Text(
                text = "Kartu Cocok (${matchingCards.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111315)
            )
        }

        items(matchingCards, key = { it.id }) { card ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${card.bankOrProvider} · ${card.cardName}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = card.category.title,
                            color = Color(0xFF6B7280),
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = if (hideBalance) "••••••" else formatFinletAmount(card.availableBalance, card.currency, formatter),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        item {
            Text(
                text = "Riwayat Transaksi (${matchingTransactions.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111315)
            )
        }

        if (matchingTransactions.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Belum ada transaksi yang cocok.",
                        color = Color(0xFF6B7280),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(matchingTransactions, key = { it.id }) { tx ->
                val prefix = when (tx.type) {
                    TransactionType.PEMASUKAN -> "+"
                    TransactionType.PENGELUARAN -> "-"
                    TransactionType.TRANSFER -> "⇄ "
                }
                val amountColor = when (tx.type) {
                    TransactionType.PEMASUKAN -> Color(0xFF15803D)
                    TransactionType.PENGELUARAN -> Color(0xFFB91C1C)
                    TransactionType.TRANSFER -> Color(0xFF1D4ED8)
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = if (tx.targetCardLabel != null) {
                                    "${tx.sourceCardLabel} → ${tx.targetCardLabel}"
                                } else {
                                    "${tx.sourceCardLabel} · ${tx.categoryTag}"
                                },
                                color = Color(0xFF6B7280),
                                fontSize = 11.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (hideBalance) "••••••" else "$prefix${formatFinletAmount(tx.amount, tx.currency, formatter)}",
                                color = amountColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(tx.timestampLabel, color = Color(0xFF9CA3AF), fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
} 
