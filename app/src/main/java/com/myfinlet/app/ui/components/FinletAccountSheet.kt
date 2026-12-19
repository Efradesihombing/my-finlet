package com.myfinlet.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.overflow.TextOverflow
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
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showSessionsSheet by remember { mutableStateOf(false) }
    var showActivitySheet by remember { mutableStateOf(false) }

    var confirmLogout by remember { mutableStateOf(false) }
    var confirmClearData by remember { mutableStateOf(false) }
    var confirmDeleteAccount by remember { mutableStateOf(false) }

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
                onClick = onDismiss
            )
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
            color = Color(0xFFF6F7FA).copy(alpha = 0.97f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
            shadowElevation = 18.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        modifier = Modifier
                            .size(42.dp)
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
                                        .clickable { showEditProfileDialog = true }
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

                            HorizontalDivider(color = Color(0xFFF1F3F5))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                AccountStatPill(label = "Kartu", value = cardCount.toString())
                                AccountStatPill(label = "Catatan", value = transactionCount.toString())
                                AccountStatPill(label = "Streak", value = "${streakCount}h")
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
                                title = "Ubah PIN / sandi",
                                subtitle = if (appLockEnabled) "Kunci aplikasi aktif" else "Atur kunci masuk lokal",
                                onClick = { showPinDialog = true }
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
                                subtitle = "Riwayat akses, PIN, & mode akun",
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
    }

    if (showEditProfileDialog) {
        var nameDraft by remember(profile.displayName) { mutableStateOf(profile.displayName) }
        var handleDraft by remember(profile.emailOrHandle) { mutableStateOf(profile.emailOrHandle) }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Edit Identitas myfinlet", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        label = { Text("Nama tampilan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = handleDraft,
                        onValueChange = { handleDraft = it },
                        label = { Text("Email atau handle") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanName = nameDraft.trim().ifEmpty { "Pengguna myfinlet" }
                        val cleanHandle = handleDraft.trim().ifEmpty { "user@myfinlet.local" }
                        onUpdateProfile(cleanName, cleanHandle)
                        showEditProfileDialog = false
                    }
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showPinDialog) {
        var pinDraft by remember(currentPin) { mutableStateOf(currentPin) }
        var lockDraft by remember(appLockEnabled) { mutableStateOf(appLockEnabled) }
        var bioDraft by remember(biometricEnabled) { mutableStateOf(biometricEnabled) }
        var pinError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("PIN & Keamanan Lokal", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Aktifkan Kunci PIN", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Switch(checked = lockDraft, onCheckedChange = { lockDraft = it })
                    }
                    OutlinedTextField(
                        value = pinDraft,
                        onValueChange = {
                            pinDraft = it.filter { ch -> ch.isDigit() }.take(6)
                            pinError = null
                        },
                        label = { Text("PIN (4–6 digit)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Biometrik / Sidik Jari", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Switch(checked = bioDraft, onCheckedChange = { bioDraft = it })
                    }
                    if (pinError != null) {
                        Text(pinError.orEmpty(), color = Color(0xFFDC2626), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (lockDraft && pinDraft.length < 4) {
                            pinError = "PIN minimal 4 digit."
                            return@Button
                        }
                        onUpdatePin(pinDraft.ifEmpty { "1234" }, lockDraft)
                        onToggleBiometric(bioDraft)
                        showPinDialog = false
                    }
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showSessionsSheet) {
        AlertDialog(
            onDismissRequest = { showSessionsSheet = false },
            title = { Text("Sesi Aktif", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Perangkat Android Saat Ini (Aktif)", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text("Penyimpanan: Lokal di perangkat (myfinlet)", fontSize = 12.sp, color = Color(0xFF6B7280))
                    Text("Terakhir diperbarui: $lastActiveLabel", fontSize = 12.sp, color = Color(0xFF6B7280))
                }
            },
            confirmButton = {
                TextButton(onClick = { showSessionsSheet = false }) {
                    Text("Tutup")
                }
            }
        )
    }

    if (showActivitySheet) {
        AlertDialog(
            onDismissRequest = { showActivitySheet = false },
            title = { Text("Aktivitas Akun", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Status kunci PIN: ${if (appLockEnabled) "Aktif" else "Nonaktif"}", fontSize = 13.sp)
                    Text("• Biometrik: ${if (biometricEnabled) "Diizinkan" else "Dimatikan"}", fontSize = 13.sp)
                    Text("• Mode akun: ${if (profile.isDemoAccount) "Demo" else "User Lokal"}", fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showActivitySheet = false }) {
                    Text("Tutup")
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
            text = { Text("Profil akun, PIN lokal, dan seluruh data keuangan di perangkat akan dihapus permanen.") },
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
private fun RowScope.AccountStatPill(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF6F7FA),
        modifier = Modifier.weight(1f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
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
