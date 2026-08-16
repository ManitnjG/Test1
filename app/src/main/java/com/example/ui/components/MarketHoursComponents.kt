package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.MarketSessionInfo
import com.example.data.model.MarketStatusType
import com.example.ui.theme.*

@Composable
fun MarketSessionStatusBanner(
    sessionInfo: MarketSessionInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val badgeColor = Color(sessionInfo.status.badgeColorHex)
    val bgColor = if (sessionInfo.isMarketOpen) Color(0xFF0F1F1A) else Color(0xFF221114)
    val borderColor = badgeColor.copy(alpha = 0.45f)

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("market_session_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Status Dot, Badge Label & Session description
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(badgeColor.copy(alpha = if (sessionInfo.isMarketOpen) pulseAlpha else 1.0f))
                )
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = sessionInfo.status.label,
                            color = badgeColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = if (sessionInfo.isMarketOpen) "• Live 09:15 - 15:30" else "• Next Open 09:15 AM",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                    Text(
                        text = sessionInfo.nextEventLabel,
                        color = TextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }

            // Right: Live Countdown Clock + Info Icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = TradeDarkSurfaceVariant,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Countdown",
                            tint = AccentGold,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = sessionInfo.countdownFormatted,
                            color = AccentGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Market Hours Info",
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun MarketHoursDetailDialog(
    sessionInfo: MarketSessionInfo,
    forcedStatus: MarketStatusType?,
    onSetForcedStatus: (MarketStatusType?) -> Unit,
    onDismiss: () -> Unit
) {
    val badgeColor = Color(sessionInfo.status.badgeColorHex)

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .testTag("dialog_market_hours"),
            colors = CardDefaults.cardColors(containerColor = TradeDarkSurface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, TradeDarkBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = AccentGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "NSE / BSE Market Timings",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Indian Standard Time (IST UTC+5:30)",
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Current Live Status Card
                Surface(
                    color = if (sessionInfo.isMarketOpen) Color(0xFF0C241C) else Color(0xFF2B1216),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = sessionInfo.status.label,
                                color = badgeColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = sessionInfo.currentIstTime,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = sessionInfo.sessionTitle,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = sessionInfo.sessionDescription,
                            color = TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Countdown Pill
                        Surface(
                            color = TradeDarkSurfaceVariant,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = sessionInfo.nextEventLabel,
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = sessionInfo.countdownFormatted,
                                    color = AccentGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Standard Indian Market Schedule
                Text(
                    text = "OFFICIAL TRADING SESSIONS (MON - FRI)",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(8.dp))

                ScheduleRow(
                    title = "Pre-Open Session",
                    time = "09:00 AM - 09:15 AM",
                    desc = "09:00-09:08 Order entry & modification. 09:08-09:15 Equilibrium price matching.",
                    isActive = sessionInfo.status == MarketStatusType.PRE_OPEN,
                    activeColor = Color(0xFFFFB020)
                )

                ScheduleRow(
                    title = "Normal Market Hours (Open)",
                    time = "09:15 AM - 03:30 PM",
                    desc = "Continuous trading in Equities, Indices & F&O Derivatives. Intraday square-off ~03:15 PM.",
                    isActive = sessionInfo.status == MarketStatusType.OPEN,
                    activeColor = BullishGreen
                )

                ScheduleRow(
                    title = "Closing Price Calculation",
                    time = "03:30 PM - 03:40 PM",
                    desc = "Weighted average price computed for final settlement.",
                    isActive = false,
                    activeColor = AccentCyan
                )

                ScheduleRow(
                    title = "Post-Market Session",
                    time = "03:40 PM - 04:00 PM",
                    desc = "Orders placed at the final closing price for Equities.",
                    isActive = sessionInfo.status == MarketStatusType.POST_MARKET,
                    activeColor = AccentCyan
                )

                ScheduleRow(
                    title = "After Market Orders (AMO)",
                    time = "04:00 PM - 08:59 AM",
                    desc = "Orders placed after hours are queued and executed at 09:15 AM next trading day.",
                    isActive = sessionInfo.status == MarketStatusType.CLOSED || sessionInfo.status == MarketStatusType.WEEKEND,
                    activeColor = BearishRed
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Market State Simulator / Tester Controls
                Text(
                    text = "SIMULATE SESSION (TESTING)",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SimulationButton(
                        label = "Real IST",
                        isSelected = forcedStatus == null,
                        onClick = { onSetForcedStatus(null) },
                        modifier = Modifier.weight(1f)
                    )
                    SimulationButton(
                        label = "Force Open",
                        isSelected = forcedStatus == MarketStatusType.OPEN,
                        onClick = { onSetForcedStatus(MarketStatusType.OPEN) },
                        modifier = Modifier.weight(1f)
                    )
                    SimulationButton(
                        label = "Force Closed",
                        isSelected = forcedStatus == MarketStatusType.CLOSED,
                        onClick = { onSetForcedStatus(MarketStatusType.CLOSED) },
                        modifier = Modifier.weight(1f)
                    )
                    SimulationButton(
                        label = "Pre-Open",
                        isSelected = forcedStatus == MarketStatusType.PRE_OPEN,
                        onClick = { onSetForcedStatus(MarketStatusType.PRE_OPEN) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleRow(
    title: String,
    time: String,
    desc: String,
    isActive: Boolean,
    activeColor: Color
) {
    Surface(
        color = if (isActive) activeColor.copy(alpha = 0.12f) else TradeDarkSurfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(8.dp),
        border = if (isActive) BorderStroke(1.dp, activeColor.copy(alpha = 0.5f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(activeColor)
                        )
                    }
                    Text(
                        text = title,
                        color = if (isActive) activeColor else TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = time,
                    color = if (isActive) activeColor else AccentCyan,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                color = TextSecondary,
                fontSize = 9.5.sp,
                lineHeight = 13.sp
            )
        }
    }
}

@Composable
private fun SimulationButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (isSelected) BullishGreen else TradeDarkSurfaceVariant,
        shape = RoundedCornerShape(6.dp),
        modifier = modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.Black else TextSecondary,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 6.dp)
        )
    }
}
