package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.WatchlistCategory
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min

@Composable
fun MarketWatchComponent(
    instruments: List<MarketInstrument>,
    feedStatus: MarketFeedStatus,
    sparklineData: Map<String, List<Double>>,
    sessionInfo: MarketSessionInfo,
    forcedStatus: MarketStatusType? = null,
    onSetForcedStatus: (MarketStatusType?) -> Unit = {},
    selectedCategory: WatchlistCategory,
    searchQuery: String,
    viewMode: MarketWatchViewMode,
    sortMode: MarketWatchSortMode,
    favoriteSymbols: Set<String>,
    onSelectCategory: (WatchlistCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectInstrument: (MarketInstrument) -> Unit,
    onQuickTrade: (MarketInstrument, OrderSide) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSetFeedMode: (DataFeedMode) -> Unit,
    onPollNow: () -> Unit,
    onSetViewMode: (MarketWatchViewMode) -> Unit,
    onSetSortMode: (MarketWatchSortMode) -> Unit,
    onAddCustomStock: (symbol: String, name: String, exchange: String, segment: InstrumentSegment, ltp: Double, prevClose: Double, sector: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showFeedModeMenu by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showHoursDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TradeDarkBackground)
    ) {
        // 1. Live Feed Connection & Telemetry Header
        MarketFeedTelemetryHeader(
            feedStatus = feedStatus,
            viewMode = viewMode,
            sortMode = sortMode,
            onOpenFeedMenu = { showFeedModeMenu = true },
            onOpenSortMenu = { showSortMenu = true },
            onPollNow = onPollNow,
            onSetViewMode = onSetViewMode,
            onOpenAddDialog = { showAddDialog = true }
        )

        // 2. Live Market Session Timings Banner (Open/Close with Countdown)
        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)) {
            MarketSessionStatusBanner(
                sessionInfo = sessionInfo,
                onClick = { showHoursDialog = true }
            )
        }

        // Feed Mode Selection Dropdown
        DropdownMenu(
            expanded = showFeedModeMenu,
            onDismissRequest = { showFeedModeMenu = false },
            modifier = Modifier.background(TradeDarkSurface)
        ) {
            Text(
                text = "SELECT DATA FEED STREAM",
                color = TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
            DataFeedMode.values().forEach { mode ->
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            mode == DataFeedMode.PAUSED -> BearishRed
                                            mode.isWebSocket -> BullishGreen
                                            else -> AccentCyan
                                        }
                                    )
                            )
                            Text(
                                text = mode.label,
                                color = if (mode == feedStatus.feedMode) BullishGreen else TextPrimary,
                                fontWeight = if (mode == feedStatus.feedMode) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.sp
                            )
                        }
                    },
                    onClick = {
                        onSetFeedMode(mode)
                        showFeedModeMenu = false
                    }
                )
            }
        }

        // Sort Mode Selection Dropdown
        DropdownMenu(
            expanded = showSortMenu,
            onDismissRequest = { showSortMenu = false },
            modifier = Modifier.background(TradeDarkSurface)
        ) {
            Text(
                text = "SORT MARKET WATCH BY",
                color = TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
            MarketWatchSortMode.values().forEach { sMode ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = sMode.label,
                            color = if (sMode == sortMode) AccentGold else TextPrimary,
                            fontWeight = if (sMode == sortMode) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                    },
                    onClick = {
                        onSetSortMode(sMode)
                        showSortMenu = false
                    }
                )
            }
        }

        // 2. Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search NSE/BSE stocks, indices, F&O...", color = TextMuted, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = TextSecondary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .testTag("market_watch_search_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = TradeDarkSurface,
                unfocusedContainerColor = TradeDarkSurface,
                focusedBorderColor = BullishGreen,
                unfocusedBorderColor = TradeDarkBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(10.dp)
        )

        // 3. Category Filter Chips Horizontal Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WatchlistCategory.values().forEach { cat ->
                val isSelected = cat == selectedCategory
                Surface(
                    color = if (isSelected) BullishGreen else TradeDarkSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = if (!isSelected) BorderStroke(1.dp, TradeDarkBorder) else null,
                    modifier = Modifier
                        .clickable { onSelectCategory(cat) }
                        .testTag("market_cat_${cat.name}")
                ) {
                    Text(
                        text = cat.label,
                        color = if (isSelected) Color.Black else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // 4. Content Area Based on View Mode
        if (instruments.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.FilterList, contentDescription = null, tint = TextMuted, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No instruments found matching criteria", color = TextSecondary, fontSize = 13.sp)
                }
            }
        } else {
            when (viewMode) {
                MarketWatchViewMode.DETAILED_LIST -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("market_watch_list"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(instruments, key = { it.symbol }) { inst ->
                            val isFav = favoriteSymbols.contains(inst.symbol)
                            val sparks = sparklineData[inst.symbol] ?: emptyList()
                            DetailedStockCard(
                                instrument = inst,
                                sparkline = sparks,
                                isFavorite = isFav,
                                onRowClick = { onSelectInstrument(inst) },
                                onBuyClick = { onQuickTrade(inst, OrderSide.BUY) },
                                onSellClick = { onQuickTrade(inst, OrderSide.SELL) },
                                onToggleFavorite = { onToggleFavorite(inst.symbol) }
                            )
                        }
                    }
                }
                MarketWatchViewMode.HEATMAP_GRID -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("market_watch_grid"),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(instruments, key = { it.symbol }) { inst ->
                            val sparks = sparklineData[inst.symbol] ?: emptyList()
                            HeatmapStockCard(
                                instrument = inst,
                                sparkline = sparks,
                                onCardClick = { onSelectInstrument(inst) },
                                onBuyClick = { onQuickTrade(inst, OrderSide.BUY) },
                                onSellClick = { onQuickTrade(inst, OrderSide.SELL) }
                            )
                        }
                    }
                }
                MarketWatchViewMode.DEPTH_SPREAD -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("market_watch_depth_list"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(instruments, key = { it.symbol }) { inst ->
                            DepthStockCard(
                                instrument = inst,
                                onCardClick = { onSelectInstrument(inst) },
                                onBuyClick = { onQuickTrade(inst, OrderSide.BUY) },
                                onSellClick = { onQuickTrade(inst, OrderSide.SELL) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Add Custom Symbol Dialog
    if (showAddDialog) {
        AddCustomStockDialog(
            onDismiss = { showAddDialog = false },
            onAddStock = { sym, nm, exch, seg, ltp, prev, sec ->
                onAddCustomStock(sym, nm, exch, seg, ltp, prev, sec)
                showAddDialog = false
            }
        )
    }

    // Market Open / Close Timings & Hours Dialog
    if (showHoursDialog) {
        MarketHoursDetailDialog(
            sessionInfo = sessionInfo,
            forcedStatus = forcedStatus,
            onSetForcedStatus = onSetForcedStatus,
            onDismiss = { showHoursDialog = false }
        )
    }
}

@Composable
private fun MarketFeedTelemetryHeader(
    feedStatus: MarketFeedStatus,
    viewMode: MarketWatchViewMode,
    sortMode: MarketWatchSortMode,
    onOpenFeedMenu: () -> Unit,
    onOpenSortMenu: () -> Unit,
    onPollNow: () -> Unit,
    onSetViewMode: (MarketWatchViewMode) -> Unit,
    onOpenAddDialog: () -> Unit
) {
    // Pulse animation for websocket stream
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(TradeDarkSurface)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Feed status pill (Clickable to switch WebSocket vs Polling)
            Surface(
                color = if (feedStatus.isConnected) Color(0xFF0F1E19) else Color(0xFF221111),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, if (feedStatus.isConnected) BullishGreen.copy(alpha = 0.4f) else BearishRed.copy(alpha = 0.4f)),
                modifier = Modifier
                    .clickable { onOpenFeedMenu() }
                    .testTag("btn_feed_mode_selector")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                if (feedStatus.isConnected) {
                                    if (feedStatus.feedMode.isWebSocket) BullishGreen.copy(alpha = pulseAlpha)
                                    else AccentCyan
                                } else BearishRed
                            )
                    )
                    Text(
                        text = if (feedStatus.feedMode.isWebSocket) "WS LIVE" else "POLL ${feedStatus.feedMode.intervalMs / 1000}s",
                        color = if (feedStatus.feedMode.isWebSocket) BullishGreen else AccentCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Feed", tint = TextMuted, modifier = Modifier.size(14.dp))
                }
            }

            // Telemetry: Latency, Ticks, Time
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${feedStatus.latencyMs}ms",
                    color = AccentCyan,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${feedStatus.totalTicksReceived} ticks",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )

                // Refresh / Poll Now Button
                IconButton(
                    onClick = onPollNow,
                    modifier = Modifier
                        .size(26.dp)
                        .testTag("btn_poll_now")
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "Poll Now",
                        tint = if (feedStatus.isPolling) BullishGreen else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Add Custom Stock Button
                IconButton(
                    onClick = onOpenAddDialog,
                    modifier = Modifier
                        .size(26.dp)
                        .testTag("btn_add_stock")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Symbol", tint = AccentGold, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Polling Progress bar indicator if in Polling mode
        if (!feedStatus.feedMode.isWebSocket && feedStatus.feedMode != DataFeedMode.PAUSED) {
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { feedStatus.pollCountdownProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp)),
                color = AccentCyan,
                trackColor = TradeDarkBorder,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Sub Bar: View Mode Switcher + Sort Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // View Mode Segmented Controls (List / Grid / Depth)
            Row(
                modifier = Modifier
                    .background(TradeDarkSurfaceVariant, RoundedCornerShape(6.dp))
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                ViewModeIconOption(
                    icon = Icons.Default.ViewList,
                    isSelected = viewMode == MarketWatchViewMode.DETAILED_LIST,
                    onClick = { onSetViewMode(MarketWatchViewMode.DETAILED_LIST) },
                    testTag = "view_mode_list"
                )
                ViewModeIconOption(
                    icon = Icons.Default.GridView,
                    isSelected = viewMode == MarketWatchViewMode.HEATMAP_GRID,
                    onClick = { onSetViewMode(MarketWatchViewMode.HEATMAP_GRID) },
                    testTag = "view_mode_grid"
                )
                ViewModeIconOption(
                    icon = Icons.Default.TableRows,
                    isSelected = viewMode == MarketWatchViewMode.DEPTH_SPREAD,
                    onClick = { onSetViewMode(MarketWatchViewMode.DEPTH_SPREAD) },
                    testTag = "view_mode_depth"
                )
            }

            // Sort Selector Button
            Surface(
                color = TradeDarkSurfaceVariant,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.clickable { onOpenSortMenu() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Sort, contentDescription = "Sort", tint = AccentGold, modifier = Modifier.size(13.dp))
                    Text(
                        text = sortMode.label,
                        color = TextPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun ViewModeIconOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (isSelected) BullishGreen else Color.Transparent)
            .clickable { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) Color.Black else TextSecondary,
            modifier = Modifier.size(15.dp)
        )
    }
}

@Composable
private fun DetailedStockCard(
    instrument: MarketInstrument,
    sparkline: List<Double>,
    isFavorite: Boolean,
    onRowClick: () -> Unit,
    onBuyClick: () -> Unit,
    onSellClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    // Tick Flash State
    var prevLtp by remember { mutableStateOf(instrument.ltp) }
    var flashColor by remember { mutableStateOf(Color.Transparent) }
    var tickDirection by remember { mutableStateOf(0) } // 1 for up, -1 for down

    LaunchedEffect(instrument.ltp) {
        if (instrument.ltp > prevLtp) {
            flashColor = BullishGreen.copy(alpha = 0.22f)
            tickDirection = 1
            delay(350)
            flashColor = Color.Transparent
        } else if (instrument.ltp < prevLtp) {
            flashColor = BearishRed.copy(alpha = 0.22f)
            tickDirection = -1
            delay(350)
            flashColor = Color.Transparent
        }
        prevLtp = instrument.ltp
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onRowClick() }
            .testTag("stock_item_${instrument.symbol}"),
        colors = CardDefaults.cardColors(containerColor = TradeDarkSurface),
        shape = RoundedCornerShape(10.dp),
        border = if (flashColor != Color.Transparent) BorderStroke(1.dp, if (tickDirection == 1) BullishGreen else BearishRed) else null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(flashColor)
                .padding(10.dp)
        ) {
            Column {
                // Top Row: Symbol, Name, Sparkline & LTP Price
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: Favorite, Symbol, Name
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) AccentGold else TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = instrument.symbol,
                                    style = MaterialTheme.typography.titleSmall,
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
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = instrument.name,
                                color = TextSecondary,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Center: Mini Sparkline Trend Chart
                    if (sparkline.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(0.9f)
                                .height(26.dp)
                                .padding(horizontal = 4.dp)
                        ) {
                            SparklineMicroChart(
                                points = sparkline,
                                isPositive = instrument.isPositive,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Right: LTP, Change & Quick Buy/Sell
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1.5f),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                if (tickDirection != 0) {
                                    Text(
                                        text = if (tickDirection == 1) "▲" else "▼",
                                        color = if (tickDirection == 1) BullishGreen else BearishRed,
                                        fontSize = 9.sp
                                    )
                                }
                                Text(
                                    text = "₹${"%.2f".format(instrument.ltp)}",
                                    color = if (instrument.isPositive) BullishGreen else BearishRed,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Text(
                                text = "${if (instrument.isPositive) "+" else ""}${"%.2f".format(instrument.change)} (${if (instrument.isPositive) "+" else ""}${"%.2f".format(instrument.changePercent)}%)",
                                color = if (instrument.isPositive) BullishGreen else BearishRed,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        // Instant 1-tap Buy & Sell Buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Surface(
                                color = BullishGreen.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(5.dp),
                                modifier = Modifier
                                    .clickable { onBuyClick() }
                                    .testTag("buy_${instrument.symbol}")
                            ) {
                                Text(
                                    text = "B",
                                    color = BullishGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                )
                            }

                            Surface(
                                color = BearishRed.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(5.dp),
                                modifier = Modifier
                                    .clickable { onSellClick() }
                                    .testTag("sell_${instrument.symbol}")
                            ) {
                                Text(
                                    text = "S",
                                    color = BearishRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Bottom Row: Day Range Meter (Low - High) & Traded Volume
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Day Range Mini Bar
                    val range = max(0.01, instrument.high - instrument.low)
                    val progress = ((instrument.ltp - instrument.low) / range).toFloat().coerceIn(0f, 1f)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "L: ${"%.1f".format(instrument.low)}",
                            color = TextMuted,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(TradeDarkBorder)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .fillMaxHeight()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(BearishRed.copy(alpha = 0.8f), BullishGreen.copy(alpha = 0.8f))
                                        )
                                    )
                            )
                        }
                        Text(
                            text = "H: ${"%.1f".format(instrument.high)}",
                            color = TextMuted,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Traded Volume Tag
                    Text(
                        text = "Vol: ${formatVolume(instrument.volume)}",
                        color = TextSecondary,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
private fun HeatmapStockCard(
    instrument: MarketInstrument,
    sparkline: List<Double>,
    onCardClick: () -> Unit,
    onBuyClick: () -> Unit,
    onSellClick: () -> Unit
) {
    val isPositive = instrument.isPositive
    val bgColor = if (isPositive) {
        Color(0xFF0D251D)
    } else {
        Color(0xFF281114)
    }
    val borderColor = if (isPositive) BullishGreen.copy(alpha = 0.3f) else BearishRed.copy(alpha = 0.3f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
            .testTag("heatmap_card_${instrument.symbol}"),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = instrument.symbol,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Surface(
                    color = if (isPositive) Color(0x3300D09C) else Color(0x33FF4B4B),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "${if (isPositive) "+" else ""}${"%.2f".format(instrument.changePercent)}%",
                        color = if (isPositive) BullishGreen else BearishRed,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "₹${"%.2f".format(instrument.ltp)}",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(4.dp))

            if (sparkline.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                ) {
                    SparklineMicroChart(
                        points = sparkline,
                        isPositive = isPositive,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 1-tap Buy & Sell Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    color = BullishGreen,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onBuyClick() }
                ) {
                    Text(
                        text = "BUY",
                        color = Color.Black,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                Surface(
                    color = BearishRed,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSellClick() }
                ) {
                    Text(
                        text = "SELL",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DepthStockCard(
    instrument: MarketInstrument,
    onCardClick: () -> Unit,
    onBuyClick: () -> Unit,
    onSellClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
            .testTag("depth_card_${instrument.symbol}"),
        colors = CardDefaults.cardColors(containerColor = TradeDarkSurface),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, TradeDarkBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = instrument.symbol, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                    Text(text = instrument.exchange, color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "₹${"%.2f".format(instrument.ltp)}",
                        color = if (instrument.isPositive) BullishGreen else BearishRed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "${if (instrument.isPositive) "+" else ""}${"%.2f".format(instrument.changePercent)}%",
                        color = if (instrument.isPositive) BullishGreen else BearishRed,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Depth Spread Bid vs Ask preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Bid Box (Top 2 bids)
                Surface(
                    color = Color(0xFF0F1E19),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(6.dp)) {
                        Text("BID (BUYERS)", color = BullishGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("₹${"%.2f".format(instrument.ltp - 0.05)}", color = TextPrimary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Text("850 qty", color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("₹${"%.2f".format(instrument.ltp - 0.10)}", color = TextPrimary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Text("1,240 qty", color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }

                // Ask Box (Top 2 asks)
                Surface(
                    color = Color(0xFF241315),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(6.dp)) {
                        Text("ASK (SELLERS)", color = BearishRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("₹${"%.2f".format(instrument.ltp + 0.05)}", color = TextPrimary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Text("620 qty", color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("₹${"%.2f".format(instrument.ltp + 0.10)}", color = TextPrimary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Text("980 qty", color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SparklineMicroChart(
    points: List<Double>,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    if (points.size < 2) return

    val strokeColor = if (isPositive) BullishGreen else BearishRed
    val fillColor = if (isPositive) BullishGreen.copy(alpha = 0.15f) else BearishRed.copy(alpha = 0.15f)

    Canvas(modifier = modifier) {
        val minVal = points.minOrNull() ?: 0.0
        val maxVal = points.maxOrNull() ?: 1.0
        val range = max(0.0001, maxVal - minVal)

        val width = size.width
        val height = size.height
        val stepX = width / (points.size - 1)

        val path = Path()
        val fillPath = Path()

        points.forEachIndexed { index, value ->
            val x = index * stepX
            val normY = ((value - minVal) / range).toFloat()
            val y = height - (normY * height * 0.85f) - (height * 0.075f)

            if (index == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, height)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }

        fillPath.lineTo(width, height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(fillColor, Color.Transparent),
                startY = 0f,
                endY = height
            )
        )

        drawPath(
            path = path,
            color = strokeColor,
            style = Stroke(width = 1.8.dp.toPx())
        )
    }
}

@Composable
private fun AddCustomStockDialog(
    onDismiss: () -> Unit,
    onAddStock: (symbol: String, name: String, exchange: String, segment: InstrumentSegment, ltp: Double, prevClose: Double, sector: String) -> Unit
) {
    var symbol by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var exchange by remember { mutableStateOf("NSE") }
    var priceStr by remember { mutableStateOf("") }
    var sector by remember { mutableStateOf("Equities") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add Stock to Market Watch",
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = symbol,
                    onValueChange = { symbol = it.uppercase() },
                    label = { Text("Stock Symbol (e.g. ZOMATO)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Company Name (e.g. Zomato Ltd)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Base Price (₹)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sector,
                    onValueChange = { sector = it },
                    label = { Text("Sector / Industry") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = priceStr.toDoubleOrNull() ?: 150.0
                    val cleanSym = symbol.ifBlank { "CUSTOM" }
                    val cleanName = name.ifBlank { "$cleanSym India Ltd" }
                    onAddStock(cleanSym, cleanName, exchange, InstrumentSegment.EQUITY, p, p * 0.99, sector)
                },
                colors = ButtonDefaults.buttonColors(containerColor = BullishGreen)
            ) {
                Text("Add to Stream", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
        containerColor = TradeDarkSurface
    )
}

private fun formatVolume(vol: Long): String {
    return when {
        vol >= 10000000 -> "${"%.2f".format(vol / 10000000.0)} Cr"
        vol >= 100000 -> "${"%.2f".format(vol / 100000.0)} L"
        vol >= 1000 -> "${"%.1f".format(vol / 1000.0)}k"
        else -> vol.toString()
    }
}
