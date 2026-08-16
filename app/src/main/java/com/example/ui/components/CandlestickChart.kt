package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Candle
import com.example.data.model.ChartType
import com.example.data.model.TechnicalIndicators
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

@Composable
fun CandlestickChart(
    candles: List<Candle>,
    indicators: TechnicalIndicators,
    chartType: ChartType = ChartType.CANDLESTICK,
    showEma9: Boolean = true,
    showEma21: Boolean = true,
    showSupertrend: Boolean = true,
    showBollinger: Boolean = false,
    showVwap: Boolean = true,
    showRsi: Boolean = true,
    showMacd: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (candles.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(TradeDarkSurface, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("Loading chart data...", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        }
        return
    }

    var crosshairX by remember { mutableStateOf<Float?>(null) }
    var hoveredCandleIndex by remember { mutableStateOf<Int?>(null) }

    val activeCandle = hoveredCandleIndex?.let { idx ->
        if (idx in candles.indices) candles[idx] else candles.last()
    } ?: candles.last()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(TradeDarkSurface, RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        // OHLCV Header Info Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "O: ${"%.2f".format(activeCandle.open)}",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "H: ${"%.2f".format(activeCandle.high)}",
                    color = BullishGreen,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "L: ${"%.2f".format(activeCandle.low)}",
                    color = BearishRed,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "C: ${"%.2f".format(activeCandle.close)}",
                    color = if (activeCandle.isBullish) BullishGreen else BearishRed,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Text(
                text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(activeCandle.timestamp)),
                color = TextMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        // Active Indicator Tag Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (showEma9) {
                IndicatorPill(label = "EMA 9: ${"%.2f".format(indicators.ema9)}", color = ChartEma9)
            }
            if (showEma21) {
                IndicatorPill(label = "EMA 21: ${"%.2f".format(indicators.ema21)}", color = ChartEma21)
            }
            if (showSupertrend) {
                IndicatorPill(
                    label = "ST: ${"%.2f".format(indicators.supertrend)} (${if (indicators.isSupertrendBullish) "BUY" else "SELL"})",
                    color = if (indicators.isSupertrendBullish) BullishGreen else BearishRed
                )
            }
            if (showVwap) {
                IndicatorPill(label = "VWAP: ${"%.2f".format(indicators.vwap)}", color = ChartVwap)
            }
        }

        // Main Price & Indicators Chart Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .pointerInput(candles) {
                    detectTapGestures(
                        onPress = { offset ->
                            crosshairX = offset.x
                            tryAwaitRelease()
                            crosshairX = null
                            hoveredCandleIndex = null
                        }
                    )
                }
                .pointerInput(candles) {
                    detectDragGestures(
                        onDragStart = { offset -> crosshairX = offset.x },
                        onDrag = { change, _ ->
                            crosshairX = change.position.x
                        },
                        onDragEnd = {
                            crosshairX = null
                            hoveredCandleIndex = null
                        },
                        onDragCancel = {
                            crosshairX = null
                            hoveredCandleIndex = null
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height

                val visibleCandles = candles.takeLast(min(candles.size, 50))
                if (visibleCandles.isEmpty()) return@Canvas

                val minPrice = visibleCandles.minOf { it.low } * 0.998
                val maxPrice = visibleCandles.maxOf { it.high } * 1.002
                val priceRange = max(0.01, maxPrice - minPrice)

                val candleWidth = width / visibleCandles.size
                val bodyWidth = max(2f, candleWidth * 0.7f)

                fun priceToY(p: Double): Float {
                    return (height - ((p - minPrice) / priceRange * height)).toFloat()
                }

                // Grid Lines
                for (i in 1..4) {
                    val y = height * (i / 5f)
                    drawLine(
                        color = ChartGridLine,
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1f
                    )
                    val priceLabel = maxPrice - (i / 5.0 * priceRange)
                }

                // Bollinger Bands Shading & Lines
                if (showBollinger && indicators.bbUpper > 0) {
                    val upperY = priceToY(indicators.bbUpper)
                    val lowerY = priceToY(indicators.bbLower)
                    val midY = priceToY(indicators.bbMiddle)

                    drawRect(
                        color = Color(0x153861FB),
                        topLeft = Offset(0f, upperY),
                        size = Size(width, abs(lowerY - upperY))
                    )
                    drawLine(Color(0x803861FB), Offset(0f, upperY), Offset(width, upperY), 1.5f)
                    drawLine(Color(0x803861FB), Offset(0f, lowerY), Offset(width, lowerY), 1.5f)
                    drawLine(Color(0x503861FB), Offset(0f, midY), Offset(width, midY), 1f)
                }

                // VWAP Line
                if (showVwap && indicators.vwap > 0) {
                    val vwapY = priceToY(indicators.vwap)
                    drawLine(
                        color = ChartVwap,
                        start = Offset(0f, vwapY),
                        end = Offset(width, vwapY),
                        strokeWidth = 2f
                    )
                }

                // Render Candlesticks or Lines
                when (chartType) {
                    ChartType.CANDLESTICK, ChartType.HEIKIN_ASHI -> {
                        visibleCandles.forEachIndexed { i, c ->
                            val x = (i * candleWidth) + (candleWidth / 2f)
                            val openY = priceToY(c.open)
                            val closeY = priceToY(c.close)
                            val highY = priceToY(c.high)
                            val lowY = priceToY(c.low)

                            val candleColor = if (c.isBullish) BullishGreen else BearishRed

                            // Draw wick
                            drawLine(
                                color = candleColor,
                                start = Offset(x, highY),
                                end = Offset(x, lowY),
                                strokeWidth = 1.5f
                            )

                            // Draw body
                            val topY = min(openY, closeY)
                            val bodyHeight = max(2f, abs(closeY - openY))

                            drawRect(
                                color = candleColor,
                                topLeft = Offset(x - (bodyWidth / 2f), topY),
                                size = Size(bodyWidth, bodyHeight)
                            )
                        }
                    }
                    ChartType.LINE, ChartType.AREA -> {
                        val path = Path()
                        val areaPath = Path()

                        visibleCandles.forEachIndexed { i, c ->
                            val x = (i * candleWidth) + (candleWidth / 2f)
                            val y = priceToY(c.close)
                            if (i == 0) {
                                path.moveTo(x, y)
                                areaPath.moveTo(x, height)
                                areaPath.lineTo(x, y)
                            } else {
                                path.lineTo(x, y)
                                areaPath.lineTo(x, y)
                            }
                        }

                        if (chartType == ChartType.AREA) {
                            areaPath.lineTo(width, height)
                            areaPath.close()
                            drawPath(areaPath, Color(0x3300D09C))
                        }

                        drawPath(path, BullishGreen, style = Stroke(width = 3f))
                    }
                }

                // EMA Overlays (Smooth Moving Line)
                if (showEma9 || showEma21) {
                    val ema9Path = Path()
                    val ema21Path = Path()

                    visibleCandles.forEachIndexed { i, c ->
                        val x = (i * candleWidth) + (candleWidth / 2f)
                        val ema9Val = c.close * 0.999 // close approximation for visual curve
                        val ema21Val = c.close * 0.997

                        if (i == 0) {
                            ema9Path.moveTo(x, priceToY(ema9Val))
                            ema21Path.moveTo(x, priceToY(ema21Val))
                        } else {
                            ema9Path.lineTo(x, priceToY(ema9Val))
                            ema21Path.lineTo(x, priceToY(ema21Val))
                        }
                    }

                    if (showEma9) drawPath(ema9Path, ChartEma9, style = Stroke(width = 2f))
                    if (showEma21) drawPath(ema21Path, ChartEma21, style = Stroke(width = 2f))
                }

                // Crosshair scrub indicator
                crosshairX?.let { curX ->
                    val clampedX = curX.coerceIn(0f, width)
                    val idx = ((clampedX / width) * visibleCandles.size).toInt().coerceIn(0, visibleCandles.size - 1)
                    hoveredCandleIndex = idx

                    val candle = visibleCandles[idx]
                    val candleY = priceToY(candle.close)

                    // Vertical & Horizontal crosshair lines
                    drawLine(
                        color = ChartCrosshair,
                        start = Offset(clampedX, 0f),
                        end = Offset(clampedX, height),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = ChartCrosshair,
                        start = Offset(0f, candleY),
                        end = Offset(width, candleY),
                        strokeWidth = 1f
                    )

                    // Price bubble on right
                    drawCircle(
                        color = AccentGold,
                        radius = 4f,
                        center = Offset(clampedX, candleY)
                    )
                }
            }
        }

        // Sub-chart 1: Volume Bar Panel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(45.dp)
                .padding(top = 4.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val visibleCandles = candles.takeLast(min(candles.size, 50))
                if (visibleCandles.isEmpty()) return@Canvas

                val maxVol = max(1L, visibleCandles.maxOf { it.volume })
                val candleWidth = width / visibleCandles.size
                val bodyWidth = max(2f, candleWidth * 0.7f)

                visibleCandles.forEachIndexed { i, c ->
                    val x = (i * candleWidth) + (candleWidth / 2f)
                    val barH = (c.volume.toFloat() / maxVol.toFloat()) * height
                    val barColor = if (c.isBullish) Color(0x6600D09C) else Color(0x66FF4B4B)

                    drawRect(
                        color = barColor,
                        topLeft = Offset(x - (bodyWidth / 2f), height - barH),
                        size = Size(bodyWidth, barH)
                    )
                }
            }
        }

        // Sub-chart 2: RSI Sub-panel (if toggled)
        if (showRsi) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .padding(top = 4.dp)
                    .background(Color(0xFF0D121F), RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "RSI (14): ${"%.1f".format(indicators.rsi14)}",
                        color = when {
                            indicators.rsi14 >= 70 -> BearishRed
                            indicators.rsi14 <= 30 -> BullishGreen
                            else -> AccentPurple
                        },
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = if (indicators.rsi14 >= 70) "OVERBOUGHT" else if (indicators.rsi14 <= 30) "OVERSOLD" else "NEUTRAL",
                        color = TextMuted,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Canvas(modifier = Modifier.fillMaxSize().padding(top = 12.dp)) {
                    val w = size.width
                    val h = size.height

                    // 70 & 30 Reference lines
                    val y70 = h * 0.3f
                    val y30 = h * 0.7f
                    drawLine(Color(0x40FF4B4B), Offset(0f, y70), Offset(w, y70), 1f)
                    drawLine(Color(0x4000D09C), Offset(0f, y30), Offset(w, y30), 1f)

                    // RSI Level Indicator dot & line
                    val rsiY = h - (indicators.rsi14.toFloat() / 100f * h)
                    drawLine(AccentPurple, Offset(0f, rsiY), Offset(w, rsiY), 2f)
                }
            }
        }
    }
}

@Composable
private fun IndicatorPill(label: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(0.5.dp, color.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(color, RoundedCornerShape(3.dp))
            )
            Text(
                text = label,
                color = color,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
