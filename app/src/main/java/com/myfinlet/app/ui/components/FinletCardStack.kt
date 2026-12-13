package com.myfinlet.app.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
        verticalArrangement = Arrangement.spacedBy((-118).dp)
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
                    .height(if (isLast) 205.dp else 185.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(card.primaryColor, card.secondaryColor)
                        )
                    )
                    .clickable { onCardClick(card) }
                    .padding(horizontal = 20.dp, vertical = 16.dp)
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
                                color = card.textColor.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.35f)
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
                    Text(
                        text = card.cardName,
                        color = card.textColor.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.align(Alignment.BottomStart)
                    )
                }
            }
        }
    }
} 
