package com.myfinlet.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.myfinlet.app.data.FinletLocalStorage
import com.myfinlet.app.model.*
import com.myfinlet.app.ui.components.*
import com.myfinlet.app.ui.screens.*
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

class MainActivity : FragmentActivity() {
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
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val storage = remember { FinletLocalStorage(context) }
    val savedSnapshot = remember { storage.loadSnapshot() }

    val initialStartTab = remember(savedSnapshot) { savedSnapshot?.startTab ?: "Home" }

    var bottomTab by remember {
        mutableStateOf(
            when (initialStartTab) {
                "Kartu" -> FinletBottomTab.CARDS
                "Dompet" -> FinletBottomTab.WALLET
                else -> FinletBottomTab.HOME
            }
        )
    }
    var selectedCategory by remember {
        mutableStateOf(
            when (initialStartTab) {
                "Kartu" -> CardCategory.KREDIT
                "Dompet" -> CardCategory.DEBIT
                else -> CardCategory.SEMUA
            }
        )
    }
    var selectedCardFilterId by remember { mutableStateOf<String?>(null) }
    var inspectedCardId by remember { mutableStateOf<String?>(null) }

    var showAnalyticsTab by remember { mutableStateOf(false) }
    var hideBalance by remember { mutableStateOf(false) }
    var showDemoBanner by remember { mutableStateOf(false) }

    var appLockEnabled by remember { mutableStateOf(savedSnapshot?.appLockEnabled ?: false) }
    var biometricEnabled by remember { mutableStateOf(true) }
    var appLockPin by remember { mutableStateOf(savedSnapshot?.appLockPin ?: "") }
    var pinDraftInput by remember { mutableStateOf(savedSnapshot?.appLockPin ?: "") }
    var isUnlocked by remember { mutableStateOf(!(savedSnapshot?.appLockEnabled ?: false)) }

    var dailyReminderEnabled by remember { mutableStateOf(true) }
    var monthlyBudgetReminderEnabled by remember { mutableStateOf(true) }

