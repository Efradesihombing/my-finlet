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
    val containerAlpha = if (isScrolled) 0.28f else 0.70f
    val blurRadius = if (isScrolled) 10.dp else 0.dp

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
                            Color.White.copy(alpha = containerAlpha * 0.45f),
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
                        .border(1.5.dp, Color.White.copy(alpha = 0.9f), CircleShape),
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
                    color = Color.White.copy(alpha = 0.45f),
                    modifier = Modifier
                        .size(44.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.9f), CircleShape)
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
            color = Color.White.copy(alpha = 0.24f),
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.3.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.95f),
                            Color.White.copy(alpha = 0.16f),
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
    val selectedIndex = tabs.indexOf(selectedTab).coerceIn(0, tabs.lastIndex)
    val density = LocalDensity.current

    var isDragging by remember { mutableStateOf(false) }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    var lastVelocityPx by remember { mutableFloatStateOf(0f) }

    val pullRatio = (abs(lastVelocityPx) / 24f).coerceIn(0f, 0.25f)
    val targetScaleX = when {
        isDragging -> 1.07f + pullRatio * 0.6f
        else -> 1f
    }
    val targetScaleY = when {
        isDragging -> 1.05f - pullRatio * 0.25f
        else -> 1f
    }

    val lensScaleX by animateFloatAsState(
        targetValue = targetScaleX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "liquidLensScaleX"
    )
    val lensScaleY by animateFloatAsState(
        targetValue = targetScaleY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "liquidLensScaleY"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Segmented Liquid Glass Track (bening transparan seperti video & referensi)
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(62.dp)
                .shadow(
                    elevation = 5.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.05f),
                    spotColor = Color.Black.copy(alpha = 0.08f)
                )
                .clip(CircleShape)
                .background(Color(0xFFD8DCE3).copy(alpha = 0.22f))
                .border(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.90f),
                            Color.White.copy(alpha = 0.22f),
                            Color.White.copy(alpha = 0.78f)
                        )
                    ),
                    shape = CircleShape
                )
                .padding(4.dp)
        ) {
            val totalInnerWidth = maxWidth.coerceAtLeast(120.dp)
            val activePillWidth = 96.dp.coerceAtMost(totalInnerWidth * 0.45f)
            val remainingSlots = (tabs.size - 1).coerceAtLeast(1)
            val inactiveSlotWidth = ((totalInnerWidth - activePillWidth) / remainingSlots).coerceAtLeast(1.dp)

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
                label = "liquidThumbOffset"
            )

            // Lensa Segmented Liquid Glass Bening dengan Refleksi & Rim Cair
            Box(
                modifier = Modifier
                    .offset(x = animatedOffset)
                    .graphicsLayer {
                        scaleX = lensScaleX
                        scaleY = lensScaleY
                    }
                    .width(activePillWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val radius = h / 2f

                    // Pusat bening transparan agar konten di belakang terlihat jelas
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.46f),
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.46f)
                            )
                        ),
                        size = Size(w, h),
                        cornerRadius = CornerRadius(radius, radius)
                    )

                    // Kilau specular melengkung atas & bawah khas lensa kaca Liquid Glass
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.85f),
                                Color.Transparent,
                                Color.Transparent,
                                Color.White.copy(alpha = 0.65f)
                            )
                        ),
                        topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                        size = Size((w - 2.dp.toPx()).coerceAtLeast(1f), (h - 2.dp.toPx()).coerceAtLeast(1f)),
                        cornerRadius = CornerRadius(radius, radius),
                        style = Stroke(width = 1.6.dp.toPx())
                    )

                    // Lingkaran pembiasan tepi kiri-kanan saat lensa ditarik
                    drawCircle(
                        color = Color.White.copy(alpha = if (isDragging) 0.28f else 0.14f),
                        radius = h * 0.45f,
                        center = Offset(h * 0.42f, h * 0.5f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = if (isDragging) 0.28f else 0.14f),
                        radius = h * 0.45f,
                        center = Offset((w - h * 0.42f).coerceAtLeast(0f), h * 0.5f)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedIndex, totalInnerWidth) {
                        val maxTravelPx = with(density) { (totalInnerWidth - activePillWidth).toPx() }.coerceAtLeast(1f)
                        val basePx = with(density) { baseTargetOffset.toPx() }
                        detectHorizontalDragGestures(
                            onDragStart = {
                                isDragging = true
                                dragOffsetPx = 0f
                                lastVelocityPx = 0f
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                lastVelocityPx = dragAmount
                                dragOffsetPx = (dragOffsetPx + dragAmount)
                                    .coerceIn(-basePx, maxTravelPx - basePx)
                            },
                            onDragEnd = {
                                val finalPx = (basePx + dragOffsetPx).coerceIn(0f, maxTravelPx)
                                val stepPx = (maxTravelPx / remainingSlots).coerceAtLeast(1f)
                                val newIndex = (finalPx / stepPx).roundToInt().coerceIn(0, tabs.lastIndex)
                                isDragging = false
                                dragOffsetPx = 0f
                                lastVelocityPx = 0f
                                onSelectTab(tabs[newIndex])
                            },
                            onDragCancel = {
                                isDragging = false
                                dragOffsetPx = 0f
                                lastVelocityPx = 0f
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

        // Tombol "+" Ungu Liquid Glass
        Box(
            modifier = Modifier
                .size(58.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    ambientColor = Color(0xFF5B46F6).copy(alpha = 0.25f),
                    spotColor = Color(0xFF5B46F6).copy(alpha = 0.35f)
                )
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF6D59FF).copy(alpha = 0.88f),
                            Color(0xFF523CE8).copy(alpha = 0.92f)
                        )
                    )
                )
                .border(
                    width = 1.3.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.78f),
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
