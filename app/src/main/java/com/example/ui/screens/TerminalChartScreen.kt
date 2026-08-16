package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.data.model.*
import com.example.ui.components.CandlestickChart
import com.example.ui.components.MarketDepthView
import com.example.ui.components.OptionChainView
import com.example.ui.theme.*

enum class TerminalSubTab(val label: String) {
    MARKET_DEPTH("L2 Depth"),
    PIVOTS_CPR("Pivots & CPR"),
    OPTION_CHAIN("Option Chain")
}

@Composable
fun TerminalChartScreen(
    instrument: MarketInstrument?,
    candles: List<Candle>,
    timeFrame: TimeFrame,
    chartType: ChartType,
    indicators: TechnicalIndicators,
    orderBook: OrderBook,
    optionChain: OptionChainData?,
    showEma9: Boolean,
    showEma21: Boolean,
    showSupertrend: Boolean,
    showBollinger: Boolean,
    showVwap: Boolean,
    showRsi: Boolean,
    onSelectTimeFrame: (TimeFrame) -> Unit,
    onSelectChartType: (ChartType) -> Unit,
    onToggleEma9: () -> Unit,
    onToggleEma21: () -> Unit,
    onToggleSupertrend: () -> Unit,
    onToggleBollinger: () -> Unit,
    onToggleVwap: () -> Unit,
    onToggleRsi: () -> Unit,
    onBuyClick: () -> Unit,
    onSellClick: () -> Unit,
    onRunAiPrediction: () -> Unit,
    onTradeOption: (Double, String, OrderSide, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    if (instrument == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Select an instrument from Watchlist", color = TextSecondary)
        }
        return
    }

    var activeSubTab by remember { mutableStateOf(TerminalSubTab.MARKET_DEPTH) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TradeDarkBackground)
    ) {
        // Scrollable Chart & Technical Analysis View
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            // Header Bar: Instrument Details & High/Low Range
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = TradeDarkSurface),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = instrument.symbol,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Surface(
                                color = TradeDarkSurfaceVariant,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = instrument.exchange,
                                    color = TextMuted,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = instrument.name,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "₹${"%.2f".format(instrument.ltp)}",
                            color = if (instrument.isPositive) BullishGreen else BearishRed,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "${if (instrument.isPositive) "+" else ""}${"%.2f".format(instrument.change)} (${if (instrument.isPositive) "+" else ""}${"%.2f".format(instrument.changePercent)}%)",
                            color = if (instrument.isPositive) BullishGreen else BearishRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Timeframes & Chart Type Control Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Timeframe Pills
                TimeFrame.values().forEach { tf ->
                    val isSelected = tf == timeFrame
                    Surface(
                        color = if (isSelected) BullishGreen else TradeDarkSurface,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.clickable { onSelectTimeFrame(tf) }
                    ) {
                        Text(
                            text = tf.label,
                            color = if (isSelected) Color.Black else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Chart Types
                ChartType.values().forEach { ct ->
                    val isSelected = ct == chartType
                    Surface(
                        color = if (isSelected) AccentCyan.copy(alpha = 0.25f) else TradeDarkSurface,
                        shape = RoundedCornerShape(6.dp),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, AccentCyan) else null,
                        modifier = Modifier.clickable { onSelectChartType(ct) }
                    ) {
                        Text(
                            text = ct.label,
                            color = if (isSelected) AccentCyan else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Indicator Toggle Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IndicatorToggleChip("EMA 9", showEma9, ChartEma9, onToggleEma9)
                IndicatorToggleChip("EMA 21", showEma21, ChartEma21, onToggleEma21)
                IndicatorToggleChip("Supertrend", showSupertrend, BullishGreen, onToggleSupertrend)
                IndicatorToggleChip("Bollinger", showBollinger, AccentBlue, onToggleBollinger)
                IndicatorToggleChip("VWAP", showVwap, ChartVwap, onToggleVwap)
                IndicatorToggleChip("RSI 14", showRsi, AccentPurple, onToggleRsi)
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main Interactive Candlestick Chart
            CandlestickChart(
                candles = candles,
                indicators = indicators,
                chartType = chartType,
                showEma9 = showEma9,
                showEma21 = showEma21,
                showSupertrend = showSupertrend,
                showBollinger = showBollinger,
                showVwap = showVwap,
                showRsi = showRsi
            )

            Spacer(modifier = Modifier.height(8.dp))

            // AI Prediction Trigger Card on Active Instrument
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF151D30)),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, AccentCyan.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Quant AI Prediction Analysis",
                                color = AccentCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Supertrend ${if (indicators.isSupertrendBullish) "Bullish" else "Bearish"} • RSI ${"%.1f".format(indicators.rsi14)} • VWAP ₹${"%.2f".format(indicators.vwap)}",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Button(
                        onClick = onRunAiPrediction,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("Analyze Signal", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sub Tabs Bar (Depth, Pivots, Option Chain)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TradeDarkSurface, RoundedCornerShape(8.dp))
                    .padding(4.dp)
            ) {
                TerminalSubTab.values().forEach { tab ->
                    val isSelected = tab == activeSubTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (isSelected) TradeDarkSurfaceVariant else Color.Transparent, RoundedCornerShape(6.dp))
                            .clickable { activeSubTab = tab }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            color = if (isSelected) TextPrimary else TextMuted,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sub Tab Content
            when (activeSubTab) {
                TerminalSubTab.MARKET_DEPTH -> {
                    MarketDepthView(orderBook = orderBook)
                }
                TerminalSubTab.PIVOTS_CPR -> {
                    PivotPointsCard(indicators = indicators)
                }
                TerminalSubTab.OPTION_CHAIN -> {
                    OptionChainView(
                        data = optionChain,
                        onTradeOption = onTradeOption,
                        modifier = Modifier.height(350.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(70.dp)) // Space for floating bottom bar
        }

        // Floating Low-Latency Fast Action Bottom Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = TradeDarkSurface,
            tonalElevation = 8.dp,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .navigationBarsPadding(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onBuyClick,
                    colors = ButtonDefaults.buttonColors(containerColor = BullishGreen),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("terminal_buy_button")
                ) {
                    Text("BUY (LTP ₹${"%.2f".format(instrument.ltp)})", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Button(
                    onClick = onSellClick,
                    colors = ButtonDefaults.buttonColors(containerColor = BearishRed),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("terminal_sell_button")
                ) {
                    Text("SELL (LTP ₹${"%.2f".format(instrument.ltp)})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun IndicatorToggleChip(
    label: String,
    isSelected: Boolean,
    color: Color,
    onToggle: () -> Unit
) {
    Surface(
        color = if (isSelected) color.copy(alpha = 0.2f) else TradeDarkSurface,
        shape = RoundedCornerShape(6.dp),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, color) else null,
        modifier = Modifier.clickable { onToggle() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(if (isSelected) color else TextMuted, RoundedCornerShape(3.dp))
            )
            Text(
                text = label,
                color = if (isSelected) TextPrimary else TextMuted,
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun PivotPointsCard(indicators: TechnicalIndicators) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = TradeDarkSurface),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("CENTRAL PIVOT RANGE (CPR) & LEVELS", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                PivotLevelItem("Top CPR", indicators.cprTop, AccentPurple)
                PivotLevelItem("Central Pivot (P)", indicators.pivot, AccentGold)
                PivotLevelItem("Bottom CPR", indicators.cprBottom, AccentPurple)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = TradeDarkBorder)
            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                PivotLevelItem("Resistance 2 (R2)", indicators.r2, BearishRed)
                PivotLevelItem("Resistance 1 (R1)", indicators.r1, BearishRed)
                PivotLevelItem("Support 1 (S1)", indicators.s1, BullishGreen)
                PivotLevelItem("Support 2 (S2)", indicators.s2, BullishGreen)
            }
        }
    }
}

@Composable
private fun PivotLevelItem(label: String, value: Double, color: Color) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(label, color = TextMuted, fontSize = 10.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "₹${"%.2f".format(value)}",
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}
