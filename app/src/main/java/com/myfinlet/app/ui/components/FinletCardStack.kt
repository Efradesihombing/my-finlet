package com.myfinlet.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.myfinlet.app.model.CardCategory
import com.myfinlet.app.model.CurrencyCode
import com.myfinlet.app.model.FinletCard
import java.text.NumberFormat
import java.util.Locale

@Composable
fun FinletCardStack(
    cards: List<FinletCard>,
    hideBalance: Boolean,
    onCardClick: (FinletCard) -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = remember { NumberFormat.getNumberInstance(Locale.US) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy((-116).dp)
    ) {
        cards.forEachIndexed { index, card ->
            val isLast = index == cards.lastIndex
            val formattedBalance = if (hideBalance) {
                "••••••"
            } else if (card.currency == CurrencyCode.JPY) {
                "¥${formatter.format(card.availableBalance)}"
            } else {
                formatter.format(card.availableBalance)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isLast) 210.dp else 188.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(card.primaryColor, card.secondaryColor)
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .clickable { onCardClick(card) }
            ) {
                // Artwork Vektor Khas per Bank / Jenis Kartu
                CardArtworkOverlay(
                    card = card,
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = card.bankOrProvider,
                                color = card.textColor,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (card.subtitle.isNotEmpty()) {
                                Text(
                                    text = card.subtitle,
                                    color = card.textColor.copy(alpha = 0.85f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.6.sp
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.36f)
                        ) {
                            Text(
                                text = formattedBalance,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    if (isLast) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = card.cardName,
                                color = card.textColor.copy(alpha = 0.9f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = card.category.title.uppercase(),
                                color = card.textColor.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardArtworkOverlay(
    card: FinletCard,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        when {
            card.bankOrProvider.contains("BCA", ignoreCase = true) -> {
                // Lengkungan metalik khas BCA Black / Prioritas
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = w * 0.48f,
                    center = Offset(w * 0.88f, h * 0.2f)
                )
                drawCircle(
                    color = Color(0xFFD4AF37).copy(alpha = 0.14f),
                    radius = w * 0.32f,
                    center = Offset(w * 0.92f, h * 0.85f)
                )
            }
            card.bankOrProvider.contains("DBS", ignoreCase = true) ||
            card.bankOrProvider.contains("digibank", ignoreCase = true) -> {
                // Pola geometris pop / multi-currency
                val path = Path().apply {
                    moveTo(w * 0.45f, 0f)
                    lineTo(w, 0f)
                    lineTo(w, h)
                    lineTo(w * 0.25f, h)
                    close()
                }
                drawPath(path, Color.White.copy(alpha = 0.10f))
                drawCircle(
                    color = Color.White.copy(alpha = 0.12f),
                    radius = h * 0.35f,
                    center = Offset(w * 0.82f, h * 0.65f)
                )
            }
            card.bankOrProvider.contains("Mandiri", ignoreCase = true) -> {
                // Pola titik kosmik khas Mandiri World / Bonvoy
                for (row in 1..5) {
                    for (col in 1..9) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.11f),
                            radius = (row * 0.9f).dp.toPx(),
                            center = Offset(w * (0.48f + col * 0.052f), h * (0.18f + row * 0.14f))
                        )
                    }
                }
            }
            card.bankOrProvider.contains("BRI", ignoreCase = true) -> {
                // Aksen emas & lengkung monogram Prioritas
                drawArc(
                    color = Color(0xFFE6C27A).copy(alpha = 0.18f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.55f, h * 0.15f),
                    size = Size(w * 0.5f, h * 0.9f),
                    style = Stroke(width = 18.dp.toPx())
                )
            }
            card.bankOrProvider.contains("OCBC", ignoreCase = true) ||
            card.bankOrProvider.contains("Danamon", ignoreCase = true) -> {
                // Gelombang kontur halus
                for (i in 1..4) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.08f),
                        radius = w * (0.18f + i * 0.09f),
                        center = Offset(w * 0.78f, h * 0.55f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
            else -> {
                // Pola gelombang cair untuk e-wallet, PayLater, dan tunai
                val wave = Path().apply {
                    moveTo(0f, h * 0.72f)
                    cubicTo(w * 0.3f, h * 0.45f, w * 0.65f, h * 0.95f, w, h * 0.55f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(wave, Color.White.copy(alpha = 0.14f))
            }
        }

        // Chip EMV untuk kartu non-tunai
        if (!card.isCash && card.category != CardCategory.LAINNYA) {
            val chipX = 22.dp.toPx()
            val chipY = h * 0.54f
            val chipW = 34.dp.toPx()
            val chipH = 25.dp.toPx()
            drawRoundRect(
                color = Color(0xFFE5D3B3).copy(alpha = 0.85f),
                topLeft = Offset(chipX, chipY),
                size = Size(chipW, chipH),
                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
            )
            drawLine(
                color = Color.Black.copy(alpha = 0.25f),
                start = Offset(chipX + chipW / 2f, chipY),
                end = Offset(chipX + chipW / 2f, chipY + chipH),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
} 
