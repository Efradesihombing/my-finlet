package com.myfinlet.app.ui.screens

import android.content.Context
import android.content.ContextWrapper
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.myfinlet.app.model.CardCategory
import com.myfinlet.app.model.FinletCard
import com.myfinlet.app.model.FinletTransaction
import com.myfinlet.app.model.TransactionType
import com.myfinlet.app.ui.components.formatFinletAmount
import java.text.NumberFormat
import java.util.Locale

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}

@Composable
fun AppLockScreen(
    expectedPin: String,
    biometricEnabled: Boolean,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    var pinInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val canUseBiometric = remember(context, biometricEnabled) {
        if (!biometricEnabled) false
        else {
            val status = BiometricManager.from(context).canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK
            )
            status == BiometricManager.BIOMETRIC_SUCCESS
        }
    }

    fun launchBiometricPrompt() {
        val activity = context.findFragmentActivity() ?: return
        val executor = ContextCompat.getMainExecutor(context)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onUnlocked()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    errorText = errString.toString()
                }
            }
        )
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Buka Kunci my finlet")
            .setSubtitle("Verifikasi identitas dengan biometrik")
            .setNegativeButtonText("Gunakan PIN")
            .build()
        prompt.authenticate(promptInfo)
    }

    LaunchedEffect(canUseBiometric) {
        if (canUseBiometric) {
            launchBiometricPrompt()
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
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Kunci Aplikasi",
                        tint = Color(0xFF523CE8),
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = "my finlet Terkunci",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111315)
                    )
                    Text(
                        text = "Masukkan PIN atau gunakan biometrik untuk membuka aplikasi.",
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280)
                    )

                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { raw ->
                            pinInput = raw.filter { it.isDigit() }.take(6)
                            errorText = null
                        },
                        label = { Text("PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorText != null) {
                        Text(
                            text = errorText.orEmpty(),
                            fontSize = 12.sp,
                            color = Color(0xFFB91C1C)
                        )
                    }

                    Button(
                        onClick = {
                            if (expectedPin.isBlank() || pinInput == expectedPin) {
                                onUnlocked()
                            } else {
                                errorText = "PIN salah. Coba lagi."
                                pinInput = ""
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF523CE8)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Buka Kunci dengan PIN", fontWeight = FontWeight.Bold)
                    }

                    if (canUseBiometric) {
                        OutlinedButton(
                            onClick = { launchBiometricPrompt() },
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Buka dengan Biometrik", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DataManagementScreen(
    categories: List<String>,
    cards: List<FinletCard>,
    transactions: List<FinletTransaction>,
    onDismiss: () -> Unit,
    onAddCategory: (String) -> Unit,
    onRemoveCategory: (String) -> Unit,
    onUpdateCardDetails: (
        cardId: String,
        bankOrProvider: String,
        cardName: String,
        category: CardCategory,
        newBalance: Long,
        newLimit: Long
    ) -> Unit,
    onUpdateTransactionDetails: (
        txId: String,
        title: String,
        amount: Long,
        categoryTag: String,
        type: TransactionType,
        sourceCardId: String
    ) -> Unit,
    onDeleteCard: (cardId: String) -> Unit,
    onDeleteTransaction: (txId: String) -> Unit
) {
    var newCatName by remember { mutableStateOf("") }

    var editingCardId by remember { mutableStateOf<String?>(null) }
    var bankDraft by remember { mutableStateOf("") }
    var cardNameDraft by remember { mutableStateOf("") }
    var cardCategoryDraft by remember { mutableStateOf(CardCategory.DEBIT) }
    var balanceDraft by remember { mutableStateOf("") }
    var limitDraft by remember { mutableStateOf("") }

    var editingTxId by remember { mutableStateOf<String?>(null) }
    var txTitleDraft by remember { mutableStateOf("") }
    var txAmountDraft by remember { mutableStateOf("") }
    var txCategoryDraft by remember { mutableStateOf("") }
    var txTypeDraft by remember { mutableStateOf(TransactionType.PENGELUARAN) }
    var txSourceCardIdDraft by remember { mutableStateOf("") }

    val formatter = remember { NumberFormat.getNumberInstance(Locale.US) }

    Surface(
        color = Color(0xFFF5F6F8),
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Kembali")
                    }
                    Text(
                        text = "Kelola Data & Kategori",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111315)
                    )
                    Spacer(modifier = Modifier.width(48.dp))
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Kategori Kustom", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newCatName,
                                onValueChange = { newCatName = it },
                                placeholder = { Text("Nama kategori baru", fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val clean = newCatName.trim()
                                    if (clean.isNotEmpty()) {
                                        onAddCategory(clean)
                                        newCatName = ""
                                    }
                                },
                                shape = CircleShape
                            ) {
                                Text("Tambah", fontSize = 12.sp)
                            }
                        }

                        categories.forEach { cat ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(cat, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                if (categories.size > 1) {
                                    IconButton(onClick = { onRemoveCategory(cat) }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Hapus $cat",
                                            tint = Color(0xFFB91C1C),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("Kartu Aktif (${cards.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            items(cards, key = { it.id }) { card ->
                val isEditing = editingCardId == card.id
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${card.bankOrProvider} · ${card.cardName}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "${card.category.title} · Saldo: ${formatFinletAmount(card.availableBalance, card.currency, formatter)}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF6B7280)
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        if (isEditing) {
                                            val parsedBalance = balanceDraft.filter { it.isDigit() }.toLongOrNull()
                                            val parsedLimit = limitDraft.filter { it.isDigit() }.toLongOrNull()
                                            if (parsedBalance != null) {
                                                onUpdateCardDetails(
                                                    card.id,
                                                    bankDraft.trim().ifEmpty { card.bankOrProvider },
                                                    cardNameDraft.trim().ifEmpty { card.cardName },
                                                    cardCategoryDraft,
                                                    parsedBalance,
                                                    parsedLimit ?: card.creditLimit
                                                )
                                            }
                                            editingCardId = null
                                        } else {
                                            editingCardId = card.id
                                            bankDraft = card.bankOrProvider
                                            cardNameDraft = card.cardName
                                            cardCategoryDraft = card.category
                                            balanceDraft = card.availableBalance.toString()
                                            limitDraft = card.creditLimit.toString()
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                                        contentDescription = "Edit Kartu",
                                        tint = Color(0xFF523CE8),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { onDeleteCard(card.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Hapus Kartu",
                                        tint = Color(0xFFB91C1C),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        if (isEditing) {
                            OutlinedTextField(
                                value = bankDraft,
                                onValueChange = { bankDraft = it },
                                label = { Text("Bank / Penyedia", fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = cardNameDraft,
                                onValueChange = { cardNameDraft = it },
                                label = { Text("Nama Kartu / Dompet", fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                listOf(CardCategory.KREDIT, CardCategory.DEBIT, CardCategory.LAINNYA).forEach { catOption ->
                                    FilterChip(
                                        selected = cardCategoryDraft == catOption,
                                        onClick = { cardCategoryDraft = catOption },
                                        label = { Text(catOption.title, fontSize = 12.sp) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = balanceDraft,
                                onValueChange = { balanceDraft = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Saldo (${card.currency.name})", fontSize = 12.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = limitDraft,
                                onValueChange = { limitDraft = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Limit (${card.currency.name})", fontSize = 12.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            item {
                Text("Riwayat Transaksi (${transactions.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            items(transactions, key = { it.id }) { tx ->
                val isEditingTx = editingTxId == tx.id
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tx.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    text = "${tx.type.label} · ${tx.categoryTag} · ${formatFinletAmount(tx.amount, tx.currency, formatter)}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF6B7280)
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        if (isEditingTx) {
                                            val parsedAmount = txAmountDraft.filter { it.isDigit() }.toLongOrNull()
                                            if (parsedAmount != null && parsedAmount > 0L) {
                                                onUpdateTransactionDetails(
                                                    tx.id,
                                                    txTitleDraft.trim().ifEmpty { tx.title },
                                                    parsedAmount,
                                                    txCategoryDraft.trim().ifEmpty { tx.categoryTag },
                                                    txTypeDraft,
                                                    txSourceCardIdDraft.ifEmpty { tx.sourceCardId }
                                                )
                                            }
                                            editingTxId = null
                                        } else {
                                            editingTxId = tx.id
                                            txTitleDraft = tx.title
                                            txAmountDraft = tx.amount.toString()
                                            txCategoryDraft = tx.categoryTag
                                            txTypeDraft = tx.type
                                            txSourceCardIdDraft = tx.sourceCardId
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isEditingTx) Icons.Default.Check else Icons.Default.Edit,
                                        contentDescription = "Edit Transaksi",
                                        tint = Color(0xFF523CE8),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { onDeleteTransaction(tx.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Hapus Transaksi",
                                        tint = Color(0xFFB91C1C),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        if (isEditingTx) {
                            OutlinedTextField(
                                value = txTitleDraft,
                                onValueChange = { txTitleDraft = it },
                                label = { Text("Judul Transaksi", fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = txAmountDraft,
                                onValueChange = { txAmountDraft = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Nominal (${tx.currency.name})", fontSize = 12.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = txCategoryDraft,
                                onValueChange = { txCategoryDraft = it },
                                label = { Text("Kategori", fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                TransactionType.entries.forEach { t ->
                                    FilterChip(
                                        selected = txTypeDraft == t,
                                        onClick = { txTypeDraft = t },
                                        label = { Text(t.label, fontSize = 12.sp) }
                                    )
                                }
                            }
                            if (cards.isNotEmpty()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.horizontalScroll(rememberScrollState())
                                ) {
                                    cards.forEach { c ->
                                        FilterChip(
                                            selected = txSourceCardIdDraft == c.id,
                                            onClick = { txSourceCardIdDraft = c.id },
                                            label = { Text(c.bankOrProvider, fontSize = 12.sp) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
} 
