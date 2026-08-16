package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.TradingRepository
import com.example.data.service.AiTradingIntelligenceService
import com.example.data.service.BacktestingEngine
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class MainNavTab(val label: String) {
    MARKET_WATCH("Market Watch"),
    CHART("Terminal / Chart"),
    PREDICTIONS("AI Predictions"),
    OPTION_CHAIN("Option Chain"),
    PORTFOLIO("Portfolio"),
    BACKTESTING("Backtesting Lab")
}

enum class WatchlistCategory(val label: String) {
    ALL("All NSE/BSE"),
    INDICES("Indices"),
    FNO_TOP("F&O Heavy"),
    GAINERS("Top Gainers"),
    LOSERS("Top Losers"),
    VOLUME_BUZZERS("Volume Buzzers"),
    FAVORITES("My Watchlist")
}

data class UiNotification(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val message: String,
    val isSuccess: Boolean = true
)

class TradingViewModel(
    private val repository: TradingRepository
) : ViewModel() {

    // Active Navigation Tab
    private val _currentTab = MutableStateFlow(MainNavTab.MARKET_WATCH)
    val currentTab: StateFlow<MainNavTab> = _currentTab.asStateFlow()

    // Watchlist category & search filter
    private val _selectedCategory = MutableStateFlow(WatchlistCategory.ALL)
    val selectedCategory: StateFlow<WatchlistCategory> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Market Watch View & Sort Mode
    private val _marketWatchViewMode = MutableStateFlow(MarketWatchViewMode.DETAILED_LIST)
    val marketWatchViewMode: StateFlow<MarketWatchViewMode> = _marketWatchViewMode.asStateFlow()

    private val _marketWatchSortMode = MutableStateFlow(MarketWatchSortMode.DEFAULT)
    val marketWatchSortMode: StateFlow<MarketWatchSortMode> = _marketWatchSortMode.asStateFlow()

    // Indicator display toggles
    private val _showEma9 = MutableStateFlow(true)
    val showEma9: StateFlow<Boolean> = _showEma9.asStateFlow()

    private val _showEma21 = MutableStateFlow(true)
    val showEma21: StateFlow<Boolean> = _showEma21.asStateFlow()

    private val _showSupertrend = MutableStateFlow(true)
    val showSupertrend: StateFlow<Boolean> = _showSupertrend.asStateFlow()

    private val _showBollinger = MutableStateFlow(false)
    val showBollinger: StateFlow<Boolean> = _showBollinger.asStateFlow()

    private val _showVwap = MutableStateFlow(true)
    val showVwap: StateFlow<Boolean> = _showVwap.asStateFlow()

    private val _showRsi = MutableStateFlow(true)
    val showRsi: StateFlow<Boolean> = _showRsi.asStateFlow()

    private val _showMacd = MutableStateFlow(false)
    val showMacd: StateFlow<Boolean> = _showMacd.asStateFlow()

    // Quick Order Execution sheet state
    private val _isTradeSheetOpen = MutableStateFlow(false)
    val isTradeSheetOpen: StateFlow<Boolean> = _isTradeSheetOpen.asStateFlow()

    private val _tradeSheetSide = MutableStateFlow(OrderSide.BUY)
    val tradeSheetSide: StateFlow<OrderSide> = _tradeSheetSide.asStateFlow()

    private val _tradeSheetProduct = MutableStateFlow(ProductType.MIS)
    val tradeSheetProduct: StateFlow<ProductType> = _tradeSheetProduct.asStateFlow()

    private val _tradeSheetOrderType = MutableStateFlow(OrderType.MARKET)
    val tradeSheetOrderType: StateFlow<OrderType> = _tradeSheetOrderType.asStateFlow()

    private val _tradeSheetQty = MutableStateFlow(1)
    val tradeSheetQty: StateFlow<Int> = _tradeSheetQty.asStateFlow()

    private val _tradeSheetPrice = MutableStateFlow("")
    val tradeSheetPrice: StateFlow<String> = _tradeSheetPrice.asStateFlow()

    private val _tradeSheetTarget = MutableStateFlow("")
    val tradeSheetTarget: StateFlow<String> = _tradeSheetTarget.asStateFlow()

    private val _tradeSheetStopLoss = MutableStateFlow("")
    val tradeSheetStopLoss: StateFlow<String> = _tradeSheetStopLoss.asStateFlow()

    // Temporary UI feedback toast/notification
    private val _notification = MutableStateFlow<UiNotification?>(null)
    val notification: StateFlow<UiNotification?> = _notification.asStateFlow()

    // App Theme State
    private val _currentTheme = MutableStateFlow(AppThemeMode.MIDNIGHT_TERMINAL)
    val currentTheme: StateFlow<AppThemeMode> = _currentTheme.asStateFlow()

    fun setTheme(theme: AppThemeMode) {
        _currentTheme.value = theme
        _notification.value = UiNotification(
            title = "🎨 Theme Switched",
            message = "Applied ${theme.title} visual palette",
            isSuccess = true
        )
    }

    // AI Trading Intelligence State Flows
    private val _aiStrategies = MutableStateFlow<List<AiTradeStrategy>>(emptyList())
    val aiStrategies: StateFlow<List<AiTradeStrategy>> = _aiStrategies.asStateFlow()

    private val _aiPatterns = MutableStateFlow<List<AiChartPattern>>(emptyList())
    val aiPatterns: StateFlow<List<AiChartPattern>> = _aiPatterns.asStateFlow()

    private val _aiNewsSentiment = MutableStateFlow<List<AiNewsSentimentItem>>(emptyList())
    val aiNewsSentiment: StateFlow<List<AiNewsSentimentItem>> = _aiNewsSentiment.asStateFlow()

    private val _aiChatMessages = MutableStateFlow<List<AiChatMessage>>(listOf(
        AiChatMessage(
            id = "init_1",
            isUser = false,
            text = "👋 Namaste! I am your AI Quant Copilot for Indian Equity & F&O markets. Ask me anything about stock technicals, option Greeks, dynamic ATR stop losses, or portfolio delta hedging.",
            timestamp = "Live",
            suggestedFollowUps = listOf(
                "Option strategy for NIFTY",
                "Key Support & Resistance",
                "Dynamic Stop Loss & Sizing",
                "Chart Pattern Confluence"
            )
        )
    ))
    val aiChatMessages: StateFlow<List<AiChatMessage>> = _aiChatMessages.asStateFlow()

    private val _aiDoctorReport = MutableStateFlow(
        AiTradingIntelligenceService.diagnosePortfolio(emptyList(), AccountSummary())
    )
    val aiDoctorReport: StateFlow<AiPortfolioDoctorReport> = _aiDoctorReport.asStateFlow()

    // Market Open/Close Session State Flow
    private val _forcedMarketStatus = MutableStateFlow<MarketStatusType?>(null)
    val forcedMarketStatus: StateFlow<MarketStatusType?> = _forcedMarketStatus.asStateFlow()

    private val _marketSession = MutableStateFlow(MarketHoursManager.getCurrentSessionInfo())
    val marketSession: StateFlow<MarketSessionInfo> = _marketSession.asStateFlow()

    // Price Alert State
    private val _priceAlerts = MutableStateFlow<List<PriceAlert>>(listOf(
        PriceAlert(
            id = "alert_1",
            symbol = "NIFTY 50",
            targetPrice = 24850.0,
            condition = AlertCondition.CROSSES_ABOVE,
            initialPrice = 24650.0,
            note = "Key 24,850 Call Resistance Level"
        ),
        PriceAlert(
            id = "alert_2",
            symbol = "RELIANCE",
            targetPrice = 3020.0,
            condition = AlertCondition.CROSSES_ABOVE,
            initialPrice = 2990.0,
            note = "Breakout above 3,000 round number"
        )
    ))
    val priceAlerts: StateFlow<List<PriceAlert>> = _priceAlerts.asStateFlow()

    private val _triggeredAlert = MutableStateFlow<PriceAlert?>(null)
    val triggeredAlert: StateFlow<PriceAlert?> = _triggeredAlert.asStateFlow()

    // Backtest State
    private val _backtestResult = MutableStateFlow<BacktestResult?>(null)
    val backtestResult: StateFlow<BacktestResult?> = _backtestResult.asStateFlow()

    // Share PnL Card State
    private val _sharePnlPosition = MutableStateFlow<Position?>(null)
    val sharePnlPosition: StateFlow<Position?> = _sharePnlPosition.asStateFlow()

    private val _isSharePnlOpen = MutableStateFlow(false)
    val isSharePnlOpen: StateFlow<Boolean> = _isSharePnlOpen.asStateFlow()

    // Price Alert Dialog State
    private val _isPriceAlertDialogOpen = MutableStateFlow(false)
    val isPriceAlertDialogOpen: StateFlow<Boolean> = _isPriceAlertDialogOpen.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                _marketSession.value = MarketHoursManager.getCurrentSessionInfo(_forcedMarketStatus.value)
                kotlinx.coroutines.delay(1000)
            }
        }
        viewModelScope.launch {
            kotlinx.coroutines.delay(300)
            refreshAiIntelligence()
            // Auto run initial backtest for default selected instrument
            val defaultInst = repository.selectedInstrument.value ?: repository.instruments.value.firstOrNull()
            if (defaultInst != null) {
                runBacktest(
                    strategy = BacktestStrategyType.EMA_CROSSOVER,
                    instrument = defaultInst,
                    timeframe = TimeFrame.M5,
                    targetPct = 2.0,
                    stopLossPct = 0.8
                )
            }
        }

        // Live Price Alert Breach Watcher
        viewModelScope.launch {
            repository.instruments.collect { instList ->
                val currentAlerts = _priceAlerts.value
                val updatedAlerts = currentAlerts.map { alert ->
                    if (!alert.isTriggered) {
                        val inst = instList.find { it.symbol == alert.symbol }
                        if (inst != null) {
                            val isBreached = when (alert.condition) {
                                AlertCondition.CROSSES_ABOVE -> inst.ltp >= alert.targetPrice
                                AlertCondition.CROSSES_BELOW -> inst.ltp <= alert.targetPrice
                            }
                            if (isBreached) {
                                val triggered = alert.copy(
                                    isTriggered = true,
                                    triggeredAt = System.currentTimeMillis(),
                                    triggeredPrice = inst.ltp
                                )
                                _triggeredAlert.value = triggered
                                _notification.value = UiNotification(
                                    title = "🔔 PRICE ALERT BREACHED!",
                                    message = "${alert.symbol} hit target ₹${"%.2f".format(alert.targetPrice)} (LTP: ₹${"%.2f".format(inst.ltp)})",
                                    isSuccess = true
                                )
                                triggered
                            } else {
                                alert
                            }
                        } else {
                            alert
                        }
                    } else {
                        alert
                    }
                }
                _priceAlerts.value = updatedAlerts
            }
        }
    }

    fun setForcedMarketStatus(status: MarketStatusType?) {
        _forcedMarketStatus.value = status
        _marketSession.value = MarketHoursManager.getCurrentSessionInfo(status)
        _notification.value = UiNotification(
            title = "🕒 Market Status Changed",
            message = if (status != null) "Simulating: ${status.label}" else "Restored to Real-Time IST Market Clock",
            isSuccess = true
        )
    }

    // Prediction filter: "ALL", "ACTIVE", "TARGET_HIT", "STOP_LOSS"
    private val _predictionFilter = MutableStateFlow("ALL")
    val predictionFilter: StateFlow<String> = _predictionFilter.asStateFlow()

    // Repository flows
    val instruments = repository.instruments
    val selectedInstrument = repository.selectedInstrument
    val chartCandles = repository.chartCandles
    val selectedTimeFrame = repository.selectedTimeFrame
    val chartType = repository.chartType
    val indicators = repository.indicators
    val orderBook = repository.orderBook
    val optionChain = repository.optionChain
    val availableBalance = repository.availableBalance
    val feedStatus = repository.feedStatus
    val sparklineData = repository.sparklineData
    val predictions: StateFlow<List<PredictionSignal>> = repository.allPredictions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val orders: StateFlow<List<TradeOrder>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val positions: StateFlow<List<Position>> = repository.positions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val watchlistSymbols: StateFlow<Set<String>> = repository.watchlistSymbols
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    // Filtered & Sorted Instruments for Market Watch
    val filteredInstruments: StateFlow<List<MarketInstrument>> = combine(
        instruments,
        _selectedCategory,
        _searchQuery,
        watchlistSymbols,
        _marketWatchSortMode
    ) { list, cat, query, favs, sortMode ->
        var filtered = when (cat) {
            WatchlistCategory.ALL -> list
            WatchlistCategory.INDICES -> list.filter { it.segment == InstrumentSegment.INDICES }
            WatchlistCategory.FNO_TOP -> list.filter { it.segment == InstrumentSegment.EQUITY }
            WatchlistCategory.GAINERS -> list.filter { it.changePercent > 0 }.sortedByDescending { it.changePercent }
            WatchlistCategory.LOSERS -> list.filter { it.changePercent < 0 }.sortedBy { it.changePercent }
            WatchlistCategory.VOLUME_BUZZERS -> list.sortedByDescending { it.volume }
            WatchlistCategory.FAVORITES -> list.filter { favs.contains(it.symbol) }
        }
        if (query.isNotBlank()) {
            filtered = filtered.filter {
                it.symbol.contains(query, ignoreCase = true) || it.name.contains(query, ignoreCase = true)
            }
        }
        when (sortMode) {
            MarketWatchSortMode.DEFAULT -> filtered
            MarketWatchSortMode.SYMBOL_ASC -> filtered.sortedBy { it.symbol }
            MarketWatchSortMode.LTP_DESC -> filtered.sortedByDescending { it.ltp }
            MarketWatchSortMode.LTP_ASC -> filtered.sortedBy { it.ltp }
            MarketWatchSortMode.GAINERS_FIRST -> filtered.sortedByDescending { it.changePercent }
            MarketWatchSortMode.LOSERS_FIRST -> filtered.sortedBy { it.changePercent }
            MarketWatchSortMode.VOLUME_DESC -> filtered.sortedByDescending { it.volume }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Predictions
    val filteredPredictions: StateFlow<List<PredictionSignal>> = combine(
        predictions,
        _predictionFilter
    ) { list, filter ->
        when (filter) {
            "ACTIVE" -> list.filter { it.status == PredictionStatus.ACTIVE }
            "TARGET_HIT" -> list.filter { it.status == PredictionStatus.TARGET1_HIT || it.status == PredictionStatus.TARGET2_HIT }
            "STOP_LOSS" -> list.filter { it.status == PredictionStatus.STOP_LOSS_HIT }
            else -> list
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Account & Prediction Statistics
    val accountSummary: StateFlow<AccountSummary> = combine(
        availableBalance,
        positions,
        predictions
    ) { balance, posList, predList ->
        val mtmTotal = posList.sumOf { it.mtmPnl }
        val used = posList.sumOf { it.investedValue }
        val targetHits = predList.count { it.status == PredictionStatus.TARGET1_HIT || it.status == PredictionStatus.TARGET2_HIT }
        val slHits = predList.count { it.status == PredictionStatus.STOP_LOSS_HIT }
        val active = predList.count { it.status == PredictionStatus.ACTIVE }

        AccountSummary(
            availableBalance = balance,
            usedMargin = used,
            totalUnrealizedPnl = mtmTotal,
            totalPredictionsCount = predList.size,
            successfulPredictionsCount = targetHits,
            failedPredictionsCount = slHits,
            activePredictionsCount = active
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AccountSummary())

    fun selectTab(tab: MainNavTab) {
        _currentTab.value = tab
    }

    fun selectCategory(cat: WatchlistCategory) {
        _selectedCategory.value = cat
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFeedMode(mode: DataFeedMode) {
        repository.setFeedMode(mode)
        _notification.value = UiNotification(
            title = "📡 Feed Mode Updated",
            message = "Market Watch switched to ${mode.label}",
            isSuccess = true
        )
    }

    fun pollNow() {
        repository.pollNow()
    }

    fun setViewMode(mode: MarketWatchViewMode) {
        _marketWatchViewMode.value = mode
    }

    fun setSortMode(mode: MarketWatchSortMode) {
        _marketWatchSortMode.value = mode
    }

    fun addCustomStock(
        symbol: String,
        name: String,
        exchange: String = "NSE",
        segment: InstrumentSegment = InstrumentSegment.EQUITY,
        ltp: Double,
        prevClose: Double,
        sector: String = "Equities"
    ) {
        repository.addCustomInstrument(symbol, name, exchange, segment, ltp, prevClose, sector)
        _notification.value = UiNotification(
            title = "✅ Symbol Added",
            message = "$symbol ($exchange) added to live Market Watch stream",
            isSuccess = true
        )
    }

    fun selectInstrument(instrument: MarketInstrument) {
        repository.selectInstrument(instrument)
        _tradeSheetQty.value = instrument.lotSize
    }

    fun setTimeFrame(tf: TimeFrame) {
        repository.setTimeFrame(tf)
    }

    fun setChartType(type: ChartType) {
        repository.setChartType(type)
    }

    fun setPredictionFilter(filter: String) {
        _predictionFilter.value = filter
    }

    fun toggleWatchlist(symbol: String) {
        viewModelScope.launch {
            repository.toggleWatchlist(symbol)
        }
    }

    fun toggleEma9() { _showEma9.value = !_showEma9.value }
    fun toggleEma21() { _showEma21.value = !_showEma21.value }
    fun toggleSupertrend() { _showSupertrend.value = !_showSupertrend.value }
    fun toggleBollinger() { _showBollinger.value = !_showBollinger.value }
    fun toggleVwap() { _showVwap.value = !_showVwap.value }
    fun toggleRsi() { _showRsi.value = !_showRsi.value }
    fun toggleMacd() { _showMacd.value = !_showMacd.value }

    fun openTradeSheet(
        side: OrderSide,
        instrument: MarketInstrument? = null,
        prefilledPrice: Double? = null,
        prefilledTarget: Double? = null,
        prefilledStopLoss: Double? = null
    ) {
        instrument?.let { selectInstrument(it) }
        _tradeSheetSide.value = side
        _tradeSheetQty.value = selectedInstrument.value?.lotSize ?: 1
        _tradeSheetPrice.value = if (prefilledPrice != null) "%.2f".format(prefilledPrice) else selectedInstrument.value?.ltp?.toString() ?: ""
        _tradeSheetTarget.value = if (prefilledTarget != null) "%.2f".format(prefilledTarget) else ""
        _tradeSheetStopLoss.value = if (prefilledStopLoss != null) "%.2f".format(prefilledStopLoss) else ""
        _isTradeSheetOpen.value = true
    }

    fun closeTradeSheet() {
        _isTradeSheetOpen.value = false
    }

    fun setTradeSheetSide(side: OrderSide) { _tradeSheetSide.value = side }
    fun setTradeSheetProduct(prod: ProductType) { _tradeSheetProduct.value = prod }
    fun setTradeSheetOrderType(type: OrderType) { _tradeSheetOrderType.value = type }
    fun setTradeSheetQty(qty: Int) { _tradeSheetQty.value = qty.coerceAtLeast(1) }
    fun setTradeSheetPrice(p: String) { _tradeSheetPrice.value = p }
    fun setTradeSheetTarget(t: String) { _tradeSheetTarget.value = t }
    fun setTradeSheetStopLoss(sl: String) { _tradeSheetStopLoss.value = sl }

    fun executeQuickTrade() {
        val inst = selectedInstrument.value ?: return
        val side = _tradeSheetSide.value
        val prod = _tradeSheetProduct.value
        val orderType = _tradeSheetOrderType.value
        val qty = _tradeSheetQty.value
        val limitPrice = _tradeSheetPrice.value.toDoubleOrNull() ?: inst.ltp
        val target = _tradeSheetTarget.value.toDoubleOrNull() ?: 0.0
        val sl = _tradeSheetStopLoss.value.toDoubleOrNull() ?: 0.0

        viewModelScope.launch {
            val order = repository.executeOrder(
                symbol = inst.symbol,
                side = side,
                orderType = orderType,
                productType = prod,
                quantity = qty,
                limitPrice = limitPrice,
                targetPrice = target,
                stopLossPrice = sl
            )
            _isTradeSheetOpen.value = false
            _notification.value = UiNotification(
                title = "⚡ ${order.side} Order Executed (${order.latencyMs}ms)",
                message = "${order.quantity} qty of ${order.symbol} @ ₹${"%.2f".format(order.executedPrice)}",
                isSuccess = true
            )
        }
    }

    fun generatePredictionForCurrent() {
        val inst = selectedInstrument.value ?: return
        viewModelScope.launch {
            val pred = repository.generateInstantPrediction(inst)
            _notification.value = UiNotification(
                title = "🎯 AI Prediction Generated: ${pred.symbol}",
                message = "${pred.action.label} with ${pred.confidencePct}% accuracy confidence. Target: ₹${"%.2f".format(pred.target1)}",
                isSuccess = true
            )
            refreshAiIntelligence()
        }
    }

    fun refreshAiIntelligence() {
        val inst = selectedInstrument.value ?: instruments.value.firstOrNull() ?: return
        val ind = indicators.value
        val strat = AiTradingIntelligenceService.generateStrategyForInstrument(inst, ind)
        _aiStrategies.value = listOf(strat)
        _aiPatterns.value = AiTradingIntelligenceService.getDetectedChartPatterns(inst.symbol, inst.ltp)
        _aiNewsSentiment.value = AiTradingIntelligenceService.getLiveMarketNewsSentiment()
        _aiDoctorReport.value = AiTradingIntelligenceService.diagnosePortfolio(positions.value, accountSummary.value)
    }

    fun sendAiChatMessage(query: String) {
        val userMsg = AiChatMessage(
            id = java.util.UUID.randomUUID().toString(),
            isUser = true,
            text = query,
            timestamp = java.text.SimpleDateFormat("HH:mm", java.util.Locale.ENGLISH).format(java.util.Date())
        )
        _aiChatMessages.value = _aiChatMessages.value + userMsg

        viewModelScope.launch {
            kotlinx.coroutines.delay(600)
            val inst = selectedInstrument.value ?: instruments.value.firstOrNull()
            val reply = AiTradingIntelligenceService.answerQuery(query, inst, indicators.value)
            _aiChatMessages.value = _aiChatMessages.value + reply
        }
    }

    fun executeAiStrategy(strategy: AiTradeStrategy) {
        val inst = instruments.value.find { it.symbol == strategy.symbol } ?: selectedInstrument.value
        if (inst != null) {
            selectInstrument(inst)
            openTradeSheet(
                side = if (strategy.action.isBullish) OrderSide.BUY else OrderSide.SELL,
                prefilledPrice = strategy.currentPrice,
                prefilledTarget = strategy.target1,
                prefilledStopLoss = strategy.stopLoss
            )
            _notification.value = UiNotification(
                title = "⚡ AI Strategy Prepared",
                message = "Prefilled entry, ATR stop loss (₹${"%.2f".format(strategy.stopLoss)}), & target (₹${"%.2f".format(strategy.target1)})",
                isSuccess = true
            )
        }
    }

    fun squareOff(pos: Position) {
        viewModelScope.launch {
            repository.squareOffPosition(pos)
            _notification.value = UiNotification(
                title = "Square Off Complete",
                message = "Closed ${pos.symbol} position with ₹${"%.2f".format(pos.mtmPnl)} P&L",
                isSuccess = pos.mtmPnl >= 0
            )
        }
    }

    fun squareOffAll() {
        viewModelScope.launch {
            repository.squareOffAllPositions()
            _notification.value = UiNotification(
                title = "All Positions Squared Off",
                message = "All open intraday and delivery positions successfully closed at market price",
                isSuccess = true
            )
        }
    }

    // Price Alert Management
    fun openPriceAlertDialog() {
        _isPriceAlertDialogOpen.value = true
    }

    fun closePriceAlertDialog() {
        _isPriceAlertDialogOpen.value = false
    }

    fun addPriceAlert(alert: PriceAlert) {
        _priceAlerts.value = _priceAlerts.value + alert
        _notification.value = UiNotification(
            title = "🔔 Price Alert Created",
            message = "Tracking ${alert.symbol} for ${alert.condition.label} ₹${"%.2f".format(alert.targetPrice)}",
            isSuccess = true
        )
    }

    fun deletePriceAlert(id: String) {
        _priceAlerts.value = _priceAlerts.value.filter { it.id != id }
        _notification.value = UiNotification(
            title = "Alert Removed",
            message = "Price alert successfully deleted",
            isSuccess = true
        )
    }

    fun clearTriggeredAlert() {
        _triggeredAlert.value = null
    }

    // Quant Strategy Backtesting Simulator
    fun runBacktest(
        strategy: BacktestStrategyType,
        instrument: MarketInstrument,
        timeframe: TimeFrame,
        targetPct: Double,
        stopLossPct: Double
    ) {
        viewModelScope.launch {
            val candles = chartCandles.value
            val result = BacktestingEngine.runBacktest(
                candles = candles,
                strategyType = strategy,
                symbol = instrument.symbol,
                timeframe = timeframe,
                initialCapital = 500000.0,
                stopLossPct = stopLossPct,
                targetPct = targetPct
            )
            _backtestResult.value = result
            _notification.value = UiNotification(
                title = "🧪 Backtest Simulation Finished",
                message = "${strategy.title} on ${instrument.symbol}: Win Rate ${"%.1f".format(result.winRate)}% with ₹${"%.2f".format(result.netProfit)} Net P&L",
                isSuccess = result.netProfit >= 0
            )
        }
    }

    // Shareable PnL Card Dialog
    fun openSharePnl(pos: Position? = null) {
        _sharePnlPosition.value = pos
        _isSharePnlOpen.value = true
    }

    fun closeSharePnl() {
        _isSharePnlOpen.value = false
        _sharePnlPosition.value = null
    }

    fun showNotification(message: String, isSuccess: Boolean = true, title: String = "⚡ Trade Terminal") {
        _notification.value = UiNotification(
            title = title,
            message = message,
            isSuccess = isSuccess
        )
    }

    fun clearNotification() {
        _notification.value = null
    }
}

class TradingViewModelFactory(private val repository: TradingRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TradingViewModel::class.java)) {
            return TradingViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
