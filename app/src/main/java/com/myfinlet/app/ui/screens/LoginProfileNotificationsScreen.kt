package com.myfinlet.app.ui.screens

import android.app.Activity
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.myfinlet.app.model.UserAccountProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val MyFinletBrandFontFamily: FontFamily = FontFamily.Cursive
private val MyFinletBylineFontFamily: FontFamily = FontFamily.SansSerif

// Isi dengan Web Client ID OAuth 2.0 (atau Firebase Web Client ID) jika sudah dikonfigurasi
private const val GOOGLE_WEB_CLIENT_ID = ""

@Composable
fun TrackingRevealBrandHeader(
    modifier: Modifier = Modifier,
    brandFontSize: TextUnit = 46.sp,
    bylineFontSize: TextUnit = 13.sp,
    bylineStartOffset: Dp = 46.dp
) {
    var playAnim by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        playAnim = true
    }

    val progress by animateFloatAsState(
        targetValue = if (playAnim) 1f else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "tracking_reveal_progress"
    )

    val brandTrackingSp = (-1.5f + (2.4f * progress)).sp
    val bylineTrackingSp = (-0.6f + (1.6f * progress)).sp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.alpha(progress.coerceIn(0.15f, 1f))
    ) {
        Text(
            text = "myfinlet",
            fontFamily = MyFinletBrandFontFamily,
            fontStyle = FontStyle.Italic,
            fontWeight = FontWeight.Bold,
            fontSize = brandFontSize,
            letterSpacing = brandTrackingSp,
            color = Color(0xFF432DD7),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = bylineStartOffset, top = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "by efrade",
                fontFamily = MyFinletBylineFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = bylineFontSize,
                letterSpacing = bylineTrackingSp,
                color = Color(0xFF4B5563),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MaskedSlideUpKeyedText(
    text: String,
    revealKey: Any,
    extraDelayMillis: Int,
    fontSize: TextUnit,
    fontWeight: FontWeight,
    color: Color,
    textAlign: TextAlign = TextAlign.Center,
    lineHeight: TextUnit = TextUnit.Unspecified,
    modifier: Modifier = Modifier
) {
    key(revealKey) {
        var revealed by remember { mutableStateOf(false) }

        LaunchedEffect(revealKey) {
            revealed = false
            if (extraDelayMillis > 0) {
                delay(extraDelayMillis.toLong())
            }
            revealed = true
        }

        val progress by animateFloatAsState(
            targetValue = if (revealed) 1f else 0f,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            label = "masked_slide_up_$extraDelayMillis"
        )

        Box(
            modifier = modifier.clipToBounds(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = fontSize,
                fontWeight = fontWeight,
                color = color,
                textAlign = textAlign,
                lineHeight = lineHeight,
                modifier = Modifier
                    .offset(y = ((1f - progress) * 28f).dp)
                    .alpha(progress)
            )
        }
    }
}

@Composable
private fun GoogleBrandMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(20.dp)) {
        val strokeWidth = size.minDimension * 0.19f
        val inset = strokeWidth / 2f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(inset, inset)
        val centerY = size.height * 0.50f
        val rightEdge = size.width - inset

        // Atas merah: dari sisi kanan-atas (-38 deg) menuju kiri-atas (-145 deg)
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -38f,
            sweepAngle = -107f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Kiri kuning: dari -145 deg (215 deg) ke kiri-bawah (125 deg)
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 215f,
            sweepAngle = -90f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Bawah hijau: dari 125 deg ke kanan-bawah (36 deg)
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 125f,
            sweepAngle = -89f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Kanan bawah biru: dari 36 deg ke 0 deg
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = 36f,
            sweepAngle = -36f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Palang horizontal "G" ke sisi kanan
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, centerY),
            end = Offset(rightEdge, centerY),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Butt
        )
    }
}

