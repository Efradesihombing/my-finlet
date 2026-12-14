package com.myfinlet.app.ui.screens

import android.content.Context
import android.content.ContextWrapper
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.myfinlet.app.model.FinletCard
import com.myfinlet.app.model.FinletTransaction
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
    onUpdateCardBalance: (cardId: String, newBalance: Long) -> Unit,
    onDeleteCard: (cardId: String) -> Unit,
    onDeleteTransaction: (txId: String) -> Unit
) {
    var newCatName by remember { mutableStateOf("") }
    var editingCardId by remember { mutableStateOf<String?>(null) }
    var balanceDraft by remember { mutableStateOf("") }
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
                                Text("${card.bankOrProvider} · ${card.cardName}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    text = "Saldo: ${formatFinletAmount(card.availableBalance, card.currency, formatter)}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF6B7280)
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        if (isEditing) {
                                            val parsed = balanceDraft.filter { it.isDigit() }.toLongOrNull()
                                            if (parsed != null) {
                                                onUpdateCardBalance(card.id, parsed)
                                            }
                                            editingCardId = null
                                        } else {
                                            editingCardId = card.id
                                            balanceDraft = card.availableBalance.toString()
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                                        contentDescription = "Edit Saldo",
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
                                value = balanceDraft,
                                onValueChange = { balanceDraft = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Saldo Baru (${card.currency.name})", fontSize = 12.sp) },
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
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = "${tx.categoryTag} · ${formatFinletAmount(tx.amount, tx.currency, formatter)}",
                                fontSize = 12.sp,
                                color = Color(0xFF6B7280)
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
            }
        }
    }
} 
