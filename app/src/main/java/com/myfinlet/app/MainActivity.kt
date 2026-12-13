package com.myfinlet.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.myfinlet.app.model.*
import com.myfinlet.app.ui.components.*
import com.myfinlet.app.ui.screens.CardStudioScreen
import com.myfinlet.app.ui.screens.SearchScreen
import com.myfinlet.app.ui.screens.TransactionSheetScreen
import kotlinx.coroutines.delay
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
                    primary = Color(0xFF523CE8)
                )
            ) {
                MyFinletApp()
            }
        }
    }
}

@Composable
fun MyFinletApp() {
    var bottomTab by remember { mutableStateOf(FinletBottomTab.HOME) }
    var selectedCategory by remember { mutableStateOf(CardCategory.SEMUA) }
    var hideBalance by remember { mutableStateOf(false) }
    var showDemoBanner by remember { mutableStateOf(false) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var showCardStudio by remember { mutableStateOf(false) }
    var showTransactionSheet by remember { mutableStateOf(false) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    val cardsState = remember {
        mutableStateListOf<FinletCard>().apply {
            addAll(DemoDataProvider.getDemoCards())
        }
    }
    val transactionsState = remember {
        mutableStateListOf<FinletTransaction>().apply {
            addAll(DemoTransactionProvider.getDemoTransactions(cardsState))
        }
    }

    LaunchedEffect(infoMessage) {
        if (infoMessage != null) {
            delay(850L)
            infoMessage = null
        }
    }

    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 10 }
    }

    val formatter = remember { NumberFormat.getNumberInstance(Locale.US) }

    val kreditCards = cardsState.filter { it.category == CardCategory.KREDIT }
    val debitCards = cardsState.filter { it.category == CardCategory.DEBIT }
    val lainnyaCards = cardsState.filter { it.category == CardCategory.LAINNYA }

    fun toIdrEquivalent(amount: Long, currency: CurrencyCode): Long =
        if (currency == CurrencyCode.JPY) amount * 105L else amount

    val kreditSisa = kreditCards.sumOf { toIdrEquivalent(it.availableBalance, it.currency) }
    val kreditLimit = kreditCards.sumOf { toIdrEquivalent(it.creditLimit, it.currency) }
    val kreditTerpakai = (kreditLimit - kreditSisa).coerceAtLeast(0L)
    val kreditPct = if (kreditLimit > 0) ((kreditTerpakai * 100) / kreditLimit).toInt() else 0

    val debitSisa = debitCards.sumOf { toIdrEquivalent(it.availableBalance, it.currency) }
    val debitIdrTotal = debitCards
        .filter { it.currency == CurrencyCode.IDR }
        .sumOf { it.availableBalance }
    val debitJpyTotal = debitCards
        .filter { it.currency == CurrencyCode.JPY }
        .sumOf { it.availableBalance }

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

    if (showCardStudio) {
        CardStudioScreen(
            onDismiss = { showCardStudio = false },
            onCardCreated = { newCard ->
                cardsState.add(0, newCard)
                selectedCategory = newCard.category
                bottomTab = when (newCard.category) {
                    CardCategory.KREDIT -> FinletBottomTab.CARDS
                    CardCategory.DEBIT, CardCategory.LAINNYA -> FinletBottomTab.WALLET
                    CardCategory.SEMUA -> FinletBottomTab.HOME
                }
                showCardStudio = false
                infoMessage = "Kartu ${newCard.bankOrProvider} ditambahkan"
            }
        )
        return
    }

    if (showTransactionSheet) {
        TransactionSheetScreen(
            cards = cardsState,
            onDismiss = { showTransactionSheet = false },
            onTransactionSaved = { tx ->
                val srcIdx = cardsState.indexOfFirst { it.id == tx.sourceCardId }
                if (srcIdx >= 0) {
                    val srcCard = cardsState[srcIdx]
                    val updatedSourceBalance = when (tx.type) {
                        TransactionType.PEMASUKAN -> srcCard.availableBalance + tx.amount
                        TransactionType.PENGELUARAN, TransactionType.TRANSFER ->
                            (srcCard.availableBalance - tx.amount).coerceAtLeast(0L)
                    }
                    cardsState[srcIdx] = srcCard.copy(availableBalance = updatedSourceBalance)
                }

                if (tx.type == TransactionType.TRANSFER && tx.targetCardId != null) {
                    val dstIdx = cardsState.indexOfFirst { it.id == tx.targetCardId }
                    if (dstIdx >= 0) {
                        val dstCard = cardsState[dstIdx]
                        cardsState[dstIdx] = dstCard.copy(availableBalance = dstCard.availableBalance + tx.amount)
                    }
                }

                transactionsState.add(0, tx)
                showTransactionSheet = false
                infoMessage = "${tx.type.label} tersimpan"
            }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6F8))
    ) {
        when (bottomTab) {
            FinletBottomTab.SEARCH -> {
                SearchScreen(
                    cards = cardsState,
                    transactions = transactionsState,
                    hideBalance = hideBalance,
                    onOpenCardStudio = { showCardStudio = true },
                    onOpenTransactionSheet = { showTransactionSheet = true }
                )
            }
            FinletBottomTab.SETTINGS -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = 114.dp,
                        bottom = if (showDemoBanner) 168.dp else 118.dp,
                        start = 18.dp,
                        end = 18.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = "Setelan my finlet",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111315)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Tampilkan Banner Data Demo",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF111315)
                                        )
                                        Text(
                                            text = "Menampilkan pill Liquid Glass di bagian bawah layar",
                                            fontSize = 12.sp,
                                            color = Color(0xFF6B7280)
                                        )
                                    }
                                    Switch(
                                        checked = showDemoBanner,
                                        onCheckedChange = { showDemoBanner = it }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = 114.dp,
                        bottom = if (showDemoBanner) 168.dp else 118.dp,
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
                                                bottomTab = when (cat) {
                                                    CardCategory.SEMUA -> FinletBottomTab.HOME
                                                    CardCategory.KREDIT -> FinletBottomTab.CARDS
                                                    CardCategory.DEBIT, CardCategory.LAINNYA -> FinletBottomTab.WALLET
                                                }
                                                categoryMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Surface(shape = CircleShape, color = Color.White) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.LocalFireDepartment,
                                        contentDescription = "Streak",
                                        tint = Color(0xFF111315),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text("37", fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
                                    text = if (hideBalance) "••••••••" else formatFinletAmount(headerSisa, CurrencyCode.IDR, formatter),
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
                                            amount = if (hideBalance) "••••••" else formatFinletAmount(kreditSisa, CurrencyCode.IDR, formatter),
                                            subAmount = "sisa · $kreditPct% terpakai",
                                            onClick = {
                                                selectedCategory = CardCategory.KREDIT
                                                bottomTab = FinletBottomTab.CARDS
                                            }
                                        )
                                        CategorySummaryRow(
                                            title = "Debit",
                                            subtitle = "${debitCards.size} kartu",
                                            amount = if (hideBalance) "••••••" else formatFinletAmount(debitSisa, CurrencyCode.IDR, formatter),
                                            subAmount = "saldo",
                                            onClick = {
                                                selectedCategory = CardCategory.DEBIT
                                                bottomTab = FinletBottomTab.WALLET
                                            }
                                        )
                                        CategorySummaryRow(
                                            title = "Lainnya",
                                            subtitle = "Pinjaman, PayLater, tunai",
                                            amount = if (hideBalance) "••••••" else formatFinletAmount(lainnyaSisa, CurrencyCode.IDR, formatter),
                                            subAmount = "sisa",
                                            onClick = {
                                                selectedCategory = CardCategory.LAINNYA
                                                bottomTab = FinletBottomTab.WALLET
                                            }
                                        )
                                    }
                                    CardCategory.KREDIT -> {
                                        MetricRow("Total limit", if (hideBalance) "••••••" else formatFinletAmount(kreditLimit, CurrencyCode.IDR, formatter))
                                        MetricRow("Terpakai ($kreditPct%)", if (hideBalance) "••••••" else formatFinletAmount(kreditTerpakai, CurrencyCode.IDR, formatter))
                                    }
                                    CardCategory.DEBIT -> {
                                        MetricRow("Rupiah Indonesia", if (hideBalance) "••••••" else formatFinletAmount(debitIdrTotal, CurrencyCode.IDR, formatter))
                                        MetricRow("Yen Jepang", if (hideBalance) "••••••" else formatFinletAmount(debitJpyTotal, CurrencyCode.JPY, formatter))
                                    }
                                    CardCategory.LAINNYA -> {
                                        MetricRow("Total limit", if (hideBalance) "••••••" else formatFinletAmount(lainnyaLimit, CurrencyCode.IDR, formatter))
                                        MetricRow("Terpakai ($lainnyaPct%)", if (hideBalance) "••••••" else formatFinletAmount(lainnyaTerpakai, CurrencyCode.IDR, formatter))
                                    }
                                }
                            }
                        }
                    }

                    val displayedCards = when (selectedCategory) {
                        CardCategory.SEMUA -> listOfNotNull(
                            kreditCards.firstOrNull(),
                            debitCards.firstOrNull(),
                            lainnyaCards.firstOrNull()
                        )
                        CardCategory.KREDIT -> kreditCards
                        CardCategory.DEBIT -> debitCards
                        CardCategory.LAINNYA -> lainnyaCards
                    }

                    val sectionTitle = when (selectedCategory) {
                        CardCategory.SEMUA -> "Kartu Utama"
                        CardCategory.KREDIT -> "Kredit"
                        CardCategory.DEBIT -> "Debit & E-Wallet"
                        CardCategory.LAINNYA -> "Tunai & PayLater"
                    }

                    if (displayedCards.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = sectionTitle,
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
                                onCardClick = { card ->
                                    infoMessage = "${card.bankOrProvider} · ${card.cardName}"
                                }
                            )
                        }
                    }
                }
            }
        }

        MyFinletTopBar(
            isScrolled = isScrolled,
            onProfileClick = { infoMessage = "Profil Efrade · myfinlet" },
            onNotificationClick = { infoMessage = "Tidak ada notifikasi baru" },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DemoModeLiquidBanner(
                visible = showDemoBanner,
                onTurnOff = { showDemoBanner = false },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            LiquidGlassIos26BottomBar(
                selectedTab = bottomTab,
                onSelectTab = { tab ->
                    bottomTab = tab
                    when (tab) {
                        FinletBottomTab.HOME -> selectedCategory = CardCategory.SEMUA
                        FinletBottomTab.CARDS -> selectedCategory = CardCategory.KREDIT
                        FinletBottomTab.WALLET -> selectedCategory = CardCategory.DEBIT
                        FinletBottomTab.SEARCH, FinletBottomTab.SETTINGS -> Unit
                    }
                },
                onAddClick = { showTransactionSheet = true }
            )
        }

        AnimatedVisibility(
            visible = infoMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 68.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF111315).copy(alpha = 0.88f)
            ) {
                Text(
                    text = infoMessage.orEmpty(),
                    color = Color.White,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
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
