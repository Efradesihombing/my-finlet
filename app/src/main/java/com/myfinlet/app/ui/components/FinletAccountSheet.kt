package com.myfinlet.app.ui.components

import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.myfinlet.app.model.UserAccountProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FinletAccountSheet(
    profile: UserAccountProfile,
    cardCount: Int,
    transactionCount: Int,
    streakCount: Int,
    appLockEnabled: Boolean,
    biometricEnabled: Boolean,
    currentPin: String,
    onDismiss: () -> Unit,
    onUpdateProfile: (displayName: String, emailOrHandle: String) -> Unit,
    onUpdatePin: (newPin: String, enableLock: Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onSwitchAccount: () -> Unit,
    onLogout: () -> Unit,
    onClearAllData: () -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditProfileSheet by remember { mutableStateOf(false) }
    var showPasswordSheet by remember { mutableStateOf(false) }
    var showForgotPinConfirm by remember { mutableStateOf(false) }
    var showSessionsSheet by remember { mutableStateOf(false) }
    var showActivitySheet by remember { mutableStateOf(false) }

    var confirmLogout by remember { mutableStateOf(false) }
    var confirmClearData by remember { mutableStateOf(false) }
    var confirmDeleteAccount by remember { mutableStateOf(false) }

    val anySubSheetOpen = showEditProfileSheet || showPasswordSheet || showSessionsSheet || showActivitySheet
    val parentBlurRadius by animateDpAsState(
        targetValue = if (anySubSheetOpen) 14.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "accountSubSheetBlur"
    )

    val initials = remember(profile.displayName) {
        profile.displayName
            .trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "M" }
    }

    val formattedHandle = remember(profile.emailOrHandle, profile.displayName) {
        val raw = profile.emailOrHandle.trim()
        if (raw.contains("@")) raw
        else "@" + profile.displayName.lowercase(Locale.ROOT).replace(" ", "")
    }

    val lastActiveLabel = remember {
        SimpleDateFormat("dd MMM yyyy · HH:mm", Locale("id", "ID")).format(Date())
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF111315).copy(alpha = 0.34f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (!anySubSheetOpen) onDismiss() }
            )
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
            color = Color(0xFFF6F7FA).copy(alpha = 0.98f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
            shadowElevation = 18.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && parentBlurRadius > 0.dp) {
                        Modifier.blur(parentBlurRadius)
                    } else {
                        Modifier
                    }
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SheetGrabHandle()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircleIconAction(
                        icon = Icons.Default.Close,
                        contentDescription = "Tutup",
                        onClick = onDismiss
                    )

                    Text(
                        text = "Akun",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111315)
                    )

                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFECE7FE),
                        modifier = Modifier.clickable(onClick = onSwitchAccount)
                    ) {
                        Text(
                            text = "Ganti",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF523CE8),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFECEEF3)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(Color(0xFF18191C), Color(0xFF523CE8))
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = initials,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = profile.displayName,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF111315),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (profile.isDemoAccount) Color(0xFF523CE8)
                                                        else Color(0xFF16A34A)
                                                    )
                                            )
                                            Text(
                                                text = if (profile.isDemoAccount) {
                                                    "$formattedHandle · Mode Demo"
                                                } else {
                                                    "$formattedHandle · Ruang Lokal"
                                                },
                                                fontSize = 12.sp,
                                                color = Color(0xFF6B7280),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFF3F4F6),
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clickable { showEditProfileSheet = true }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit Profil",
                                            tint = Color(0xFF111315),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AccountStatCard(label = "Kartu", value = cardCount.toString())
                                AccountStatCard(label = "Catatan", value = transactionCount.toString())
                                AccountStatCard(label = "Streak", value = "${streakCount}h")
                            }
                        }
                    }

                    Text(
                        text = "Keamanan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4B5563),
                        modifier = Modifier.padding(start = 4.dp)
                    )

                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFECEEF3)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            AccountMenuRow(
                                icon = Icons.Default.Key,
                                iconTint = Color(0xFFD97706),
                                iconBg = Color(0xFFFEF3C7),
                                title = "Ubah kata sandi",
                                subtitle = if (appLockEnabled) "Kunci aplikasi aktif" else "Atur kata sandi lokal",
                                onClick = { showPasswordSheet = true }
                            )
                            HorizontalDivider(color = Color(0xFFF3F4F6), modifier = Modifier.padding(horizontal = 16.dp))
                            AccountMenuRow(
                                icon = Icons.Default.Devices,
                                iconTint = Color(0xFF2563EB),
                                iconBg = Color(0xFFDBEAFE),
                                title = "Sesi aktif",
                                subtitle = "Perangkat ini · Terakhir $lastActiveLabel",
                                onClick = { showSessionsSheet = true }
                            )
                            HorizontalDivider(color = Color(0xFFF3F4F6), modifier = Modifier.padding(horizontal = 16.dp))
                            AccountMenuRow(
                                icon = Icons.Default.History,
                                iconTint = Color(0xFF16A34A),
                                iconBg = Color(0xFFDCFCE7),
                                title = "Aktivitas akun",
                                subtitle = "Riwayat akses, sandi, & mode akun",
                                onClick = { showActivitySheet = true }
                            )
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFECEEF3)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            AccountDestructiveRow(
                                icon = Icons.AutoMirrored.Filled.Logout,
                                title = "Keluar",
                                color = Color(0xFFDC2626),
                                bg = Color(0xFFFEE2E2),
                                onClick = { confirmLogout = true }
                            )
                            HorizontalDivider(color = Color(0xFFF3F4F6), modifier = Modifier.padding(horizontal = 16.dp))
                            AccountDestructiveRow(
                                icon = Icons.Default.CleaningServices,
                                title = "Hapus data",
                                color = Color(0xFFDC2626),
                                bg = Color(0xFFFEE2E2),
                                onClick = { confirmClearData = true }
                            )
                            HorizontalDivider(color = Color(0xFFF3F4F6), modifier = Modifier.padding(horizontal = 16.dp))
                            AccountDestructiveRow(
                                icon = Icons.Default.DeleteForever,
                                title = "Hapus akun",
                                color = Color(0xFFB91C1C),
                                bg = Color(0xFFFECACA),
                                onClick = { confirmDeleteAccount = true }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        if (showEditProfileSheet) {
            EditIdentityLiquidSheet(
                currentName = profile.displayName,
                currentHandle = profile.emailOrHandle,
                onDismiss = { showEditProfileSheet = false },
                onSave = { cleanName, cleanHandle ->
                    onUpdateProfile(cleanName, cleanHandle)
                    showEditProfileSheet = false
                }
            )
        }

        if (showPasswordSheet) {
            ChangePasswordLiquidSheet(
                currentPassword = currentPin,
                appLockEnabled = appLockEnabled,
                biometricEnabled = biometricEnabled,
                onDismiss = { showPasswordSheet = false },
                onSavePassword = { newPassword, enableLock ->
                    onUpdatePin(newPassword, enableLock)
                    showPasswordSheet = false
                },
                onToggleBiometric = onToggleBiometric,
                onForgotPasswordClick = { showForgotPinConfirm = true }
            )
        }

        if (showSessionsSheet) {
            ActiveSessionsLiquidSheet(
                lastActiveLabel = lastActiveLabel,
                isDemoAccount = profile.isDemoAccount,
                onDismiss = { showSessionsSheet = false }
            )
        }

        if (showActivitySheet) {
            AccountActivityLiquidSheet(
                profile = profile,
                appLockEnabled = appLockEnabled,
                biometricEnabled = biometricEnabled,
                cardCount = cardCount,
                transactionCount = transactionCount,
                streakCount = streakCount,
                lastActiveLabel = lastActiveLabel,
                onDismiss = { showActivitySheet = false }
            )
        }
    }

    if (showForgotPinConfirm) {
        AlertDialog(
            onDismissRequest = { showForgotPinConfirm = false },
            title = { Text("Reset Kata Sandi?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Kunci aplikasi akan dinonaktifkan dan kata sandi lokal dikosongkan agar kamu bisa mengatur ulang.")
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF523CE8)),
                    onClick = {
                        showForgotPinConfirm = false
                        showPasswordSheet = false
                        onUpdatePin("", false)
                    }
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotPinConfirm = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Keluar dari Akun?", fontWeight = FontWeight.Bold) },
            text = { Text("Sesi akun aktif akan ditutup. Data lokal di perangkat tetap dapat diakses kembali saat masuk.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    onClick = {
                        confirmLogout = false
                        onLogout()
                    }
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmLogout = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (confirmClearData) {
        AlertDialog(
            onDismissRequest = { confirmClearData = false },
            title = { Text("Hapus Semua Data?", fontWeight = FontWeight.Bold) },
            text = { Text("Seluruh kartu, transaksi, anggaran, dan streak di perangkat akan dikosongkan. Akun tetap ada.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    onClick = {
                        confirmClearData = false
                        onClearAllData()
                    }
                ) {
                    Text("Hapus Data")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearData = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (confirmDeleteAccount) {
        AlertDialog(
            onDismissRequest = { confirmDeleteAccount = false },
            title = { Text("Hapus Akun myfinlet?", fontWeight = FontWeight.Bold) },
            text = { Text("Profil akun, kata sandi lokal, dan seluruh data keuangan di perangkat akan dihapus permanen.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C)),
                    onClick = {
                        confirmDeleteAccount = false
                        onDeleteAccount()
                    }
                ) {
                    Text("Hapus Akun")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteAccount = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun EditIdentityLiquidSheet(
    currentName: String,
    currentHandle: String,
    onDismiss: () -> Unit,
    onSave: (displayName: String, emailOrHandle: String) -> Unit
) {
    var nameDraft by remember(currentName) { mutableStateOf(currentName) }
    var handleDraft by remember(currentHandle) { mutableStateOf(currentHandle) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    SubLiquidSheet(
        title = "Edit Identitas",
        heightFraction = 0.56f,
        canConfirm = nameDraft.trim().isNotEmpty(),
        onDismiss = onDismiss,
        onConfirm = {
            val cleanName = nameDraft.trim()
            if (cleanName.isEmpty()) {
                errorMsg = "Nama tampilan wajib diisi."
                return@SubLiquidSheet
            }
            val cleanHandle = handleDraft.trim().ifEmpty { "user@myfinlet.local" }
            onSave(cleanName, cleanHandle)
        }
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFECEEF3)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                CleanRowInput(
                    label = "Username",
                    hint = "Wajib diisi",
                    value = nameDraft,
                    onValueChange = {
                        nameDraft = it
                        errorMsg = null
                    }
                )
                HorizontalDivider(color = Color(0xFFF3F4F6), modifier = Modifier.padding(horizontal = 16.dp))
                CleanRowInput(
                    label = "Email",
                    hint = "nama@myfinlet.local",
                    value = handleDraft,
                    onValueChange = { handleDraft = it }
                )
            }
        }

        if (errorMsg != null) {
            Text(
                text = errorMsg.orEmpty(),
                color = Color(0xFFDC2626),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ChangePasswordLiquidSheet(
    currentPassword: String,
    appLockEnabled: Boolean,
    biometricEnabled: Boolean,
    onDismiss: () -> Unit,
    onSavePassword: (newPassword: String, enableLock: Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onForgotPasswordClick: () -> Unit
) {
    var oldPassDraft by remember { mutableStateOf("") }
    var newPassDraft by remember { mutableStateOf("") }
    var confirmPassDraft by remember { mutableStateOf("") }
    var lockDraft by remember(appLockEnabled) { mutableStateOf(appLockEnabled) }
    var bioDraft by remember(biometricEnabled) { mutableStateOf(biometricEnabled) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val hasExistingPass = currentPassword.isNotBlank()
    val canConfirm = remember(lockDraft, oldPassDraft, newPassDraft, confirmPassDraft, hasExistingPass) {
        if (!lockDraft) true
        else {
            val oldOk = !hasExistingPass || oldPassDraft == currentPassword
            oldOk && newPassDraft.length >= 6 && newPassDraft == confirmPassDraft
        }
    }

    SubLiquidSheet(
        title = "Ubah Kata Sandi",
        heightFraction = 0.72f,
        canConfirm = canConfirm,
        onDismiss = onDismiss,
        onConfirm = {
            if (!lockDraft) {
                onToggleBiometric(bioDraft)
                onSavePassword(currentPassword, false)
                return@SubLiquidSheet
            }
            if (hasExistingPass && oldPassDraft != currentPassword) {
                errorMsg = "Kata sandi saat ini tidak sesuai."
                return@SubLiquidSheet
            }
            if (newPassDraft.length < 6) {
                errorMsg = "Kata sandi baru minimal 6 karakter."
                return@SubLiquidSheet
            }
            if (newPassDraft != confirmPassDraft) {
                errorMsg = "Konfirmasi kata sandi baru tidak cocok."
                return@SubLiquidSheet
            }
            onToggleBiometric(bioDraft)
            onSavePassword(newPassDraft, true)
        }
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFECEEF3)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                CleanPasswordRow(
                    label = "Kata sandi saat ini",
                    hint = if (hasExistingPass) "Wajib diisi" else "Belum diatur",
                    value = oldPassDraft,
                    onValueChange = {
                        oldPassDraft = it
                        errorMsg = null
                    }
                )
                HorizontalDivider(color = Color(0xFFF3F4F6), modifier = Modifier.padding(horizontal = 16.dp))
                CleanPasswordRow(
                    label = "Kata sandi baru",
                    hint = "Min. 6 karakter",
                    value = newPassDraft,
                    onValueChange = {
                        newPassDraft = it
                        errorMsg = null
                    }
                )
                HorizontalDivider(color = Color(0xFFF3F4F6), modifier = Modifier.padding(horizontal = 16.dp))
                CleanPasswordRow(
                    label = "Konfirmasi kata sandi baru",
                    hint = "Wajib diisi",
                    value = confirmPassDraft,
                    onValueChange = {
                        confirmPassDraft = it
                        errorMsg = null
                    }
                )
            }
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFECEEF3)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Kunci Aplikasi Aktif", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Minta kata sandi saat aplikasi dibuka", fontSize = 12.sp, color = Color(0xFF6B7280))
                    }
                    Switch(checked = lockDraft, onCheckedChange = { lockDraft = it })
                }
                HorizontalDivider(color = Color(0xFFF3F4F6))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Biometrik / Sidik Jari", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Buka kunci cepat di perangkat", fontSize = 12.sp, color = Color(0xFF6B7280))
                    }
                    Switch(checked = bioDraft, onCheckedChange = { bioDraft = it })
                }
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFECEEF3)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onForgotPasswordClick)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFEF3C7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HelpOutline,
                            contentDescription = null,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text("Lupa kata sandi", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF111315))
                        Text("Reset kunci lokal perangkat ini", fontSize = 12.sp, color = Color(0xFF6B7280))
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color(0xFF9CA3AF)
                )
            }
        }

        if (errorMsg != null) {
            Text(
                text = errorMsg.orEmpty(),
                color = Color(0xFFDC2626),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun CleanRowInput(
    label: String,
    hint: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF111315)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            if (value.isEmpty()) {
                Text(
                    text = hint,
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
                    color = Color(0xFF111315),
                    textAlign = TextAlign.End
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CleanPasswordRow(
    label: String,
    hint: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF111315),
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .width(136.dp)
                .padding(start = 8.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            if (value.isEmpty()) {
                Text(
                    text = hint,
                    fontSize = 13.sp,
                    color = Color(0xFF9CA3AF),
                    textAlign = TextAlign.End
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                textStyle = TextStyle(
                    fontSize = 14.sp,
                    color = Color(0xFF111315),
                    textAlign = TextAlign.End
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ActiveSessionsLiquidSheet(
    lastActiveLabel: String,
    isDemoAccount: Boolean,
    onDismiss: () -> Unit
) {
    SubLiquidSheet(
        title = "Sesi Aktif",
        heightFraction = 0.54f,
        canConfirm = false,
        onDismiss = onDismiss,
        onConfirm = {}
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFDBEAFE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Smartphone,
                            contentDescription = null,
                            tint = Color(0xFF2563EB)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Perangkat Android Saat Ini", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("Aktif · $lastActiveLabel", fontSize = 12.sp, color = Color(0xFF16A34A))
                    }
                }
                HorizontalDivider(color = Color(0xFFF3F4F6))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Penyimpanan", fontSize = 13.sp, color = Color(0xFF6B7280))
                    Text("Lokal (myfinlet)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Mode sesi", fontSize = 13.sp, color = Color(0xFF6B7280))
                    Text(if (isDemoAccount) "Akun Demo" else "Pengguna Lokal", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun AccountActivityLiquidSheet(
    profile: UserAccountProfile,
    appLockEnabled: Boolean,
    biometricEnabled: Boolean,
    cardCount: Int,
    transactionCount: Int,
    streakCount: Int,
    lastActiveLabel: String,
    onDismiss: () -> Unit
) {
    SubLiquidSheet(
        title = "Aktivitas Akun",
        heightFraction = 0.60f,
        canConfirm = false,
        onDismiss = onDismiss,
        onConfirm = {}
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
                ActivityItemRow("Akses ruang ${profile.displayName}", "Terakhir dibuka · $lastActiveLabel")
                HorizontalDivider(color = Color(0xFFF3F4F6))
                ActivityItemRow(
                    "Kunci & Biometrik",
                    "Kata sandi ${if (appLockEnabled) "aktif" else "nonaktif"} · Biometrik ${if (biometricEnabled) "aktif" else "nonaktif"}"
                )
                HorizontalDivider(color = Color(0xFFF3F4F6))
                ActivityItemRow(
                    "Ringkasan data lokal",
                    "$cardCount kartu · $transactionCount catatan · Streak ${streakCount}h"
                )
            }
        }
    }
}

@Composable
private fun ActivityItemRow(title: String, detail: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF111315))
        Text(detail, fontSize = 12.sp, color = Color(0xFF6B7280))
    }
}

@Composable
private fun SubLiquidSheet(
    title: String,
    heightFraction: Float,
    canConfirm: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111315).copy(alpha = 0.30f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = Color(0xFFF8F9FB).copy(alpha = 0.96f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.9f)),
            shadowElevation = 24.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(heightFraction)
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
                SheetGrabHandle()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircleIconAction(
                        icon = Icons.Default.Close,
                        contentDescription = "Tutup",
                        onClick = onDismiss
                    )

                    Text(
                        text = title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111315)
                    )

                    if (canConfirm) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF523CE8),
                            modifier = Modifier
                                .size(42.dp)
                                .clickable(onClick = onConfirm)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Simpan",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.size(42.dp))
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = content
                )
            }
        }
    }
}

@Composable
private fun SheetGrabHandle() {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(Color(0xFFCBD0D8))
        )
    }
}

@Composable
private fun CircleIconAction(
    icon: ImageVector,
    contentDescription: String,
    size: Dp = 42.dp,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        modifier = Modifier
            .size(size)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color(0xFF111315),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun RowScope.AccountStatCard(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF3F4F6),
        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        modifier = Modifier.weight(1f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111315))
            Text(label, fontSize = 11.sp, color = Color(0xFF6B7280))
        }
    }
}

@Composable
private fun AccountMenuRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF111315))
            Text(subtitle, fontSize = 12.sp, color = Color(0xFF6B7280), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color(0xFF9CA3AF)
        )
    }
}

@Composable
private fun AccountDestructiveRow(
    icon: ImageVector,
    title: String,
    color: Color,
    bg: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(19.dp))
        }
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
            modifier = Modifier.weight(1f)
        )
    }
}
