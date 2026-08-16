package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.TradingDatabase
import com.example.data.model.OrderSide
import com.example.data.repository.TradingRepository
import com.example.data.security.SecureApiKeyManager
import com.example.ui.components.OptionChainView
import com.example.ui.components.PriceAlertManagerDialog
import com.example.ui.components.QuickTradeSheet
import com.example.ui.components.SharePnlCardDialog
import com.example.ui.components.ThemeSelectorDialog
import com.example.ui.components.TopMarketTicker
import com.example.ui.screens.AiIntelligenceCenterScreen
import com.example.ui.screens.BacktestingScreen
import com.example.ui.screens.PortfolioOrdersScreen
import com.example.ui.screens.TerminalChartScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.theme.*
import com.example.ui.util.SoundAndHapticManager
import com.example.ui.viewmodel.MainNavTab
import com.example.ui.viewmodel.TradingViewModel
import com.example.ui.viewmodel.TradingViewModelFactory
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize hardware/AES encrypted secret key storage
        SecureApiKeyManager.initializeKey(this)

        setContent {
            val context = LocalContext.current
            val database = remember { TradingDatabase.getDatabase(context) }
            val repository = remember {
                TradingRepository(
                    predictionDao = database.predictionDao(),
                    orderDao = database.orderDao(),
                    positionDao = database.positionDao(),
                    watchlistDao = database.watchlistDao()
                )
            }
            val viewModel: TradingViewModel = viewModel(
                factory = TradingViewModelFactory(repository)
            )

            val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()

            BharatTradeTheme(themeMode = currentTheme) {
                TradingApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradingApp(viewModel: TradingViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()
    val instruments by viewModel.instruments.collectAsStateWithLifecycle()
    val filteredInstruments by viewModel.filteredInstruments.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedInstrument by viewModel.selectedInstrument.collectAsStateWithLifecycle()
    val chartCandles by viewModel.chartCandles.collectAsStateWithLifecycle()
    val selectedTimeFrame by viewModel.selectedTimeFrame.collectAsStateWithLifecycle()
    val chartType by viewModel.chartType.collectAsStateWithLifecycle()
    val indicators by viewModel.indicators.collectAsStateWithLifecycle()
    val orderBook by viewModel.orderBook.collectAsStateWithLifecycle()
    val optionChain by viewModel.optionChain.collectAsStateWithLifecycle()
    val availableBalance by viewModel.availableBalance.collectAsStateWithLifecycle()
    val filteredPredictions by viewModel.filteredPredictions.collectAsStateWithLifecycle()
    val predictionFilter by viewModel.predictionFilter.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val positions by viewModel.positions.collectAsStateWithLifecycle()
    val watchlistSymbols by viewModel.watchlistSymbols.collectAsStateWithLifecycle()
    val accountSummary by viewModel.accountSummary.collectAsStateWithLifecycle()
    val notification by viewModel.notification.collectAsStateWithLifecycle()
    val feedStatus by viewModel.feedStatus.collectAsStateWithLifecycle()
    val sparklineData by viewModel.sparklineData.collectAsStateWithLifecycle()
    val marketSession by viewModel.marketSession.collectAsStateWithLifecycle()
    val forcedMarketStatus by viewModel.forcedMarketStatus.collectAsStateWithLifecycle()
    val marketWatchViewMode by viewModel.marketWatchViewMode.collectAsStateWithLifecycle()
    val marketWatchSortMode by viewModel.marketWatchSortMode.collectAsStateWithLifecycle()

    // AI Intelligence state
    val aiStrategies by viewModel.aiStrategies.collectAsStateWithLifecycle()
    val aiPatterns by viewModel.aiPatterns.collectAsStateWithLifecycle()
    val aiNewsSentiment by viewModel.aiNewsSentiment.collectAsStateWithLifecycle()
    val aiChatMessages by viewModel.aiChatMessages.collectAsStateWithLifecycle()
    val aiDoctorReport by viewModel.aiDoctorReport.collectAsStateWithLifecycle()

    // Theme selector state
    var showThemeDialog by remember { mutableStateOf(false) }

    // Price Alerts & Backtesting & Share PnL states
    val priceAlerts by viewModel.priceAlerts.collectAsStateWithLifecycle()
    val triggeredAlert by viewModel.triggeredAlert.collectAsStateWithLifecycle()
    val backtestResult by viewModel.backtestResult.collectAsStateWithLifecycle()
    val sharePnlPosition by viewModel.sharePnlPosition.collectAsStateWithLifecycle()
    val isSharePnlOpen by viewModel.isSharePnlOpen.collectAsStateWithLifecycle()
    val isPriceAlertDialogOpen by viewModel.isPriceAlertDialogOpen.collectAsStateWithLifecycle()

    // Indicator Toggles
    val showEma9 by viewModel.showEma9.collectAsStateWithLifecycle()
    val showEma21 by viewModel.showEma21.collectAsStateWithLifecycle()
    val showSupertrend by viewModel.showSupertrend.collectAsStateWithLifecycle()
    val showBollinger by viewModel.showBollinger.collectAsStateWithLifecycle()
    val showVwap by viewModel.showVwap.collectAsStateWithLifecycle()
    val showRsi by viewModel.showRsi.collectAsStateWithLifecycle()

    // Trade Sheet State
    val isTradeSheetOpen by viewModel.isTradeSheetOpen.collectAsStateWithLifecycle()
    val tradeSheetSide by viewModel.tradeSheetSide.collectAsStateWithLifecycle()
    val tradeSheetProduct by viewModel.tradeSheetProduct.collectAsStateWithLifecycle()
    val tradeSheetOrderType by viewModel.tradeSheetOrderType.collectAsStateWithLifecycle()
    val tradeSheetQty by viewModel.tradeSheetQty.collectAsStateWithLifecycle()
    val tradeSheetPrice by viewModel.tradeSheetPrice.collectAsStateWithLifecycle()
    val tradeSheetTarget by viewModel.tradeSheetTarget.collectAsStateWithLifecycle()
    val tradeSheetStopLoss by viewModel.tradeSheetStopLoss.collectAsStateWithLifecycle()

    val context = LocalContext.current

    // Trigger Sound/Haptics on notifications or alert breaches
    LaunchedEffect(notification) {
        if (notification != null) {
            SoundAndHapticManager.playOrderPlacedFeedback(context)
            delay(3500)
            viewModel.clearNotification()
        }
    }

    LaunchedEffect(triggeredAlert) {
        if (triggeredAlert != null) {
            SoundAndHapticManager.playAlertTriggeredFeedback(context)
        }
    }

    if (showThemeDialog) {
        ThemeSelectorDialog(
            currentTheme = currentTheme,
            onSelectTheme = {
                viewModel.setTheme(it)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 700.dp
        val isSplitPane = maxWidth >= 960.dp

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .statusBarsPadding()
                ) {
                    // Top Brand Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TrendingUp,
                                    contentDescription = "Logo",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .size(20.dp)
                                )
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "BHARAT TRADE",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(
                                        color = AccentGold,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "PRO",
                                            color = Color.Black,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "NSE • BSE • F&O DMA Terminal",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Price Alerts Button
                            IconButton(
                                onClick = viewModel::openPriceAlertDialog,
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("btn_price_alerts")
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    val activeCount = priceAlerts.count { !it.isTriggered }
                                    Box(contentAlignment = Alignment.Center) {
                                        if (activeCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(
                                                        containerColor = AccentGold,
                                                        contentColor = Color.Black
                                                    ) {
                                                        Text(
                                                            text = "$activeCount",
                                                            fontSize = 8.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.NotificationsActive,
                                                    contentDescription = "Price Alerts",
                                                    tint = AccentGold,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.NotificationsNone,
                                                contentDescription = "Price Alerts",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Theme Switcher Button
                            IconButton(
                                onClick = { showThemeDialog = true },
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("btn_theme_switcher")
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = "Themes",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .size(18.dp)
                                    )
                                }
                            }

                            // Balance Pill
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.clickable { viewModel.selectTab(MainNavTab.PORTFOLIO) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Wallet", tint = AccentCyan, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "₹${"%,.0f".format(accountSummary.netWorth)}",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }

                    // Live Indices Marquee Ticker & Market Session Status
                    TopMarketTicker(
                        instruments = instruments,
                        selectedSymbol = selectedInstrument?.symbol,
                        sessionInfo = marketSession,
                        forcedStatus = forcedMarketStatus,
                        onSetForcedStatus = viewModel::setForcedMarketStatus,
                        onSelectIndex = { inst ->
                            viewModel.selectInstrument(inst)
                            viewModel.selectTab(MainNavTab.CHART)
                        }
                    )
                }
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        NavigationBarItem(
                            selected = currentTab == MainNavTab.MARKET_WATCH,
                            onClick = { viewModel.selectTab(MainNavTab.MARKET_WATCH) },
                            icon = { Icon(Icons.Default.FormatListNumbered, contentDescription = "Market Watch") },
                            label = { Text("Market Watch", fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_market_watch")
                        )
                        NavigationBarItem(
                            selected = currentTab == MainNavTab.CHART,
                            onClick = { viewModel.selectTab(MainNavTab.CHART) },
                            icon = { Icon(Icons.AutoMirrored.Filled.ShowChart, contentDescription = "Terminal") },
                            label = { Text("Terminal", fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_chart")
                        )
                        NavigationBarItem(
                            selected = currentTab == MainNavTab.PREDICTIONS,
                            onClick = { viewModel.selectTab(MainNavTab.PREDICTIONS) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = Color.Black
                                        ) {
                                            Text("AI", fontWeight = FontWeight.Bold, fontSize = 8.sp)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI Hub")
                                }
                            },
                            label = { Text("AI Hub", fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_predictions")
                        )
                        NavigationBarItem(
                            selected = currentTab == MainNavTab.OPTION_CHAIN,
                            onClick = { viewModel.selectTab(MainNavTab.OPTION_CHAIN) },
                            icon = { Icon(Icons.Default.GridView, contentDescription = "Options") },
                            label = { Text("Options", fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_option_chain")
                        )
                        NavigationBarItem(
                            selected = currentTab == MainNavTab.PORTFOLIO,
                            onClick = { viewModel.selectTab(MainNavTab.PORTFOLIO) },
                            icon = {
                                if (positions.isNotEmpty()) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = if (accountSummary.todaysPnL >= 0) BullishGreen else BearishRed,
                                                contentColor = Color.Black
                                            ) {
                                                Text(
                                                    text = "${positions.size}",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 9.sp
                                                )
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.PieChart, contentDescription = "Portfolio")
                                    }
                                } else {
                                    Icon(Icons.Default.PieChart, contentDescription = "Portfolio")
                                }
                            },
                            label = { Text("Positions", fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_portfolio")
                        )
                        NavigationBarItem(
                            selected = currentTab == MainNavTab.BACKTESTING,
                            onClick = { viewModel.selectTab(MainNavTab.BACKTESTING) },
                            icon = { Icon(Icons.Default.Science, contentDescription = "Backtest") },
                            label = { Text("Backtest", fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_backtest")
                        )
                    }
                }
            }
        ) { paddingValues ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Tablet / Large Screen Navigation Rail
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))
                        NavigationRailItem(
                            selected = currentTab == MainNavTab.MARKET_WATCH,
                            onClick = { viewModel.selectTab(MainNavTab.MARKET_WATCH) },
                            icon = { Icon(Icons.Default.FormatListNumbered, contentDescription = "Market Watch") },
                            label = { Text("Watchlist", fontSize = 9.5.sp) },
                            modifier = Modifier.testTag("rail_tab_market_watch")
                        )
                        NavigationRailItem(
                            selected = currentTab == MainNavTab.CHART,
                            onClick = { viewModel.selectTab(MainNavTab.CHART) },
                            icon = { Icon(Icons.AutoMirrored.Filled.ShowChart, contentDescription = "Terminal") },
                            label = { Text("Terminal", fontSize = 9.5.sp) },
                            modifier = Modifier.testTag("rail_tab_chart")
                        )
                        NavigationRailItem(
                            selected = currentTab == MainNavTab.PREDICTIONS,
                            onClick = { viewModel.selectTab(MainNavTab.PREDICTIONS) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        Badge(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.Black) {
                                            Text("AI", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI Hub")
                                }
                            },
                            label = { Text("AI Hub", fontSize = 9.5.sp) },
                            modifier = Modifier.testTag("rail_tab_predictions")
                        )
                        NavigationRailItem(
                            selected = currentTab == MainNavTab.OPTION_CHAIN,
                            onClick = { viewModel.selectTab(MainNavTab.OPTION_CHAIN) },
                            icon = { Icon(Icons.Default.GridView, contentDescription = "Options") },
                            label = { Text("Options", fontSize = 9.5.sp) },
                            modifier = Modifier.testTag("rail_tab_option_chain")
                        )
                        NavigationRailItem(
                            selected = currentTab == MainNavTab.PORTFOLIO,
                            onClick = { viewModel.selectTab(MainNavTab.PORTFOLIO) },
                            icon = {
                                if (positions.isNotEmpty()) {
                                    BadgedBox(
                                        badge = {
                                            Badge(containerColor = if (accountSummary.todaysPnL >= 0) BullishGreen else BearishRed, contentColor = Color.Black) {
                                                Text("${positions.size}", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.PieChart, contentDescription = "Positions")
                                    }
                                } else {
                                    Icon(Icons.Default.PieChart, contentDescription = "Positions")
                                }
                            },
                            label = { Text("Positions", fontSize = 9.5.sp) },
                            modifier = Modifier.testTag("rail_tab_portfolio")
                        )
                        NavigationRailItem(
                            selected = currentTab == MainNavTab.BACKTESTING,
                            onClick = { viewModel.selectTab(MainNavTab.BACKTESTING) },
                            icon = { Icon(Icons.Default.Science, contentDescription = "Backtest") },
                            label = { Text("Backtest", fontSize = 9.5.sp) },
                            modifier = Modifier.testTag("rail_tab_backtest")
                        )
                    }
                }

                // Main Content Pane
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    if (isSplitPane && currentTab == MainNavTab.CHART) {
                        // Multi-Pane Split Terminal on wide screens
                        Row(modifier = Modifier.fillMaxSize()) {
                            // Left Pane: Market Watch
                            Box(
                                modifier = Modifier
                                    .weight(0.38f)
                                    .fillMaxHeight()
                            ) {
                                WatchlistScreen(
                                    instruments = filteredInstruments,
                                    feedStatus = feedStatus,
                                    sparklineData = sparklineData,
                                    sessionInfo = marketSession,
                                    forcedStatus = forcedMarketStatus,
                                    onSetForcedStatus = viewModel::setForcedMarketStatus,
                                    selectedCategory = selectedCategory,
                                    searchQuery = searchQuery,
                                    viewMode = marketWatchViewMode,
                                    sortMode = marketWatchSortMode,
                                    favoriteSymbols = watchlistSymbols,
                                    onSelectCategory = viewModel::selectCategory,
                                    onSearchQueryChange = viewModel::setSearchQuery,
                                    onSelectInstrument = { inst ->
                                        viewModel.selectInstrument(inst)
                                    },
                                    onQuickTrade = { inst, side ->
                                        viewModel.openTradeSheet(side, inst)
                                    },
                                    onToggleFavorite = viewModel::toggleWatchlist,
                                    onSetFeedMode = viewModel::setFeedMode,
                                    onPollNow = viewModel::pollNow,
                                    onSetViewMode = viewModel::setViewMode,
                                    onSetSortMode = viewModel::setSortMode,
                                    onAddCustomStock = viewModel::addCustomStock
                                )
                            }

                            VerticalDivider(color = MaterialTheme.colorScheme.outline)

                            // Right Pane: Chart & Terminal
                            Box(
                                modifier = Modifier
                                    .weight(0.62f)
                                    .fillMaxHeight()
                            ) {
                                TerminalChartScreen(
                                    instrument = selectedInstrument,
                                    candles = chartCandles,
                                    timeFrame = selectedTimeFrame,
                                    chartType = chartType,
                                    indicators = indicators,
                                    orderBook = orderBook,
                                    optionChain = optionChain,
                                    showEma9 = showEma9,
                                    showEma21 = showEma21,
                                    showSupertrend = showSupertrend,
                                    showBollinger = showBollinger,
                                    showVwap = showVwap,
                                    showRsi = showRsi,
                                    onSelectTimeFrame = viewModel::setTimeFrame,
                                    onSelectChartType = viewModel::setChartType,
                                    onToggleEma9 = viewModel::toggleEma9,
                                    onToggleEma21 = viewModel::toggleEma21,
                                    onToggleSupertrend = viewModel::toggleSupertrend,
                                    onToggleBollinger = viewModel::toggleBollinger,
                                    onToggleVwap = viewModel::toggleVwap,
                                    onToggleRsi = viewModel::toggleRsi,
                                    onBuyClick = { viewModel.openTradeSheet(OrderSide.BUY) },
                                    onSellClick = { viewModel.openTradeSheet(OrderSide.SELL) },
                                    onRunAiPrediction = viewModel::generatePredictionForCurrent,
                                    onTradeOption = { strike, type, side, ltp ->
                                        viewModel.openTradeSheet(side)
                                    }
                                )
                            }
                        }
                    } else {
                        // Standard Tab Switcher
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "ScreenTransition"
                        ) { tab ->
                            when (tab) {
                                MainNavTab.MARKET_WATCH -> {
                                    WatchlistScreen(
                                        instruments = filteredInstruments,
                                        feedStatus = feedStatus,
                                        sparklineData = sparklineData,
                                        sessionInfo = marketSession,
                                        forcedStatus = forcedMarketStatus,
                                        onSetForcedStatus = viewModel::setForcedMarketStatus,
                                        selectedCategory = selectedCategory,
                                        searchQuery = searchQuery,
                                        viewMode = marketWatchViewMode,
                                        sortMode = marketWatchSortMode,
                                        favoriteSymbols = watchlistSymbols,
                                        onSelectCategory = viewModel::selectCategory,
                                        onSearchQueryChange = viewModel::setSearchQuery,
                                        onSelectInstrument = { inst ->
                                            viewModel.selectInstrument(inst)
                                            viewModel.selectTab(MainNavTab.CHART)
                                        },
                                        onQuickTrade = { inst, side ->
                                            viewModel.openTradeSheet(side, inst)
                                        },
                                        onToggleFavorite = viewModel::toggleWatchlist,
                                        onSetFeedMode = viewModel::setFeedMode,
                                        onPollNow = viewModel::pollNow,
                                        onSetViewMode = viewModel::setViewMode,
                                        onSetSortMode = viewModel::setSortMode,
                                        onAddCustomStock = viewModel::addCustomStock
                                    )
                                }
                                MainNavTab.CHART -> {
                                    TerminalChartScreen(
                                        instrument = selectedInstrument,
                                        candles = chartCandles,
                                        timeFrame = selectedTimeFrame,
                                        chartType = chartType,
                                        indicators = indicators,
                                        orderBook = orderBook,
                                        optionChain = optionChain,
                                        showEma9 = showEma9,
                                        showEma21 = showEma21,
                                        showSupertrend = showSupertrend,
                                        showBollinger = showBollinger,
                                        showVwap = showVwap,
                                        showRsi = showRsi,
                                        onSelectTimeFrame = viewModel::setTimeFrame,
                                        onSelectChartType = viewModel::setChartType,
                                        onToggleEma9 = viewModel::toggleEma9,
                                        onToggleEma21 = viewModel::toggleEma21,
                                        onToggleSupertrend = viewModel::toggleSupertrend,
                                        onToggleBollinger = viewModel::toggleBollinger,
                                        onToggleVwap = viewModel::toggleVwap,
                                        onToggleRsi = viewModel::toggleRsi,
                                        onBuyClick = { viewModel.openTradeSheet(OrderSide.BUY) },
                                        onSellClick = { viewModel.openTradeSheet(OrderSide.SELL) },
                                        onRunAiPrediction = viewModel::generatePredictionForCurrent,
                                        onTradeOption = { strike, type, side, ltp ->
                                            viewModel.openTradeSheet(side)
                                        }
                                    )
                                }
                                MainNavTab.PREDICTIONS -> {
                                    AiIntelligenceCenterScreen(
                                        summary = accountSummary,
                                        predictions = filteredPredictions,
                                        strategies = aiStrategies,
                                        patterns = aiPatterns,
                                        newsSentiment = aiNewsSentiment,
                                        chatMessages = aiChatMessages,
                                        doctorReport = aiDoctorReport,
                                        selectedFilter = predictionFilter,
                                        selectedInstrument = selectedInstrument,
                                        onSelectFilter = viewModel::setPredictionFilter,
                                        onRunNewPrediction = viewModel::generatePredictionForCurrent,
                                        onTradeSignal = { signal ->
                                            val inst = instruments.find { it.symbol == signal.symbol } ?: selectedInstrument
                                            inst?.let {
                                                viewModel.openTradeSheet(
                                                    if (signal.isBullish) OrderSide.BUY else OrderSide.SELL,
                                                    it
                                                )
                                            }
                                        },
                                        onExecuteStrategy = viewModel::executeAiStrategy,
                                        onSendChatMessage = viewModel::sendAiChatMessage
                                    )
                                }
                                MainNavTab.OPTION_CHAIN -> {
                                    OptionChainView(
                                        data = optionChain,
                                        onTradeOption = { strike, type, side, ltp ->
                                            viewModel.openTradeSheet(side)
                                        }
                                    )
                                }
                                MainNavTab.PORTFOLIO -> {
                                    PortfolioOrdersScreen(
                                        summary = accountSummary,
                                        positions = positions,
                                        orders = orders,
                                        onSquareOff = viewModel::squareOff,
                                        onSquareOffAll = viewModel::squareOffAll,
                                        onSharePosition = { pos -> viewModel.openSharePnl(pos) },
                                        onSharePortfolio = { viewModel.openSharePnl(null) }
                                    )
                                }
                                MainNavTab.BACKTESTING -> {
                                    BacktestingScreen(
                                        instruments = instruments,
                                        selectedInstrument = selectedInstrument,
                                        candles = chartCandles,
                                        backtestResult = backtestResult,
                                        onRunBacktest = { strategy, instrument, timeframe, targetPct, stopLossPct ->
                                            viewModel.runBacktest(strategy, instrument, timeframe, targetPct, stopLossPct)
                                        },
                                        onShareResult = {
                                            viewModel.openSharePnl(null)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Price Alerts Manager Dialog Modal
                    if (isPriceAlertDialogOpen) {
                        PriceAlertManagerDialog(
                            selectedInstrument = selectedInstrument,
                            allInstruments = instruments,
                            alerts = priceAlerts,
                            onAddAlert = viewModel::addPriceAlert,
                            onDeleteAlert = viewModel::deletePriceAlert,
                            onDismiss = viewModel::closePriceAlertDialog
                        )
                    }

                    // Share PnL Card Modal Dialog
                    if (isSharePnlOpen) {
                        SharePnlCardDialog(
                            position = sharePnlPosition,
                            accountSummary = accountSummary,
                            onDismiss = viewModel::closeSharePnl,
                            onShowToast = { msg ->
                                viewModel.showNotification(msg, true)
                            }
                        )
                    }

                    // Real-time Notification Banner Floating Overlay
                    notification?.let { notif ->
                        Card(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (notif.isSuccess) Color(0xFF0F2B20) else Color(0xFF331515)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (notif.isSuccess) BullishGreen else BearishRed
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = notif.title,
                                        color = if (notif.isSuccess) BullishGreen else BearishRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = notif.message,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 11.sp
                                    )
                                }
                                IconButton(
                                    onClick = viewModel::clearNotification,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    // Quick Order Execution Modal Sheet
                    QuickTradeSheet(
                        isOpen = isTradeSheetOpen,
                        instrument = selectedInstrument,
                        side = tradeSheetSide,
                        productType = tradeSheetProduct,
                        orderType = tradeSheetOrderType,
                        quantity = tradeSheetQty,
                        priceText = tradeSheetPrice,
                        targetText = tradeSheetTarget,
                        stopLossText = tradeSheetStopLoss,
                        availableBalance = availableBalance,
                        onSideChange = viewModel::setTradeSheetSide,
                        onProductChange = viewModel::setTradeSheetProduct,
                        onOrderTypeChange = viewModel::setTradeSheetOrderType,
                        onQuantityChange = viewModel::setTradeSheetQty,
                        onPriceChange = viewModel::setTradeSheetPrice,
                        onTargetChange = viewModel::setTradeSheetTarget,
                        onStopLossChange = viewModel::setTradeSheetStopLoss,
                        onExecute = viewModel::executeQuickTrade,
                        onDismiss = viewModel::closeTradeSheet
                    )
                }
            }
        }
    }
}
