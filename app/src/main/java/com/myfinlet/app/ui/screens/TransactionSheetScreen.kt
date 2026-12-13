package com.myfinlet.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.myfinlet.app.model.FinletCard
import com.myfinlet.app.model.FinletTransaction
import com.myfinlet.app.model.TransactionType

@Composable
fun TransactionSheetScreen(
    cards: List<FinletCard>,
    onDismiss: () -> Unit,
    onTransactionSaved: (FinletTransaction) -> Unit
) {
    var selectedType by remember { mutableStateOf(TransactionType.PENGELUARAN) }
    var titleInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var categoryInput by remember { mutableStateOf("Umum") }

    var sourceCard by remember(cards) { mutableStateOf(cards.firstOrNull()) }
    var targetCard by remember(cards) {
        mutableStateOf(cards.getOrNull(1) ?: cards.firstOrNull())
    }
    var sourceMenuOpen by remember { mutableStateOf(false) }
    var targetMenuOpen by remember { mutableStateOf(false) }

    val quickTags = listOf("Makanan", "Transport", "Tagihan", "Belanja", "Gaji", "Tabungan")

    Surface(
        color = Color(0xFFF5F6F8),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup")
                }
                Text(
                    text = "Catat Transaksi & Transfer",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111315)
                )
                IconButton(
                    onClick = {
                        val parsedAmount = amountInput.filter { it.isDigit() }.toLongOrNull() ?: 0L
                        val src = sourceCard
                        if (parsedAmount > 0L && src != null) {
                            val cleanTitle = titleInput.trim().ifEmpty {
                                when (selectedType) {
                                    TransactionType.PENGELUARAN -> "Pengeluaran $categoryInput"
                                    TransactionType.PEMASUKAN -> "Pemasukan $categoryInput"
                                    TransactionType.TRANSFER -> "Transfer ke ${targetCard?.cardName ?: "Kartu Tujuan"}"
                                }
                            }
                            onTransactionSaved(
                                FinletTransaction(
                                    id = "tx_${System.currentTimeMillis()}",
                                    title = cleanTitle,
                                    amount = parsedAmount,
                                    currency = src.currency,
                                    type = selectedType,
                                    sourceCardId = src.id,
                                    sourceCardLabel = "${src.bankOrProvider} · ${src.cardName}",
                                    targetCardId = if (selectedType == TransactionType.TRANSFER) targetCard?.id else null,
                                    targetCardLabel = if (selectedType == TransactionType.TRANSFER) {
                                        targetCard?.let { "${it.bankOrProvider} · ${it.cardName}" }
                                    } else null,
                                    categoryTag = categoryInput,
                                    timestampLabel = "Baru saja"
                                )
                            )
                        }
                    }
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Simpan Transaksi",
                        tint = Color(0xFF523CE8)
                    )
                }
            }

            // Pilihan Jenis Transaksi
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                TransactionType.entries.forEach { txType ->
                    FilterChip(
                        selected = selectedType == txType,
                        onClick = { selectedType = txType },
                        label = { Text(txType.label, fontSize = 12.sp) }
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Nominal") },
                        placeholder = { Text("Contoh: 50000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Keterangan / Catatan") },
                        placeholder = { Text("Contoh: Makan siang, Top up, Cicilan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Kartu Asal
                    Box {
                        OutlinedTextField(
                            value = sourceCard?.let { "${it.bankOrProvider} · ${it.cardName}" } ?: "Pilih kartu",
                            onValueChange = {},
                            readOnly = true,
                            label = {
                                Text(
                                    if (selectedType == TransactionType.TRANSFER) "Dari Kartu / Dompet"
                                    else "Kartu / Dompet"
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { sourceMenuOpen = true }
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { sourceMenuOpen = true }
                        )
                        DropdownMenu(
                            expanded = sourceMenuOpen,
                            onDismissRequest = { sourceMenuOpen = false }
                        ) {
                            cards.forEach { card ->
                                DropdownMenuItem(
                                    text = { Text("${card.bankOrProvider} · ${card.cardName}") },
                                    onClick = {
                                        sourceCard = card
                                        sourceMenuOpen = false
                                    }
                                )
                            }
                        }
                    }

                    // Kartu Tujuan jika TRANSFER
                    if (selectedType == TransactionType.TRANSFER) {
                        Box {
                            OutlinedTextField(
                                value = targetCard?.let { "${it.bankOrProvider} · ${it.cardName}" } ?: "Pilih tujuan",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Ke Kartu / Dompet Tujuan") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { targetMenuOpen = true }
                            )
                            DropdownMenu(
                                expanded = targetMenuOpen,
                                onDismissRequest = { targetMenuOpen = false }
                            ) {
                                cards.forEach { card ->
                                    DropdownMenuItem(
                                        text = { Text("${card.bankOrProvider} · ${card.cardName}") },
                                        onClick = {
                                            targetCard = card
                                            targetMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Kategori Singkat",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF6B7280)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        quickTags.take(3).forEach { tag ->
                            FilterChip(
                                selected = categoryInput == tag,
                                onClick = { categoryInput = tag },
                                label = { Text(tag, fontSize = 11.sp) }
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        quickTags.drop(3).forEach { tag ->
                            FilterChip(
                                selected = categoryInput == tag,
                                onClick = { categoryInput = tag },
                                label = { Text(tag, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        }
    }
} 