    var startTabLabel by remember { mutableStateOf(initialStartTab) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    var dismissedInitialLogin by rememberSaveable { mutableStateOf(false) }
    var showLoginScreen by remember {
        mutableStateOf(!(savedSnapshot?.appLockEnabled ?: false) && !dismissedInitialLogin)
    }
    var showAddCardSheet by remember { mutableStateOf(false) }
    var showTransactionSheet by remember { mutableStateOf(false) }
    var showProfileScreen by remember { mutableStateOf(false) }
    var showNotificationsScreen by remember { mutableStateOf(false) }
    var showDataManageScreen by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var backupTextInput by remember { mutableStateOf("") }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    var profile by remember {
        mutableStateOf(
            UserAccountProfile(
                isLoggedIn = false,
                displayName = "Tamu myfinlet",
                emailOrHandle = "user@myfinlet.local",
                isDemoAccount = false
            )
        )
    }

    var streakCount by remember { mutableIntStateOf(savedSnapshot?.streakCount ?: 0) }
    var jpyToIdrRate by remember { mutableLongStateOf(savedSnapshot?.jpyToIdrRate ?: 105L) }
    var jpyRateInput by remember { mutableStateOf(jpyToIdrRate.toString()) }

    val cardsState = remember {
        mutableStateListOf<FinletCard>().apply {
            if (savedSnapshot != null && savedSnapshot.cards.isNotEmpty()) {
                addAll(savedSnapshot.cards)
            }
        }
    }
    val transactionsState = remember {
        mutableStateListOf<FinletTransaction>().apply {
            if (savedSnapshot != null) {
                addAll(savedSnapshot.transactions)
            }
        }
    }
    val budgetsState = remember {
        mutableStateListOf<CategoryBudget>().apply {
            addAll(savedSnapshot?.budgets ?: DefaultBudgetsProvider.defaultBudgets())
        }
    }
    val categoriesState = remember {
        mutableStateListOf<String>().apply {
            addAll(savedSnapshot?.customCategories ?: DefaultBudgetsProvider.defaultCategories())
        }
    }
    val notificationsState = remember {
        mutableStateListOf<FinletNotificationItem>().apply {
            addAll(InitialNotificationProvider.defaultNotifications())
        }
    }

    val hasUnreadNotifications = notificationsState.any { !it.isRead }

    DisposableEffect(lifecycleOwner, appLockEnabled) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && appLockEnabled) {
                isUnlocked = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun pushNotification(title: String, detail: String) {
        notificationsState.add(
            0,
            FinletNotificationItem(
                id = "notif_${System.currentTimeMillis()}",
                title = title,
                detail = detail,
                timeLabel = "Baru saja",
                isRead = false
            )
        )
    }

    fun persistNow() {
        storage.saveSnapshot(
            cards = cardsState.toList(),
            transactions = transactionsState.toList(),
            budgets = budgetsState.toList(),
            streakCount = streakCount,
            jpyToIdrRate = jpyToIdrRate,
            appLockEnabled = appLockEnabled,
            appLockPin = appLockPin,
            startTab = startTabLabel,
            customCategories = categoriesState.toList()
        )
    }

    fun checkBudgetAlert(categoryTag: String) {
        if (!monthlyBudgetReminderEnabled) return
        val budget = budgetsState.firstOrNull { it.categoryTag.equals(categoryTag, ignoreCase = true) } ?: return
        if (budget.monthlyLimitIdr <= 0L) return
        val spentIdr = transactionsState
            .filter { it.type == TransactionType.PENGELUARAN && it.categoryTag.equals(categoryTag, ignoreCase = true) }
            .sumOf { if (it.currency == CurrencyCode.JPY) it.amount * jpyToIdrRate else it.amount }
        val pct = (spentIdr * 100) / budget.monthlyLimitIdr
        if (pct >= 80L) {
            pushNotification(
                title = "Peringatan Anggaran ${budget.categoryTag}",
                detail = "Pengeluaran kategori ${budget.categoryTag} sudah mencapai $pct% dari batas bulanan."
            )
        }
    }

    fun applyDemoAccount(enableDemo: Boolean) {
        profile = profile.copy(isDemoAccount = enableDemo)
        showDemoBanner = enableDemo
        selectedCardFilterId = null
        inspectedCardId = null
        if (enableDemo) {
            val demoCards = DemoDataProvider.getDemoCards()
            cardsState.clear()
            cardsState.addAll(demoCards)
            transactionsState.clear()
            transactionsState.addAll(DemoTransactionProvider.getDemoTransactions(demoCards))
            streakCount = 37
            persistNow()
            pushNotification("Akun Demo Aktif", "Seluruh kartu & transaksi contoh telah dimuat.")
            infoMessage = "Akun Demo diaktifkan"
        } else {
            cardsState.clear()
            transactionsState.clear()
            streakCount = 0
            persistNow()
            pushNotification("Akun Demo Dinonaktifkan", "Tampilan dikosongkan untuk data pribadimu.")
            infoMessage = "Akun Demo dimatikan"
        }
    }

    LaunchedEffect(infoMessage) {
        if (infoMessage != null) {
            delay(1100L)
            infoMessage = null
        }
    }

    if (appLockEnabled && !isUnlocked) {
        AppLockScreen(
            expectedPin = appLockPin,
            biometricEnabled = biometricEnabled,
            onUnlocked = { isUnlocked = true }
        )
        return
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
        if (currency == CurrencyCode.JPY) amount * jpyToIdrRate else amount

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

    if (showBackupDialog) {
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            title = { Text("Ekspor & Impor Snapshot JSON", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Berisi seluruh kartu, transaksi, anggaran, kategori, streak, dan kurs.",
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280)
                    )
                    OutlinedTextField(
                        value = backupTextInput,
                        onValueChange = { backupTextInput = it },
                        minLines = 5,
                        maxLines = 9,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val imported = FinletJsonCodec.decodeSnapshot(backupTextInput)
                        if (imported != null) {
                            cardsState.clear()
                            cardsState.addAll(imported.cards)
                            transactionsState.clear()
                            transactionsState.addAll(imported.transactions)
                            budgetsState.clear()
                            budgetsState.addAll(imported.budgets)
                            categoriesState.clear()
                            categoriesState.addAll(imported.customCategories)
                            streakCount = imported.streakCount
                            jpyToIdrRate = imported.jpyToIdrRate
                            jpyRateInput = imported.jpyToIdrRate.toString()
                            appLockEnabled = imported.appLockEnabled
                            appLockPin = imported.appLockPin
                            pinDraftInput = imported.appLockPin
                            startTabLabel = imported.startTab
                            selectedCardFilterId = null
                            persistNow()
                            showBackupDialog = false
                            pushNotification("Backup Dipulihkan", "Seluruh data snapshot JSON berhasil dimuat.")
                            infoMessage = "Snapshot JSON berhasil diimpor"
                        } else {
                            infoMessage = "Format JSON snapshot tidak valid"
                        }
                    }
                ) {
                    Text("Impor Semua")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBackupDialog = false }) {
                    Text("Tutup")
                }
            }
        )
    }

    if (showDataManageScreen) {
        DataManagementScreen(
            categories = categoriesState,
            cards = cardsState,
            transactions = transactionsState,
            onDismiss = { showDataManageScreen = false },
            onAddCategory = { newCat ->
                if (categoriesState.none { it.equals(newCat, ignoreCase = true) }) {
                    categoriesState.add(newCat)
                    if (budgetsState.none { it.categoryTag.equals(newCat, ignoreCase = true) }) {
                        budgetsState.add(CategoryBudget(newCat, 1_500_000L))
                    }
                    persistNow()
                    infoMessage = "Kategori $newCat ditambahkan"
                }
            },
            onRemoveCategory = { cat ->
                categoriesState.removeAll { it.equals(cat, ignoreCase = true) }
                budgetsState.removeAll { it.categoryTag.equals(cat, ignoreCase = true) }
                persistNow()
                infoMessage = "Kategori $cat dihapus"
            },
            onUpdateCardDetails = { cardId, bankOrProvider, cardName, category, newBalance, newLimit ->
                val idx = cardsState.indexOfFirst { it.id == cardId }
                if (idx >= 0) {
                    cardsState[idx] = cardsState[idx].copy(
                        bankOrProvider = bankOrProvider,
                        cardName = cardName,
                        category = category,
                        availableBalance = newBalance,
                        creditLimit = newLimit
                    )
                    persistNow()
                    infoMessage = "Detail kartu diperbarui"
                }
            },
            onUpdateTransactionDetails = { txId, title, amount, categoryTag, type, sourceCardId ->
                val txIdx = transactionsState.indexOfFirst { it.id == txId }
                if (txIdx >= 0) {
                    val oldTx = transactionsState[txIdx]
                    val oldSrcIdx = cardsState.indexOfFirst { it.id == oldTx.sourceCardId }
                    if (oldSrcIdx >= 0) {
                        val oldSrc = cardsState[oldSrcIdx]
                        val reverted = when (oldTx.type) {
                            TransactionType.PEMASUKAN -> (oldSrc.availableBalance - oldTx.amount).coerceAtLeast(0L)
                            TransactionType.PENGELUARAN, TransactionType.TRANSFER -> oldSrc.availableBalance + oldTx.amount
                        }
                        cardsState[oldSrcIdx] = oldSrc.copy(availableBalance = reverted)
                    }

                    val updatedTx = oldTx.copy(
                        title = title,
                        amount = amount,
                        categoryTag = categoryTag,
                        type = type,
                        sourceCardId = sourceCardId
                    )
                    transactionsState[txIdx] = updatedTx

                    val newSrcIdx = cardsState.indexOfFirst { it.id == sourceCardId }
                    if (newSrcIdx >= 0) {
                        val newSrc = cardsState[newSrcIdx]
                        val applied = when (type) {
                            TransactionType.PEMASUKAN -> newSrc.availableBalance + amount
                            TransactionType.PENGELUARAN, TransactionType.TRANSFER ->
                                (newSrc.availableBalance - amount).coerceAtLeast(0L)
                        }
                        cardsState[newSrcIdx] = newSrc.copy(availableBalance = applied)
                    }

                    persistNow()
                    if (type == TransactionType.PENGELUARAN) {
                        checkBudgetAlert(categoryTag)
                    }
                    infoMessage = "Transaksi diperbarui"
                }
            },
            onDeleteCard = { cardId ->
                if (selectedCardFilterId == cardId) selectedCardFilterId = null
                if (inspectedCardId == cardId) inspectedCardId = null
                cardsState.removeAll { it.id == cardId }
                persistNow()
                infoMessage = "Kartu dihapus"
            },
            onDeleteTransaction = { txId ->
                transactionsState.removeAll { it.id == txId }
                persistNow()
                infoMessage = "Transaksi dihapus"
            }
        )
        return
    }

    if (showLoginScreen) {
        LoginScreen(
            currentProfile = profile,
            showBackButton = dismissedInitialLogin,
            onDismiss = {
                dismissedInitialLogin = true
                showLoginScreen = false
            },
            onLoginSubmit = { name, email, activateDemo ->
                profile = UserAccountProfile(
                    isLoggedIn = true,
                    displayName = name,
                    emailOrHandle = email,
                    isDemoAccount = activateDemo
                )
                if (activateDemo) {
                    applyDemoAccount(true)
                }
                dismissedInitialLogin = true
                showLoginScreen = false
                pushNotification("Login Berhasil", "Selamat datang kembali, $name.")
                infoMessage = "Masuk sebagai $name"
            }
        )
        return
    }

    if (showProfileScreen) {
        ProfileScreen(
            profile = profile,
            cardCount = cardsState.size,
            transactionCount = transactionsState.size,
            streakCount = streakCount,
            onDismiss = { showProfileScreen = false },
            onOpenLogin = {
                showProfileScreen = false
                showLoginScreen = true
            },
            onLogout = {
                profile = UserAccountProfile(
                    isLoggedIn = false,
                    displayName = "Tamu myfinlet",
                    emailOrHandle = "user@myfinlet.local",
                    isDemoAccount = false
                )
                applyDemoAccount(false)
                dismissedInitialLogin = false
                showProfileScreen = false
                showLoginScreen = true
                infoMessage = "Berhasil keluar dari akun"
            },
            onToggleDemoAccount = { enabled ->
                applyDemoAccount(enabled)
            }
        )
        return
    }

    if (showNotificationsScreen) {
        NotificationsScreen(
            notifications = notificationsState,
            onDismiss = { showNotificationsScreen = false },
            onMarkAllRead = {
                for (i in notificationsState.indices) {
                    notificationsState[i] = notificationsState[i].copy(isRead = true)
                }
                infoMessage = "Semua notifikasi ditandai dibaca"
            },
            onClearAll = {
                notificationsState.clear()
                infoMessage = "Semua notifikasi dihapus"
            },
            onMarkItemRead = { id ->
                val idx = notificationsState.indexOfFirst { it.id == id }
                if (idx >= 0) {
                    notificationsState[idx] = notificationsState[idx].copy(isRead = true)
                }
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
                streakCount += 1
                persistNow()
                showTransactionSheet = false
                pushNotification("${tx.type.label} Tercatat", "${tx.title} · ${formatFinletAmount(tx.amount, tx.currency, formatter)}")
                if (tx.type == TransactionType.PENGELUARAN) {
                    checkBudgetAlert(tx.categoryTag)
                }
                infoMessage = "${tx.type.label} tersimpan"
            }
        )
        return
    }

    val selectedCardObj = cardsState.firstOrNull { it.id == selectedCardFilterId }
    val filteredRecentTransactions = remember(transactionsState.size, selectedCardFilterId, selectedCategory, cardsState.size) {
        val baseList = if (selectedCardFilterId != null) {
            transactionsState.filter {
                it.sourceCardId == selectedCardFilterId || it.targetCardId == selectedCardFilterId
            }
        } else if (selectedCategory == CardCategory.SEMUA) {
            transactionsState.toList()
        } else {
            val validCardIds = cardsState.filter { it.category == selectedCategory }.map { it.id }.toSet()
            transactionsState.filter { it.sourceCardId in validCardIds || it.targetCardId in validCardIds }
        }
        baseList.take(5)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6F8))
    ) {
        when {
            showAnalyticsTab -> {
                AnalyticsBudgetScreen(
                    transactions = transactionsState,
                    budgets = budgetsState,
                    streakCount = streakCount,
                    jpyToIdrRate = jpyToIdrRate,
                    hideBalance = hideBalance,
                    onUpdateBudgetLimit = { tag, newLimit ->
                        val idx = budgetsState.indexOfFirst { it.categoryTag == tag }
                        if (idx >= 0) {
                            budgetsState[idx] = budgetsState[idx].copy(monthlyLimitIdr = newLimit)
                            persistNow()
                            infoMessage = "Anggaran $tag diperbarui"
                        }
                    }
                )
            }
            bottomTab == FinletBottomTab.SEARCH -> {
                SearchScreen(
                    cards = cardsState,
                    transactions = transactionsState,
                    hideBalance = hideBalance,
                    onOpenCardStudio = { showAddCardSheet = true },
                    onOpenTransactionSheet = { showTransactionSheet = true }
                )
            }
            bottomTab == FinletBottomTab.SETTINGS -> {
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
                        Text(
                            text = "Pengaturan",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111315)
                        )
                    }

                    item {
                        SettingsSectionTitle("Kenali myfinlet")
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Akun Demo", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            if (profile.isDemoAccount) {
                                                "Aktif · Menampilkan semua kartu & transaksi contoh"
                                            } else {
                                                "Nonaktif · Tampilan awal bersih untuk user"
                                            },
                                            fontSize = 12.sp,
                                            color = Color(0xFF6B7280)
                                        )
                                    }
                                    Switch(
                                        checked = profile.isDemoAccount,
                                        onCheckedChange = { applyDemoAccount(it) }
                                    )
                                }

                                HorizontalDivider(color = Color(0xFFF1F3F5))

                                SettingsActionRow(
                                    title = "Ulangi Tur Aplikasi",
                                    trailingText = "Panduan",
                                    onClick = {
                                        infoMessage = "Geser lensa bawah, tekan + untuk transaksi, atau buka tambah kartu"
                                    }
                                )
                            }
                        }
                    }

                    item {
                        SettingsSectionTitle("Pengingat & Notifikasi")
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Pengingat Catat Harian", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            if (dailyReminderEnabled) "Aktif · Menjaga streak pencatatan" else "Nonaktif",
                                            fontSize = 12.sp,
                                            color = Color(0xFF6B7280)
                                        )
                                    }
                                    Switch(
                                        checked = dailyReminderEnabled,
                                        onCheckedChange = {
                                            dailyReminderEnabled = it
                                            infoMessage = if (it) "Pengingat harian aktif" else "Pengingat harian nonaktif"
                                        }
                                    )
                                }

                                HorizontalDivider(color = Color(0xFFF1F3F5))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Peringatan Anggaran Bulanan", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            if (monthlyBudgetReminderEnabled) "Aktif saat pengeluaran menyentuh 80%" else "Nonaktif",
                                            fontSize = 12.sp,
                                            color = Color(0xFF6B7280)
                                        )
                                    }
                                    Switch(
                                        checked = monthlyBudgetReminderEnabled,
                                        onCheckedChange = {
                                            monthlyBudgetReminderEnabled = it
                                            infoMessage = if (it) "Peringatan anggaran aktif" else "Peringatan anggaran nonaktif"
                                        }
                                    )
                                }

                                HorizontalDivider(color = Color(0xFFF1F3F5))

                                SettingsActionRow(
                                    title = "Kirim Uji Coba Notifikasi",
                                    trailingText = "Uji",
                                    onClick = {
                                        pushNotification(
                                            title = "Uji Coba Pengingat myfinlet",
                                            detail = "Notifikasi terjadwal dan peringatan anggaran siap diuji."
                                        )
                                        infoMessage = "Notifikasi uji coba ditambahkan"
                                    }
                                )
                            }
                        }
                    }

                    item {
                        SettingsSectionTitle("Akun & Keamanan")
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SettingsActionRow(
                                    title = if (profile.isLoggedIn) "Akun (${profile.displayName})" else "Masuk / Login Akun",
                                    trailingText = if (profile.isLoggedIn) "Profil" else "Login",
                                    onClick = {
                                        if (profile.isLoggedIn) showProfileScreen = true else showLoginScreen = true
                                    }
                                )

                                HorizontalDivider(color = Color(0xFFF1F3F5))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Kunci Aplikasi (PIN)", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            if (appLockEnabled) "Aktif saat dibuka" else "Nonaktif",
                                            fontSize = 12.sp,
                                            color = Color(0xFF6B7280)
                                        )
                                    }
                                    Switch(
                                        checked = appLockEnabled,
                                        onCheckedChange = { enabled ->
                                            if (enabled && pinDraftInput.length < 4) {
                                                pinDraftInput = "1234"
                                            }
                                            appLockEnabled = enabled
                                            if (enabled) appLockPin = pinDraftInput.ifEmpty { "1234" }
                                            persistNow()
                                            infoMessage = if (enabled) "Kunci PIN aktif" else "Kunci PIN nonaktif"
                                        }
                                    )
                                }

                                if (appLockEnabled) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Sidik Jari / Biometrik", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                if (biometricEnabled) "Buka kunci dengan sidik jari" else "Hanya gunakan PIN",
                                                fontSize = 12.sp,
                                                color = Color(0xFF6B7280)
                                            )
                                        }
                                        Switch(
                                            checked = biometricEnabled,
                                            onCheckedChange = {
                                                biometricEnabled = it
                                                infoMessage = if (it) "Biometrik aktif" else "Biometrik nonaktif"
                                            }
                                        )
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = pinDraftInput,
                                            onValueChange = { pinDraftInput = it.filter { ch -> ch.isDigit() }.take(6) },
                                            label = { Text("PIN (min 4 digit)", fontSize = 12.sp) },
                                            visualTransformation = PasswordVisualTransformation(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Button(
                                            onClick = {
                                                if (pinDraftInput.length >= 4) {
                                                    appLockPin = pinDraftInput
                                                    persistNow()
                                                    infoMessage = "PIN disimpan"
                                                } else {
                                                    infoMessage = "PIN minimal 4 digit"
                                                }
                                            }
                                        ) {
                                            Text("Set PIN", fontSize = 12.sp)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                appLockPin = pinDraftInput.ifEmpty { "1234" }
                                                persistNow()
                                                isUnlocked = false
                                            }
                                        ) {
                                            Text("Kunci", fontSize = 12.sp)
                                        }
                                    }
                                }

                                HorizontalDivider(color = Color(0xFFF1F3F5))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Detail Kartu & Nominal", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            if (!hideBalance) "Nominal tampil jelas" else "Nominal disembunyikan",
                                            fontSize = 12.sp,
                                            color = Color(0xFF6B7280)
                                        )
                                    }
                                    Switch(
                                        checked = !hideBalance,
                                        onCheckedChange = { hideBalance = !it }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        SettingsSectionTitle("Manajemen Data")
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SettingsActionRow(
                                    title = "Kelola Kategori, Edit & Hapus Data",
                                    trailingText = "${categoriesState.size} kat · ${cardsState.size} kartu",
                                    onClick = { showDataManageScreen = true }
                                )
                                HorizontalDivider(color = Color(0xFFF1F3F5))
                                SettingsActionRow(
                                    title = "Daftar Kartu & Tambah Kartu",
                                    trailingText = "${cardsState.size} kartu",
                                    onClick = { showAddCardSheet = true }
                                )
                                HorizontalDivider(color = Color(0xFFF1F3F5))
                                SettingsActionRow(
                                    title = "Riwayat & Pencarian Transaksi",
                                    trailingText = "${transactionsState.size} catatan",
                                    onClick = { bottomTab = FinletBottomTab.SEARCH }
                                )
                                HorizontalDivider(color = Color(0xFFF1F3F5))
                                SettingsActionRow(
                                    title = "Anggaran & Analitik",
                                    trailingText = "${budgetsState.size} kategori",
                                    onClick = {
                                        showAnalyticsTab = true
                                        bottomTab = FinletBottomTab.HOME
                                    }
                                )
                                HorizontalDivider(color = Color(0xFFF1F3F5))
                                SettingsActionRow(
                                    title = "Ekspor & Impor Snapshot Lengkap",
                                    trailingText = "JSON",
                                    onClick = {
                                        backupTextInput = FinletJsonCodec.encodeSnapshot(
                                            FinletSnapshot(
                                                cards = cardsState.toList(),
                                                transactions = transactionsState.toList(),
                                                budgets = budgetsState.toList(),
                                                streakCount = streakCount,
                                                jpyToIdrRate = jpyToIdrRate,
                                                appLockEnabled = appLockEnabled,
                                                appLockPin = appLockPin,
                                                startTab = startTabLabel,
                                                customCategories = categoriesState.toList()
                                            )
                                        )
                                        showBackupDialog = true
                                    }
                                )
                            }
                        }
                    }

                    item {
                        SettingsSectionTitle("Preferensi & Tentang")
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SettingsActionRow(
                                    title = "Halaman Awal Saat Dibuka",
                                    trailingText = startTabLabel,
                                    onClick = {
                                        startTabLabel = when (startTabLabel) {
                                            "Home" -> "Kartu"
                                            "Kartu" -> "Dompet"
                                            else -> "Home"
                                        }
                                        persistNow()
                                        infoMessage = "Halaman awal: $startTabLabel"
                                    }
                                )

                                HorizontalDivider(color = Color(0xFFF1F3F5))

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Kurs Multi-Currency (1 JPY ke IDR)",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = jpyRateInput,
                                            onValueChange = { jpyRateInput = it.filter { ch -> ch.isDigit() } },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Button(
                                            onClick = {
                                                val parsedRate = jpyRateInput.toLongOrNull()
                                                if (parsedRate != null && parsedRate > 0L) {
                                                    jpyToIdrRate = parsedRate
                                                    persistNow()
                                                    infoMessage = "Kurs JPY = Rp$parsedRate disimpan"
                                                }
                                            }
                                        ) {
                                            Text("Simpan", fontSize = 12.sp)
                                        }
                                    }
                                }

                                HorizontalDivider(color = Color(0xFFF1F3F5))

                                MetricRow("Tentang myfinlet", "Make Every Penny myfinlet.")

                                OutlinedButton(
                                    onClick = {
                                        applyDemoAccount(false)
                                        budgetsState.clear()
                                        budgetsState.addAll(DefaultBudgetsProvider.defaultBudgets())
                                        categoriesState.clear()
                                        categoriesState.addAll(DefaultBudgetsProvider.defaultCategories())
                                        jpyToIdrRate = 105L
                                        jpyRateInput = "105"
                                        persistNow()
                                        infoMessage = "Data direset ke tampilan user bersih"
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Kosongkan Data ke Mode User")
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
                                                selectedCardFilterId = null
                                                showAnalyticsTab = false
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

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    modifier = Modifier.clickable { showAnalyticsTab = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.BarChart,
                                            contentDescription = "Analitik",
                                            tint = Color(0xFF523CE8),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text("Budget", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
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
                                        Text(
                                            text = streakCount.toString(),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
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
                                                selectedCardFilterId = null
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
                                                selectedCardFilterId = null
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
                                                selectedCardFilterId = null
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
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = sectionTitle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Ketuk kartu untuk detail · ${displayedCards.size} kartu",
                                    color = Color(0xFF6B7280),
                                    fontSize = 12.sp
                                )
                            }
                        }
                        item {
                            FinletCardStack(
                                cards = displayedCards,
                                hideBalance = hideBalance,
                                onCardClick = { card ->
                                    inspectedCardId = card.id
                                }
                            )
                        }
                    } else {
                        item {
                            DashedEmptyCardSlot(
                                onClick = { showAddCardSheet = true }
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (selectedCardObj != null) {
                                        "Transaksi · ${selectedCardObj.bankOrProvider}"
                                    } else {
                                        "Transaksi Terbaru"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color(0xFF111315)
                                )
                                if (selectedCardObj != null) {
                                    Text(
                                        text = selectedCardObj.cardName,
                                        fontSize = 12.sp,
                                        color = Color(0xFF6B7280)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (selectedCardObj != null) {
                                    TextButton(onClick = { selectedCardFilterId = null }) {
                                        Text("Reset", fontSize = 12.sp)
                                    }
                                }
                                TextButton(onClick = { showDataManageScreen = true }) {
                                    Text("Kelola", fontSize = 12.sp)
                                }
                                TextButton(onClick = { bottomTab = FinletBottomTab.SEARCH }) {
                                    Text("Semua", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    if (filteredRecentTransactions.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Belum ada transaksi pada pilihan ini",
                                        fontSize = 13.sp,
                                        color = Color(0xFF6B7280)
                                    )
                                    TextButton(onClick = { showTransactionSheet = true }) {
                                        Text("Catat +", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        items(filteredRecentTransactions, key = { "home_${it.id}" }) { tx ->
                            val cardLabel = cardsState.firstOrNull { it.id == tx.sourceCardId }?.bankOrProvider ?: "Akun"
                            val amountPrefix = when (tx.type) {
                                TransactionType.PEMASUKAN -> "+"
                                TransactionType.PENGELUARAN -> "-"
                                TransactionType.TRANSFER -> "⇄ "
                            }
                            val amountColor = when (tx.type) {
                                TransactionType.PEMASUKAN -> Color(0xFF15803D)
                                TransactionType.PENGELUARAN -> Color(0xFF111315)
                                TransactionType.TRANSFER -> Color(0xFF523CE8)
                            }
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showDataManageScreen = true }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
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
                                            text = "${tx.categoryTag} · $cardLabel",
                                            fontSize = 12.sp,
                                            color = Color(0xFF6B7280)
                                        )
                                    }
                                    Text(
                                        text = if (hideBalance) "••••••" else "$amountPrefix${formatFinletAmount(tx.amount, tx.currency, formatter)}",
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
        }

        MyFinletTopBar(
            isScrolled = isScrolled,
            unreadNotifications = hasUnreadNotifications,
            onProfileClick = {
                if (profile.isLoggedIn) showProfileScreen = true else showLoginScreen = true
            },
            onNotificationClick = { showNotificationsScreen = true },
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
                onTurnOff = { applyDemoAccount(false) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            LiquidGlassIos26BottomBar(
                selectedTab = bottomTab,
                onSelectTab = { tab ->
                    bottomTab = tab
                    showAnalyticsTab = false
                    selectedCardFilterId = null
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

        if (showAddCardSheet) {
            FinletAddCardBottomSheet(
                initialCategory = if (selectedCategory == CardCategory.SEMUA) CardCategory.KREDIT else selectedCategory,
                onDismiss = { showAddCardSheet = false },
                onCardCreated = { newCard ->
                    cardsState.add(0, newCard)
                    selectedCategory = newCard.category
                    selectedCardFilterId = newCard.id
                    showAnalyticsTab = false
                    bottomTab = when (newCard.category) {
                        CardCategory.KREDIT -> FinletBottomTab.CARDS
                        CardCategory.DEBIT, CardCategory.LAINNYA -> FinletBottomTab.WALLET
                        CardCategory.SEMUA -> FinletBottomTab.HOME
                    }
                    persistNow()
                    showAddCardSheet = false
                    pushNotification("Kartu Baru Ditambahkan", "${newCard.bankOrProvider} · ${newCard.cardName}")
                    infoMessage = "Kartu ${newCard.bankOrProvider} ditambahkan"
                }
            )
        }

        val inspectedCard = cardsState.firstOrNull { it.id == inspectedCardId }
        if (inspectedCard != null) {
            FinletCardDetailBottomSheet(
                card = inspectedCard,
                allTransactions = transactionsState,
                hideBalance = hideBalance,
                formatter = formatter,
                onDismiss = { inspectedCardId = null },
                onOpenTransactionSheet = { showTransactionSheet = true },
                onPayOffBill = { targetCard ->
                    val idx = cardsState.indexOfFirst { it.id == targetCard.id }
                    if (idx >= 0) {
                        val current = cardsState[idx]
                        val used = (current.creditLimit - current.availableBalance).coerceAtLeast(0L)
                        if (used > 0L) {
                            cardsState[idx] = current.copy(availableBalance = current.creditLimit)
                            transactionsState.add(
                                0,
                                FinletTransaction(
                                    id = "tx_${System.currentTimeMillis()}",
                                    title = "Pembayaran tagihan",
                                    amount = used,
                                    currency = current.currency,
                                    type = TransactionType.PEMASUKAN,
                                    categoryTag = "Tagihan",
                                    sourceCardId = current.id,
                                    dateLabel = "Hari ini"
                                )
                            )
                            persistNow()
                            infoMessage = "Tagihan ${current.bankOrProvider} dilunasi"
                        } else {
                            infoMessage = "Tagihan sudah lunas"
                        }
                    }
                },
                onUpdateLimit = { targetCard, newLimit ->
                    val idx = cardsState.indexOfFirst { it.id == targetCard.id }
                    if (idx >= 0) {
                        val current = cardsState[idx]
                        val used = (current.creditLimit - current.availableBalance).coerceAtLeast(0L)
                        val updatedAvailable = (newLimit - used).coerceAtLeast(0L)
                        cardsState[idx] = current.copy(
                            creditLimit = newLimit,
                            availableBalance = updatedAvailable
                        )
                        persistNow()
                        infoMessage = "Limit ${current.bankOrProvider} diperbarui"
                    }
                }
            )
        }

        if (infoMessage != null) {
            Box(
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
}

private enum class CardPatternStyle {
    CLEAN,
    DIAGONAL_STRIPES,
    GEO_MESH,
    DARK_FACETS,
    BRUSHED_CURVE,
    PLAYFUL_BLUE,
    EMERALD_WAVE,
    ORBIT_DOTS
}

private data class CardDesignTemplate(
    val id: String,
    val bank: String,
    val fullName: String,
    val subBadge: String,
    val networkLabel: String,
    val kind: FinletCardKindOption,
    val startColor: Color,
    val endColor: Color,
    val isLightSurface: Boolean = false,
    val pattern: CardPatternStyle = CardPatternStyle.CLEAN
)

private val FinletCardTemplates = listOf(
    CardDesignTemplate(
        id = "mayapada_skorcard",
        bank = "Bank Mayapada",
        fullName = "Skorcard Visa",
        subBadge = "Skorcard",
        networkLabel = "VISA",
        kind = FinletCardKindOption.KREDIT,
        startColor = Color(0xFF1C1D21),
        endColor = Color(0xFF101114),
        pattern = CardPatternStyle.DIAGONAL_STRIPES
    ),
    CardDesignTemplate(
        id = "sinarmas_indigo",
        bank = "Bank Sinarmas",
        fullName = "Visa Indigo",
        subBadge = "INDIGO",
        networkLabel = "VISA",
        kind = FinletCardKindOption.KREDIT,
        startColor = Color(0xFFD9EEF0),
        endColor = Color(0xFFB7DDE0),
        isLightSurface = true,
        pattern = CardPatternStyle.GEO_MESH
    ),
    CardDesignTemplate(
        id = "sinarmas_platinum",
        bank = "Bank Sinarmas",
        fullName = "Visa Platinum",
        subBadge = "CASHBACK",
        networkLabel = "VISA Platinum",
        kind = FinletCardKindOption.KREDIT,
        startColor = Color(0xFF23252A),
        endColor = Color(0xFF121316),
        pattern = CardPatternStyle.DARK_FACETS
    ),
    CardDesignTemplate(
        id = "bca_amex",
        bank = "BCA",
        fullName = "American Express",
        subBadge = "PLATINUM",
        networkLabel = "AMEX",
        kind = FinletCardKindOption.KREDIT,
        startColor = Color(0xFFE3E6EA),
        endColor = Color(0xFFC5CBD3),
        isLightSurface = true,
        pattern = CardPatternStyle.GEO_MESH
    ),
    CardDesignTemplate(
        id = "bca_black_titanium",
        bank = "BCA",
        fullName = "Black Titanium Mastercard",
        subBadge = "BLACK titanium",
        networkLabel = "Mastercard",
        kind = FinletCardKindOption.KREDIT,
        startColor = Color(0xFF2B2D32),
        endColor = Color(0xFF141518),
        pattern = CardPatternStyle.BRUSHED_CURVE
    ),
    CardDesignTemplate(
        id = "bca_visa_signature",
        bank = "BCA",
        fullName = "Black Visa Signature",
        subBadge = "BLACK",
        networkLabel = "VISA Signature",
        kind = FinletCardKindOption.KREDIT,
        startColor = Color(0xFF26282D),
        endColor = Color(0xFF111215),
        pattern = CardPatternStyle.BRUSHED_CURVE
    ),
    CardDesignTemplate(
        id = "bca_blibli",
        bank = "BCA",
        fullName = "Blibli Mastercard",
        subBadge = "blibli platinum",
        networkLabel = "Mastercard",
        kind = FinletCardKindOption.KREDIT,
        startColor = Color(0xFF0095DA),
        endColor = Color(0xFF0072B5),
        pattern = CardPatternStyle.PLAYFUL_BLUE
    ),
    CardDesignTemplate(
        id = "mandiri_prioritas_world",
        bank = "Bank Mandiri",
        fullName = "Mandiri Prioritas World Credit",
        subBadge = "WORLD credit",
        networkLabel = "Mastercard",
        kind = FinletCardKindOption.KREDIT,
        startColor = Color(0xFF222429),
        endColor = Color(0xFF0E0F12),
        pattern = CardPatternStyle.ORBIT_DOTS
    ),
    CardDesignTemplate(
        id = "bca_paspor_debit",
        bank = "BCA",
        fullName = "Paspor BCA Mastercard",
        subBadge = "DEBIT",
        networkLabel = "Mastercard",
        kind = FinletCardKindOption.DEBIT,
        startColor = Color(0xFF1D4ED8),
        endColor = Color(0xFF1E3A8A),
        pattern = CardPatternStyle.BRUSHED_CURVE
    ),
    CardDesignTemplate(
        id = "gopay_paylater",
        bank = "GoPay",
        fullName = "GoPay Later Limit",
        subBadge = "PAYLATER",
        networkLabel = "QRIS",
        kind = FinletCardKindOption.PAYLATER,
        startColor = Color(0xFF059669),
        endColor = Color(0xFF047857),
        pattern = CardPatternStyle.EMERALD_WAVE
    )
)

private data class FinletCardSwatch(
    val label: String,
    val dotColor: Color,
    val startColor: Color,
    val endColor: Color
)

private val FinletCardSwatches = listOf(
    FinletCardSwatch("Grafit", Color(0xFF2B2D33), Color(0xFF34373E), Color(0xFF1B1D22)),
    FinletCardSwatch("Finlet Ungu", Color(0xFF523CE8), Color(0xFF6B56F6), Color(0xFF3E28C8)),
    FinletCardSwatch("Biru Laut", Color(0xFF2563EB), Color(0xFF3B82F6), Color(0xFF1D4ED8)),
    FinletCardSwatch("Zamrud", Color(0xFF059669), Color(0xFF10B981), Color(0xFF047857)),
    FinletCardSwatch("Senja", Color(0xFFEA580C), Color(0xFFF97316), Color(0xFFC2410C))
)

private enum class FinletCardKindOption(val label: String, val targetCategory: CardCategory) {
    KREDIT("Kredit", CardCategory.KREDIT),
    DEBIT("Debit", CardCategory.DEBIT),
    PAYLATER("PayLater", CardCategory.LAINNYA),
    PINJAMAN("Pinjaman", CardCategory.LAINNYA)
}

@Composable
private fun CardSimChip(
    modifier: Modifier = Modifier,
    width: Dp = 40.dp,
    height: Dp = 28.dp,
    isSilver: Boolean = false
) {
    val baseFill = if (isSilver) Color(0xFFD5D8DE) else Color(0xFFE7C778)
    val lineColor = if (isSilver) Color(0xFF8C929C) else Color(0xFFB59245)

    Canvas(
        modifier = modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(6.dp))
    ) {
        drawRoundRect(
            color = baseFill,
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )
        val w = size.width
        val h = size.height
        val stroke = 1.2.dp.toPx()
        drawLine(lineColor, Offset(w * 0.34f, 0f), Offset(w * 0.34f, h), strokeWidth = stroke)
        drawLine(lineColor, Offset(w * 0.66f, 0f), Offset(w * 0.66f, h), strokeWidth = stroke)
        drawLine(lineColor, Offset(0f, h * 0.35f), Offset(w * 0.34f, h * 0.35f), strokeWidth = stroke)
        drawLine(lineColor, Offset(0f, h * 0.65f), Offset(w * 0.34f, h * 0.65f), strokeWidth = stroke)
        drawLine(lineColor, Offset(w * 0.66f, h * 0.35f), Offset(w, h * 0.35f), strokeWidth = stroke)
        drawLine(lineColor, Offset(w * 0.66f, h * 0.65f), Offset(w, h * 0.65f), strokeWidth = stroke)
    }
}

@Composable
private fun CardGraphicArtwork(
    template: CardDesignTemplate?,
    startColor: Color,
    endColor: Color,
    bankText: String,
    productText: String,
    categoryText: String,
    modifier: Modifier = Modifier,
    isMini: Boolean = false
) {
    val isLight = template?.isLightSurface == true
    val primaryTextColor = if (isLight) Color(0xFF181A1F) else Color.White
    val secondaryTextColor = if (isLight) Color(0xFF4B5563) else Color.White.copy(alpha = 0.82f)
    val pattern = template?.pattern ?: CardPatternStyle.CLEAN

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (isMini) 6.dp else 22.dp))
            .background(Brush.linearGradient(colors = listOf(startColor, endColor)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (pattern) {
                CardPatternStyle.DIAGONAL_STRIPES -> {
                    val stripeColor = Color.White.copy(alpha = 0.92f)
                    for (i in 0..2) {
                        val offsetX = w * (0.14f + i * 0.16f)
                        val path = Path().apply {
                            moveTo(offsetX, h)
                            lineTo(offsetX + w * 0.24f, h * 0.44f)
                            lineTo(offsetX + w * 0.33f, h * 0.44f)
                            lineTo(offsetX + w * 0.09f, h)
                            close()
                        }
                        drawPath(path, stripeColor)
                    }
                }
                CardPatternStyle.GEO_MESH -> {
                    val meshColor = if (isLight) Color(0xFF64748B).copy(alpha = 0.28f) else Color.White.copy(alpha = 0.16f)
                    val s = 1.dp.toPx()
                    drawLine(meshColor, Offset(w * 0.45f, 0f), Offset(w, h * 0.65f), strokeWidth = s)
                    drawLine(meshColor, Offset(w * 0.62f, 0f), Offset(w * 0.38f, h), strokeWidth = s)
                    drawLine(meshColor, Offset(w * 0.28f, h), Offset(w, h * 0.28f), strokeWidth = s)
                    drawLine(meshColor, Offset(w * 0.78f, 0f), Offset(w * 0.92f, h), strokeWidth = s)
                }
                CardPatternStyle.DARK_FACETS -> {
                    val facet1 = Path().apply {
                        moveTo(w * 0.35f, 0f)
                        lineTo(w, 0f)
                        lineTo(w * 0.68f, h * 0.58f)
                        close()
                    }
                    val facet2 = Path().apply {
                        moveTo(w * 0.68f, h * 0.58f)
                        lineTo(w, h * 0.25f)
                        lineTo(w, h)
                        lineTo(w * 0.42f, h)
                        close()
                    }
                    drawPath(facet1, Color.White.copy(alpha = 0.06f))
                    drawPath(facet2, Color.White.copy(alpha = 0.09f))
                }
                CardPatternStyle.BRUSHED_CURVE -> {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.09f),
                        radius = h * 0.55f,
                        center = Offset(w * 0.62f, h * 0.48f),
                        style = Stroke(width = 16.dp.toPx())
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.06f),
                        radius = h * 0.38f,
                        center = Offset(w * 0.78f, h * 0.85f),
                        style = Stroke(width = 12.dp.toPx())
                    )
                }
                CardPatternStyle.PLAYFUL_BLUE -> {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.14f),
                        radius = h * 0.48f,
                        center = Offset(w * 0.54f, h * 0.62f)
                    )
                    drawArc(
                        color = Color.White.copy(alpha = 0.85f),
                        startAngle = 20f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(w * 0.44f, h * 0.46f),
                        size = Size(w * 0.22f, h * 0.28f),
                        style = Stroke(width = if (isMini) 1.5.dp.toPx() else 3.5.dp.toPx())
                    )
                }
                CardPatternStyle.EMERALD_WAVE -> {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.10f),
                        radius = h * 0.7f,
                        center = Offset(w * 0.85f, h * 0.2f)
                    )
                }
                CardPatternStyle.ORBIT_DOTS -> {
                    val center = Offset(w * 0.54f, h * 0.56f)
                    val radii = listOf(h * 0.16f, h * 0.28f, h * 0.40f, h * 0.52f)
                    radii.forEach { r ->
                        drawCircle(
                            color = Color.White.copy(alpha = 0.16f),
                            radius = r,
                            center = center,
                            style = Stroke(
                                width = 2.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 8f), 0f)
                            )
                        )
                    }
                }
                CardPatternStyle.CLEAN -> Unit
            }
        }

        if (!isMini) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = bankText.ifBlank { "myfinlet" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = template?.subBadge ?: "myfinlet",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = secondaryTextColor,
                        maxLines = 1
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CardSimChip(
                        width = 36.dp,
                        height = 26.dp,
                        isSilver = template != null
                    )
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = null,
                        tint = secondaryTextColor,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Column(
                    modifier = Modifier.align(Alignment.BottomStart),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = productText.ifBlank { categoryText },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = template?.networkLabel ?: categoryText.uppercase(Locale.ROOT),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    color = primaryTextColor,
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
        } else {
            CardSimChip(
                width = 9.dp,
                height = 6.dp,
                isSilver = true,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 3.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FinletAddCardBottomSheet(
    initialCategory: CardCategory,
    onDismiss: () -> Unit,
    onCardCreated: (FinletCard) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = false
    )

    var selectedSwatchIndex by remember { mutableIntStateOf(0) }
    var selectedTemplate by remember { mutableStateOf<CardDesignTemplate?>(null) }
    var showDesignGallerySheet by remember { mutableStateOf(false) }

    var bankInput by remember { mutableStateOf("BCA") }
    var productNameInput by remember { mutableStateOf("Kartu Harian") }
    var selectedKind by remember {
        mutableStateOf(
            when (initialCategory) {
                CardCategory.DEBIT -> FinletCardKindOption.DEBIT
                CardCategory.LAINNYA -> FinletCardKindOption.PAYLATER
                else -> FinletCardKindOption.KREDIT
            }
        )
    }
    var selectedCurrency by remember { mutableStateOf(CurrencyCode.IDR) }
    var balanceOrLimitInput by remember { mutableStateOf("") }

    var dueDay by remember { mutableIntStateOf(1) }
    var showDueDayGrid by remember { mutableStateOf(false) }

    var statementNote by remember { mutableStateOf("Belum diatur") }

    // 0 = Mati, 1..7 = 1 hari .. 7 hari
    var billingDelayDays by remember { mutableIntStateOf(3) }
    var showBillingDelayGrid by remember { mutableStateOf(false) }

    var showSharedLimitField by remember { mutableStateOf(false) }
    var sharedLimitInput by remember { mutableStateOf("") }
    var showExtraNoteField by remember { mutableStateOf(false) }
    var extraNoteInput by remember { mutableStateOf("") }
    var colorMenuExpanded by remember { mutableStateOf(false) }

    var showMissingDataAlert by remember { mutableStateOf(false) }

    LaunchedEffect(dueDay, showDueDayGrid) {
        if (showDueDayGrid) {
            delay(550L) // < 0.90 detik otomatis menutup grid setelah memilih tanggal
            showDueDayGrid = false
        }
    }

    LaunchedEffect(showMissingDataAlert) {
        if (showMissingDataAlert) {
            delay(2400L)
            showMissingDataAlert = false
        }
    }

    val activeSwatch = FinletCardSwatches[selectedSwatchIndex]
    val previewStartColor = selectedTemplate?.startColor ?: activeSwatch.startColor
    val previewEndColor = selectedTemplate?.endColor ?: activeSwatch.endColor
    val hasRequiredCardData = bankInput.isNotBlank() && productNameInput.isNotBlank()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = Color(0xFFF6F7F9),
        scrimColor = Color.Black.copy(alpha = 0.46f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD1D5DB))
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 560.dp) // Posisi awal sheet naik lebih tinggi hingga menutupi bagian Kredit
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Baris header: X | Tambah Kartu | ✓
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier
                        .size(44.dp)
                        .clickable(onClick = onDismiss)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = Color(0xFF111315),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = "Tambah Kartu",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111315)
                )

                Surface(
                    shape = CircleShape,
                    color = if (hasRequiredCardData) Color(0xFF523CE8) else Color(0xFFE2E4E9),
                    modifier = Modifier
                        .size(44.dp)
                        .clickable {
                            if (!hasRequiredCardData) {
                                showMissingDataAlert = true
                                return@clickable
                            }
                            val parsedAmount = balanceOrLimitInput
                                .filter { it.isDigit() }
                                .toLongOrNull() ?: 0L
                            val cleanBank = bankInput.trim()
                            val cleanName = productNameInput.trim()
                            val resolvedCategory = selectedKind.targetCategory

                            onCardCreated(
                                FinletCard(
                                    id = "card_${System.currentTimeMillis()}",
                                    bankOrProvider = cleanBank,
                                    cardName = cleanName,
                                    category = resolvedCategory,
                                    currency = selectedCurrency,
                                    availableBalance = parsedAmount,
                                    creditLimit = if (resolvedCategory == CardCategory.KREDIT) {
                                        parsedAmount.coerceAtLeast(1_000_000L)
                                    } else {
                                        parsedAmount
                                    },
                                    primaryColor = previewStartColor,
                                    secondaryColor = previewEndColor
                                )
                            )
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Simpan Kartu",
                            tint = if (hasRequiredCardData) Color.White else Color(0xFF9CA3AF),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Notifikasi peringatan di bawah tulisan "Tambah Kartu" jika data belum lengkap
            AnimatedVisibility(visible = showMissingDataAlert) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFDC2626),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF7F1D1D)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "!",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "lengkapi data kartu kamu dulu",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Pratinjau kartu interaktif dengan chip SIM
            CardGraphicArtwork(
                template = selectedTemplate,
                startColor = previewStartColor,
                endColor = previewEndColor,
                bankText = bankInput,
                productText = productNameInput,
                categoryText = selectedKind.label,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(186.dp)
            )

            // Baris kontrol: Warna | Desain | Memo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        modifier = Modifier.clickable { colorMenuExpanded = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(if (selectedTemplate != null) previewStartColor else activeSwatch.dotColor)
                            )
                            Text(
                                text = if (selectedTemplate != null) "Kustom" else activeSwatch.label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF111315)
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Pilih Warna",
                                tint = Color(0xFF4B5563),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = colorMenuExpanded,
                        onDismissRequest = { colorMenuExpanded = false }
                    ) {
                        FinletCardSwatches.forEachIndexed { idx, swatch ->
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(swatch.dotColor)
                                        )
                                        Text(swatch.label, fontSize = 13.sp)
                                    }
                                },
                                onClick = {
                                    selectedTemplate = null
                                    selectedSwatchIndex = idx
                                    colorMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                // Tombol "Desain" dengan ikon kartu mini
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    modifier = Modifier.clickable { showDesignGallerySheet = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CardGraphicArtwork(
                            template = selectedTemplate ?: FinletCardTemplates.first(),
                            startColor = previewStartColor,
                            endColor = previewEndColor,
                            bankText = "",
                            productText = "",
                            categoryText = "",
                            isMini = true,
                            modifier = Modifier.size(width = 28.dp, height = 18.dp)
                        )
                        Text(
                            text = "Desain",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF111315)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    modifier = Modifier.clickable { showExtraNoteField = !showExtraNoteField }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = null,
                            tint = Color(0xFF374151),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Memo",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF111315)
                        )
                    }
                }
            }

            // Input polos tanpa kotak tebal untuk Bank, Nama produk, dan Catatan
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PolosFieldRow(
                        label = "Bank",
                        value = bankInput,
                        onValueChange = {
                            bankInput = it
                            if (it.isNotBlank() && productNameInput.isNotBlank()) showMissingDataAlert = false
                        },
                        placeholder = "BCA"
                    )
                    HorizontalDivider(color = Color(0xFFF1F3F5))
                    PolosFieldRow(
                        label = "Nama produk",
                        value = productNameInput,
                        onValueChange = {
                            productNameInput = it
                            if (bankInput.isNotBlank() && it.isNotBlank()) showMissingDataAlert = false
                        },
                        placeholder = "Kartu Harian"
                    )
                    if (showExtraNoteField) {
                        HorizontalDivider(color = Color(0xFFF1F3F5))
                        PolosFieldRow(
                            label = "Catatan",
                            value = extraNoteInput,
                            onValueChange = { extraNoteInput = it },
                            placeholder = "Opsional"
                        )
                    }
                }
            }

            // Segmented control jenis kartu
            Surface(
                shape = CircleShape,
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFECEEF2)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FinletCardKindOption.entries.forEach { kind ->
                        val isSelected = selectedKind == kind
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (isSelected) Color(0xFF18191C) else Color.Transparent)
                                .clickable { selectedKind = kind }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = kind.label,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color(0xFF374151)
                            )
                        }
                    }
                }
            }

            // Mata uang & limit kredit/saldo awal polos
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedCurrency = if (selectedCurrency == CurrencyCode.IDR) {
                                    CurrencyCode.JPY
                                } else {
                                    CurrencyCode.IDR
                                }
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mata uang",
                            fontSize = 14.sp,
                            color = Color(0xFF374151)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFF3F4F6)
                            ) {
                                Text(
                                    text = if (selectedCurrency == CurrencyCode.IDR) "Rp" else "¥",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF374151),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = if (selectedCurrency == CurrencyCode.IDR) {
                                    "Rupiah Indonesia IDR"
                                } else {
                                    "Yen Jepang JPY"
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF111315)
                            )
                            Icon(
                                imageVector = Icons.Default.UnfoldMore,
                                contentDescription = "Ganti Mata Uang",
                                tint = Color(0xFF6B7280),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = Color(0xFFF1F3F5))

                    PolosFieldRow(
                        label = if (selectedKind == FinletCardKindOption.KREDIT) "Limit kredit" else "Saldo awal",
                        value = balanceOrLimitInput,
                        onValueChange = { balanceOrLimitInput = it.filter { ch -> ch.isDigit() } },
                        placeholder = "0",
                        keyboardType = KeyboardType.Number
                    )

                    if (showSharedLimitField) {
                        HorizontalDivider(color = Color(0xFFF1F3F5))
                        PolosFieldRow(
                            label = "Limit bersama",
                            value = sharedLimitInput,
                            onValueChange = { sharedLimitInput = it.filter { ch -> ch.isDigit() } },
                            placeholder = "0",
                            keyboardType = KeyboardType.Number
                        )
                    }
                }
            }

            // Chip jadwal & grid interaktif
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Tombol Jatuh tempo · X
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    modifier = Modifier.clickable {
                        showBillingDelayGrid = false
                        showDueDayGrid = !showDueDayGrid
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = Color(0xFF374151),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Jatuh tempo · $dueDay",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF111315)
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Color(0xFF6B7280),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Grid tanggal 1..31 yang menghilang otomatis < 0.90 detik setelah dipilih
                AnimatedVisibility(visible = showDueDayGrid) {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (1..31).toList().chunked(7).forEach { week ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    for (slot in 0 until 7) {
                                        val day = week.getOrNull(slot)
                                        if (day != null) {
                                            val isPicked = dueDay == day
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isPicked) Color(0xFF18191C) else Color.Transparent)
                                                    .clickable {
                                                        dueDay = day
                                                        showDueDayGrid = false
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = day.toString(),
                                                    fontSize = 13.sp,
                                                    fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isPicked) Color.White else Color(0xFF111315)
                                                )
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.size(38.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Tanggal cetak tagihan
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    modifier = Modifier.clickable {
                        statementNote = if (statementNote == "Belum diatur") "Setiap awal bulan" else "Belum diatur"
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = Color(0xFF374151),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Tanggal cetak tagihan · $statementNote",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF111315)
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Color(0xFF6B7280),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Tombol Ditagih setelah · X hari / Mati
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    modifier = Modifier.clickable {
                        showDueDayGrid = false
                        showBillingDelayGrid = !showBillingDelayGrid
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = Color(0xFF374151),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (billingDelayDays == 0) {
                                "Ditagih setelah · Mati"
                            } else {
                                "Ditagih setelah · $billingDelayDays hari"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF111315)
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Color(0xFF6B7280),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Grid Mati + 1..7 hari dengan caption orisinal myfinlet
                AnimatedVisibility(visible = showBillingDelayGrid) {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val isOff = billingDelayDays == 0
                            Surface(
                                shape = CircleShape,
                                color = if (isOff) Color(0xFF18191C) else Color(0xFFF3F4F6),
                                modifier = Modifier.clickable { billingDelayDays = 0 }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Block,
                                        contentDescription = null,
                                        tint = if (isOff) Color.White else Color(0xFF374151),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Mati",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isOff) Color.White else Color(0xFF111315)
                                    )
                                }
                            }

                            listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7)).forEach { rowDays ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    rowDays.forEach { d ->
                                        val selected = billingDelayDays == d
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (selected) Color(0xFF18191C) else Color.Transparent)
                                                .clickable { billingDelayDays = d }
                                                .padding(horizontal = 18.dp, vertical = 9.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$d hari",
                                                fontSize = 13.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) Color.White else Color(0xFF111315)
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Masa tenang sebelum tagihan aktif. Catatan di luar periode ini dihitung setelahnya.",
                                fontSize = 12.sp,
                                color = Color(0xFF6B7280),
                                lineHeight = 16.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(CircleShape)
                            .clickable { showSharedLimitField = !showSharedLimitField },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRoundRect(
                                color = Color(0xFFD1D5DB),
                                style = Stroke(
                                    width = 2.5f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                ),
                                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                            )
                        }
                        Text(
                            text = "+ Limit bersama",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF374151)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(CircleShape)
                            .clickable { showExtraNoteField = !showExtraNoteField },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRoundRect(
                                color = Color(0xFFD1D5DB),
                                style = Stroke(
                                    width = 2.5f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                ),
                                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                            )
                        }
                        Text(
                            text = "+ Detail kartu",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF374151)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (showDesignGallerySheet) {
        PilihTampilanKartuBottomSheet(
            initialSelectedTemplate = selectedTemplate,
            onDismiss = { showDesignGallerySheet = false },
            onApplyTemplate = { chosen ->
                selectedTemplate = chosen
                bankInput = chosen.bank
                productNameInput = chosen.fullName
                selectedKind = chosen.kind
                showMissingDataAlert = false
                showDesignGallerySheet = false
            }
        )
    }
}

