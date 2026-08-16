package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class MarketStatusType(val label: String, val badgeColorHex: Long) {
    OPEN("MARKET OPEN", 0xFF00D09C),
    PRE_OPEN("PRE-MARKET", 0xFFFFB020),
    POST_MARKET("POST-MARKET", 0xFF38BDF8),
    CLOSED("MARKET CLOSED", 0xFFFF4B4B),
    WEEKEND("WEEKEND CLOSED", 0xFFFF4B4B)
}

data class MarketSessionInfo(
    val status: MarketStatusType,
    val isMarketOpen: Boolean,
    val currentIstTime: String,
    val currentIstDate: String,
    val sessionTitle: String,
    val sessionDescription: String,
    val openTimeStr: String = "09:15 AM IST",
    val closeTimeStr: String = "03:30 PM IST",
    val preOpenTimeStr: String = "09:00 AM - 09:15 AM IST",
    val postMarketTimeStr: String = "03:40 PM - 04:00 PM IST",
    val nextEventLabel: String,
    val countdownFormatted: String,
    val remainingSeconds: Long
)

object MarketHoursManager {
    private val IST_TIMEZONE = TimeZone.getTimeZone("Asia/Kolkata")

    fun getCurrentSessionInfo(forcedStatus: MarketStatusType? = null): MarketSessionInfo {
        val nowCal = Calendar.getInstance(IST_TIMEZONE)
        val dayOfWeek = nowCal.get(Calendar.DAY_OF_WEEK)
        val hour = nowCal.get(Calendar.HOUR_OF_DAY)
        val minute = nowCal.get(Calendar.MINUTE)
        val second = nowCal.get(Calendar.SECOND)

        val timeFormat = SimpleDateFormat("HH:mm:ss 'IST'", Locale.ENGLISH).apply {
            timeZone = IST_TIMEZONE
        }
        val dateFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.ENGLISH).apply {
            timeZone = IST_TIMEZONE
        }
        val currentIstTime = timeFormat.format(nowCal.time)
        val currentIstDate = dateFormat.format(nowCal.time)

        val minuteOfDay = hour * 60 + minute
        val secondOfDay = minuteOfDay * 60 + second

        // Regular trading hours in seconds from midnight:
        // 09:00 AM = 9 * 3600 = 32400
        // 09:15 AM = 9 * 3600 + 15 * 60 = 33300
        // 15:30 PM = 15 * 3600 + 30 * 60 = 55800
        // 15:40 PM = 15 * 3600 + 40 * 60 = 56400
        // 16:00 PM = 16 * 3600 = 57600

        val actualStatus: MarketStatusType = when {
            dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY -> MarketStatusType.WEEKEND
            secondOfDay in 32400 until 33300 -> MarketStatusType.PRE_OPEN
            secondOfDay in 33300 until 55800 -> MarketStatusType.OPEN
            secondOfDay in 56400 until 57600 -> MarketStatusType.POST_MARKET
            else -> MarketStatusType.CLOSED
        }

        val effectiveStatus = forcedStatus ?: actualStatus

        var nextEventLabel = ""
        var remainingSecs = 0L

        when (effectiveStatus) {
            MarketStatusType.OPEN -> {
                val closeSec = 55800L
                remainingSecs = if (secondOfDay < closeSec) (closeSec - secondOfDay) else 14400L
                nextEventLabel = "Market Closes at 03:30 PM"
            }
            MarketStatusType.PRE_OPEN -> {
                val openSec = 33300L
                remainingSecs = if (secondOfDay < openSec) (openSec - secondOfDay) else 600L
                nextEventLabel = "Normal Trading starts at 09:15 AM"
            }
            MarketStatusType.POST_MARKET -> {
                val endPostSec = 57600L
                remainingSecs = if (secondOfDay < endPostSec) (endPostSec - secondOfDay) else 1200L
                nextEventLabel = "Post-market closes at 04:00 PM"
            }
            MarketStatusType.CLOSED, MarketStatusType.WEEKEND -> {
                // Calculate time until next market open (09:15 AM)
                var daysToAdd = 0
                if (dayOfWeek == Calendar.FRIDAY && secondOfDay >= 55800) {
                    daysToAdd = 3 // Monday
                } else if (dayOfWeek == Calendar.SATURDAY) {
                    daysToAdd = 2 // Monday
                } else if (dayOfWeek == Calendar.SUNDAY) {
                    daysToAdd = 1 // Monday
                } else if (secondOfDay >= 55800) {
                    daysToAdd = 1 // Tomorrow
                }

                val nextOpenCal = Calendar.getInstance(IST_TIMEZONE).apply {
                    add(Calendar.DAY_OF_YEAR, daysToAdd)
                    set(Calendar.HOUR_OF_DAY, 9)
                    set(Calendar.MINUTE, 15)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                val diffMs = nextOpenCal.timeInMillis - nowCal.timeInMillis
                remainingSecs = (diffMs / 1000).coerceAtLeast(3600L)
                nextEventLabel = if (daysToAdd == 0) "Opens today at 09:15 AM IST"
                else if (daysToAdd == 1) "Opens Tomorrow at 09:15 AM IST"
                else "Opens Monday at 09:15 AM IST"
            }
        }

        val hours = remainingSecs / 3600
        val mins = (remainingSecs % 3600) / 60
        val secs = remainingSecs % 60
        val countdownFormatted = if (hours > 0) {
            String.format("%02dh %02dm %02ds", hours, mins, secs)
        } else {
            String.format("%02dm %02ds", mins, secs)
        }

        val sessionTitle = when (effectiveStatus) {
            MarketStatusType.OPEN -> "Regular Trading Session Active"
            MarketStatusType.PRE_OPEN -> "Pre-Market Order Collection"
            MarketStatusType.POST_MARKET -> "Post-Market Closing Session"
            MarketStatusType.CLOSED -> "Market Closed (After Hours)"
            MarketStatusType.WEEKEND -> "Weekend Trading Holiday"
        }

        val sessionDesc = when (effectiveStatus) {
            MarketStatusType.OPEN -> "NSE/BSE equity & derivative orders are executing live. Intraday auto square-off at 03:15 PM."
            MarketStatusType.PRE_OPEN -> "Pre-open order discovery session (09:00 - 09:08 order entry, 09:08 - 09:15 price equilibrium matching)."
            MarketStatusType.POST_MARKET -> "Post-market session for trades at closing benchmark price (03:40 - 04:00 PM)."
            MarketStatusType.CLOSED -> "Trading is closed. Orders placed now will be queued as AMO (After Market Orders) for next trading session."
            MarketStatusType.WEEKEND -> "Markets are closed for the weekend. Normal trading resumes Monday at 09:15 AM IST."
        }

        return MarketSessionInfo(
            status = effectiveStatus,
            isMarketOpen = effectiveStatus == MarketStatusType.OPEN || effectiveStatus == MarketStatusType.PRE_OPEN,
            currentIstTime = currentIstTime,
            currentIstDate = currentIstDate,
            sessionTitle = sessionTitle,
            sessionDescription = sessionDesc,
            nextEventLabel = nextEventLabel,
            countdownFormatted = countdownFormatted,
            remainingSeconds = remainingSecs
        )
    }
}
