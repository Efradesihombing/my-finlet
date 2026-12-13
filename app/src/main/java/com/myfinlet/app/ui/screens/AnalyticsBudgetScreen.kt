package com.myfinlet.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.myfinlet.app.model.*
import com.myfinlet.app.ui.components.formatFinletAmount
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AnalyticsBudgetScreen(
    transactions: List<FinletTransaction>,
    budgets: List<CategoryBudget>,
    streakCount: Int,
    jpyToIdrRate: Long,
    hideBalance: Boolean,
    onUpdateBudgetLimit: (String, Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = remember { NumberFormat.getNumberInstance(Locale.US) }

    fun toIdr(amount: Long, currency: CurrencyCode): Long =
        if (currency == CurrencyCode.JPY) amount * jpyToIdrRate else amount

    val totalPemasukanIdr = remember(transactions, jpyToIdrRate) {
        transactions
            .filter { it.type == TransactionType.PEMASUKAN }
            .sumOf { toIdr(it.amount, it.currency) }
    }
    val totalPengeluaranIdr = remember(transactions, jpyToIdrRate) {
        transactions
            .filter { it.type == TransactionType.PENGELUARAN }
            .sumOf { toIdr(it.amount, it.currency) }
    }

    val spendingByTag = remember(transactions, jpyToIdrRate) {
        transactions
            .filter { it.type == TransactionType.PENGELUARAN }
            .groupBy { it.categoryTag }
            .mapValues { (_, list) -> list.sumOf { toIdr(it.amount, it.currency) } }
    }

    var editingTag by remember { mutableStateOf<String?>(null) }
    var budgetDraftInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 114.dp,
            bottom = 124.dp,
            start = 18.dp,
            end = 18.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Analitik & Anggaran",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111315)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Streak",
                            tint = Color(0xFF523CE8),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$streakCount hari",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pemasukan", fontSize = 12.sp, color = Color(0xFF6B7280))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (hideBalance) "••••••" else formatFinletAmount(totalPemasukanIdr, CurrencyCode.IDR, formatter),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text("Pengeluaran", fontSize = 12.sp, color = Color(0xFF6B7280))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (hideBalance) "••••••" else formatFinletAmount(totalPengeluaranIdr, CurrencyCode.IDR, formatter),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB91C1C)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Anggaran Kategori Bulanan",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111315)
            )
        }

        items(budgets, key = { it.categoryTag }) { budget ->
            val spent = spendingByTag[budget.categoryTag] ?: 0L
            val ratio = if (budget.monthlyLimitIdr > 0L) {
                (spent.toFloat() / budget.monthlyLimitIdr.toFloat()).coerceIn(0f, 1f)
            } else 0f
            val pct = if (budget.monthlyLimitIdr > 0L) {
                ((spent * 100) / budget.monthlyLimitIdr).toInt()
            } else 0
            val isEditing = editingTag == budget.categoryTag

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${budget.categoryTag} ($pct%)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        TextButton(
                            onClick = {
                                if (isEditing) {
                                    val newLim = budgetDraftInput.filter { it.isDigit() }.toLongOrNull()
                                    if (newLim != null && newLim > 0L) {
                                        onUpdateBudgetLimit(budget.categoryTag, newLim)
                                    }
                                    editingTag = null
                                } else {
                                    editingTag = budget.categoryTag
                                    budgetDraftInput = budget.monthlyLimitIdr.toString()
                                }
                            }
                        ) {
                            Text(if (isEditing) "Simpan" else "Ubah Limit", fontSize = 12.sp)
                        }
                    }

                    Text(
                        text = if (hideBalance) {
                            "•••••• / ••••••"
                        } else {
                            "${formatFinletAmount(spent, CurrencyCode.IDR, formatter)} / ${formatFinletAmount(budget.monthlyLimitIdr, CurrencyCode.IDR, formatter)}"
                        },
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280)
                    )

                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = if (pct >= 90) Color(0xFFB91C1C) else Color(0xFF523CE8),
                        trackColor = Color(0xFFE5E7EB)
                    )

                    if (isEditing) {
                        OutlinedTextField(
                            value = budgetDraftInput,
                            onValueChange = { budgetDraftInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Batas Anggaran (IDR)", fontSize = 12.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
} 
