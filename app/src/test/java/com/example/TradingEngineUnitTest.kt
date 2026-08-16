package com.example

import com.example.data.model.*
import com.example.data.repository.TechnicalAnalysisEngine
import com.example.data.service.BacktestingEngine
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

class TradingEngineUnitTest {

    private fun generateMockCandles(count: Int = 50, startPrice: Double = 100.0, step: Double = 1.0): List<Candle> {
        val list = mutableListOf<Candle>()
        var current = startPrice
        val now = System.currentTimeMillis()
        for (i in 0 until count) {
            val open = current
            val close = current + step
            val high = maxOf(open, close) + 0.5
            val low = minOf(open, close) - 0.5
            val volume = 1000L + (i * 10L)
            list.add(
                Candle(
                    timestamp = now - (count - i) * 60000L,
                    open = open,
                    high = high,
                    low = low,
                    close = close,
                    volume = volume
                )
            )
            current = close
        }
        return list
    }

    @Test
    fun `test TechnicalAnalysisEngine calculates valid indicators`() {
        val candles = generateMockCandles(40, startPrice = 24500.0, step = 10.0)
        val indicators = TechnicalAnalysisEngine.calculateIndicators(candles)

        // RSI should be calculated and within 0..100
        assertTrue("RSI should be between 0 and 100", indicators.rsi14 in 0.0..100.0)
        // EMA should be calculated
        assertTrue("EMA9 should be non-zero", indicators.ema9 > 0)
        assertTrue("EMA21 should be non-zero", indicators.ema21 > 0)
        // Bollinger Bands
        assertTrue("Upper BB should be >= Lower BB", indicators.bbUpper >= indicators.bbLower)
        // VWAP
        assertTrue("VWAP should be positive", indicators.vwap > 0)
        // Pivot points
        assertTrue("Pivot should be positive", indicators.pivot > 0)
        assertTrue("R1 should be >= S1", indicators.r1 >= indicators.s1)
    }

    @Test
    fun `test Backtesting Engine executes trades and produces metrics`() {
        val candles = generateMockCandles(80, startPrice = 24000.0, step = 20.0)
        val result = BacktestingEngine.runBacktest(
            candles = candles,
            strategyType = BacktestStrategyType.EMA_CROSSOVER,
            symbol = "NIFTY 50",
            timeframe = TimeFrame.M5,
            initialCapital = 500000.0,
            targetPct = 2.0,
            stopLossPct = 1.0
        )

        assertEquals("NIFTY 50", result.symbol)
        assertEquals(BacktestStrategyType.EMA_CROSSOVER, result.strategy)
        assertTrue(result.equityCurve.isNotEmpty())
        assertEquals(500000.0, result.initialCapital, 0.001)
        assertTrue("Win rate between 0 and 100", result.winRate in 0.0..100.0)
        assertTrue("Max drawdown >= 0", result.maxDrawdownPct >= 0.0)
    }

    @Test
    fun `test Position PnL and MTM calculations for BUY and SELL`() {
        val buyPosition = Position(
            id = "pos_buy_1",
            symbol = "RELIANCE",
            side = OrderSide.BUY,
            productType = ProductType.MIS,
            quantity = 100,
            buyAvgPrice = 2950.0,
            ltp = 3000.0
        )

        // 100 * (3000 - 2950) = +5000
        assertEquals(5000.0, buyPosition.mtmPnl, 0.01)
        assertEquals(1.6949, buyPosition.pnlPercent, 0.01)
        assertEquals(295000.0, buyPosition.investedValue, 0.01)
        assertEquals(300000.0, buyPosition.currentValue, 0.01)

        val sellPosition = Position(
            id = "pos_sell_1",
            symbol = "HDFCBANK",
            side = OrderSide.SELL,
            productType = ProductType.MIS,
            quantity = 50,
            buyAvgPrice = 1650.0,
            ltp = 1630.0
        )

        // Short position profit: 50 * (1650 - 1630) = +1000
        assertEquals(1000.0, sellPosition.mtmPnl, 0.01)
        assertTrue(sellPosition.mtmPnl > 0)
    }

    @Test
    fun `test Price Alert logic triggers on price cross`() {
        val alertAbove = PriceAlert(
            id = "test_alert_above",
            symbol = "RELIANCE",
            targetPrice = 3000.0,
            condition = AlertCondition.CROSSES_ABOVE,
            initialPrice = 2950.0
        )

        val alertBelow = PriceAlert(
            id = "test_alert_below",
            symbol = "RELIANCE",
            targetPrice = 2900.0,
            condition = AlertCondition.CROSSES_BELOW,
            initialPrice = 2950.0
        )

        val ltpHigh = 3010.0
        val isAboveTriggered = when (alertAbove.condition) {
            AlertCondition.CROSSES_ABOVE -> ltpHigh >= alertAbove.targetPrice
            AlertCondition.CROSSES_BELOW -> ltpHigh <= alertAbove.targetPrice
        }
        assertTrue(isAboveTriggered)

        val ltpLow = 2890.0
        val isBelowTriggered = when (alertBelow.condition) {
            AlertCondition.CROSSES_ABOVE -> ltpLow >= alertBelow.targetPrice
            AlertCondition.CROSSES_BELOW -> ltpLow <= alertBelow.targetPrice
        }
        assertTrue(isBelowTriggered)
    }

    @Test
    fun `test AccountSummary win rate and margin computation`() {
        val summary = AccountSummary(
            availableBalance = 1000000.0,
            usedMargin = 150000.0,
            totalRealizedPnl = 12500.0,
            totalUnrealizedPnl = 4800.0,
            successfulPredictionsCount = 8,
            failedPredictionsCount = 2
        )

        assertEquals(850000.0, summary.availableMargin, 0.01)
        assertEquals(17300.0, summary.todaysPnL, 0.01)
        assertEquals(1017300.0, summary.netWorth, 0.01)
        assertEquals(80.0, summary.winRatePercent, 0.01)
    }

    @Test
    fun `test SecureApiKeyManager AES encryption decryption and masking`() {
        val testKey = "AIzaSyBh4r4tTr4d3S3cur3K3y9988776655"
        val (encrypted, iv) = com.example.data.security.SecureApiKeyManager.encrypt(testKey)

        assertNotNull(encrypted)
        assertNotNull(iv)
        assertTrue(encrypted.isNotBlank())
        assertTrue(iv.isNotBlank())
        assertNotEquals(testKey, encrypted)

        val decrypted = com.example.data.security.SecureApiKeyManager.decrypt(encrypted, iv)
        assertEquals(testKey, decrypted)

        val masked = com.example.data.security.SecureApiKeyManager.getMaskedApiKey(null)
        assertNotNull(masked)
    }
}
