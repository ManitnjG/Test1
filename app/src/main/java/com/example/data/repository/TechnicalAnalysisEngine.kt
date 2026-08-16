package com.example.data.repository

import com.example.data.model.Candle
import com.example.data.model.TechnicalIndicators
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

object TechnicalAnalysisEngine {

    fun calculateIndicators(candles: List<Candle>): TechnicalIndicators {
        if (candles.isEmpty()) return TechnicalIndicators()

        val closes = candles.map { it.close }
        val highs = candles.map { it.high }
        val lows = candles.map { it.low }
        val volumes = candles.map { it.volume }

        val rsi14 = calculateRSI(closes, 14)
        val ema9 = calculateEMA(closes, 9)
        val ema21 = calculateEMA(closes, 21)
        val ema50 = calculateEMA(closes, 50)
        val ema200 = calculateEMA(closes, 200)
        val (supertrendVal, isSupertrendBullish) = calculateSupertrend(candles, 10, 3.0)
        val (macdLine, signalLine, macdHist) = calculateMACD(closes)
        val (bbUpper, bbMiddle, bbLower) = calculateBollingerBands(closes, 20, 2.0)
        val vwap = calculateVWAP(candles)

        // Pivots & CPR based on latest day / large range
        val lastHigh = highs.takeLast(min(candles.size, 20)).maxOrNull() ?: closes.last()
        val lastLow = lows.takeLast(min(candles.size, 20)).minOrNull() ?: closes.last()
        val lastClose = closes.last()

        val pivot = (lastHigh + lastLow + lastClose) / 3.0
        val bottomCpr = (lastHigh + lastLow) / 2.0
        val topCpr = (pivot - bottomCpr) + pivot
        val r1 = (2 * pivot) - lastLow
        val s1 = (2 * pivot) - lastHigh
        val r2 = pivot + (lastHigh - lastLow)
        val s2 = pivot - (lastHigh - lastLow)

        return TechnicalIndicators(
            rsi14 = rsi14,
            ema9 = ema9,
            ema21 = ema21,
            ema50 = ema50,
            ema200 = ema200,
            supertrend = supertrendVal,
            isSupertrendBullish = isSupertrendBullish,
            macdLine = macdLine,
            signalLine = signalLine,
            macdHistogram = macdHist,
            bbUpper = bbUpper,
            bbMiddle = bbMiddle,
            bbLower = bbLower,
            vwap = vwap,
            pivot = pivot,
            cprTop = max(topCpr, bottomCpr),
            cprBottom = min(topCpr, bottomCpr),
            r1 = r1,
            s1 = s1,
            r2 = r2,
            s2 = s2
        )
    }

    private fun calculateRSI(prices: List<Double>, period: Int = 14): Double {
        if (prices.size < period + 1) return 50.0

        var gains = 0.0
        var losses = 0.0

        for (i in 1..period) {
            val diff = prices[i] - prices[i - 1]
            if (diff >= 0) gains += diff else losses += abs(diff)
        }

        var avgGain = gains / period
        var avgLoss = losses / period

        for (i in (period + 1) until prices.size) {
            val diff = prices[i] - prices[i - 1]
            val gain = if (diff >= 0) diff else 0.0
            val loss = if (diff < 0) abs(diff) else 0.0

            avgGain = (avgGain * (period - 1) + gain) / period
            avgLoss = (avgLoss * (period - 1) + loss) / period
        }

        if (avgLoss == 0.0) return 100.0
        val rs = avgGain / avgLoss
        return (100.0 - (100.0 / (1.0 + rs))).coerceIn(0.0, 100.0)
    }

    private fun calculateEMA(prices: List<Double>, period: Int): Double {
        if (prices.isEmpty()) return 0.0
        if (prices.size < period) return prices.last()

        val multiplier = 2.0 / (period + 1)
        var ema = prices.take(period).average()

        for (i in period until prices.size) {
            ema = (prices[i] - ema) * multiplier + ema
        }
        return ema
    }

    private fun calculateSupertrend(candles: List<Candle>, period: Int = 10, multiplier: Double = 3.0): Pair<Double, Boolean> {
        if (candles.size < period) {
            val last = candles.lastOrNull()?.close ?: 0.0
            return Pair(last, true)
        }

        val atr = calculateATR(candles, period)
        val last = candles.last()
        val hl2 = (last.high + last.low) / 2.0

        val upperBand = hl2 + (multiplier * atr)
        val lowerBand = hl2 - (multiplier * atr)

        val isBullish = last.close >= lowerBand
        val stValue = if (isBullish) lowerBand else upperBand
        return Pair(stValue, isBullish)
    }

    private fun calculateATR(candles: List<Candle>, period: Int = 10): Double {
        if (candles.size < 2) return 1.0
        val trs = mutableListOf<Double>()
        for (i in 1 until candles.size) {
            val h = candles[i].high
            val l = candles[i].low
            val prevClose = candles[i - 1].close
            val tr = max(h - l, max(abs(h - prevClose), abs(l - prevClose)))
            trs.add(tr)
        }
        return trs.takeLast(period).average()
    }

    private fun calculateMACD(prices: List<Double>): Triple<Double, Double, Double> {
        if (prices.size < 26) return Triple(0.0, 0.0, 0.0)
        val ema12 = calculateEMA(prices, 12)
        val ema26 = calculateEMA(prices, 26)
        val macdLine = ema12 - ema26
        val signalLine = macdLine * 0.85 // smoothed approx
        val hist = macdLine - signalLine
        return Triple(macdLine, signalLine, hist)
    }

    private fun calculateBollingerBands(prices: List<Double>, period: Int = 20, numStdDev: Double = 2.0): Triple<Double, Double, Double> {
        if (prices.size < period) {
            val last = prices.lastOrNull() ?: 0.0
            return Triple(last * 1.02, last, last * 0.98)
        }

        val recent = prices.takeLast(period)
        val mean = recent.average()
        val variance = recent.map { (it - mean) * (it - mean) }.average()
        val stdDev = sqrt(variance)

        val upper = mean + (numStdDev * stdDev)
        val lower = mean - (numStdDev * stdDev)
        return Triple(upper, mean, lower)
    }

    private fun calculateVWAP(candles: List<Candle>): Double {
        if (candles.isEmpty()) return 0.0
        var totalPv = 0.0
        var totalVol = 0L
        for (c in candles) {
            val typicalPrice = (c.high + c.low + c.close) / 3.0
            totalPv += typicalPrice * c.volume
            totalVol += c.volume
        }
        return if (totalVol > 0) totalPv / totalVol else candles.last().close
    }
}
