package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.BearishRed
import com.example.ui.theme.BullishGreen
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun BacktestingScreen(
    instruments: List<MarketInstrument>,
    selectedInstrument: MarketInstrument?,
    candles: List<Candle>,
    backtestResult: BacktestResult?,
    onRunBacktest: (strategy: BacktestStrategyType, instrument: MarketInstrument, timeframe: TimeFrame, targetPct: Double, stopLossPct: Double) -> Unit,
    onShareResult: (BacktestResult) -> Unit,
    modifier: Modifier = Modifier
) {
    var chosenStrategy by remember { mutableStateOf(BacktestStrategyType.EMA_CROSSOVER) }
    var chosenInstrument by remember(selectedInstrument) {
        mutableStateOf(selectedInstrument ?: instruments.firstOrNull())
    }
    var chosenTimeframe by remember { mutableStateOf(TimeFrame.M5) }
    var targetPct by remember { mutableFloatStateOf(2.0f) }
    var stopLossPct by remember { mutableFloatStateOf(0.8f) }
    var isInstrumentMenuOpen by remember { mutableStateOf(false) }

    val currencyFormatter = remember { NumberFormat.getCurrencyInstance(Locale("en", "IN")) }
    val timeFormatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
            .testTag("backtesting_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(vertical = 14.dp)
    ) {
        // Hero Strategy Config Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Science,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Quant Backtesting Lab",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "Simulate technical algorithms on multi-period candles",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Strategy Selector
                    Text("Select Quant Strategy", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        BacktestStrategyType.values().forEach { strategy ->
                            val isSelected = chosenStrategy == strategy
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        chosenStrategy = strategy
                                        targetPct = strategy.defaultTargetPct.toFloat()
                                        stopLossPct = strategy.defaultStopLossPct.toFloat()
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            chosenStrategy = strategy
                                            targetPct = strategy.defaultTargetPct.toFloat()
                                            stopLossPct = strategy.defaultStopLossPct.toFloat()
                                        },
                                        colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(strategy.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(strategy.subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    // Instrument & Timeframe row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Instrument Picker
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isInstrumentMenuOpen = true },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Asset", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = chosenInstrument?.symbol ?: "Select",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = isInstrumentMenuOpen,
                                onDismissRequest = { isInstrumentMenuOpen = false }
                            ) {
                                instruments.take(12).forEach { inst ->
                                    DropdownMenuItem(
                                        text = { Text(inst.symbol, fontWeight = FontWeight.Bold) },
                                        onClick = {
                                            chosenInstrument = inst
                                            isInstrumentMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }

                        // Timeframe chips
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Timeframe", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        listOf(TimeFrame.M1, TimeFrame.M5, TimeFrame.M15, TimeFrame.H1).forEach { tf ->
                                            val isTfSelected = chosenTimeframe == tf
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { chosenTimeframe = tf },
                                                shape = RoundedCornerShape(4.dp),
                                                color = if (isTfSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                                            ) {
                                                Text(
                                                    text = tf.label,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isTfSelected) Color.Black else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(vertical = 2.dp),
                                                    fontFamily = FontFamily.Monospace,
                                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Target & Stop Loss Sliders
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Take Profit Target", fontSize = 11.sp, color = BullishGreen)
                                Text("${String.format(Locale.US, "%.1f", targetPct)}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BullishGreen)
                            }
                            Slider(
                                value = targetPct,
                                onValueChange = { targetPct = it },
                                valueRange = 0.5f..5.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = BullishGreen,
                                    activeTrackColor = BullishGreen
                                )
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Stop Loss Limit", fontSize = 11.sp, color = BearishRed)
                                Text("${String.format(Locale.US, "%.1f", stopLossPct)}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BearishRed)
                            }
                            Slider(
                                value = stopLossPct,
                                onValueChange = { stopLossPct = it },
                                valueRange = 0.3f..3.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = BearishRed,
                                    activeTrackColor = BearishRed
                                )
                            )
                        }
                    }

                    // Run Simulation Button
                    Button(
                        onClick = {
                            val inst = chosenInstrument ?: return@Button
                            onRunBacktest(chosenStrategy, inst, chosenTimeframe, targetPct.toDouble(), stopLossPct.toDouble())
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("run_backtest_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.Black
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Execute Strategy Backtest", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        // Backtest Results Section
        if (backtestResult != null) {
            val isProfit = backtestResult.netProfit >= 0
            val pnlColor = if (isProfit) BullishGreen else BearishRed

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.5.dp, pnlColor.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Header Result Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = backtestResult.strategy.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "${backtestResult.symbol} • ${backtestResult.timeframe.label} • ${backtestResult.candlesTested} Candles",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            FilledTonalButton(
                                onClick = { onShareResult(backtestResult) },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Share Card", fontSize = 11.sp)
                            }
                        }

                        // Big Net Profit Display
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = pnlColor.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, pnlColor.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("NET SIMULATED P&L", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = "${if (isProfit) "+₹" else "-₹"}${String.format(Locale.US, "%,.2f", kotlin.math.abs(backtestResult.netProfit))}",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black,
                                        color = pnlColor,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = pnlColor.copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, pnlColor)
                                ) {
                                    Text(
                                        text = "${if (backtestResult.totalReturnPercent >= 0) "+" else ""}${String.format(Locale.US, "%.2f", backtestResult.totalReturnPercent)}% ROI",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = pnlColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }

                        // 6-Metric Stat Grid
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricBox(
                                    modifier = Modifier.weight(1f),
                                    title = "Win Rate",
                                    value = "${String.format(Locale.US, "%.1f", backtestResult.winRate)}%",
                                    color = BullishGreen,
                                    subtitle = "${backtestResult.winningTrades}W / ${backtestResult.losingTrades}L"
                                )
                                MetricBox(
                                    modifier = Modifier.weight(1f),
                                    title = "Profit Factor",
                                    value = String.format(Locale.US, "%.2f", backtestResult.profitFactor),
                                    color = if (backtestResult.profitFactor >= 1.5) BullishGreen else MaterialTheme.colorScheme.onSurface,
                                    subtitle = if (backtestResult.profitFactor >= 1.5) "High Alpha" else "Moderate"
                                )
                                MetricBox(
                                    modifier = Modifier.weight(1f),
                                    title = "Total Trades",
                                    value = "${backtestResult.totalTrades}",
                                    color = MaterialTheme.colorScheme.primary,
                                    subtitle = "Simulated"
                                )
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricBox(
                                    modifier = Modifier.weight(1f),
                                    title = "Max Drawdown",
                                    value = "${String.format(Locale.US, "%.1f", backtestResult.maxDrawdownPct)}%",
                                    color = if (backtestResult.maxDrawdownPct < 5.0) BullishGreen else BearishRed,
                                    subtitle = "Peak-to-Trough"
                                )
                                MetricBox(
                                    modifier = Modifier.weight(1f),
                                    title = "Sharpe Ratio",
                                    value = String.format(Locale.US, "%.2f", backtestResult.sharpeRatio),
                                    color = if (backtestResult.sharpeRatio >= 1.0) BullishGreen else MaterialTheme.colorScheme.onSurface,
                                    subtitle = "Risk-Adjusted"
                                )
                                MetricBox(
                                    modifier = Modifier.weight(1f),
                                    title = "Avg Trade P&L",
                                    value = "₹${String.format(Locale.US, "%.0f", backtestResult.avgTradePnl)}",
                                    color = if (backtestResult.avgTradePnl >= 0) BullishGreen else BearishRed,
                                    subtitle = "Per Position"
                                )
                            }
                        }

                        // Equity Trajectory Curve Visualizer
                        if (backtestResult.equityCurve.size > 1) {
                            Text(
                                text = "Simulated Equity Curve (Trajectory)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            EquityCurveChart(
                                equityCurve = backtestResult.equityCurve,
                                lineColor = pnlColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                            )
                        }
                    }
                }
            }

            // Trade Execution Log Table
            if (backtestResult.trades.isNotEmpty()) {
                item {
                    Text(
                        text = "Historical Strategy Trade Logs (${backtestResult.trades.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                items(backtestResult.trades, key = { it.id }) { trade ->
                    val tradeProfit = trade.pnl >= 0
                    val tradeColor = if (tradeProfit) BullishGreen else BearishRed

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        )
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
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = BullishGreen.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = "BUY LONG",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            color = BullishGreen,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = trade.exitReason.replace("_", " "),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Entry ₹${String.format(Locale.US, "%.2f", trade.entryPrice)} → Exit ₹${String.format(Locale.US, "%.2f", trade.exitPrice)} (Qty ${trade.quantity})",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = timeFormatter.format(Date(trade.entryTimestamp)),
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${if (tradeProfit) "+₹" else "-₹"}${String.format(Locale.US, "%,.2f", kotlin.math.abs(trade.pnl))}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = tradeColor,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "${if (trade.returnPercent >= 0) "+" else ""}${String.format(Locale.US, "%.2f", trade.returnPercent)}%",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tradeColor,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    color: Color,
    subtitle: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                fontFamily = FontFamily.Monospace
            )
            Text(subtitle, fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
        }
    }
}

@Composable
private fun EquityCurveChart(
    equityCurve: List<Double>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val minVal = equityCurve.minOrNull() ?: 0.0
    val maxVal = equityCurve.maxOrNull() ?: 1.0
    val range = if (maxVal - minVal > 0) maxVal - minVal else 1.0

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.3f))
            .border(BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)), RoundedCornerShape(10.dp))
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val step = width / (equityCurve.size - 1).coerceAtLeast(1)

            val points = equityCurve.mapIndexed { index, equity ->
                val x = index * step
                val normalizedY = (equity - minVal) / range
                val y = height - (normalizedY * height).toFloat()
                Offset(x, y.coerceIn(0f, height))
            }

            // Draw area gradient
            val path = Path().apply {
                moveTo(points.first().x, height)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, height)
                close()
            }

            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.3f), Color.Transparent),
                    startY = 0f,
                    endY = height
                )
            )

            // Draw line
            for (i in 0 until points.size - 1) {
                drawLine(
                    color = lineColor,
                    start = points[i],
                    end = points[i + 1],
                    strokeWidth = 2.5.dp.toPx()
                )
            }
        }
    }
}
