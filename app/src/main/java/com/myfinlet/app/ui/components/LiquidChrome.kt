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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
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
    val containerAlpha = if (isScrolled) 0.28f else 0.72f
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
                    color = Color.White.copy(alpha = 0.48f),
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
            color = Color.White.copy(alpha = 0.25f),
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
private fun SegmentedItemsRow(
    tabs: List<FinletBottomTab>,
    selectedTab: FinletBottomTab,
    activePillWidth: Dp,
    isMagnifiedPass: Boolean,
    onSelectTab: (FinletBottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxSize(),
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
                    .graphicsLayer {
                        val boost = if (isMagnifiedPass) 1.14f else 1f
                        scaleX = boost
                        scaleY = boost
                    }
                    .then(
                        if (!isMagnifiedPass) {
                            Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectTab(tab) }
                        } else {
                            Modifier
                        }
                    ),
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
                        tint = Color(0xFF111315).copy(alpha = if (isMagnifiedPass) 0.95f else 0.72f),
                        modifier = Modifier.size(21.dp)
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

    val pullMagnitude = abs(lastVelocityPx) / 22f
    val targetScaleX = if (isDragging) (1.06f + pullMagnitude.coerceIn(0f, 0.22f)) else 1f
    val targetScaleY = if (isDragging) (1.05f - (pullMagnitude.coerceIn(0f, 0.22f) * 0.25f)) else 1f

    val lensScaleX by animateFloatAsState(
        targetValue = targetScaleX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "liquidLensScaleX"
    )
    val lensScaleY by animateFloatAsState(
        targetValue = targetScaleY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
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
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(64.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.08f),
                    spotColor = Color.Black.copy(alpha = 0.12f)
                )
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFE5E7EB).copy(alpha = 0.34f),
                            Color(0xFFD1D5DB).copy(alpha = 0.22f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.55f),
                    shape = CircleShape
                )
                .padding(4.dp)
        ) {
            val totalInnerWidth = maxWidth.coerceAtLeast(120.dp)
            val activePillWidth = 98.dp.coerceAtMost(totalInnerWidth * 0.45f)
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

            // Lapisan dasar item segmen
            SegmentedItemsRow(
                tabs = tabs,
                selectedTab = selectedTab,
                activePillWidth = activePillWidth,
                isMagnifiedPass = false,
                onSelectTab = onSelectTab
            )

            // Lensa kaca bening bergerak + membesar saat ditarik + memberi efek lensa pembesar di atas item yang dilewati
            Box(
                modifier = Modifier
                    .offset(x = animatedOffset)
                    .graphicsLayer {
                        scaleX = lensScaleX
                        scaleY = lensScaleY
                    }
                    .width(activePillWidth)
                    .fillMaxHeight()
                    .shadow(
                        elevation = if (isDragging) 10.dp else 5.dp,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = 0.12f),
                        spotColor = Color.Black.copy(alpha = 0.16f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.46f),
                                Color.White.copy(alpha = 0.16f),
                                Color.White.copy(alpha = 0.34f)
                            )
                        )
                    )
                    .border(
                        width = 1.6.dp,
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
                Box(
                    modifier = Modifier
                        .offset(x = -animatedOffset)
                        .width(totalInnerWidth)
                        .fillMaxHeight()
                ) {
                    SegmentedItemsRow(
                        tabs = tabs,
                        selectedTab = selectedTab,
                        activePillWidth = activePillWidth,
                        isMagnifiedPass = true,
                        onSelectTab = onSelectTab
                    )
                }
            }

            // Area sentuh gestur tahan & geser kiri/kanan di seluruh kapsul
            Box(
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
                    }
            )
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
                            Color(0xFF6D59FF).copy(alpha = 0.90f),
                            Color(0xFF523CE8).copy(alpha = 0.94f)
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