@Composable
fun LoginScreen(
    currentProfile: UserAccountProfile,
    showBackButton: Boolean = false,
    onDismiss: () -> Unit,
    onLoginSubmit: (displayName: String, emailOrHandle: String, activateDemo: Boolean) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var showEmailForm by remember { mutableStateOf(false) }
    var isRegisterMode by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var nameInput by remember {
        mutableStateOf(if (currentProfile.isLoggedIn) currentProfile.displayName else "")
    }
    var emailInput by remember {
        mutableStateOf(if (currentProfile.isLoggedIn) currentProfile.emailOrHandle else "")
    }
    var errorText by remember { mutableStateOf<String?>(null) }
    var legalDialogTitle by remember { mutableStateOf<String?>(null) }

    val headingText = if (isRegisterMode) {
        "Hii kamuu, mulai dari sini yuk"
    } else {
        "Hai, senang bertemu denganmu lagi"
    }

    val subtitleText = if (isRegisterMode) {
        "Buat akun dan mulai catat langkah kecil keuanganmu hari ini."
    } else {
        "Masuk dan jadikan setiap sen berharga."
    }

    fun startRealGoogleSignIn() {
        if (isGoogleLoading) return
        val activity = context as? Activity
        if (activity == null) {
            errorText = "Konteks Activity tidak tersedia untuk login Google."
            return
        }
        val clientId = GOOGLE_WEB_CLIENT_ID.trim()
        if (clientId.isEmpty()) {
            errorText = "Isi GOOGLE_WEB_CLIENT_ID terlebih dahulu agar login Google asli aktif."
            return
        }

        isGoogleLoading = true
        errorText = null

        coroutineScope.launch {
            try {
                val credentialManager = CredentialManager.create(activity)
                val googleOption = GetSignInWithGoogleOption.Builder(clientId).build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleOption)
                    .build()

                val result = credentialManager.getCredential(
                    context = activity,
                    request = request
                )
                val credential = result.credential
                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val resolvedName = googleCredential.displayName?.trim()
                        ?.takeIf { it.isNotEmpty() }
                        ?: googleCredential.id.substringBefore("@").ifEmpty { "Pengguna Google" }
                    val resolvedEmail = googleCredential.id.trim().ifEmpty { "google.account@gmail.com" }
                    onLoginSubmit(resolvedName, resolvedEmail, false)
                } else {
                    errorText = "Kredensial Google tidak dikenali."
                }
            } catch (_: GetCredentialCancellationException) {
                errorText = "Login Google dibatalkan."
            } catch (e: GetCredentialException) {
                errorText = e.message?.takeIf { it.isNotBlank() }
                    ?: "Gagal masuk dengan akun Google di perangkat ini."
            } catch (e: Exception) {
                errorText = e.message?.takeIf { it.isNotBlank() }
                    ?: "Terjadi kendala saat memproses login Google."
            } finally {
                isGoogleLoading = false
            }
        }
    }

    if (legalDialogTitle != null) {
        AlertDialog(
            onDismissRequest = { legalDialogTitle = null },
            title = {
                Text(
                    text = legalDialogTitle.orEmpty(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = if (legalDialogTitle == "Ketentuan Layanan") {
                        "my finlet membantu mencatat keuangan pribadi, kartu, anggaran, dan transaksi secara lokal di perangkatmu."
                    } else {
                        "Data kartu, transaksi, PIN, dan snapshot kamu disimpan secara lokal di perangkat tanpa dikirim ke server pihak ketiga."
                    },
                    fontSize = 13.sp,
                    color = Color(0xFF4B5563),
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { legalDialogTitle = null }) {
                    Text("Mengerti")
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6F8))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (showBackButton) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp, top = 12.dp)
                    .size(44.dp)
                    .background(Color.White, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Color(0xFF111315)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(52.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                TrackingRevealBrandHeader(
                    brandFontSize = 46.sp,
                    bylineFontSize = 13.sp,
                    bylineStartOffset = 46.dp
                )

                Spacer(modifier = Modifier.height(34.dp))

                MaskedSlideUpKeyedText(
                    text = headingText,
                    revealKey = isRegisterMode,
                    extraDelayMillis = 120,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF111315),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                MaskedSlideUpKeyedText(
                    text = subtitleText,
                    revealKey = isRegisterMode,
                    extraDelayMillis = 260,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF6B7280),
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                if (showEmailForm) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isRegisterMode) "Buat akun my finlet" else "Masuk dengan email",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color(0xFF111315)
                            )
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = {
                                    nameInput = it
                                    errorText = null
                                },
                                label = { Text("Nama panggilan") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = {
                                    emailInput = it
                                    errorText = null
                                },
                                label = { Text("Email atau @handle") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (errorText != null && !isGoogleLoading) {
                                Text(
                                    text = errorText.orEmpty(),
                                    fontSize = 12.sp,
                                    color = Color(0xFFDC2626)
                                )
                            }
                            Button(
                                onClick = {
                                    val cleanName = nameInput.trim()
                                    val cleanEmail = emailInput.trim()
                                    if (cleanName.isEmpty() && cleanEmail.isEmpty()) {
                                        errorText = "Isi nama atau email terlebih dahulu."
                                    } else {
                                        val finalName = cleanName.ifEmpty {
                                            cleanEmail.substringBefore("@").ifEmpty { "Pengguna my finlet" }
                                        }
                                        val finalEmail = cleanEmail.ifEmpty { "user@myfinlet.local" }
                                        onLoginSubmit(finalName, finalEmail, false)
                                    }
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111315)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = if (isRegisterMode) "Masuk" else "Lanjutkan",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                if (!showEmailForm && errorText != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = errorText.orEmpty(),
                        fontSize = 12.sp,
                        color = Color(0xFFDC2626),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = { startRealGoogleSignIn() },
                    enabled = !isGoogleLoading,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color(0xFFD1D5DB)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF111315)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (isGoogleLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        GoogleBrandMark()
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isGoogleLoading) "Menghubungkan ke Google..." else "Lanjutkan dengan Google",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = {
                        isRegisterMode = false
                        errorText = null
                        showEmailForm = !showEmailForm
                    },
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color(0xFFD1D5DB)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF111315)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Lanjutkan dengan email",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = "Lanjut tanpa akun",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF4B5563)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = "Baru di my finlet? ",
                        fontSize = 13.sp,
                        color = Color(0xFF6B7280)
                    )
                    Text(
                        text = "Buat akun",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111315),
                        modifier = Modifier.clickable {
                            isRegisterMode = true
                            errorText = null
                            showEmailForm = true
                        }
                    )
                }

                Text(
                    text = buildAnnotatedString {
                        append("Dengan melanjutkan, kamu setuju dengan ")
                        withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                            append("Ketentuan")
                        }
                        append(" dan ")
                        withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                            append("Kebijakan Privasi")
                        }
                        append(".")
                    },
                    fontSize = 11.sp,
                    color = Color(0xFF6B7280),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(top = 6.dp, bottom = 4.dp)
                        .clickable { legalDialogTitle = "Ketentuan Layanan & Privasi" }
                )
            }
        }
    }
}

