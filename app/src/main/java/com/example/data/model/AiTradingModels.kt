package com.example.data.model

enum class AppThemeMode(
    val title: String,
    val subtitle: String,
    val isDark: Boolean,
    val primaryHex: Long,
    val backgroundHex: Long,
    val surfaceHex: Long,
    val borderHex: Long
) {
    MIDNIGHT_TERMINAL(
        title = "Midnight Pro",
        subtitle = "Standard NSE Pro Terminal",
        isDark = true,
        primaryHex = 0xFF00D09C,
        backgroundHex = 0xFF090D16,
        surfaceHex = 0xFF111726,
        borderHex = 0xFF26324D
    ),
    OLED_MATRIX(
        title = "OLED Matrix",
        subtitle = "Pure Pitch Black & Neon High Contrast",
        isDark = true,
        primaryHex = 0xFF00FF66,
        backgroundHex = 0xFF000000,
        surfaceHex = 0xFF0A0A0A,
        borderHex = 0xFF1F2937
    ),
    BLOOMBERG_AMBER(
        title = "Bloomberg Amber",
        subtitle = "Classic Financial Terminal Workstation",
        isDark = true,
        primaryHex = 0xFFFFB000,
        backgroundHex = 0xFF0D1117,
        surfaceHex = 0xFF161B22,
        borderHex = 0xFF30363D
    ),
    CYBERPUNK_NEON(
        title = "Cyberpunk Neon",
        subtitle = "Vivid Electric Cyan & Ultraviolet",
        isDark = true,
        primaryHex = 0xFF00F0FF,
        backgroundHex = 0xFF0B0819,
        surfaceHex = 0xFF15102A,
        borderHex = 0xFF3B2A68
    ),
    EMERALD_TRADER(
        title = "Emerald Vault",
        subtitle = "Deep Forest Pine & Mint Green",
        isDark = true,
        primaryHex = 0xFF10B981,
        backgroundHex = 0xFF04130E,
        surfaceHex = 0xFF0A221A,
        borderHex = 0xFF164E3D
    ),
    CLEAN_LIGHT(
        title = "Clean Matrix Light",
        subtitle = "Ultra Sharp Crisp Light Mode",
        isDark = false,
        primaryHex = 0xFF059669,
        backgroundHex = 0xFFF8FAFC,
        surfaceHex = 0xFFFFFFFF,
        borderHex = 0xFFE2E8F0
    )
}

data class AiTradeStrategy(
    val id: String,
    val symbol: String,
    val strategyName: String,
    val action: SignalAction,
    val timeHorizon: String, // "Intraday (15m)", "Swing (1-3 Days)", "Positional"
    val confidencePercent: Int,
    val currentPrice: Double,
    val entryRange: String,
    val stopLoss: Double,
    val target1: Double,
    val target2: Double,
    val target3: Double,
    val riskRewardRatio: String,
    val recommendedCapitalPercent: Double,
    val optionStrategyType: String, // "Bull Call Spread", "Iron Condor", "Long Straddle", "Cash Equity"
    val greeksInsight: String,
    val technicalRationale: List<String>,
    val catalystTrigger: String
)

data class AiChartPattern(
    val id: String,
    val symbol: String,
    val patternName: String,
    val direction: String, // "BULLISH", "BEARISH", "NEUTRAL"
    val probabilityPercent: Int,
    val timeframe: String,
    val breakoutLevel: Double,
    val invalidationLevel: Double,
    val estimatedTarget: Double,
    val description: String,
    val volumeConfirmation: String,
    val ageCandles: Int
)

data class AiNewsSentimentItem(
    val id: String,
    val headline: String,
    val summary: String,
    val sentimentScore: Int, // -100 to +100
    val sentimentCategory: String, // "BULLISH", "BEARISH", "NEUTRAL"
    val category: String, // "RBI / Macro", "Corporate Earnings", "FII / DII Flows", "Global Cues"
    val impactedSectors: List<String>,
    val timestampStr: String,
    val keyTakeaway: String
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestamp: String,
    val structuredStrategy: AiTradeStrategy? = null,
    val suggestedFollowUps: List<String> = emptyList()
)

data class AiPortfolioDoctorReport(
    val healthScore: Int, // 0 to 100
    val riskRating: String, // "LOW RISK", "MODERATE RISK", "HIGH VOLATILITY", "OVEREXPOSED"
    val betaScore: Double,
    val maxDrawdownEstimate: Double,
    val sectorConcentrationWarning: String?,
    val deltaExposure: String,
    val actionableHedges: List<String>,
    val topStrengths: List<String>,
    val suggestedAdjustments: List<String>
)
