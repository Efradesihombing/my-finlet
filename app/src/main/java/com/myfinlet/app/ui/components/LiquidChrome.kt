package com.myfinlet.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.roundToInt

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
    val containerAlpha = if (isScrolled) 0.36f else 0.74f
    val blurRadius = if (isScrolled) 14.dp else 0.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .blur(blurRadius)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = containerAlpha),
                            Color.White.copy(alpha = containerAlpha * 0.55f),
                            Color.Transparent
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
                        .border(1.5.dp, Color.White.copy(alpha = 0.92f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Foto Profil",
                        tint = Color.White.copy(alpha = 0.92f),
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

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clickable(onClick = onNotificationClick)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.52f),
                    modifier = Modifier
                        .size(44.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.92f), CircleShape)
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
            color = Color.White.copy(alpha = 0.34f),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.3.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.96f),
                            Color.White.copy(alpha = 0.22f),
                            Color.White.copy(alpha = 0.85f)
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
                    color = Color(0xFF111315).copy(alpha = 0.88f),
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
    val density = LocalDensity.current

    var isDragging by remember { mutableStateOf(false) }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    var pullVelocityPx by remember { mutableFloatStateOf(0f) }

    val pullIntensity = (abs(pullVelocityPx) / 28f).coerceIn(0f, 1f)
    val targetStretchX = if (isDragging) 1f + (0.14f * pullIntensity) else 1f
    val targetStretchY = if (isDragging) 1f - (0.06f * pullIntensity) + (0.05f * pullIntensity) else 1.06f

    val stretchX by animateFloatAsState(
        targetValue = targetStretchX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "liquidStretchX"
    )
    val stretchY by animateFloatAsState(
        targetValue = targetStretchY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "liquidStretchY"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Kapsul Liquid Glass Bening (Clear) dengan Efek Tarikan & Pembiasan Tepi Kaca
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(64.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.05f),
                    spotColor = Color.Black.copy(alpha = 0.08f)
                )
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.18f),
                            Color.White.copy(alpha = 0.07f),
                            Color.White.copy(alpha = 0.16f)
                        )
                    )
                )
                .border(
                    width = 1.4.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.96f),
                            Color.White.copy(alpha = 0.22f),
                            Color.White.copy(alpha = 0.90f)
                        )
                    ),
                    shape = CircleShape
                )
                .padding(4.dp)
        ) {
            // Kilau lensa di pinggir kiri & kanan kapsul kaca
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.height / 2f
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.34f),
                            Color.Transparent,
                            Color.Transparent,
                            Color.White.copy(alpha = 0.34f)
                        )
                    ),
                    size = size,
                    cornerRadius = CornerRadius(r, r)
                )
            }

            val totalInnerWidth = maxWidth
            val activePillWidth = 98.dp
            val inactiveSlotWidth = (totalInnerWidth - activePillWidth) / (tabs.size - 1)

            val baseTargetOffset = (inactiveSlotWidth * selectedIndex)
                .coerceAtLeast(0.dp)
                .coerceAtMost((totalInnerWidth - activePillWidth).coerceAtLeast(0.dp))

            val dragOffsetDp = with(density) { dragOffsetPx.toDp() }
            val rawTargetOffset = if (isDragging) {
                (baseTargetOffset + dragOffsetDp)
                    .coerceAtLeast(0.dp)
                    .coerceAtMost((totalInnerWidth - activePillWidth).coerceAtLeast(0.dp))
            } else {
                baseTargetOffset
            }

            val animatedOffset by animateDpAsState(
                targetValue = rawTargetOffset,
                animationSpec = if (isDragging) {
                    spring(dampingRatio = 1f, stiffness = Spring.StiffnessHigh)
                } else {
                    spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                },
                label = "liquidPillOffset"
            )

            // Lensa Liquid Glass Aktif yang Ikut Tertarik & Meregang saat Digeser
            Box(
                modifier = Modifier
                    .offset(x = animatedOffset)
                    .width(activePillWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        scaleX = stretchX
                        scaleY = stretchY
                    }
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.56f),
                                Color.White.copy(alpha = 0.18f),
                                Color.White.copy(alpha = 0.46f)
                            )
                        )
                    )
                    .border(
                        width = 1.4.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White,
                                Color.White.copy(alpha = 0.25f),
                                Color.White.copy(alpha = 0.92f)
                            )
                        ),
                        shape = CircleShape
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val h = size.height
                    drawCircle(
                        color = Color.White.copy(alpha = 0.35f),
                        radius = h * 0.46f,
                        center = Offset(h * 0.48f, h * 0.5f),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedIndex, totalInnerWidth) {
                        val maxTravelPx = with(density) { (totalInnerWidth - activePillWidth).toPx() }
                        val basePx = with(density) { baseTargetOffset.toPx() }
                        detectHorizontalDragGestures(
                            onDragStart = {
                                isDragging = true
                                dragOffsetPx = 0f
                                pullVelocityPx = 0f
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                pullVelocityPx = dragAmount
                                dragOffsetPx = (dragOffsetPx + dragAmount)
                                    .coerceIn(-basePx, maxTravelPx - basePx)
                            },
                            onDragEnd = {
                                val finalPx = (basePx + dragOffsetPx).coerceIn(0f, maxTravelPx)
                                val stepPx = if (tabs.size > 1) maxTravelPx / (tabs.size - 1) else 1f
                                val newIndex = (finalPx / stepPx).roundToInt().coerceIn(0, tabs.lastIndex)
                                isDragging = false
                                dragOffsetPx = 0f
                                pullVelocityPx = 0f
                                onSelectTab(tabs[newIndex])
                            },
                            onDragCancel = {
                                isDragging = false
                                dragOffsetPx = 0f
                                pullVelocityPx = 0f
                            }
                        )
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                            .then(
                                if (isSelected) Modifier.width(activePillWidth)
                                else Modifier.weight(1f)
                            )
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
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 6.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    tint = Color(0xFF111315),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = tab.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111315),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        } else {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = Color(0xFF111315).copy(alpha = 0.85f),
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
                            Color(0xFF6D59FF).copy(alpha = 0.90f),
                            Color(0xFF523CE8).copy(alpha = 0.95f)
                        )
                    )
                )
                .border(
                    width = 1.4.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.85f),
                            Color.White.copy(alpha = 0.15f)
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
