package com.example.data.model

enum class InstrumentSegment {
    INDICES, EQUITY, FNO_CALL, FNO_PUT
}

enum class TimeFrame(val label: String, val seconds: Long) {
    M1("1m", 60),
    M3("3m", 180),
    M5("5m", 300),
    M15("15m", 900),
    H1("1h", 3600),
    D1("1D", 86400)
}

enum class ChartType(val label: String) {
    CANDLESTICK("Candles"),
    HEIKIN_ASHI("Heikin-Ashi"),
    LINE("Line"),
    AREA("Area")
}

data class MarketInstrument(
    val symbol: String,
    val name: String,
    val exchange: String = "NSE",
    val segment: InstrumentSegment = InstrumentSegment.EQUITY,
    val ltp: Double,
    val prevClose: Double,
    val open: Double,
    val high: Double,
    val low: Double,
    val volume: Long,
    val lotSize: Int = 1,
    val tickSize: Double = 0.05,
    val sector: String = "Broad Market",
    val isFavorite: Boolean = false,
    val strikePrice: Double = 0.0,
    val optionType: String = "" // "CE" or "PE"
) {
    val change: Double get() = ltp - prevClose
    val changePercent: Double get() = if (prevClose > 0) (change / prevClose) * 100 else 0.0
    val isPositive: Boolean get() = change >= 0
}

data class Candle(
    val timestamp: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Long
) {
    val isBullish: Boolean get() = close >= open
}

data class DepthLevel(
    val price: Double,
    val orders: Int,
    val quantity: Int
)

data class OrderBook(
    val bids: List<DepthLevel>,
    val asks: List<DepthLevel>,
    val totalBuyQty: Int,
    val totalSellQty: Int
) {
    val buyRatio: Float get() = if (totalBuyQty + totalSellQty > 0) totalBuyQty.toFloat() / (totalBuyQty + totalSellQty) else 0.5f
}

data class TechnicalIndicators(
    val rsi14: Double = 50.0,
    val ema9: Double = 0.0,
    val ema21: Double = 0.0,
    val ema50: Double = 0.0,
    val ema200: Double = 0.0,
    val supertrend: Double = 0.0,
    val isSupertrendBullish: Boolean = true,
    val macdLine: Double = 0.0,
    val signalLine: Double = 0.0,
    val macdHistogram: Double = 0.0,
    val bbUpper: Double = 0.0,
    val bbMiddle: Double = 0.0,
    val bbLower: Double = 0.0,
    val vwap: Double = 0.0,
    val pivot: Double = 0.0,
    val cprTop: Double = 0.0,
    val cprBottom: Double = 0.0,
    val r1: Double = 0.0,
    val s1: Double = 0.0,
    val r2: Double = 0.0,
    val s2: Double = 0.0
)

enum class SignalAction(val label: String, val isBullish: Boolean) {
    STRONG_BUY("STRONG BUY", true),
    BUY("BUY", true),
    NEUTRAL("NEUTRAL", true),
    SELL("SELL", false),
    STRONG_SELL("STRONG SELL", false)
}

enum class PredictionStatus(val label: String) {
    ACTIVE("Active / In Progress"),
    TARGET1_HIT("Target 1 Achieved"),
    TARGET2_HIT("Target 2 Achieved"),
    STOP_LOSS_HIT("Stop Loss Hit"),
    EXPIRED("Expired")
}

data class PredictionSignal(
    val id: String,
    val symbol: String,
    val timestamp: Long,
    val timeframe: String,
    val action: SignalAction,
    val entryPrice: Double,
    val currentPrice: Double,
    val target1: Double,
    val target2: Double,
    val stopLoss: Double,
    val confidencePct: Int, // e.g. 92
    val riskReward: String, // e.g. "1:2.4"
    val rationale: String,
    val status: PredictionStatus = PredictionStatus.ACTIVE,
    val resultPoints: Double = 0.0,
    val resultPct: Double = 0.0,
    val resolvedAt: Long? = null,
    val triggers: List<String> = emptyList()
) {
    val isBullish: Boolean get() = action == SignalAction.BUY || action == SignalAction.STRONG_BUY
    val isResolved: Boolean get() = status != PredictionStatus.ACTIVE
    val isSuccess: Boolean get() = status == PredictionStatus.TARGET1_HIT || status == PredictionStatus.TARGET2_HIT
}

data class OptionStrike(
    val strikePrice: Double,
    val callLtp: Double,
    val callChange: Double,
    val callOi: Long,
    val callOiChg: Long,
    val callIv: Double,
    val callDelta: Double,
    val putLtp: Double,
    val putChange: Double,
    val putOi: Long,
    val putOiChg: Long,
    val putIv: Double,
    val putDelta: Double,
    val isAtm: Boolean = false,
    val isItmCall: Boolean = false,
    val isItmPut: Boolean = false
)

data class OptionChainData(
    val underlyingSymbol: String,
    val underlyingPrice: Double,
    val pcr: Double,
    val maxPain: Double,
    val strikes: List<OptionStrike>
)

enum class OrderSide(val label: String) {
    BUY("BUY"),
    SELL("SELL")
}

enum class OrderType(val label: String) {
    MARKET("Market"),
    LIMIT("Limit"),
    SL_LIMIT("SL-Limit"),
    SL_MARKET("SL-M")
}

enum class ProductType(val label: String, val leverageMultiplier: Int) {
    MIS("Intraday (MIS)", 5),
    CNC("Delivery (CNC)", 1),
    NRML("F&O (NRML)", 1)
}

