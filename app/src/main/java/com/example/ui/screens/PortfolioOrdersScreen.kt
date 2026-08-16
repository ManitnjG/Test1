package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountSummary
import com.example.data.model.OrderSide
import com.example.data.model.Position
import com.example.data.model.TradeOrder
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class PortfolioTab(val label: String) {
    POSITIONS("Active Positions"),
    ORDERS("Order Book")
}

@Composable
fun PortfolioOrdersScreen(
    summary: AccountSummary,
    positions: List<Position>,
    orders: List<TradeOrder>,
    onSquareOff: (Position) -> Unit,
    onSquareOffAll: () -> Unit,
    onSharePosition: ((Position) -> Unit)? = null,
    onSharePortfolio: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(PortfolioTab.POSITIONS) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TradeDarkBackground)
            .padding(10.dp)
    ) {
        // Demo Account Capital & P&L Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = TradeDarkSurface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TOTAL DEMO CAPITAL & NET WORTH", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "₹${"%,.2f".format(summary.netWorth)}",
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("TOTAL MTM P&L", color = TextMuted, fontSize = 10.sp)
                            if (onSharePortfolio != null) {
                                IconButton(
                                    onClick = onSharePortfolio,
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Share PnL",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${if (summary.totalUnrealizedPnl >= 0) "+" else ""}₹${"%.2f".format(summary.totalUnrealizedPnl)}",
                            color = if (summary.totalUnrealizedPnl >= 0) BullishGreen else BearishRed,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = TradeDarkBorder)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PortfolioMetric("Available Margin", "₹${"%,.2f".format(summary.availableBalance)}", TextPrimary)
                    PortfolioMetric("Used Margin", "₹${"%,.2f".format(summary.usedMargin)}", AccentGold)
                    PortfolioMetric("Realized P&L", "₹${"%.2f".format(summary.totalRealizedPnl)}", if (summary.totalRealizedPnl >= 0) BullishGreen else BearishRed)
                }

                if (positions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSquareOffAll,
                            colors = ButtonDefaults.buttonColors(containerColor = BearishRedDark),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .testTag("square_off_all_button")
                        ) {
                            Text("Square Off All (${positions.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        if (onSharePortfolio != null) {
                            OutlinedButton(
                                onClick = onSharePortfolio,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Share P&L Card", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tabs (Positions vs Orders)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TradeDarkSurface, RoundedCornerShape(8.dp))
                .padding(4.dp)
        ) {
            PortfolioTab.values().forEach { tab ->
                val isSelected = tab == activeTab
                val count = if (tab == PortfolioTab.POSITIONS) positions.size else orders.size
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (isSelected) TradeDarkSurfaceVariant else Color.Transparent, RoundedCornerShape(6.dp))
                        .clickable { activeTab = tab }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${tab.label} ($count)",
                        color = if (isSelected) TextPrimary else TextMuted,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Tab Content
        when (activeTab) {
            PortfolioTab.POSITIONS -> {
                if (positions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.WorkOutline, contentDescription = null, tint = TextMuted, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No open positions", color = TextSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Execute orders from Terminal or AI Predictions", color = TextMuted, fontSize = 11.sp)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(positions, key = { it.id }) { pos ->
                            PositionCard(
                                pos = pos,
                                onSquareOff = { onSquareOff(pos) },
                                onShare = { onSharePosition?.invoke(pos) }
                            )
                        }
                    }
                }
            }
            PortfolioTab.ORDERS -> {
                if (orders.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No order history yet", color = TextSecondary)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(orders, key = { it.id }) { order ->
                            OrderCard(order = order)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PositionCard(
    pos: Position,
    onSquareOff: () -> Unit,
    onShare: (() -> Unit)? = null
) {
    val isProfit = pos.mtmPnl >= 0
    val pnlColor = if (isProfit) BullishGreen else BearishRed

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = TradeDarkSurface),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(pos.symbol, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Surface(
                        color = if (pos.side == OrderSide.BUY) BullishGreen.copy(alpha = 0.2f) else BearishRed.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "${pos.productType.name} ${pos.side.name} • ${pos.quantity} Qty",
                            color = if (pos.side == OrderSide.BUY) BullishGreen else BearishRed,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // MTM P&L & Share
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${if (isProfit) "+" else ""}₹${"%.2f".format(pos.mtmPnl)}",
                            color = pnlColor,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "${if (isProfit) "+" else ""}${"%.2f".format(pos.pnlPercent)}%",
                            color = pnlColor,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    if (onShare != null) {
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share Position Card",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Price Details & Square Off
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column {
                        Text("Avg Price", color = TextMuted, fontSize = 10.sp)
                        Text("₹${"%.2f".format(pos.buyAvgPrice)}", color = TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                    Column {
                        Text("LTP", color = TextMuted, fontSize = 10.sp)
                        Text("₹${"%.2f".format(pos.ltp)}", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                    Column {
                        Text("Invested", color = TextMuted, fontSize = 10.sp)
                        Text("₹${"%,.2f".format(pos.investedValue)}", color = TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                }

                Button(
                    onClick = onSquareOff,
                    colors = ButtonDefaults.buttonColors(containerColor = TradeDarkSurfaceVariant),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text("Square Off", color = BearishRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun OrderCard(order: TradeOrder) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = TradeDarkSurface),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(order.symbol, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Surface(
                        color = if (order.side == OrderSide.BUY) BullishGreen.copy(alpha = 0.2f) else BearishRed.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "${order.side.name} ${order.productType.name}",
                            color = if (order.side == OrderSide.BUY) BullishGreen else BearishRed,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${order.quantity} Qty @ ₹${"%.2f".format(order.executedPrice)} (${order.orderType.label})",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = SimpleDateFormat("dd MMM, HH:mm:ss", Locale.getDefault()).format(Date(order.timestamp)),
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    color = BullishGreen.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BullishGreen, modifier = Modifier.size(12.dp))
                        Text(order.status.name, color = BullishGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(12.dp))
                    Text("Latency: ${order.latencyMs}ms", color = AccentCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

@Composable
private fun PortfolioMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(label, color = TextMuted, fontSize = 10.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}
