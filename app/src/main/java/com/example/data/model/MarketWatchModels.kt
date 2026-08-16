package com.example.data.model

enum class DataFeedMode(val label: String, val intervalMs: Long, val isWebSocket: Boolean) {
    WEBSOCKET_STREAM("WebSocket Live (250ms)", 250L, true),
    POLLING_500MS("Polling (500ms)", 500L, false),
    POLLING_1S("Polling (1.0s)", 1000L, false),
    POLLING_3S("Polling (3.0s)", 3000L, false),
    POLLING_5S("Polling (5.0s)", 5000L, false),
    PAUSED("Feed Paused", 0L, false)
}

enum class MarketWatchViewMode(val label: String) {
    DETAILED_LIST("List View"),
    HEATMAP_GRID("Heatmap Grid"),
    DEPTH_SPREAD("Depth Spread")
}

enum class MarketWatchSortMode(val label: String) {
    DEFAULT("Default"),
    SYMBOL_ASC("Symbol (A-Z)"),
    LTP_DESC("Price (High to Low)"),
    LTP_ASC("Price (Low to High)"),
    GAINERS_FIRST("Top Gainers %"),
    LOSERS_FIRST("Top Losers %"),
    VOLUME_DESC("Most Active (Volume)")
}

data class MarketFeedStatus(
    val feedMode: DataFeedMode = DataFeedMode.WEBSOCKET_STREAM,
    val isConnected: Boolean = true,
    val totalTicksReceived: Long = 0L,
    val latencyMs: Int = 12,
    val lastTickTimeFormatted: String = "--:--:--",
    val isPolling: Boolean = false,
    val pollCountdownProgress: Float = 1.0f
)

data class SparklinePoint(
    val value: Double,
    val timestamp: Long
)
