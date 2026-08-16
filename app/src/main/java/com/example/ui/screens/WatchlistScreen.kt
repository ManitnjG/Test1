package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.data.model.*
import com.example.ui.components.MarketWatchComponent
import com.example.ui.viewmodel.WatchlistCategory

@Composable
fun WatchlistScreen(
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
    MarketWatchComponent(
        instruments = instruments,
        feedStatus = feedStatus,
        sparklineData = sparklineData,
        sessionInfo = sessionInfo,
        forcedStatus = forcedStatus,
        onSetForcedStatus = onSetForcedStatus,
        selectedCategory = selectedCategory,
        searchQuery = searchQuery,
        viewMode = viewMode,
        sortMode = sortMode,
        favoriteSymbols = favoriteSymbols,
        onSelectCategory = onSelectCategory,
        onSearchQueryChange = onSearchQueryChange,
        onSelectInstrument = onSelectInstrument,
        onQuickTrade = onQuickTrade,
        onToggleFavorite = onToggleFavorite,
        onSetFeedMode = onSetFeedMode,
        onPollNow = onPollNow,
        onSetViewMode = onSetViewMode,
        onSetSortMode = onSetSortMode,
        onAddCustomStock = onAddCustomStock,
        modifier = modifier
    )
}
