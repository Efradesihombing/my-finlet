package com.myfinlet.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.myfinlet.app.model.CardCategory
import com.myfinlet.app.model.CurrencyCode
import com.myfinlet.app.model.DemoDataProvider
import com.myfinlet.app.ui.components.FinletCardStack
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    background = Color(0xFFF5F6F8),
                    surface = Color.White,
                    primary = Color(0xFF111315)
                )
            ) {
                MyFinletApp()
            }
        }
    }
}

@Composable
fun MyFinletApp() {
    var selectedCategory by remember { mutableStateOf(CardCategory.SEMUA) }
    var hideBalance by remember { mutableStateOf(false) }
    var demoMode by remember { mutableStateOf(true) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    val allCards = remember(demoMode) {
        if (demoMode) DemoDataProvider.getDemoCards() else emptyList()
    }
    val formatter = remember { NumberFormat.getNumberInstance(Locale.US) }

    val kreditCards = allCards.filter { it.category == CardCategory.KREDIT }
    val debitCards = allCards.filter { it.category == CardCategory.DEBIT }
    val lainnyaCards = allCards.filter { it.category == CardCategory.LAINNYA }

    // Konversi sederhana demo: 1 JPY ≈ 105 IDR untuk agregat tampilan
    fun toIdrEquivalent(amount: Long, currency: CurrencyCode): Long =
        if (currency == CurrencyCode.JPY) amount * 105L else amount

    val kreditSisa = kreditCards.sumOf { toIdrEquivalent(it.availableBalance, it.currency) }
    val kreditLimit = kreditCards.sumOf { toIdrEquivalent(it.creditLimit, it.currency) }
    val kreditTerpakai = (kreditLimit - kreditSisa).coerceAtLeast(0L)
    val kreditPct = if (kreditLimit > 0) ((kreditTerpakai * 100) / kreditLimit).toInt() else 0

    val debitSisa = debitCards.sumOf { toIdrEquivalent(it.availableBalance, it.currency) }
    val lainnyaSisa = lainnyaCards.sumOf { toIdrEquivalent(it.availableBalance, it.currency) }
    val lainnyaLimit = lainnyaCards.sumOf { toIdrEquivalent(it.creditLimit, it.currency) }
    val lainnyaTerpakai = (lainnyaLimit - lainnyaSisa).coerceAtLeast(0L)
    val lainnyaPct = if (lainnyaLimit > 0) ((lainnyaTerpakai * 100) / lainnyaLimit).toInt() else 0

    val headerSisa = when (selectedCategory) {
        CardCategory.SEMUA -> kreditSisa + debitSisa + lainnyaSisa
        CardCategory.KREDIT -> kreditSisa
        CardCategory.DEBIT -> debitSisa
        CardCategory.LAINNYA -> lainnyaSisa
    }

    Scaffold(
        containerColor = Color(0xFFF5F6F8),
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (demoMode) "Data Demo · Datamu aman" else "Mode Data Asli",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Button(
                            onClick = { demoMode = !demoMode },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF111315),
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Text(if (demoMode) "Matikan" else "Nyalakan", fontSize = 12.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(52.dp)
                            .clickable { selectedCategory = CardCategory.KREDIT }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.CreditCard, contentDescription = "Kartu")
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(62.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Add, contentDescription = "Tambah", modifier = Modifier.size(28.dp))
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(52.dp)
                            .clickable { selectedCategory = CardCategory.SEMUA }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.GridView, contentDescription = "Semua")
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 18.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Dropdown Kategori + Streak + Home
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        Row(
                            modifier = Modifier.clickable { categoryMenuExpanded = true },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedCategory.title,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111315)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Pilih Kategori")
                        }
                        DropdownMenu(
                            expanded = categoryMenuExpanded,
                            onDismissRequest = { categoryMenuExpanded = false }
                        ) {
                            CardCategory.entries.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.title) },
                                    onClick = {
                                        selectedCategory = cat
                                        categoryMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CircleShape, color = Color.White) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.LocalFireDepartment,
                                    contentDescription = "Streak",
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("37", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier
                                .size(38.dp)
                                .clickable { selectedCategory = CardCategory.SEMUA }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Home, contentDescription = "Beranda", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Kartu Ringkasan Utama
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Sisa", fontSize = 14.sp, color = Color(0xFF6B7280))
                            IconButton(onClick = { hideBalance = !hideBalance }) {
                                Icon(
                                    imageVector = if (hideBalance) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Sembunyikan saldo",
                                    tint = Color(0xFF6B7280)
                                )
                            }
                        }
                        Text(
                            text = if (hideBalance) "••••••••" else formatter.format(headerSisa),
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF111315)
                        )

                        HorizontalDivider(color = Color(0xFFF1F3F5))

                        when (selectedCategory) {
                            CardCategory.SEMUA -> {
                                CategorySummaryRow(
                                    title = "Kredit",
                                    subtitle = "${kreditCards.size} kartu",
                                    amount = if (hideBalance) "••••••" else formatter.format(kreditSisa),
                                    subAmount = "sisa · $kreditPct% terpakai",
                                    onClick = { selectedCategory = CardCategory.KREDIT }
                                )
                                CategorySummaryRow(
                                    title = "Debit",
                                    subtitle = "${debitCards.size} kartu",
                                    amount = if (hideBalance) "••••••" else formatter.format(debitSisa),
                                    subAmount = "saldo",
                                    onClick = { selectedCategory = CardCategory.DEBIT }
                                )
                                CategorySummaryRow(
                                    title = "Lainnya",
                                    subtitle = "Pinjaman, PayLater, tunai",
                                    amount = if (hideBalance) "••••••" else formatter.format(lainnyaSisa),
                                    subAmount = "sisa",
                                    onClick = { selectedCategory = CardCategory.LAINNYA }
                                )
                            }
                            CardCategory.KREDIT -> {
                                MetricRow("Total limit", if (hideBalance) "••••••" else formatter.format(kreditLimit))
                                MetricRow("Terpakai ($kreditPct%)", if (hideBalance) "••••••" else formatter.format(kreditTerpakai))
                            }
                            CardCategory.DEBIT -> {
                                MetricRow("Rupiah Indonesia", if (hideBalance) "••••••" else "73,355,606")
                                MetricRow("Yen Jepang", if (hideBalance) "••••••" else "¥14,660")
                            }
                            CardCategory.LAINNYA -> {
                                MetricRow("Total limit", if (hideBalance) "••••••" else formatter.format(lainnyaLimit))
                                MetricRow("Terpakai ($lainnyaPct%)", if (hideBalance) "••••••" else formatter.format(lainnyaTerpakai))
                            }
                        }
                    }
                }
            }

            // Tumpukan Kartu
            val displayedCards = when (selectedCategory) {
                CardCategory.SEMUA -> kreditCards
                CardCategory.KREDIT -> kreditCards
                CardCategory.DEBIT -> debitCards
                CardCategory.LAINNYA -> lainnyaCards
            }

            if (displayedCards.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (selectedCategory == CardCategory.SEMUA) "Kredit" else selectedCategory.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "${displayedCards.size} kartu",
                            color = Color(0xFF6B7280),
                            fontSize = 13.sp
                        )
                    }
                }
                item {
                    FinletCardStack(
                        cards = displayedCards,
                        hideBalance = hideBalance,
                        onCardClick = { /* Tahap 4 & 5: Detail kartu & transaksi */ }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategorySummaryRow(
    title: String,
    subtitle: String,
    amount: String,
    subAmount: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(subtitle, color = Color(0xFF6B7280), fontSize = 12.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(amount, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subAmount, color = Color(0xFF6B7280), fontSize = 12.sp)
        }
    }
}

@Composable
private fun MetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color(0xFF6B7280), fontSize = 14.sp)
        Text(value, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
} 
