package com.myfinlet.app

import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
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
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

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
    var showAccountSheet by remember { mutableStateOf(false) }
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

    fun clearAllUserData() {
        cardsState.clear()
        transactionsState.clear()
        selectedCardFilterId = null
        inspectedCardId = null
        streakCount = 0
        showDemoBanner = false
        profile = profile.copy(isDemoAccount = false)
        persistNow()
        infoMessage = "Seluruh data lokal dihapus"
    }

    fun deleteLocalAccount() {
        clearAllUserData()
        appLockEnabled = false
        appLockPin = ""
        pinDraftInput = ""
        budgetsState.clear()
        budgetsState.addAll(DefaultBudgetsProvider.defaultBudgets())
        categoriesState.clear()
        categoriesState.addAll(DefaultBudgetsProvider.defaultCategories())
        profile = UserAccountProfile(
            isLoggedIn = false,
            displayName = "Tamu myfinlet",
            emailOrHandle = "user@myfinlet.local",
            isDemoAccount = false
        )
        persistNow()
        showAccountSheet = false
        dismissedInitialLogin = false
        showLoginScreen = true
        infoMessage = "Akun myfinlet dihapus"
    }

    LaunchedEffect(infoMessage) {
        if (infoMessage != null) {
            delay(1300L)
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
    val debitIdrTotal = debitCards.filter { it.currency == CurrencyCode.IDR }.sumOf { it.availableBalance }
    val debitJpyTotal = debitCards.filter { it.currency == CurrencyCode.JPY }.sumOf { it.availableBalance }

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
    val inspectedCardObj = cardsState.firstOrNull { it.id == inspectedCardId }
    val anyLiquidSheetOpen = showAddCardSheet || inspectedCardObj != null || showAccountSheet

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

    val backgroundBlurRadius by animateDpAsState(
        targetValue = if (anyLiquidSheetOpen) 16.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "liquidGlassBlur"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6F8))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && backgroundBlurRadius > 0.dp) {
                        Modifier.blur(backgroundBlurRadius)
                    } else {
                        Modifier
                    }
                )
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
                                                if (profile.isDemoAccount) "Aktif · Menampilkan semua kartu & transaksi contoh"
                                                else "Nonaktif · Tampilan awal bersih untuk user",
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
                                        onClick = { infoMessage = "Geser lensa bawah, tekan + untuk transaksi, atau buka tambah kartu" }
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
                                        title = "Akun (${profile.displayName})",
                                        trailingText = "Kelola",
                                        onClick = { showAccountSheet = true }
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
                                        Text("Kurs Multi-Currency (1 JPY ke IDR)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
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
                                            clearAllUserData()
                                            budgetsState.clear()
                                            budgetsState.addAll(DefaultBudgetsProvider.defaultBudgets())
                                            categoriesState.clear()
                                            categoriesState.addAll(DefaultBudgetsProvider.defaultCategories())
                                            jpyToIdrRate = 105L
                                            jpyRateInput = "105"
                                            persistNow()
                                            infoMessage = "Data direset ke mode user bersih"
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
                                        onDismissRequest = { categoryMenuExpanded = false },
                                        shape = RoundedCornerShape(18.dp),
                                        containerColor = Color.White,
                                        tonalElevation = 0.dp,
                                        shadowElevation = 6.dp
                                    ) {
                                        CardCategory.entries.forEach { cat ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = cat.title,
                                                        fontWeight = if (cat == selectedCategory) FontWeight.Bold else FontWeight.Medium,
                                                        color = Color(0xFF111315)
                                                    )
                                                },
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
                                            Icon(Icons.Default.BarChart, contentDescription = "Analitik", tint = Color(0xFF523CE8), modifier = Modifier.size(16.dp))
                                            Text("Budget", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                        }
                                    }

                                    Surface(shape = CircleShape, color = Color.White) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.LocalFireDepartment, contentDescription = "Streak", tint = Color(0xFF111315), modifier = Modifier.size(16.dp))
                                            Text(streakCount.toString(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
                            CardCategory.SEMUA -> listOfNotNull(kreditCards.firstOrNull(), debitCards.firstOrNull(), lainnyaCards.firstOrNull())
                            CardCategory.KREDIT -> kreditCards
                            CardCategory.DEBIT -> debitCards
                            CardCategory.LAINNYA -> lainnyaCards
                        }

                        if (displayedCards.isNotEmpty()) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Kartu Utama", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    TextButton(onClick = { showAddCardSheet = true }) {
                                        Text("+ Tambah", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                            item {
                                FinletCardStack(
                                    cards = displayedCards,
                                    hideBalance = hideBalance,
                                    onCardClick = { inspectedCardId = it.id }
                                )
                            }
                        } else {
                            item {
                                EmptyFirstCardPrompt(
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
                                Text(
                                    text = selectedCardObj?.let { "Transaksi · ${it.bankOrProvider}" } ?: "Transaksi Terbaru",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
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
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Belum ada transaksi pada pilihan ini", fontSize = 13.sp, color = Color(0xFF6B7280))
                                        TextButton(onClick = { showTransactionSheet = true }) {
                                            Text("Catat +", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        } else {
                            items(filteredRecentTransactions, key = { "home_${it.id}" }) { tx ->
                                val cardLabel = cardsState.firstOrNull { it.id == tx.sourceCardId }?.bankOrProvider ?: "Akun"
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    modifier = Modifier.fillMaxWidth().clickable { showDataManageScreen = true }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(tx.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("${tx.categoryTag} · $cardLabel", fontSize = 12.sp, color = Color(0xFF6B7280))
                                        }
                                        Text(
                                            text = if (hideBalance) "••••••" else formatFinletAmount(tx.amount, tx.currency, formatter),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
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
                    if (profile.isLoggedIn) showAccountSheet = true else showLoginScreen = true
                },
                onNotificationClick = { showNotificationsScreen = true },
                modifier = Modifier.align(Alignment.TopCenter)
            )

            Column(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FinletDemoGlassBanner(
                    visible = showDemoBanner,
                    onTurnOff = { applyDemoAccount(false) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                FinletInstagramStyleLiquidBottomBar(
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
        }

        if (showAddCardSheet) {
            QuickAddCardLiquidSheet(
                defaultCategory = if (selectedCategory == CardCategory.SEMUA) CardCategory.KREDIT else selectedCategory,
                onDismiss = { showAddCardSheet = false },
                onSaveCard = { newCard ->
                    cardsState.add(0, newCard)
                    persistNow()
                    showAddCardSheet = false
                    pushNotification("Kartu Ditambahkan", "${newCard.bankOrProvider} · ${newCard.cardName} siap digunakan.")
                    infoMessage = "Kartu ${newCard.bankOrProvider} ditambahkan"
                }
            )
        }

        if (inspectedCardObj != null) {
            QuickCardDetailLiquidSheet(
                card = inspectedCardObj,
                hideBalance = hideBalance,
                formatter = formatter,
                onDismiss = { inspectedCardId = null },
                onManageClick = {
                    inspectedCardId = null
                    showDataManageScreen = true
                }
            )
        }

        if (showAccountSheet) {
            FinletAccountSheet(
                profile = profile,
                cardCount = cardsState.size,
                transactionCount = transactionsState.size,
                streakCount = streakCount,
                appLockEnabled = appLockEnabled,
                biometricEnabled = biometricEnabled,
                currentPin = appLockPin.ifEmpty { pinDraftInput },
                onDismiss = { showAccountSheet = false },
                onUpdateProfile = { newName, newHandle ->
                    profile = profile.copy(displayName = newName, emailOrHandle = newHandle)
                    persistNow()
                    infoMessage = "Profil akun diperbarui"
                },
                onUpdatePin = { newPin, enableLock ->
                    appLockPin = newPin
                    pinDraftInput = newPin
                    appLockEnabled = enableLock
                    persistNow()
                    infoMessage = if (enableLock) "Kata sandi diperbarui" else "Kunci dinonaktifkan"
                },
                onToggleBiometric = { enabled ->
                    biometricEnabled = enabled
                    infoMessage = if (enabled) "Biometrik aktif" else "Biometrik nonaktif"
                },
                onSwitchAccount = {
                    showAccountSheet = false
                    dismissedInitialLogin = true
                    showLoginScreen = true
                },
                onLogout = {
                    showAccountSheet = false
                    profile = profile.copy(isLoggedIn = false)
                    dismissedInitialLogin = true
                    showLoginScreen = true
                    infoMessage = "Berhasil keluar"
                },
                onClearAllData = {
                    clearAllUserData()
                },
                onDeleteAccount = {
                    deleteLocalAccount()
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
                Surface(shape = CircleShape, color = Color(0xFF111315).copy(alpha = 0.88f)) {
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

@Composable
private fun EmptyFirstCardPrompt(onClick: () -> Unit) {
    val dashStroke = remember {
        Stroke(
            width = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
        )
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .drawBehind {
                drawRoundRect(
                    color = Color(0xFFD5D9E2),
                    cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                    style = dashStroke
                )
            }
            .clickable(onClick = onClick)
            .padding(vertical = 32.dp, horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFFF3F4F6),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah Kartu",
                        tint = Color(0xFF111315),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Text(
                text = "Mulai kartu pertamamu",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111315)
            )
            Text(
                text = "Rekening bank, dompet digital, atau PayLater",
                fontSize = 13.sp,
                color = Color(0xFF6B7280)
            )
        }
    }
}

@Composable
private fun QuickAddCardLiquidSheet(
    defaultCategory: CardCategory,
    onDismiss: () -> Unit,
    onSaveCard: (FinletCard) -> Unit
) {
    var bankInput by remember { mutableStateOf("") }
    var cardNameInput by remember { mutableStateOf("") }
    var balanceInput by remember { mutableStateOf("") }
    var limitInput by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf(defaultCategory) }
    var selectedCurrency by remember { mutableStateOf(CurrencyCode.IDR) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111315).copy(alpha = 0.34f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = Color(0xFFF8F9FB),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.9f)),
            shadowElevation = 22.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .width(38.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFCBD0D8))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        modifier = Modifier.size(42.dp).clickable(onClick = onDismiss)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color(0xFF111315), modifier = Modifier.size(20.dp))
                        }
                    }

                    Text("Tambah Kartu", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111315))

                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF523CE8),
                        modifier = Modifier.size(42.dp).clickable {
                            val cleanBank = bankInput.trim()
                            val cleanName = cardNameInput.trim()
                            if (cleanBank.isEmpty() || cleanName.isEmpty()) {
                                errorText = "Nama bank/penyedia dan nama kartu wajib diisi."
                                return@clickable
                            }
                            val balance = balanceInput.toLongOrNull() ?: 0L
                            val limit = if (selectedCat == CardCategory.DEBIT) balance else (limitInput.toLongOrNull() ?: balance)
                            val (primaryColor, secondaryColor) = when (selectedCat) {
                                CardCategory.KREDIT -> Color(0xFF18191C) to Color(0xFF523CE8)
                                CardCategory.DEBIT -> Color(0xFF0F766E) to Color(0xFF2563EB)
                                CardCategory.LAINNYA, CardCategory.SEMUA -> Color(0xFF312E81) to Color(0xFF7C3AED)
                            }
                            onSaveCard(
                                FinletCard(
                                    id = "card_${System.currentTimeMillis()}",
                                    bankOrProvider = cleanBank,
                                    cardName = cleanName,
                                    category = selectedCat,
                                    availableBalance = balance,
                                    creditLimit = limit,
                                    currency = selectedCurrency,
                                    primaryColor = primaryColor,
                                    secondaryColor = secondaryColor
                                )
                            )
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Check, contentDescription = "Simpan", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFECEEF3)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Kategori Kartu", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF6B7280))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(CardCategory.KREDIT, CardCategory.DEBIT, CardCategory.LAINNYA).forEach { cat ->
                                    FilterChip(
                                        selected = selectedCat == cat,
                                        onClick = { selectedCat = cat },
                                        label = { Text(cat.title, fontSize = 12.sp) },
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = bankInput,
                                onValueChange = { bankInput = it; errorText = null },
                                label = { Text("Bank / Penyedia (contoh: BCA, GoPay)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = cardNameInput,
                                onValueChange = { cardNameInput = it; errorText = null },
                                label = { Text("Nama Kartu / Rekening") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CurrencyCode.entries.forEach { curr ->
                                    FilterChip(
                                        selected = selectedCurrency == curr,
                                        onClick = { selectedCurrency = curr },
                                        label = { Text(curr.name, fontSize = 12.sp) },
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = balanceInput,
                                onValueChange = { balanceInput = it.filter { ch -> ch.isDigit() } },
                                label = { Text(if (selectedCat == CardCategory.DEBIT) "Saldo Saat Ini" else "Sisa Limit") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (selectedCat != CardCategory.DEBIT) {
                                OutlinedTextField(
                                    value = limitInput,
                                    onValueChange = { limitInput = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Total Limit Kartu") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    if (errorText != null) {
                        Text(errorText.orEmpty(), color = Color(0xFFDC2626), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickCardDetailLiquidSheet(
    card: FinletCard,
    hideBalance: Boolean,
    formatter: NumberFormat,
    onDismiss: () -> Unit,
    onManageClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111315).copy(alpha = 0.34f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = Color(0xFFF8F9FB),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${card.bankOrProvider} · ${card.cardName}", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup")
                    }
                }
                MetricRow("Kategori", card.category.title)
                MetricRow(
                    if (card.category == CardCategory.DEBIT) "Saldo" else "Sisa Limit",
                    if (hideBalance) "••••••" else formatFinletAmount(card.availableBalance, card.currency, formatter)
                )
                Button(
                    onClick = onManageClick,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Edit / Kelola di Manajemen Data")
                }
            }
        }
    }
}

@Composable
private fun FinletInstagramStyleLiquidBottomBar(
    selectedTab: FinletBottomTab,
    onSelectTab: (FinletBottomTab) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navTabs = remember {
        listOf(
            FinletBottomTab.HOME to ("Home" to Icons.Default.Home),
            FinletBottomTab.CARDS to ("Kartu" to Icons.Default.CreditCard),
            FinletBottomTab.WALLET to ("Dompet" to Icons.Default.AccountBalanceWallet),
            FinletBottomTab.SEARCH to ("Cari" to Icons.Default.Search),
            FinletBottomTab.SETTINGS to ("Setelan" to Icons.Default.Settings)
        )
    }
    val selectedIndex = navTabs.indexOfFirst { it.first == selectedTab }.coerceAtLeast(0)
    val coroutineScope = rememberCoroutineScope()

    var pillWidthPx by remember { mutableFloatStateOf(0f) }
    var pillHeightPx by remember { mutableFloatStateOf(0f) }
    val bubbleOffsetPx = remember { Animatable(0f) }
    var isSwipingBubble by remember { mutableStateOf(false) }

    val slotWidthPx = if (pillWidthPx > 0f) pillWidthPx / navTabs.size.toFloat() else 0f

    LaunchedEffect(selectedIndex, slotWidthPx, isSwipingBubble) {
        if (!isSwipingBubble && slotWidthPx > 0f) {
            bubbleOffsetPx.animateTo(
                targetValue = selectedIndex * slotWidthPx,
                animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMediumLow)
            )
        }
    }

    val activeIndexByDrag by remember {
        derivedStateOf {
            if (slotWidthPx <= 0f) selectedIndex
            else ((bubbleOffsetPx.value + slotWidthPx * 0.5f) / slotWidthPx).toInt().coerceIn(0, navTabs.lastIndex)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(62.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(1.dp, Color(0xFFECEEF2), CircleShape)
                .padding(4.dp)
                .onSizeChanged { size ->
                    pillWidthPx = size.width.toFloat()
                    pillHeightPx = size.height.toFloat()
                }
                .pointerInput(slotWidthPx, navTabs.size) {
                    if (slotWidthPx <= 0f) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { isSwipingBubble = true },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val maxOffset = (navTabs.lastIndex * slotWidthPx).coerceAtLeast(0f)
                            val next = (bubbleOffsetPx.value + dragAmount).coerceIn(0f, maxOffset)
                            coroutineScope.launch { bubbleOffsetPx.snapTo(next) }
                        },
                        onDragEnd = {
                            isSwipingBubble = false
                            val targetIdx = ((bubbleOffsetPx.value + slotWidthPx * 0.5f) / slotWidthPx)
                                .toInt().coerceIn(0, navTabs.lastIndex)
                            coroutineScope.launch {
                                bubbleOffsetPx.animateTo(
                                    targetValue = targetIdx * slotWidthPx,
                                    animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMediumLow)
                                )
                            }
                            onSelectTab(navTabs[targetIdx].first)
                        },
                        onDragCancel = { isSwipingBubble = false }
                    )
                }
        ) {
            if (slotWidthPx > 0f && pillHeightPx > 0f) {
                val bubbleWidthDp = with(LocalDensity.current) { slotWidthPx.toDp() }
                val bubbleHeightDp = with(LocalDensity.current) { pillHeightPx.toDp() }
                val bubbleScale by animateFloatAsState(
                    targetValue = if (isSwipingBubble) 1.04f else 1f,
                    animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
                    label = "liquidBubbleScale"
                )
                Box(
                    modifier = Modifier
                        .offset { IntOffset(bubbleOffsetPx.value.roundToInt(), 0) }
                        .width(bubbleWidthDp)
                        .height(bubbleHeightDp)
                        .graphicsLayer { scaleX = bubbleScale; scaleY = bubbleScale }
                        .clip(CircleShape)
                        .background(Color(0xFFF1F3F6))
                        .border(1.dp, Color(0xFFE4E7EC), CircleShape)
                )
            }

            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                navTabs.forEachIndexed { idx, (tab, meta) ->
                    val (label, icon) = meta
                    val isHighlighted = if (isSwipingBubble) idx == activeIndexByDrag else tab == selectedTab
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectTab(tab) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(icon, contentDescription = label, tint = if (isHighlighted) Color(0xFF111315) else Color(0xFF4B5563), modifier = Modifier.size(21.dp))
                        if (isHighlighted) {
                            Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF111315), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        Surface(
            shape = CircleShape,
            color = Color(0xFF674CE8),
            shadowElevation = 4.dp,
            modifier = Modifier.size(62.dp).clickable(onClick = onAddClick)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Transaksi", tint = Color.White, modifier = Modifier.size(28.dp))
            }
        }
    }
}

@Composable
private fun FinletDemoGlassBanner(
    visible: Boolean,
    onTurnOff: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!visible) return
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.90f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF523CE8), modifier = Modifier.size(16.dp))
                Text("Mode Contoh myfinlet · Jelajahi alur kartu & saldo", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1F2937), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Surface(shape = CircleShape, color = Color(0xFF18191C), modifier = Modifier.clickable(onClick = onTurnOff)) {
                Text("Matikan", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
            }
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4B5563), modifier = Modifier.padding(bottom = 6.dp, start = 4.dp))
}

@Composable
private fun SettingsActionRow(title: String, trailingText: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF111315))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(trailingText, fontSize = 13.sp, color = Color(0xFF6B7280))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun CategorySummaryRow(title: String, subtitle: String, amount: String, subAmount: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 4.dp),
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
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color(0xFF6B7280), fontSize = 14.sp)
        Text(value, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}
