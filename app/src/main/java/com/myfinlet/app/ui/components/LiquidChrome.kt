package com.myfinlet.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class FinletBottomTab(val label: String) {
    HOME("Home"),
    CARDS("Kartu"),
    WALLET("Dompet"),
    SEARCH("Cari"),
    SETTINGS("Setelan")
}

@Composable
fun MyFinletTopBar(
    isScrolled: Boolean,
    unreadNotifications: Boolean = true,
    onProfileClick: () -> Unit,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerAlpha = if (isScrolled) 0.72f else 0.92f
    val blurRadius = if (isScrolled) 18.dp else 0.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        // Lapisan kaca transparan + blur saat di-scroll sehingga konten di bawah terlihat samar
        Box(
            modifier = Modifier
                .matchParentSize()
                .blur(blurRadius)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = containerAlpha),
                            Color.White.copy(alpha = containerAlpha * 0.85f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Foto Profil Kiri + Dot Indikator
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clickable(onClick = onProfileClick)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF1F2430), Color(0xFF4B5563))
                            )
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Foto Profil",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(22.dp)
                    )
                }
                if (unreadNotifications) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(Color(0xFF2820D8))
                            .border(1.5.dp, Color.White, CircleShape)
                    )
                }
            }

            // Judul Brand: "myfinlet" dengan "by efrade" sedikit ke kanan di bawahnya
            Column(
                horizontalAlignment = Alignment.Start,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Text(
                    text = "myfinlet",
                    fontFamily = FontFamily.Cursive,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Bold,
                    fontSize = 27.sp,
                    color = Color(0xFF2820D8),
                    letterSpacing = 0.4.sp
                )
                Text(
                    text = "by efrade",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF4B5563),
                    modifier = Modifier.padding(start = 34.dp)
                )
            }

            // Tombol Notifikasi Kanan + Dot Indikator
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clickable(onClick = onNotificationClick)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF3F4F6).copy(alpha = 0.9f),
                    modifier = Modifier
                        .size(44.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifikasi",
                            tint = Color(0xFF111315),
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
                if (unreadNotifications) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(Color(0xFF2820D8))
                            .border(1.5.dp, Color.White, CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
fun DemoModeLiquidBanner(
    visible: Boolean,
    onTurnOff: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            initialOffsetY = { it / 2 }
        ) + fadeIn(),
        exit = slideOutVertically(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            targetOffsetY = { it / 2 }
        ) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.78f),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.95f),
                            Color(0xFFE5E7EB).copy(alpha = 0.6f)
                        )
                    ),
                    shape = CircleShape
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFF111315),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Data Demo · Datamu aman",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF111315),
                        maxLines = 1
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0xFF111315).copy(alpha = 0.92f),
                    modifier = Modifier.clickable(onClick = onTurnOff)
                ) {
                    Text(
                        text = "Matikan",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun LiquidGlassIos26BottomBar(
    selectedTab: FinletBottomTab,
    onSelectTab: (FinletBottomTab) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = FinletBottomTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Kapsul Liquid Glass Utama
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(64.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.08f),
                    spotColor = Color.Black.copy(alpha = 0.12f)
                )
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.86f),
                            Color(0xFFF3F4F8).copy(alpha = 0.74f)
                        )
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.98f),
                            Color.White.copy(alpha = 0.35f)
                        )
                    ),
                    shape = CircleShape
                )
                .padding(4.dp)
        ) {
            val slotWidth = maxWidth / tabs.size
            val activePillWidth = (slotWidth + 14.dp).coerceAtMost(maxWidth * 0.36f)
            val targetOffset = ((slotWidth * selectedIndex) - 4.dp)
                .coerceAtLeast(0.dp)
                .coerceAtMost((maxWidth - activePillWidth).coerceAtLeast(0.dp))

            val animatedOffset by animateDpAsState(
                targetValue = targetOffset,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "liquidPillOffset"
            )

            // Indikator kaca cair yang meluncur mulus mengikuti tab aktif
            Box(
                modifier = Modifier
                    .offset(x = animatedOffset)
                    .width(activePillWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.98f),
                                Color(0xFFECEEF5).copy(alpha = 0.90f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.95f),
                        shape = CircleShape
                    )
            )

            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val icon: ImageVector = when (tab) {
                        FinletBottomTab.HOME -> if (isSelected) Icons.Filled.Home else Icons.Outlined.Home
                        FinletBottomTab.CARDS -> if (isSelected) Icons.Filled.CreditCard else Icons.Outlined.CreditCard
                        FinletBottomTab.WALLET -> if (isSelected) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
                        FinletBottomTab.SEARCH -> Icons.Filled.Search
                        FinletBottomTab.SETTINGS -> if (isSelected) Icons.Filled.Settings else Icons.Outlined.Settings
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectTab(tab) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    tint = Color(0xFF111315),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = tab.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111315),
                                    maxLines = 1
                                )
                            }
                        } else {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = Color(0xFF1F2937).copy(alpha = 0.85f),
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }
        }

        // Tombol Aksi "+" Ungu Liquid Glass di Kanan
        Box(
            modifier = Modifier
                .size(60.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = Color(0xFF5B46F6).copy(alpha = 0.25f),
                    spotColor = Color(0xFF5B46F6).copy(alpha = 0.35f)
                )
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF6D59FF),
                            Color(0xFF523CE8)
                        )
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.65f),
                            Color.White.copy(alpha = 0.12f)
                        )
                    ),
                    shape = CircleShape
                )
                .clickable(onClick = onAddClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Tambah",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
} 
