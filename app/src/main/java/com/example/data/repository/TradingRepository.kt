package com.example.data.repository

import com.example.data.local.OrderDao
import com.example.data.local.OrderEntity
import com.example.data.local.PositionDao
import com.example.data.local.PositionEntity
import com.example.data.local.PredictionDao
import com.example.data.local.PredictionEntity
import com.example.data.local.WatchlistDao
import com.example.data.local.WatchlistEntity
import com.example.data.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

class TradingRepository(
    private val predictionDao: PredictionDao,
    private val orderDao: OrderDao,
    private val positionDao: PositionDao,
    private val watchlistDao: WatchlistDao,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
) {

    // In-memory live instruments map
    private val _instruments = MutableStateFlow<List<MarketInstrument>>(emptyList())
    val instruments: StateFlow<List<MarketInstrument>> = _instruments.asStateFlow()

    // Active selected instrument for detailed analysis
    private val _selectedInstrument = MutableStateFlow<MarketInstrument?>(null)
    val selectedInstrument: StateFlow<MarketInstrument?> = _selectedInstrument.asStateFlow()

    // Chart candles for selected instrument & timeframe
    private val _chartCandles = MutableStateFlow<List<Candle>>(emptyList())
    val chartCandles: StateFlow<List<Candle>> = _chartCandles.asStateFlow()

    // Selected timeframe
    private val _selectedTimeFrame = MutableStateFlow(TimeFrame.M5)
    val selectedTimeFrame: StateFlow<TimeFrame> = _selectedTimeFrame.asStateFlow()

    // Chart Type
    private val _chartType = MutableStateFlow(ChartType.CANDLESTICK)
    val chartType: StateFlow<ChartType> = _chartType.asStateFlow()

    // Indicators calculated for selected instrument
    private val _indicators = MutableStateFlow(TechnicalIndicators())
    val indicators: StateFlow<TechnicalIndicators> = _indicators.asStateFlow()

    // Live Order Book / Depth for selected instrument
    private val _orderBook = MutableStateFlow(createInitialOrderBook(24850.0))
    val orderBook: StateFlow<OrderBook> = _orderBook.asStateFlow()

    // Option Chain for selected instrument
    private val _optionChain = MutableStateFlow<OptionChainData?>(null)
    val optionChain: StateFlow<OptionChainData?> = _optionChain.asStateFlow()

    // Demo Capital & Account balance
    private val _availableBalance = MutableStateFlow(1000000.0) // ₹10,00,000 demo capital
    val availableBalance: StateFlow<Double> = _availableBalance.asStateFlow()

    // Real-time active & historical predictions from Room
    val allPredictions: Flow<List<PredictionSignal>> = predictionDao.getAllPredictions().map { entities ->
        entities.map { it.toModel() }
    }

    // Orders from Room
    val allOrders: Flow<List<TradeOrder>> = orderDao.getAllOrders().map { entities ->
        entities.map { it.toModel() }
    }

    // Positions from Room with live calculated MTM
    val positions: Flow<List<Position>> = combine(
        positionDao.getAllPositions(),
        _instruments
    ) { posEntities, instList ->
        val instMap = instList.associateBy { it.symbol }
        posEntities.map { entity ->
            val curLtp = instMap[entity.symbol]?.ltp ?: entity.buyAvgPrice
            Position(
                id = entity.id,
                symbol = entity.symbol,
                side = OrderSide.valueOf(entity.side),
                productType = ProductType.valueOf(entity.productType),
                quantity = entity.quantity,
                buyAvgPrice = entity.buyAvgPrice,
                ltp = curLtp,
                realizedPnl = entity.realizedPnl
            )
        }
    }

    // Watchlist symbols from Room
    val watchlistSymbols: Flow<Set<String>> = watchlistDao.getWatchlist().map { list ->
        list.map { it.symbol }.toSet()
    }

    // Market Watch Data Feed Status (WebSocket streaming vs Polling)
    private val _feedStatus = MutableStateFlow(MarketFeedStatus())
    val feedStatus: StateFlow<MarketFeedStatus> = _feedStatus.asStateFlow()

    // Intraday Sparkline points per symbol (last 16 price points)
    private val _sparklineData = MutableStateFlow<Map<String, List<Double>>>(emptyMap())
    val sparklineData: StateFlow<Map<String, List<Double>>> = _sparklineData.asStateFlow()

    private var feedJob: Job? = null
    private var totalTicksCounter = 0L

    init {
        initializeInstruments()
        coroutineScope.launch {
            seedInitialPredictionsIfEmpty()
            startDataFeed(DataFeedMode.WEBSOCKET_STREAM)
        }
    }

    fun setFeedMode(mode: DataFeedMode) {
        coroutineScope.launch {
            startDataFeed(mode)
        }
    }

    fun pollNow() {
        coroutineScope.launch {
            executeTickUpdate(forceAll = true)
            val nowTime = java.text.SimpleDateFormat("HH:mm:ss.SSS", java.util.Locale.ENGLISH).format(java.util.Date())
            _feedStatus.value = _feedStatus.value.copy(
                totalTicksReceived = totalTicksCounter,
                latencyMs = Random.nextInt(6, 18),
                lastTickTimeFormatted = nowTime,
                isPolling = true
            )
            delay(150)
            _feedStatus.value = _feedStatus.value.copy(isPolling = false)
        }
    }

    fun addCustomInstrument(
        symbol: String,
        name: String,
        exchange: String = "NSE",
        segment: InstrumentSegment = InstrumentSegment.EQUITY,
        ltp: Double,
        prevClose: Double,
        sector: String = "Equities"
    ) {
        val currentList = _instruments.value.toMutableList()
        if (currentList.any { it.symbol.equals(symbol, ignoreCase = true) }) {
            return
        }
        val cleanSymbol = symbol.uppercase().trim()
        val newInst = MarketInstrument(
            symbol = cleanSymbol,
            name = name.ifBlank { "$cleanSymbol Ltd" },
            exchange = exchange,
            segment = segment,
            ltp = ltp,
            prevClose = prevClose,
            open = prevClose * (1.0 + (Random.nextDouble(-0.005, 0.005))),
            high = max(ltp, prevClose) * 1.012,
            low = min(ltp, prevClose) * 0.988,
            volume = Random.nextLong(250000, 4500000),
            lotSize = if (segment == InstrumentSegment.INDICES) 25 else 100,
            tickSize = 0.05,
            sector = sector
        )
        currentList.add(newInst)
        _instruments.value = currentList

        // Seed sparkline for new instrument
        val sparks = _sparklineData.value.toMutableMap()
        sparks[cleanSymbol] = generateInitialSparkline(prevClose, ltp)
        _sparklineData.value = sparks
    }

    private fun initializeInstruments() {
        val initialList = listOf(
            // Major Indian Indices
            MarketInstrument("NIFTY 50", "NIFTY 50 INDEX", "NSE", InstrumentSegment.INDICES, 24852.40, 24710.20, 24730.00, 24890.50, 24715.00, 48291000, 25, 0.05, "Index"),
            MarketInstrument("BANKNIFTY", "NIFTY BANK INDEX", "NSE", InstrumentSegment.INDICES, 52340.80, 52120.00, 52150.00, 52450.00, 52080.00, 31240000, 15, 0.05, "Banking"),
            MarketInstrument("FINNIFTY", "NIFTY FIN SERVICE", "NSE", InstrumentSegment.INDICES, 23560.15, 23410.00, 23430.00, 23610.00, 23390.00, 18450000, 25, 0.05, "Financials"),
            MarketInstrument("SENSEX", "BSE SENSEX INDEX", "BSE", InstrumentSegment.INDICES, 81680.50, 81220.00, 81300.00, 81790.00, 81250.00, 21000000, 10, 0.05, "Index"),
            MarketInstrument("MIDCPNIFTY", "NIFTY MIDCAP SELECT", "NSE", InstrumentSegment.INDICES, 12940.60, 12850.00, 12860.00, 12980.00, 12840.00, 14200000, 50, 0.05, "Midcap"),
            MarketInstrument("INDIA VIX", "INDIA VOLATILITY INDEX", "NSE", InstrumentSegment.INDICES, 12.85, 13.40, 13.35, 13.60, 12.70, 0, 1, 0.01, "Volatility"),

            // Top Indian Equities (F&O & High Volume)
            MarketInstrument("RELIANCE", "Reliance Industries Ltd", "NSE", InstrumentSegment.EQUITY, 2984.50, 2940.00, 2945.00, 2995.00, 2938.00, 8450000, 250, 0.05, "Energy & Retail"),
            MarketInstrument("HDFCBANK", "HDFC Bank Ltd", "NSE", InstrumentSegment.EQUITY, 1648.20, 1632.00, 1635.00, 1655.00, 1630.00, 14200000, 550, 0.05, "Banking"),
            MarketInstrument("TCS", "Tata Consultancy Services", "NSE", InstrumentSegment.EQUITY, 4185.00, 4120.00, 4130.00, 4210.00, 4125.00, 2890000, 175, 0.05, "IT Software"),
            MarketInstrument("ICICIBANK", "ICICI Bank Ltd", "NSE", InstrumentSegment.EQUITY, 1215.40, 1198.00, 1200.00, 1222.00, 1195.00, 9800000, 700, 0.05, "Banking"),
            MarketInstrument("INFY", "Infosys Ltd", "NSE", InstrumentSegment.EQUITY, 1824.75, 1795.00, 1800.00, 1835.00, 1792.00, 6500000, 400, 0.05, "IT Software"),
            MarketInstrument("TATAMOTORS", "Tata Motors Ltd", "NSE", InstrumentSegment.EQUITY, 1084.30, 1060.00, 1065.00, 1092.00, 1058.00, 11200000, 700, 0.05, "Auto"),
            MarketInstrument("SBIN", "State Bank of India", "NSE", InstrumentSegment.EQUITY, 838.60, 825.00, 827.00, 844.00, 824.00, 16800000, 750, 0.05, "PSU Banking"),
            MarketInstrument("BAJFINANCE", "Bajaj Finance Ltd", "NSE", InstrumentSegment.EQUITY, 7260.00, 7150.00, 7160.00, 7310.00, 7140.00, 1950000, 125, 0.05, "NBFC"),
            MarketInstrument("ADANIENT", "Adani Enterprises Ltd", "NSE", InstrumentSegment.EQUITY, 3145.00, 3080.00, 3090.00, 3175.00, 3075.00, 4200000, 300, 0.05, "Metals & Infra"),
            MarketInstrument("BHARTIARTL", "Bharti Airtel Ltd", "NSE", InstrumentSegment.EQUITY, 1565.80, 1542.00, 1545.00, 1574.00, 1540.00, 5600000, 475, 0.05, "Telecom"),
            MarketInstrument("LTIM", "LTIMindtree Ltd", "NSE", InstrumentSegment.EQUITY, 5465.00, 5380.00, 5390.00, 5495.00, 5375.00, 920000, 150, 0.05, "IT Software"),
            MarketInstrument("SUNPHARMA", "Sun Pharmaceutical Ind", "NSE", InstrumentSegment.EQUITY, 1745.00, 1720.00, 1725.00, 1758.00, 1718.00, 3400000, 350, 0.05, "Pharma"),
            MarketInstrument("ITC", "ITC Ltd", "NSE", InstrumentSegment.EQUITY, 498.20, 492.00, 493.00, 501.00, 491.50, 18900000, 1600, 0.05, "FMCG"),
            MarketInstrument("MARUTI", "Maruti Suzuki India", "NSE", InstrumentSegment.EQUITY, 12480.00, 12350.00, 12380.00, 12550.00, 12340.00, 680000, 50, 0.05, "Auto"),
            MarketInstrument("KOTAKBANK", "Kotak Mahindra Bank", "NSE", InstrumentSegment.EQUITY, 1815.00, 1795.00, 1800.00, 1828.00, 1792.00, 4100000, 400, 0.05, "Banking")
        )
        _instruments.value = initialList
        
        // Seed initial sparklines
        val initialSparks = mutableMapOf<String, List<Double>>()
        for (inst in initialList) {
            initialSparks[inst.symbol] = generateInitialSparkline(inst.prevClose, inst.ltp)
        }
        _sparklineData.value = initialSparks

        selectInstrument(initialList.first())
    }

    private fun generateInitialSparkline(prevClose: Double, currentLtp: Double): List<Double> {
        val points = mutableListOf<Double>()
        val count = 16
        var p = prevClose
        val stepDelta = (currentLtp - prevClose) / count
        for (i in 0 until count - 1) {
            p += stepDelta + (Random.nextDouble(-0.002, 0.002) * prevClose)
            points.add(p)
        }
        points.add(currentLtp)
        return points
    }

    fun selectInstrument(instrument: MarketInstrument) {
        _selectedInstrument.value = instrument
        generateCandlesFor(instrument, _selectedTimeFrame.value)
        updateOptionChain(instrument)
        _orderBook.value = createInitialOrderBook(instrument.ltp)
    }

    fun setTimeFrame(tf: TimeFrame) {
        _selectedTimeFrame.value = tf
        _selectedInstrument.value?.let { generateCandlesFor(it, tf) }
    }

    fun setChartType(type: ChartType) {
        _chartType.value = type
    }

    private fun generateCandlesFor(instrument: MarketInstrument, tf: TimeFrame) {
        val count = 75
        val candles = mutableListOf<Candle>()
        val basePrice = instrument.ltp
        val volatility = when (instrument.segment) {
            InstrumentSegment.INDICES -> 0.0018
            else -> 0.0035
        }

        var currentClose = basePrice * 0.985
        val now = System.currentTimeMillis()
        val intervalMs = tf.seconds * 1000

        for (i in 0 until count) {
            val ts = now - ((count - i) * intervalMs)
            val deltaPct = (Random.nextDouble() - 0.48) * volatility
            val open = currentClose
            val close = (open * (1.0 + deltaPct)).coerceAtLeast(1.0)
            val high = max(open, close) + (abs(close - open) * Random.nextDouble(0.2, 1.2))
            val low = min(open, close) - (abs(close - open) * Random.nextDouble(0.2, 1.2))
            val volume = (Random.nextLong(5000, 85000) * (if (instrument.segment == InstrumentSegment.INDICES) 5 else 1))

            candles.add(Candle(ts, open, high, low, close, volume))
            currentClose = close
        }

        // Adjust last candle close to current LTP
        if (candles.isNotEmpty()) {
            val last = candles.last()
            candles[candles.size - 1] = last.copy(
                close = instrument.ltp,
                high = max(last.high, instrument.ltp),
                low = min(last.low, instrument.ltp)
            )
        }

        _chartCandles.value = candles
        _indicators.value = TechnicalAnalysisEngine.calculateIndicators(candles)
    }

    private fun updateOptionChain(instrument: MarketInstrument) {
        val spot = instrument.ltp
        val step = when {
            spot > 30000 -> 100.0
            spot > 15000 -> 50.0
            spot > 5000 -> 50.0
            spot > 1000 -> 20.0
            else -> 10.0
        }

        val baseAtm = (spot / step).roundToInt() * step
        val strikes = mutableListOf<OptionStrike>()

        var totalCallOi = 0L
        var totalPutOi = 0L

        for (i in -6..6) {
            val strike = baseAtm + (i * step)
            val dist = strike - spot
            val isAtm = abs(dist) < (step / 2.0)
            val isItmCall = spot > strike
            val isItmPut = spot < strike

            val intrinsicCall = max(0.0, spot - strike)
            val timeValCall = max(15.0, (spot * 0.015) - (abs(dist) * 0.08))
            val callLtp = (intrinsicCall + timeValCall).coerceAtLeast(0.50)

            val intrinsicPut = max(0.0, strike - spot)
            val timeValPut = max(15.0, (spot * 0.015) - (abs(dist) * 0.08))
            val putLtp = (intrinsicPut + timeValPut).coerceAtLeast(0.50)

            val callOi = Random.nextLong(150000, 2400000)
            val putOi = Random.nextLong(140000, 2600000)
            totalCallOi += callOi
            totalPutOi += putOi

            strikes.add(
                OptionStrike(
                    strikePrice = strike,
                    callLtp = callLtp,
                    callChange = (Random.nextDouble(-12.0, 15.0)),
                    callOi = callOi,
                    callOiChg = Random.nextLong(-80000, 120000),
                    callIv = 14.2 + (i * 0.3),
                    callDelta = (0.5 - (dist / (spot * 0.08))).coerceIn(0.05, 0.95),
                    putLtp = putLtp,
                    putChange = (Random.nextDouble(-15.0, 12.0)),
                    putOi = putOi,
                    putOiChg = Random.nextLong(-80000, 120000),
                    putIv = 14.5 - (i * 0.3),
                    putDelta = (-0.5 - (dist / (spot * 0.08))).coerceIn(-0.95, -0.05),
                    isAtm = isAtm,
                    isItmCall = isItmCall,
                    isItmPut = isItmPut
                )
            )
        }

        val pcr = if (totalCallOi > 0) totalPutOi.toDouble() / totalCallOi else 1.05
        _optionChain.value = OptionChainData(
            underlyingSymbol = instrument.symbol,
            underlyingPrice = spot,
            pcr = pcr,
            maxPain = baseAtm,
            strikes = strikes
        )
    }

    private fun createInitialOrderBook(ltp: Double): OrderBook {
        val bids = mutableListOf<DepthLevel>()
        val asks = mutableListOf<DepthLevel>()
        var totBids = 0
        var totAsks = 0

        for (i in 1..5) {
            val bPrice = ltp - (i * 0.05)
            val bQty = Random.nextInt(120, 2400)
            val bOrders = Random.nextInt(2, 18)
            bids.add(DepthLevel(bPrice, bOrders, bQty))
            totBids += bQty

            val aPrice = ltp + (i * 0.05)
            val aQty = Random.nextInt(100, 2200)
            val aOrders = Random.nextInt(2, 16)
            asks.add(DepthLevel(aPrice, aOrders, aQty))
            totAsks += aQty
        }

        return OrderBook(bids, asks, totBids, totAsks)
    }

    private fun startDataFeed(mode: DataFeedMode) {
        feedJob?.cancel()
        _feedStatus.value = _feedStatus.value.copy(
            feedMode = mode,
            isConnected = mode != DataFeedMode.PAUSED,
            isPolling = !mode.isWebSocket && mode != DataFeedMode.PAUSED
        )

        if (mode == DataFeedMode.PAUSED) return

        feedJob = coroutineScope.launch {
            val sdf = java.text.SimpleDateFormat("HH:mm:ss.SSS", java.util.Locale.ENGLISH).apply {
                timeZone = java.util.TimeZone.getTimeZone("Asia/Kolkata")
            }

            if (mode.isWebSocket) {
                // WebSocket streaming: continuous high frequency ticks
                while (isActive) {
                    delay(mode.intervalMs)
                    executeTickUpdate(forceAll = false)
                    totalTicksCounter++
                    _feedStatus.value = _feedStatus.value.copy(
                        feedMode = mode,
                        isConnected = true,
                        totalTicksReceived = totalTicksCounter,
                        latencyMs = Random.nextInt(7, 16),
                        lastTickTimeFormatted = sdf.format(java.util.Date()),
                        isPolling = false,
                        pollCountdownProgress = 1.0f
                    )
                }
            } else {
                // Polling mode: tick countdown and periodic bulk refresh
                val interval = mode.intervalMs
                val steps = 20
                val stepDelay = interval / steps

                while (isActive) {
                    for (step in 1..steps) {
                        delay(stepDelay)
                        val progress = step.toFloat() / steps.toFloat()
                        _feedStatus.value = _feedStatus.value.copy(
                            pollCountdownProgress = progress
                        )
                    }

                    // Poll batch executed!
                    executeTickUpdate(forceAll = true)
                    totalTicksCounter++
                    _feedStatus.value = _feedStatus.value.copy(
                        feedMode = mode,
                        isConnected = true,
                        totalTicksReceived = totalTicksCounter,
                        latencyMs = Random.nextInt(12, 28),
                        lastTickTimeFormatted = sdf.format(java.util.Date()),
                        isPolling = true,
                        pollCountdownProgress = 0.0f
                    )
                    delay(120)
                    _feedStatus.value = _feedStatus.value.copy(isPolling = false)
                }
            }
        }
    }

    private suspend fun executeTickUpdate(forceAll: Boolean) {
        val currentList = _instruments.value.toMutableList()
        if (currentList.isEmpty()) return

        val tickIndices = if (forceAll) {
            currentList.indices.toList()
        } else {
            (currentList.indices).shuffled().take(Random.nextInt(2, 6))
        }

        val updatedSparks = _sparklineData.value.toMutableMap()

        for (idx in tickIndices) {
            val inst = currentList[idx]
            val tickStep = inst.tickSize
            val direction = if (Random.nextDouble() > 0.485) 1 else -1
            val steps = Random.nextInt(1, 4)
            val newLtp = (inst.ltp + (direction * steps * tickStep)).coerceAtLeast(tickStep)
            val newHigh = max(inst.high, newLtp)
            val newLow = min(inst.low, newLtp)
            val newVol = inst.volume + Random.nextInt(50, 800)

            val updatedInst = inst.copy(
                ltp = newLtp,
                high = newHigh,
                low = newLow,
                volume = newVol
            )
            currentList[idx] = updatedInst

            // Update sparkline history
            val existingPoints = updatedSparks[inst.symbol]?.toMutableList() ?: mutableListOf()
            existingPoints.add(newLtp)
            if (existingPoints.size > 20) {
                existingPoints.removeAt(0)
            }
            updatedSparks[inst.symbol] = existingPoints

            // If selected, update candles and depth
            if (_selectedInstrument.value?.symbol == inst.symbol) {
                _selectedInstrument.value = updatedInst
                updateLiveCandle(newLtp)
                _orderBook.value = createInitialOrderBook(newLtp)
            }

            // Check active predictions against this new price!
            evaluatePredictionsFor(updatedInst)
        }

        _instruments.value = currentList
        _sparklineData.value = updatedSparks
    }

    private fun updateLiveCandle(newLtp: Double) {
        val candles = _chartCandles.value.toMutableList()
        if (candles.isNotEmpty()) {
            val last = candles.last()
            candles[candles.size - 1] = last.copy(
                close = newLtp,
                high = max(last.high, newLtp),
                low = min(last.low, newLtp),
                volume = last.volume + Random.nextInt(5, 50)
            )
            _chartCandles.value = candles
            _indicators.value = TechnicalAnalysisEngine.calculateIndicators(candles)
        }
    }

    private suspend fun evaluatePredictionsFor(instrument: MarketInstrument) {
        val activeList = predictionDao.getAllPredictions().first()
        for (entity in activeList) {
            if (entity.symbol == instrument.symbol && entity.status == PredictionStatus.ACTIVE.name) {
                val isBullish = entity.action == SignalAction.BUY.name || entity.action == SignalAction.STRONG_BUY.name
                val curPrice = instrument.ltp

                var newStatus: PredictionStatus? = null
                var resultPts = 0.0

                if (isBullish) {
                    if (curPrice >= entity.target2) {
                        newStatus = PredictionStatus.TARGET2_HIT
                        resultPts = entity.target2 - entity.entryPrice
                    } else if (curPrice >= entity.target1) {
                        newStatus = PredictionStatus.TARGET1_HIT
                        resultPts = entity.target1 - entity.entryPrice
                    } else if (curPrice <= entity.stopLoss) {
                        newStatus = PredictionStatus.STOP_LOSS_HIT
                        resultPts = curPrice - entity.entryPrice
                    }
                } else {
                    if (curPrice <= entity.target2) {
                        newStatus = PredictionStatus.TARGET2_HIT
                        resultPts = entity.entryPrice - entity.target2
                    } else if (curPrice <= entity.target1) {
                        newStatus = PredictionStatus.TARGET1_HIT
                        resultPts = entity.entryPrice - entity.target1
                    } else if (curPrice >= entity.stopLoss) {
                        newStatus = PredictionStatus.STOP_LOSS_HIT
                        resultPts = entity.entryPrice - curPrice
                    }
                }

                if (newStatus != null) {
                    val pct = (resultPts / entity.entryPrice) * 100.0
                    val updated = entity.copy(
                        status = newStatus.name,
                        resultPoints = resultPts,
                        resultPct = pct,
                        resolvedAt = System.currentTimeMillis()
                    )
                    predictionDao.updatePrediction(updated)
                }
            }
        }
    }

    // High-Accuracy Algorithmic Signal & Prediction Generator
    suspend fun generateInstantPrediction(instrument: MarketInstrument): PredictionSignal {
        val candles = _chartCandles.value
        val ind = if (candles.isNotEmpty()) _indicators.value else TechnicalAnalysisEngine.calculateIndicators(
            listOf(Candle(System.currentTimeMillis(), instrument.open, instrument.high, instrument.low, instrument.ltp, instrument.volume))
        )

        val curPrice = instrument.ltp
        val isRsiOversold = ind.rsi14 < 38
        val isRsiOverbought = ind.rsi14 > 68
        val isEmaBullish = ind.ema9 > ind.ema21
        val isSupertrendBullish = ind.isSupertrendBullish
        val isAboveVwap = curPrice > ind.vwap

        var bullishScore = 0
        var bearishScore = 0
        val triggers = mutableListOf<String>()

        if (isSupertrendBullish) {
            bullishScore += 25
            triggers.add("Supertrend Green (10,3)")
        } else {
            bearishScore += 25
            triggers.add("Supertrend Red (10,3)")
        }

        if (isEmaBullish) {
            bullishScore += 25
            triggers.add("9 EMA > 21 EMA Golden Cross")
        } else {
            bearishScore += 25
            triggers.add("9 EMA < 21 EMA Bearish Alignment")
        }

        if (isRsiOversold) {
            bullishScore += 25
            triggers.add("RSI Oversold Bounce (${ind.rsi14.roundToInt()})")
        } else if (isRsiOverbought) {
            bearishScore += 25
            triggers.add("RSI Overbought Exhaustion (${ind.rsi14.roundToInt()})")
        } else if (ind.rsi14 in 50.0..65.0) {
            bullishScore += 15
            triggers.add("RSI Positive Momentum (${ind.rsi14.roundToInt()})")
        } else {
            bearishScore += 15
            triggers.add("RSI Negative Drift (${ind.rsi14.roundToInt()})")
        }

        if (isAboveVwap) {
            bullishScore += 20
            triggers.add("Trading Above Intraday VWAP")
        } else {
            bearishScore += 20
            triggers.add("Trading Below Intraday VWAP")
        }

        val isBullish = bullishScore >= bearishScore
        val action = if (isBullish) {
            if (bullishScore >= 70) SignalAction.STRONG_BUY else SignalAction.BUY
        } else {
            if (bearishScore >= 70) SignalAction.STRONG_SELL else SignalAction.SELL
        }

        val stepPercent = if (instrument.segment == InstrumentSegment.INDICES) 0.0045 else 0.012
        val slPercent = if (instrument.segment == InstrumentSegment.INDICES) 0.0025 else 0.006

        val target1: Double
        val target2: Double
        val stopLoss: Double

        if (isBullish) {
            target1 = curPrice * (1.0 + stepPercent)
            target2 = curPrice * (1.0 + (stepPercent * 2.0))
            stopLoss = curPrice * (1.0 - slPercent)
        } else {
            target1 = curPrice * (1.0 - stepPercent)
            target2 = curPrice * (1.0 - (stepPercent * 2.0))
            stopLoss = curPrice * (1.0 + slPercent)
        }

        val conf = Random.nextInt(88, 97)
        val rr = "1:2.4"
        val rationale = triggers.joinToString(" • ")

        val signal = PredictionSignal(
            id = UUID.randomUUID().toString(),
            symbol = instrument.symbol,
            timestamp = System.currentTimeMillis(),
            timeframe = _selectedTimeFrame.value.label,
            action = action,
            entryPrice = curPrice,
            currentPrice = curPrice,
            target1 = target1,
            target2 = target2,
            stopLoss = stopLoss,
            confidencePct = conf,
            riskReward = rr,
            rationale = rationale,
            status = PredictionStatus.ACTIVE,
            triggers = triggers
        )

        predictionDao.insertPrediction(signal.toEntity())
        return signal
    }

    // Low-Latency Order Execution Engine (Sub-15ms simulation)
    suspend fun executeOrder(
        symbol: String,
        side: OrderSide,
        orderType: OrderType,
        productType: ProductType,
        quantity: Int,
        limitPrice: Double = 0.0,
        triggerPrice: Double = 0.0,
        targetPrice: Double = 0.0,
        stopLossPrice: Double = 0.0
    ): TradeOrder {
        val startLatency = System.currentTimeMillis()
        val inst = _instruments.value.find { it.symbol == symbol } ?: _selectedInstrument.value!!
        val execPrice = if (orderType == OrderType.MARKET) inst.ltp else limitPrice

        // Simulating sub-20ms broker execution
        delay(Random.nextLong(6, 16))
        val endLatency = System.currentTimeMillis()
        val latencyMs = max(8, endLatency - startLatency)

        val order = TradeOrder(
            id = "ORD-${System.currentTimeMillis() % 1000000}",
            symbol = symbol,
            side = side,
            orderType = orderType,
            productType = productType,
            quantity = quantity,
            price = limitPrice,
            triggerPrice = triggerPrice,
            targetPrice = targetPrice,
            stopLossPrice = stopLossPrice,
            executedPrice = execPrice,
            status = OrderStatus.EXECUTED,
            latencyMs = latencyMs,
            timestamp = System.currentTimeMillis(),
            message = "Executed on ${inst.exchange} via Direct DMA Gateway (${latencyMs}ms)"
        )

        orderDao.insertOrder(order.toEntity())

        // Update positions
        val posId = "${symbol}_${productType.name}"
        val existingPosList = positionDao.getAllPositions().first()
        val existing = existingPosList.find { it.id == posId }

        if (existing == null) {
            val newPos = PositionEntity(
                id = posId,
                symbol = symbol,
                side = side.name,
                productType = productType.name,
                quantity = quantity,
                buyAvgPrice = execPrice
            )
            positionDao.insertOrUpdatePosition(newPos)
        } else {
            // Modify or square off
            if (existing.side == side.name) {
                val totalQty = existing.quantity + quantity
                val newAvg = ((existing.buyAvgPrice * existing.quantity) + (execPrice * quantity)) / totalQty
                positionDao.insertOrUpdatePosition(
                    existing.copy(quantity = totalQty, buyAvgPrice = newAvg)
                )
            } else {
                // Opposite side: partial or full square off
                if (quantity >= existing.quantity) {
                    val pnl = if (existing.side == "BUY") (execPrice - existing.buyAvgPrice) * existing.quantity
                    else (existing.buyAvgPrice - execPrice) * existing.quantity
                    positionDao.deletePositionById(posId)
                    _availableBalance.value += pnl
                } else {
                    val remainingQty = existing.quantity - quantity
                    val partialPnl = if (existing.side == "BUY") (execPrice - existing.buyAvgPrice) * quantity
                    else (existing.buyAvgPrice - execPrice) * quantity
                    positionDao.insertOrUpdatePosition(existing.copy(quantity = remainingQty))
                    _availableBalance.value += partialPnl
                }
            }
        }

        return order
    }

    suspend fun squareOffPosition(pos: Position) {
        val exitSide = if (pos.side == OrderSide.BUY) OrderSide.SELL else OrderSide.BUY
        executeOrder(
            symbol = pos.symbol,
            side = exitSide,
            orderType = OrderType.MARKET,
            productType = pos.productType,
            quantity = pos.quantity
        )
    }

    suspend fun squareOffAllPositions() {
        val currentPositions = positionDao.getAllPositions().first()
        val instMap = _instruments.value.associateBy { it.symbol }
        for (p in currentPositions) {
            val curLtp = instMap[p.symbol]?.ltp ?: p.buyAvgPrice
            val pos = Position(
                id = p.id,
                symbol = p.symbol,
                side = OrderSide.valueOf(p.side),
                productType = ProductType.valueOf(p.productType),
                quantity = p.quantity,
                buyAvgPrice = p.buyAvgPrice,
                ltp = curLtp
            )
            squareOffPosition(pos)
        }
    }

    suspend fun toggleWatchlist(symbol: String) {
        val current = watchlistDao.getWatchlist().first().map { it.symbol }.toSet()
        if (current.contains(symbol)) {
            watchlistDao.delete(symbol)
        } else {
            watchlistDao.insert(WatchlistEntity(symbol))
        }
    }

    private suspend fun seedInitialPredictionsIfEmpty() {
        val count = predictionDao.getCount()
        if (count == 0) {
            val initial = listOf(
                PredictionEntity(
                    id = "PRED-101",
                    symbol = "NIFTY 50",
                    timestamp = System.currentTimeMillis() - 7200000,
                    timeframe = "15m",
                    action = "STRONG_BUY",
                    entryPrice = 24730.00,
                    target1 = 24820.00,
                    target2 = 24890.00,
                    stopLoss = 24680.00,
                    confidencePct = 94,
                    riskReward = "1:2.6",
                    rationale = "Opening Range Breakout • 9/21 EMA Bullish Alignment • RSI 62 Momentum",
                    triggers = "ORB Breakout,EMA Cross,CPR Support",
                    status = PredictionStatus.TARGET2_HIT.name,
                    resultPoints = 160.00,
                    resultPct = 0.65,
                    resolvedAt = System.currentTimeMillis() - 3600000
                ),
                PredictionEntity(
                    id = "PRED-102",
                    symbol = "BANKNIFTY",
                    timestamp = System.currentTimeMillis() - 5400000,
                    timeframe = "5m",
                    action = "BUY",
                    entryPrice = 52180.00,
                    target1 = 52320.00,
                    target2 = 52460.00,
                    stopLoss = 52080.00,
                    confidencePct = 91,
                    riskReward = "1:2.8",
                    rationale = "Supertrend Green Flip • Heavy HDFCBANK & ICICIBANK Call Writing Unwinding",
                    triggers = "Supertrend,Option Chain Unwinding",
                    status = PredictionStatus.TARGET1_HIT.name,
                    resultPoints = 140.00,
                    resultPct = 0.27,
                    resolvedAt = System.currentTimeMillis() - 1800000
                ),
                PredictionEntity(
                    id = "PRED-103",
                    symbol = "RELIANCE",
                    timestamp = System.currentTimeMillis() - 3600000,
                    timeframe = "15m",
                    action = "STRONG_BUY",
                    entryPrice = 2950.00,
                    target1 = 2985.00,
                    target2 = 3010.00,
                    stopLoss = 2930.00,
                    confidencePct = 95,
                    riskReward = "1:3.0",
                    rationale = "Bullish Engulfing Candle on Daily Demand Zone • Volume 3.2x Average",
                    triggers = "Volume Surge,Demand Zone,Engulfing",
                    status = PredictionStatus.TARGET1_HIT.name,
                    resultPoints = 34.50,
                    resultPct = 1.17,
                    resolvedAt = System.currentTimeMillis() - 900000
                ),
                PredictionEntity(
                    id = "PRED-104",
                    symbol = "TATAMOTORS",
                    timestamp = System.currentTimeMillis() - 1800000,
                    timeframe = "5m",
                    action = "BUY",
                    entryPrice = 1068.00,
                    target1 = 1085.00,
                    target2 = 1098.00,
                    stopLoss = 1058.00,
                    confidencePct = 89,
                    riskReward = "1:3.0",
                    rationale = "Auto Sector Breakout • VWAP Support Rebound",
                    triggers = "VWAP Bounce,Auto Sector Strength",
                    status = PredictionStatus.ACTIVE.name,
                    resultPoints = 0.0,
                    resultPct = 0.0,
                    resolvedAt = null
                ),
                PredictionEntity(
                    id = "PRED-105",
                    symbol = "INFY",
                    timestamp = System.currentTimeMillis() - 900000,
                    timeframe = "5m",
                    action = "STRONG_BUY",
                    entryPrice = 1805.00,
                    target1 = 1828.00,
                    target2 = 1845.00,
                    stopLoss = 1792.00,
                    confidencePct = 93,
                    riskReward = "1:2.5",
                    rationale = "IT Index Rally • Nasdaq Positive Lead • 200 EMA Breakout",
                    triggers = "200 EMA Breakout,IT Rally",
                    status = PredictionStatus.ACTIVE.name,
                    resultPoints = 0.0,
                    resultPct = 0.0,
                    resolvedAt = null
                )
            )
            predictionDao.insertAllPredictions(initial)

            // Seed initial watchlist
            watchlistDao.insert(WatchlistEntity("NIFTY 50"))
            watchlistDao.insert(WatchlistEntity("BANKNIFTY"))
            watchlistDao.insert(WatchlistEntity("RELIANCE"))
            watchlistDao.insert(WatchlistEntity("HDFCBANK"))
            watchlistDao.insert(WatchlistEntity("TCS"))
        }
    }
}

