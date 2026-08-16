package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.OrderBook
import com.example.ui.theme.*

@Composable
fun MarketDepthView(
    orderBook: OrderBook,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(TradeDarkSurface, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MARKET DEPTH (L2)",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "⚡ Real-time DMA Feed",
                color = AccentCyan,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Ratio Bar (Total Buyers vs Total Sellers)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Buy Qty: ${"%,d".format(orderBook.totalBuyQty)} (${"%.1f".format(orderBook.buyRatio * 100)}%)",
                color = BullishGreen,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Sell Qty: ${"%,d".format(orderBook.totalSellQty)} (${"%.1f".format((1f - orderBook.buyRatio) * 100)}%)",
                color = BearishRed,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        LinearProgressIndicator(
            progress = { orderBook.buyRatio },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = BullishGreen,
            trackColor = BearishRed
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Table Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TradeDarkSurfaceVariant, RoundedCornerShape(4.dp))
                .padding(vertical = 4.dp, horizontal = 6.dp)
        ) {
            Text("Orders", color = TextMuted, fontSize = 10.sp, modifier = Modifier.weight(0.8f), fontFamily = FontFamily.Monospace)
            Text("Buy Qty", color = TextMuted, fontSize = 10.sp, modifier = Modifier.weight(1.2f), fontFamily = FontFamily.Monospace)
            Text("Bid Price", color = BullishGreen, fontSize = 10.sp, modifier = Modifier.weight(1.5f), fontFamily = FontFamily.Monospace)
            Text("Ask Price", color = BearishRed, fontSize = 10.sp, modifier = Modifier.weight(1.5f), fontFamily = FontFamily.Monospace, textAlign = TextAlign.End)
            Text("Sell Qty", color = TextMuted, fontSize = 10.sp, modifier = Modifier.weight(1.2f), fontFamily = FontFamily.Monospace, textAlign = TextAlign.End)
            Text("Orders", color = TextMuted, fontSize = 10.sp, modifier = Modifier.weight(0.8f), fontFamily = FontFamily.Monospace, textAlign = TextAlign.End)
        }

        Spacer(modifier = Modifier.height(4.dp))

        // 5 Levels of Bids & Asks
        val maxQty = maxOf(
            orderBook.bids.maxOfOrNull { it.quantity } ?: 1,
            orderBook.asks.maxOfOrNull { it.quantity } ?: 1
        )

        for (i in 0 until minOf(5, orderBook.bids.size, orderBook.asks.size)) {
            val bid = orderBook.bids[i]
            val ask = orderBook.asks[i]

            val bidDepth = (bid.quantity.toFloat() / maxQty).coerceIn(0f, 1f)
            val askDepth = (ask.quantity.toFloat() / maxQty).coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            ) {
                // Background depth shading for bids & asks
                Row(modifier = Modifier.matchParentSize()) {
                    Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterEnd) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(bidDepth)
                                .background(Color(0x1800D09C), RoundedCornerShape(2.dp))
                        )
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterStart) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(askDepth)
                                .background(Color(0x18FF4B4B), RoundedCornerShape(2.dp))
                        )
                    }
                }

                // Row values
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${bid.orders}", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.weight(0.8f), fontFamily = FontFamily.Monospace)
                    Text("${bid.quantity}", color = TextPrimary, fontSize = 11.sp, modifier = Modifier.weight(1.2f), fontFamily = FontFamily.Monospace)
                    Text("₹${"%.2f".format(bid.price)}", color = BullishGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.5f), fontFamily = FontFamily.Monospace)
                    Text("₹${"%.2f".format(ask.price)}", color = BearishRed, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.5f), fontFamily = FontFamily.Monospace, textAlign = TextAlign.End)
                    Text("${ask.quantity}", color = TextPrimary, fontSize = 11.sp, modifier = Modifier.weight(1.2f), fontFamily = FontFamily.Monospace, textAlign = TextAlign.End)
                    Text("${ask.orders}", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.weight(0.8f), fontFamily = FontFamily.Monospace, textAlign = TextAlign.End)
                }
            }
        }
    }
}
