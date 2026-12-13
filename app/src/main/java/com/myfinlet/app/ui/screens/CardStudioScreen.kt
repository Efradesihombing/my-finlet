package com.myfinlet.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.myfinlet.app.model.CardCategory
import com.myfinlet.app.model.CardDesignPreset
import com.myfinlet.app.model.CardStudioPresets
import com.myfinlet.app.model.FinletCard

@Composable
fun CardStudioScreen(
    onDismiss: () -> Unit,
    onCardCreated: (FinletCard) -> Unit
) {
    val presets = remember { CardStudioPresets.allPresets() }
    var searchQuery by remember { mutableStateOf("") }
    var filterCategory by remember { mutableStateOf<CardCategory?>(null) }
    var selectedPreset by remember { mutableStateOf(presets.first()) }
    var targetCategory by remember { mutableStateOf(presets.first().defaultCategory) }
    var balanceInput by remember { mutableStateOf("5000000") }
    var limitInput by remember { mutableStateOf("15000000") }

    val filteredPresets = remember(searchQuery, filterCategory, presets) {
        presets.filter { preset ->
            val matchCat = filterCategory == null || preset.defaultCategory == filterCategory
            val matchQuery = searchQuery.isBlank() ||
                preset.bankOrProvider.contains(searchQuery, ignoreCase = true) ||
                preset.cardName.contains(searchQuery, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    Surface(
        color = Color(0xFFF5F6F8),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Bar Card Studio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup")
                }
                Text(
                    text = "Pilih Tampilan Kartu",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111315)
                )
                IconButton(
                    onClick = {
                        val bal = balanceInput.filter { it.isDigit() }.toLongOrNull() ?: 0L
                        val lim = limitInput.filter { it.isDigit() }.toLongOrNull() ?: 0L
                        onCardCreated(
                            selectedPreset.toFinletCard(
                                balance = bal,
                                creditLimit = lim,
                                category = targetCategory
                            )
                        )
                    }
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Simpan Kartu",
                        tint = Color(0xFF523CE8)
                    )
                }
            }

            // Kolom Pencarian
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari bank, e-wallet, atau kartu...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Filter Kategori Preset
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = filterCategory == null,
                    onClick = { filterCategory = null },
                    label = { Text("Semua", fontSize = 12.sp) }
                )
                listOf(CardCategory.KREDIT, CardCategory.DEBIT, CardCategory.LAINNYA).forEach { cat ->
                    FilterChip(
                        selected = filterCategory == cat,
                        onClick = {
                            filterCategory = cat
                            targetCategory = cat
                        },
                        label = { Text(cat.title, fontSize = 12.sp) }
                    )
                }
            }

            // Form Nominal & Kategori Kartu Terpilih
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Terpilih: ${selectedPreset.bankOrProvider} · ${selectedPreset.cardName}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = balanceInput,
                            onValueChange = { balanceInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Saldo / Sisa", fontSize = 12.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        if (targetCategory == CardCategory.KREDIT || targetCategory == CardCategory.LAINNYA) {
                            OutlinedTextField(
                                value = limitInput,
                                onValueChange = { limitInput = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Total Limit", fontSize = 12.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Grid 2 Kolom Preset Kartu
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredPresets.chunked(2)) { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowItems.forEach { preset ->
                            val isSelected = preset.id == selectedPreset.id
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        selectedPreset = preset
                                        targetCategory = preset.defaultCategory
                                    },
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(preset.primaryColor, preset.secondaryColor)
                                            )
                                        )
                                        .border(
                                            width = if (isSelected) 2.5.dp else 1.dp,
                                            color = if (isSelected) Color(0xFF523CE8) else Color.White.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = preset.bankOrProvider,
                                        color = preset.textColor,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        modifier = Modifier.align(Alignment.TopStart)
                                    )
                                    Text(
                                        text = preset.subtitle,
                                        color = preset.textColor.copy(alpha = 0.8f),
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.sp,
                                        modifier = Modifier.align(Alignment.BottomStart)
                                    )
                                }
                                Text(
                                    text = preset.cardName,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = Color(0xFF111315)
                                )
                            }
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
} 