enum class OrderStatus(val label: String) {
    PENDING("PENDING"),
    EXECUTED("EXECUTED"),
    REJECTED("REJECTED"),
    CANCELLED("CANCELLED")
}

data class TradeOrder(
    val id: String,
    val symbol: String,
    val side: OrderSide,
    val orderType: OrderType,
    val productType: ProductType,
    val quantity: Int,
    val price: Double,
    val triggerPrice: Double = 0.0,
    val targetPrice: Double = 0.0,
    val stopLossPrice: Double = 0.0,
    val executedPrice: Double = 0.0,
    val status: OrderStatus = OrderStatus.EXECUTED,
    val latencyMs: Long = 12,
    val timestamp: Long = System.currentTimeMillis(),
    val message: String = "Order executed instantly"
)

data class Position(
    val id: String,
    val symbol: String,
    val side: OrderSide,
    val productType: ProductType,
    val quantity: Int,
    val buyAvgPrice: Double,
    val ltp: Double,
    val realizedPnl: Double = 0.0
) {
    val mtmPnl: Double
        get() = if (side == OrderSide.BUY) {
            (ltp - buyAvgPrice) * quantity
        } else {
            (buyAvgPrice - ltp) * quantity
        }

    val pnlPercent: Double
        get() = if (buyAvgPrice > 0) {
            if (side == OrderSide.BUY) ((ltp - buyAvgPrice) / buyAvgPrice) * 100
            else ((buyAvgPrice - ltp) / buyAvgPrice) * 100
        } else 0.0

    val investedValue: Double get() = buyAvgPrice * quantity
    val currentValue: Double get() = ltp * quantity
}

data class AccountSummary(
    val availableBalance: Double = 1000000.0, // ₹10,00,000 initial capital
    val usedMargin: Double = 0.0,
    val totalRealizedPnl: Double = 0.0,
    val totalUnrealizedPnl: Double = 0.0,
    val totalPredictionsCount: Int = 0,
    val successfulPredictionsCount: Int = 0,
    val failedPredictionsCount: Int = 0,
    val activePredictionsCount: Int = 0
) {
    val winRatePercent: Double
        get() {
            val completed = successfulPredictionsCount + failedPredictionsCount
            return if (completed > 0) (successfulPredictionsCount.toDouble() / completed) * 100 else 0.0
        }
    val todaysPnL: Double get() = totalUnrealizedPnl + totalRealizedPnl
    val availableMargin: Double get() = availableBalance - usedMargin
    val netWorth: Double get() = availableBalance + totalUnrealizedPnl + totalRealizedPnl
}

enum class AlertCondition(val label: String) {
    CROSSES_ABOVE("Crosses Above (≥)"),
    CROSSES_BELOW("Crosses Below (≤)")
}

data class PriceAlert(
    val id: String,
    val symbol: String,
    val targetPrice: Double,
    val condition: AlertCondition,
    val initialPrice: Double,
    val note: String = "",
    val isTriggered: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val triggeredAt: Long? = null,
    val triggeredPrice: Double? = null
)

enum class BacktestStrategyType(
    val title: String,
    val subtitle: String,
    val defaultStopLossPct: Double,
    val defaultTargetPct: Double
) {
    EMA_CROSSOVER(
        title = "EMA 9 / 21 Golden Cross",
        subtitle = "Trend following strategy entering when Fast 9 EMA crosses above Slow 21 EMA",
        defaultStopLossPct = 0.8,
        defaultTargetPct = 2.0
    ),
    SUPERTREND_MOMENTUM(
        title = "Supertrend (10, 3) Trend Rider",
        subtitle = "Captures directional volatility breakouts using ATR trailing stop line",
        defaultStopLossPct = 1.0,
        defaultTargetPct = 2.5
    ),
    RSI_MEAN_REVERSION(
        title = "RSI (14) Dynamic Oversold / Overbought",
        subtitle = "Contrarian mean-reversion buying RSI < 30 and exiting on RSI > 70",
        defaultStopLossPct = 1.2,
        defaultTargetPct = 2.2
    ),
    VWAP_VOLUME_BREAKOUT(
        title = "VWAP Institutional Volume Breakout",
        subtitle = "Intraday momentum strategy entering on volume spikes above VWAP anchor",
        defaultStopLossPct = 0.7,
        defaultTargetPct = 1.8
    ),
    MACD_MOMENTUM_PULSE(
        title = "MACD Zero-Line & Signal Crossover",
        subtitle = "Momentum impulse strategy confirming MACD histogram expansion",
        defaultStopLossPct = 1.0,
        defaultTargetPct = 2.4
    )
}

data class BacktestTrade(
    val id: String,
    val entryIndex: Int,
    val exitIndex: Int,
    val side: OrderSide,
    val entryPrice: Double,
    val exitPrice: Double,
    val quantity: Int,
    val entryTimestamp: Long,
    val exitTimestamp: Long,
    val pnl: Double,
    val returnPercent: Double,
    val exitReason: String // "TARGET", "STOP_LOSS", "SIGNAL_REVERSAL"
)

data class BacktestResult(
    val strategy: BacktestStrategyType,
    val symbol: String,
    val timeframe: TimeFrame,
    val initialCapital: Double,
    val totalTrades: Int,
    val winningTrades: Int,
    val losingTrades: Int,
    val winRate: Double,
    val netProfit: Double,
    val totalReturnPercent: Double,
    val profitFactor: Double,
    val maxDrawdownPct: Double,
    val sharpeRatio: Double,
    val avgTradePnl: Double,
    val trades: List<BacktestTrade>,
    val equityCurve: List<Double>,
    val candlesTested: Int
)