@Composable
private fun PolosFieldRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color(0xFF374151),
            modifier = Modifier.width(108.dp)
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    fontSize = 14.sp,
                    color = Color(0xFF9CA3AF),
                    textAlign = TextAlign.End
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF111315),
                    textAlign = TextAlign.End
                ),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                cursorBrush = SolidColor(Color(0xFF523CE8)),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FinletCardDetailBottomSheet(
    card: FinletCard,
    allTransactions: List<FinletTransaction>,
    hideBalance: Boolean,
    formatter: NumberFormat,
    onDismiss: () -> Unit,
    onOpenTransactionSheet: () -> Unit,
    onPayOffBill: (FinletCard) -> Unit,
    onUpdateLimit: (FinletCard, Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    var periodIndex by remember { mutableIntStateOf(0) }
    val periods = listOf("Des 2026", "Nov 2026", "Okt 2026")
    var showLimitEditor by remember { mutableStateOf(false) }
    var limitInput by remember { mutableStateOf(card.creditLimit.toString()) }
    var showConvertInfo by remember { mutableStateOf(false) }

    val matchingTemplate = remember(card.bankOrProvider, card.cardName) {
        FinletCardTemplates.firstOrNull {
            it.bank.equals(card.bankOrProvider, ignoreCase = true) ||
                it.fullName.equals(card.cardName, ignoreCase = true)
        }
    }

    val cardTransactions = remember(allTransactions, card.id) {
        allTransactions.filter { it.sourceCardId == card.id || it.targetCardId == card.id }
    }

    val effectiveLimit = if (card.creditLimit > 0L) card.creditLimit else card.availableBalance.coerceAtLeast(1_000_000L)
    val usedAmount = (effectiveLimit - card.availableBalance).coerceAtLeast(0L)
    val usedPct = if (effectiveLimit > 0L) ((usedAmount * 100) / effectiveLimit).toInt().coerceIn(0, 100) else 0
    val progressFraction = (usedPct / 100f).coerceIn(0f, 1f)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = Color(0xFFF6F7F9),
        scrimColor = Color.Black.copy(alpha = 0.46f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD1D5DB))
                )
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header navigasi: < | < Des 2026 v > | Cari & ...
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier
                                .size(42.dp)
                                .clickable(onClick = onDismiss)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = "Kembali",
                                    tint = Color(0xFF111315)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable {
                                            periodIndex = (periodIndex + 1) % periods.size
                                        }
                                )
                                Text(
                                    text = periods[periodIndex],
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF111315)
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable {
                                            periodIndex = (periodIndex - 1 + periods.size) % periods.size
                                        }
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Cari",
                                    modifier = Modifier.size(18.dp)
                                )
                                Icon(
                                    imageVector = Icons.Default.MoreHoriz,
                                    contentDescription = "Opsi",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Kartu besar dengan chip SIM
                item {
                    CardGraphicArtwork(
                        template = matchingTemplate,
                        startColor = card.primaryColor,
                        endColor = card.secondaryColor,
                        bankText = card.bankOrProvider,
                        productText = card.cardName,
                        categoryText = card.category.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(194.dp)
                    )
                }

                // Kartu Sisa limit, progress bar, & Tagihan / Jatuh tempo
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (card.category == CardCategory.KREDIT) "Sisa limit" else "Saldo tersedia",
                                fontSize = 13.sp,
                                color = Color(0xFF6B7280)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (hideBalance) "••••••••" else formatFinletAmount(card.availableBalance, card.currency, formatter),
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF111315)
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFECEEF2)
                                ) {
                                    Text(
                                        text = "$usedPct% terpakai",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF4B5563),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE5E7EB))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progressFraction)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(Color(0xFF18191C))
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${formatFinletAmount(usedAmount, card.currency, formatter)} terpakai",
                                    fontSize = 12.sp,
                                    color = Color(0xFF6B7280)
                                )
                                Text(
                                    text = "dari ${formatFinletAmount(effectiveLimit, card.currency, formatter)}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF6B7280)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFF6F7F9),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "Tagihan",
                                            fontSize = 12.sp,
                                            color = Color(0xFF6B7280)
                                        )
                                        Text(
                                            text = if (hideBalance) "••••" else formatFinletAmount(usedAmount, card.currency, formatter),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF15803D)
                                        )
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Jatuh tempo 18 Des",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF111315)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (usedAmount == 0L) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                                        ) {
                                            Text(
                                                text = if (usedAmount == 0L) "Lunas" else "Aktif",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (usedAmount == 0L) Color(0xFF15803D) else Color(0xFFB45309),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Menu Convert Limit
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showConvertInfo = !showConvertInfo }
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CreditCard,
                                        contentDescription = null,
                                        tint = Color(0xFF374151),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Convert Limit",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF111315)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = Color(0xFF9CA3AF)
                                )
                            }
                            if (showConvertInfo) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Simulasi konversi limit kartu ${card.bankOrProvider} tersedia untuk cicilan dan pengaturan anggaran di myfinlet.",
                                    fontSize = 12.sp,
                                    color = Color(0xFF6B7280)
                                )
                            }
                        }
                    }
                }

                // Ringkasan bank & limit kartu
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = null,
                                tint = Color(0xFF374151),
                                modifier = Modifier.size(20.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = card.bankOrProvider,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111315)
                                )
                                Text(
                                    text = "${card.cardName} · Limit ${formatFinletAmount(effectiveLimit, card.currency, formatter)} · ${formatFinletAmount(usedAmount, card.currency, formatter)} terpakai",
                                    fontSize = 12.sp,
                                    color = Color(0xFF6B7280),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (showLimitEditor) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = limitInput,
                                    onValueChange = { limitInput = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Limit baru", fontSize = 12.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        val parsed = limitInput.toLongOrNull()
                                        if (parsed != null && parsed >= 0L) {
                                            onUpdateLimit(card, parsed)
                                            showLimitEditor = false
                                        }
                                    }
                                ) {
                                    Text("Simpan", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Riwayat transaksi kartu
                if (cardTransactions.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Belum ada transaksi tercatat pada kartu ini.",
                                fontSize = 13.sp,
                                color = Color(0xFF6B7280),
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(cardTransactions, key = { "detail_tx_${it.id}" }) { tx ->
                        val isIncome = tx.type == TransactionType.PEMASUKAN
                        val sign = if (isIncome) "+" else "-"
                        val color = if (isIncome) Color(0xFF15803D) else Color(0xFFDC2626)

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = tx.dateLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF6B7280)
                                )
                                Text(
                                    text = if (hideBalance) "••••" else "$sign${formatFinletAmount(tx.amount, tx.currency, formatter)}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = color
                                )
                            }

                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFFF3F4F6),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (isIncome) Icons.Default.SouthWest else Icons.Default.ShoppingBag,
                                                    contentDescription = null,
                                                    tint = color,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = tx.title,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF111315),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = tx.categoryTag,
                                                fontSize = 12.sp,
                                                color = Color(0xFF6B7280)
                                            )
                                        }
                                    }

                                    Text(
                                        text = if (hideBalance) "••••" else "$sign${formatFinletAmount(tx.amount, tx.currency, formatter)}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = color
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bar aksi bawah: Lunas | Ubah Limit | +
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clickable { onPayOffBill(card) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Lunas",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF16A34A)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(50.dp)
                        .clickable {
                            limitInput = effectiveLimit.toString()
                            showLimitEditor = !showLimitEditor
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Ubah Limit",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111315)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(50.dp)
                        .clickable(onClick = onOpenTransactionSheet)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah Transaksi",
                            tint = Color(0xFF111315),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PilihTampilanKartuBottomSheet(
    initialSelectedTemplate: CardDesignTemplate?,
    onDismiss: () -> Unit,
    onApplyTemplate: (CardDesignTemplate) -> Unit
) {
    val gallerySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var candidateTemplate by remember { mutableStateOf(initialSelectedTemplate ?: FinletCardTemplates.first()) }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var filterKind by remember { mutableStateOf<FinletCardKindOption?>(null) }
    var filterMenuExpanded by remember { mutableStateOf(false) }

    val filteredTemplates = remember(searchQuery, filterKind) {
        FinletCardTemplates.filter { tpl ->
            val matchesKind = filterKind == null || tpl.kind == filterKind
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                tpl.bank.contains(q, ignoreCase = true) ||
                tpl.fullName.contains(q, ignoreCase = true)
            matchesKind && matchesQuery
        }
    }

    val groupedByBank = remember(filteredTemplates) {
        filteredTemplates.groupBy { it.bank }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = gallerySheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = Color(0xFFF6F7F9),
        scrimColor = Color.Black.copy(alpha = 0.45f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD1D5DB))
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier
                        .size(44.dp)
                        .clickable(onClick = onDismiss)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = Color(0xFF111315),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = "Pilih Tampilan Kartu",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111315)
                )

                Surface(
                    shape = CircleShape,
                    color = Color(0xFF523CE8),
                    modifier = Modifier
                        .size(44.dp)
                        .clickable { onApplyTemplate(candidateTemplate) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Terapkan Tampilan",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    modifier = Modifier
                        .size(42.dp)
                        .clickable {
                            searchOpen = !searchOpen
                            if (!searchOpen) searchQuery = ""
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Cari Kartu",
                            tint = Color(0xFF111315),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Box {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        modifier = Modifier.clickable { filterMenuExpanded = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = filterKind?.label ?: "Semua",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF111315)
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = Color(0xFF4B5563),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = filterMenuExpanded,
                        onDismissRequest = { filterMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Semua") },
                            onClick = {
                                filterKind = null
                                filterMenuExpanded = false
                            }
                        )
                        FinletCardKindOption.entries.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt.label) },
                                onClick = {
                                    filterKind = opt
                                    filterMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .size(width = 18.dp, height = 12.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .border(0.5.dp, Color(0xFFD1D5DB), RoundedCornerShape(2.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .background(Color(0xFFDC2626))
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .background(Color.White)
                                )
                            }
                            Text(
                                text = "Indonesia",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF111315)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Color(0xFF4B5563),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (searchOpen) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari nama bank atau kartu...", fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                groupedByBank.forEach { (bankName, itemsInBank) ->
                    item(key = "header_$bankName") {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFECEDF0),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = bankName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111315)
                                )
                                Text(
                                    text = itemsInBank.size.toString(),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF6B7280)
                                )
                            }
                        }
                    }

                    val rows = itemsInBank.chunked(2)
                    items(rows, key = { row -> row.joinToString("_") { it.id } }) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { tpl ->
                                val isSelected = candidateTemplate.id == tpl.id
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { candidateTemplate = tpl },
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(108.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(
                                                width = if (isSelected) 2.5.dp else 0.dp,
                                                color = if (isSelected) Color(0xFF523CE8) else Color.Transparent,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                    ) {
                                        CardGalleryTileArtwork(template = tpl)
                                    }
                                    Text(
                                        text = tpl.fullName,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = Color(0xFF111315),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardGalleryTileArtwork(template: CardDesignTemplate) {
    val primaryTextColor = if (template.isLightSurface) Color(0xFF181A1F) else Color.White
    val secondaryTextColor = if (template.isLightSurface) Color(0xFF4B5563) else Color.White.copy(alpha = 0.85f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(template.startColor, template.endColor)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (template.pattern) {
                CardPatternStyle.DIAGONAL_STRIPES -> {
                    for (i in 0..2) {
                        val ox = w * (0.14f + i * 0.16f)
                        val p = Path().apply {
                            moveTo(ox, h)
                            lineTo(ox + w * 0.24f, h * 0.44f)
                            lineTo(ox + w * 0.33f, h * 0.44f)
                            lineTo(ox + w * 0.09f, h)
                            close()
                        }
                        drawPath(p, Color.White.copy(alpha = 0.92f))
                    }
                }
                CardPatternStyle.GEO_MESH -> {
                    val c = if (template.isLightSurface) Color(0xFF64748B).copy(alpha = 0.28f) else Color.White.copy(alpha = 0.16f)
                    val s = 0.8.dp.toPx()
                    drawLine(c, Offset(w * 0.4f, 0f), Offset(w, h * 0.7f), strokeWidth = s)
                    drawLine(c, Offset(w * 0.65f, 0f), Offset(w * 0.35f, h), strokeWidth = s)
                    drawLine(c, Offset(w * 0.25f, h), Offset(w, h * 0.25f), strokeWidth = s)
                }
                CardPatternStyle.DARK_FACETS -> {
                    val p = Path().apply {
                        moveTo(w * 0.45f, 0f)
                        lineTo(w, 0f)
                        lineTo(w, h)
                        lineTo(w * 0.38f, h)
                        close()
                    }
                    drawPath(p, Color.White.copy(alpha = 0.08f))
                }
                CardPatternStyle.BRUSHED_CURVE -> {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.10f),
                        radius = h * 0.56f,
                        center = Offset(w * 0.64f, h * 0.50f),
                        style = Stroke(width = 10.dp.toPx())
                    )
                }
                CardPatternStyle.PLAYFUL_BLUE -> {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.16f),
                        radius = h * 0.52f,
                        center = Offset(w * 0.55f, h * 0.65f)
                    )
                    drawArc(
                        color = Color.White.copy(alpha = 0.9f),
                        startAngle = 20f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(w * 0.43f, h * 0.45f),
                        size = Size(w * 0.24f, h * 0.30f),
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }
                CardPatternStyle.EMERALD_WAVE -> {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.12f),
                        radius = h * 0.75f,
                        center = Offset(w * 0.85f, h * 0.2f)
                    )
                }
                CardPatternStyle.ORBIT_DOTS -> {
                    val center = Offset(w * 0.54f, h * 0.56f)
                    listOf(h * 0.18f, h * 0.32f, h * 0.46f).forEach { r ->
                        drawCircle(
                            color = Color.White.copy(alpha = 0.18f),
                            radius = r,
                            center = center,
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 6f), 0f)
                            )
                        )
                    }
                }
                CardPatternStyle.CLEAN -> Unit
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = template.bank,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = primaryTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = template.subBadge,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = secondaryTextColor,
                    maxLines = 1
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CardSimChip(
                    width = 22.dp,
                    height = 16.dp,
                    isSilver = true
                )
                Icon(
                    imageVector = Icons.Default.Wifi,
                    contentDescription = null,
                    tint = secondaryTextColor,
                    modifier = Modifier.size(11.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = template.networkLabel,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = primaryTextColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun DashedEmptyCardSlot(
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    val dashStroke = Stroke(
        width = 3.5f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.65f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radiusPx = 22.dp.toPx()
            drawRoundRect(
                color = Color(0xFFD1D5DB),
                style = dashStroke,
                cornerRadius = CornerRadius(radiusPx, radiusPx)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah Kartu",
                        tint = Color(0xFF374151),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Text(
                text = "Mulai kartu pertamamu",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111315),
                textAlign = TextAlign.Center
            )
            Text(
                text = "Rekening bank, dompet digital, atau PayLater",
                fontSize = 12.sp,
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF4B5563),
        modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
    )
}

@Composable
private fun SettingsActionRow(
    title: String,
    trailingText: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF111315)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = trailingText,
                fontSize = 13.sp,
                color = Color(0xFF6B7280)
            )
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF9CA3AF),
                modifier = Modifier.size(18.dp)
            )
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