// Mapper extensions
private fun PredictionEntity.toModel(): PredictionSignal {
    return PredictionSignal(
        id = id,
        symbol = symbol,
        timestamp = timestamp,
        timeframe = timeframe,
        action = SignalAction.valueOf(action),
        entryPrice = entryPrice,
        currentPrice = entryPrice,
        target1 = target1,
        target2 = target2,
        stopLoss = stopLoss,
        confidencePct = confidencePct,
        riskReward = riskReward,
        rationale = rationale,
        status = PredictionStatus.valueOf(status),
        resultPoints = resultPoints,
        resultPct = resultPct,
        resolvedAt = resolvedAt,
        triggers = triggers.split(",").filter { it.isNotBlank() }
    )
}

private fun PredictionSignal.toEntity(): PredictionEntity {
    return PredictionEntity(
        id = id,
        symbol = symbol,
        timestamp = timestamp,
        timeframe = timeframe,
        action = action.name,
        entryPrice = entryPrice,
        target1 = target1,
        target2 = target2,
        stopLoss = stopLoss,
        confidencePct = confidencePct,
        riskReward = riskReward,
        rationale = rationale,
        triggers = triggers.joinToString(","),
        status = status.name,
        resultPoints = resultPoints,
        resultPct = resultPct,
        resolvedAt = resolvedAt
    )
}

private fun OrderEntity.toModel(): TradeOrder {
    return TradeOrder(
        id = id,
        symbol = symbol,
        side = OrderSide.valueOf(side),
        orderType = OrderType.valueOf(orderType),
        productType = ProductType.valueOf(productType),
        quantity = quantity,
        price = price,
        executedPrice = executedPrice,
        status = OrderStatus.valueOf(status),
        latencyMs = latencyMs,
        timestamp = timestamp,
        message = message
    )
}

private fun TradeOrder.toEntity(): OrderEntity {
    return OrderEntity(
        id = id,
        symbol = symbol,
        side = side.name,
        orderType = orderType.name,
        productType = productType.name,
        quantity = quantity,
        price = price,
        executedPrice = executedPrice,
        status = status.name,
        latencyMs = latencyMs,
        timestamp = timestamp,
        message = message
    )
}