@Composable
fun ProfileScreen(
    profile: UserAccountProfile,
    cardCount: Int,
    transactionCount: Int,
    streakCount: Int,
    onDismiss: () -> Unit,
    onOpenLogin: () -> Unit,
    onLogout: () -> Unit,
    onToggleDemoAccount: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6F8))
            .statusBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Profil Akun",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111315)
            )
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF523CE8).copy(alpha = 0.12f),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color(0xFF523CE8),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = profile.displayName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111315)
                    )
                    Text(
                        text = profile.emailOrHandle,
                        fontSize = 13.sp,
                        color = Color(0xFF6B7280)
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Jumlah Kartu", color = Color(0xFF6B7280), fontSize = 14.sp)
                    Text(cardCount.toString(), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Jumlah Transaksi", color = Color(0xFF6B7280), fontSize = 14.sp)
                    Text(transactionCount.toString(), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Streak Aktif", color = Color(0xFF6B7280), fontSize = 14.sp)
                    Text("$streakCount hari", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
                HorizontalDivider(color = Color(0xFFF1F3F5))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Mode Akun Demo", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Switch(
                        checked = profile.isDemoAccount,
                        onCheckedChange = onToggleDemoAccount
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onOpenLogin,
                modifier = Modifier.weight(1f)
            ) {
                Text("Ganti Akun")
            }
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111315)),
                modifier = Modifier.weight(1f)
            ) {
                Text("Keluar")
            }
        }
    }
} 
