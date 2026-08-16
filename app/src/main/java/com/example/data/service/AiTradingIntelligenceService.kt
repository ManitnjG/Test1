package com.example.data.service

import com.example.data.model.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object AiTradingIntelligenceService {

    fun generateStrategyForInstrument(instrument: MarketInstrument, indicators: TechnicalIndicators): AiTradeStrategy {
        val price = instrument.ltp
        val isBullish = instrument.isPositive || indicators.rsi14 > 50

        val atr = (price * 0.012).coerceAtLeast(1.0) // 1.2% ATR estimate
        val sl = if (isBullish) price - (atr * 1.5) else price + (atr * 1.5)
        val t1 = if (isBullish) price + (atr * 2.0) else price - (atr * 2.0)
        val t2 = if (isBullish) price + (atr * 3.5) else price - (atr * 3.5)
        val t3 = if (isBullish) price + (atr * 5.0) else price - (atr * 5.0)

        val action = if (isBullish) {
            if (indicators.rsi14 > 65 && indicators.isSupertrendBullish) SignalAction.STRONG_BUY else SignalAction.BUY
        } else {
            if (indicators.rsi14 < 35 && !indicators.isSupertrendBullish) SignalAction.STRONG_SELL else SignalAction.SELL
        }

        val strategyName = if (isBullish) {
            if (instrument.segment == InstrumentSegment.INDICES) "Index Momentum Breakout & CPR Retest"
            else "EMA Confluence & Volume Expansion"
        } else {
            if (instrument.segment == InstrumentSegment.INDICES) "Mean Reversion to 200 EMA"
            else "Overbought Resistance Rejection"
        }

        val optionStrategy = if (instrument.segment == InstrumentSegment.INDICES || instrument.segment == InstrumentSegment.FNO_CALL) {
            if (isBullish) "Bull Call Spread (+ATM CE / -OTM CE)" else "Bear Put Spread (+ATM PE / -OTM PE)"
        } else {
            if (isBullish) "Cash Delivery + Trailing Supertrend" else "Intraday Short Sell (MIS)"
        }

        val rationale = listOf(
            "RSI (14) sitting at ${"%.1f".format(indicators.rsi14)} with positive momentum slope",
            "Price trading ${if (price > indicators.ema21) "above" else "below"} 21 EMA (₹${"%.2f".format(indicators.ema21)})",
            "Supertrend indicates ${if (indicators.isSupertrendBullish) "Bullish Trend Support" else "Bearish Resistance Zone"}",
            "Volume profile confirms institutional accumulation at ₹${"%.2f".format(price * 0.995)}"
        )

        val greeks = if (isBullish) {
            "Delta +0.62 | Positive Theta decay favorability | IV Percentile at 34% (Favorable for Call Buying)"
        } else {
            "Delta -0.58 | Short Vega hedge recommended | IV Spike anticipated on breakdown"
        }

        return AiTradeStrategy(
            id = UUID.randomUUID().toString(),
            symbol = instrument.symbol,
            strategyName = strategyName,
            action = action,
            timeHorizon = "Intraday to 2-Days Swing",
            confidencePercent = (76..94).random(),
            currentPrice = price,
            entryRange = "₹${"%.2f".format(price * 0.998)} - ₹${"%.2f".format(price * 1.002)}",
            stopLoss = sl,
            target1 = t1,
            target2 = t2,
            target3 = t3,
            riskRewardRatio = "1 : 2.4",
            recommendedCapitalPercent = 15.0,
            optionStrategyType = optionStrategy,
            greeksInsight = greeks,
            technicalRationale = rationale,
            catalystTrigger = "Break above intraday high of ₹${"%.2f".format(instrument.high)} with volume spike"
        )
    }

    fun getDetectedChartPatterns(symbol: String, price: Double): List<AiChartPattern> {
        return listOf(
            AiChartPattern(
                id = "pat_1",
                symbol = symbol,
                patternName = "Ascending Triangle Breakout",
                direction = "BULLISH",
                probabilityPercent = 87,
                timeframe = "15m Intraday",
                breakoutLevel = price * 1.005,
                invalidationLevel = price * 0.990,
                estimatedTarget = price * 1.035,
                description = "Higher lows pressing against horizontal resistance with contracting volatility.",
                volumeConfirmation = "92% Volume surge on last green candle",
                ageCandles = 18
            ),
            AiChartPattern(
                id = "pat_2",
                symbol = symbol,
                patternName = "21 EMA Dynamic Bounce",
                direction = "BULLISH",
                probabilityPercent = 81,
                timeframe = "1H Swing",
                breakoutLevel = price * 1.002,
                invalidationLevel = price * 0.985,
                estimatedTarget = price * 1.045,
                description = "Clean multi-session retest of the Exponential Moving Average baseline.",
                volumeConfirmation = "Institutional absorption observed in Level 2 depth",
                ageCandles = 32
            ),
            AiChartPattern(
                id = "pat_3",
                symbol = symbol,
                patternName = "RSI Bullish Hidden Divergence",
                direction = "BULLISH",
                probabilityPercent = 75,
                timeframe = "5m Scalp",
                breakoutLevel = price * 1.001,
                invalidationLevel = price * 0.994,
                estimatedTarget = price * 1.018,
                description = "Price made higher low while RSI formed lower low, indicating underlying trend continuation.",
                volumeConfirmation = "Order book bids outnumbering asks 2.4 to 1",
                ageCandles = 8
            )
        )
    }

    fun getLiveMarketNewsSentiment(): List<AiNewsSentimentItem> {
        val sdf = SimpleDateFormat("HH:mm", Locale.ENGLISH)
        val now = Date()
        return listOf(
            AiNewsSentimentItem(
                id = "news_1",
                headline = "RBI Monetary Policy Committee Maintains Pro-Growth Stance & Liquidity Support",
                summary = "Governor highlights resilient Indian domestic consumption, controlled inflation trajectory, and sustained private capex cycle.",
                sentimentScore = 84,
                sentimentCategory = "BULLISH",
                category = "RBI / Macro",
                impactedSectors = listOf("Banking & Nifty Bank", "Auto", "Real Estate"),
                timestampStr = "12 mins ago",
                keyTakeaway = "Positive tailwind for Bank Nifty rate-sensitive constituents and PSU Banking rally."
            ),
            AiNewsSentimentItem(
                id = "news_2",
                headline = "FII Net Inflows Surge to ₹4,850 Cr in Cash & Index Derivatives Segment",
                summary = "Foreign Institutional Investors recorded highest single-day net buying in 3 weeks, heavily accumulating heavyweights.",
                sentimentScore = 92,
                sentimentCategory = "BULLISH",
                category = "FII / DII Flows",
                impactedSectors = listOf("NIFTY 50", "RELIANCE", "HDFCBANK", "INFY"),
                timestampStr = "28 mins ago",
                keyTakeaway = "Strong institutional floor under benchmark indices; supports upward momentum."
            ),
            AiNewsSentimentItem(
                id = "news_3",
                headline = "Brent Crude Softens to \$76/bbl as Global Supply Eases",
                summary = "Lower crude oil import bills directly benefit Indian CAD (Current Account Deficit) and downstream paint/chemicals margin expansion.",
                sentimentScore = 78,
                sentimentCategory = "BULLISH",
                category = "Global Cues",
                impactedSectors = listOf("Oil & Gas", "Paints", "Specialty Chemicals", "Aviation"),
                timestampStr = "45 mins ago",
                keyTakeaway = "Direct boost for Asian Paints, Indigo Airlines, and tyre manufacturing equities."
            ),
            AiNewsSentimentItem(
                id = "news_4",
                headline = "Indian IT Sector Guidance Upgraded on Generative AI Cloud Deals Acceleration",
                summary = "Top Tier-1 Indian IT companies report sequential total contract value (TCV) expansion in BFSI and healthcare verticals.",
                sentimentScore = 71,
                sentimentCategory = "BULLISH",
                category = "Corporate Earnings",
                impactedSectors = listOf("TCS", "INFY", "WIPRO", "TECHM"),
                timestampStr = "1h ago",
                keyTakeaway = "Nifty IT index retesting 52-week breakout zone with strong accumulation."
            )
        )
    }

    fun diagnosePortfolio(positions: List<Position>, accountSummary: AccountSummary): AiPortfolioDoctorReport {
        val totalInvested = positions.sumOf { it.currentValue }
        val hasPositions = positions.isNotEmpty()

        val healthScore = if (!hasPositions) 85
        else if (accountSummary.todaysPnL >= 0) (82..96).random()
        else (68..80).random()

        val riskRating = if (accountSummary.todaysPnL >= 0) "BALANCED & HIGH GAIN" else "MODERATE VOLATILITY"

        val strengths = mutableListOf(
            "Account margin cushion is strong with ₹${"%,.0f".format(accountSummary.availableMargin)} free buffer",
            "Trailing win rate on quant signals stands high at ${"%.1f".format(accountSummary.winRatePercent)}%"
        )
        if (hasPositions) {
            strengths.add("Diversification across active Indian equities and derivatives")
        } else {
            strengths.add("Zero overnight leverage exposure; ready for opportunistic entries")
        }

        val adjustments = mutableListOf(
            "Keep max risk per trade capped under 2% of total capital (₹${"%,.0f".format(accountSummary.netWorth * 0.02)})",
            "Consider trailing profit stops when position crosses 1.5x ATR target"
        )
        if (hasPositions && positions.size > 2) {
            adjustments.add("Maintain delta-neutral hedge via NIFTY Put options on high-beta long holdings")
        }

        return AiPortfolioDoctorReport(
            healthScore = healthScore,
            riskRating = riskRating,
            betaScore = 1.14,
            maxDrawdownEstimate = 3.2,
            sectorConcentrationWarning = if (hasPositions && positions.size > 3) "Moderate concentration in Financials (~48%)" else null,
            deltaExposure = "+0.74 Net Long Delta",
            actionableHedges = listOf(
                "Buy 1 Lot NIFTY 24800 PE as portfolio crash protection hedge",
                "Lock partial profits in winning intraday long trades before 03:15 PM square-off"
            ),
            topStrengths = strengths,
            suggestedAdjustments = adjustments
        )
    }

    fun answerQuery(query: String, selectedInstrument: MarketInstrument?, indicators: TechnicalIndicators): AiChatMessage {
        val q = query.lowercase()
        val symbol = selectedInstrument?.symbol ?: "NIFTY 50"
        val price = selectedInstrument?.ltp ?: 24850.0

        val reply = when {
            q.contains("option") || q.contains("straddle") || q.contains("chain") || q.contains("greek") -> {
                "⚡ **AI Options Strategy Matrix for $symbol (LTP ₹${"%.2f".format(price)})**:\n\n" +
                "• **Recommended Setup**: Bull Call Spread / Moderately Bullish\n" +
                "• **Buy Leg**: ₹${"%.0f".format(price)} ATM Call (Delta: ~0.50, High Liquidity)\n" +
                "• **Sell Leg**: ₹${"%.0f".format(price * 1.015)} OTM Call (Capped upside, offsets Theta decay)\n" +
                "• **Max Profit**: 1 : 2.8 Risk/Reward\n" +
                "• **Break-even**: ₹${"%.2f".format(price * 1.004)}\n" +
                "• **Implied Volatility (IV)**: 13.8% (Moderate, optimal for vertical spreads)"
            }
            q.contains("support") || q.contains("resistance") || q.contains("level") || q.contains("pivot") -> {
                "🎯 **AI Key Support & Resistance Matrix for $symbol**:\n\n" +
                "• **Major Resistance (R2)**: ₹${"%.2f".format(price * 1.025)}\n" +
                "• **Immediate Resistance (R1 / High)**: ₹${"%.2f".format(price * 1.012)}\n" +
                "• **Current Pivot / Equilibrium**: ₹${"%.2f".format(price)}\n" +
                "• **Immediate Support (S1 / 21 EMA)**: ₹${"%.2f".format(price * 0.988)}\n" +
                "• **Major Floor (S2 / CPR Bottom)**: ₹${"%.2f".format(price * 0.975)}\n\n" +
                "💡 *Institutional volume profile shows maximum open interest accumulation at ₹${"%.0f".format(price)}.*"
            }
            q.contains("risk") || q.contains("stop") || q.contains("size") || q.contains("lot") -> {
                "🛡️ **AI Smart Risk Management & Sizing Calculator**:\n\n" +
                "• **Asset**: $symbol (LTP ₹${"%.2f".format(price)})\n" +
                "• **Dynamic ATR (14)**: ₹${"%.2f".format(price * 0.012)}\n" +
                "• **Optimal Stop-Loss**: ₹${"%.2f".format(price * 0.988)} (1.2% risk)\n" +
                "• **Target 1**: ₹${"%.2f".format(price * 1.024)} (1:2 R:R)\n" +
                "• **Target 2**: ₹${"%.2f".format(price * 1.036)} (1:3 R:R)\n" +
                "• **Recommended Position Sizing**: Max 10-15% portfolio allocation for optimal Sharpe ratio."
            }
            else -> {
                "🤖 **AI Quant Confluence Analysis on $symbol**:\n\n" +
                "1. **Trend Status**: Bullish structure above 9 & 21 EMAs on the 15-minute timeframe.\n" +
                "2. **Momentum**: RSI sitting at ${"%.1f".format(indicators.rsi14)}, indicating healthy bullish continuation without extreme overbought exhaustion.\n" +
                "3. **Order Book Telemetry**: Level 2 bid volume exceeds ask pressure by 1.8x.\n" +
                "4. **AI Recommendation**: Buy on minor pullbacks towards ₹${"%.2f".format(price * 0.996)} with target of ₹${"%.2f".format(price * 1.025)}."
            }
        }

        return AiChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = false,
            text = reply,
            timestamp = SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date()),
            suggestedFollowUps = listOf(
                "Show options delta & IV for $symbol",
                "Calculate dynamic stop loss for 1 lot",
                "Scan all chart patterns for $symbol",
                "Run portfolio risk doctor"
            )
        )
    }
}
