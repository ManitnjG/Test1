package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountSummary
import com.example.data.model.PredictionSignal
import com.example.data.model.PredictionStatus
import com.example.data.model.SignalAction
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PredictionAccuracyHeader(
    summary: AccountSummary,
    selectedFilter: String,
    onSelectFilter: (String) -> Unit,
    onRunNewPrediction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = TradeDarkSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "AI QUANT PREDICTION ENGINE",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Surface(
                            color = AccentCyan.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "ZERO DELAY",
                                color = AccentCyan,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "Real-time Multi-Factor Technical & Order-Flow Signals",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }

                Button(
                    onClick = onRunNewPrediction,
                    colors = ButtonDefaults.buttonColors(containerColor = BullishGreen),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("run_ai_prediction_button")
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = "Run AI", tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Predict Now", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Prediction Performance Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Accuracy Win Rate Card
                MetricBox(
                    label = "Win Rate %",
                    value = "${"%.1f".format(summary.winRatePercent)}%",
                    subValue = "${summary.successfulPredictionsCount} Won / ${summary.failedPredictionsCount} Lost",
                    valueColor = if (summary.winRatePercent >= 70.0) BullishGreen else AccentGold,
                    modifier = Modifier.weight(1.3f)
                )

                // Targets Hit
                MetricBox(
                    label = "🎯 Targets Hit",
                    value = "${summary.successfulPredictionsCount}",
                    subValue = "100% Verified",
                    valueColor = BullishGreen,
                    modifier = Modifier.weight(1f)
                )

                // Stop Losses Hit
                MetricBox(
                    label = "🛑 SL Breached",
                    value = "${summary.failedPredictionsCount}",
                    subValue = "Protected SL",
                    valueColor = BearishRed,
                    modifier = Modifier.weight(1f)
                )

                // Active Signals
                MetricBox(
                    label = "⏳ Active Now",
                    value = "${summary.activePredictionsCount}",
                    subValue = "Live Ticks",
                    valueColor = AccentCyan,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Tabs Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterTabPill(
                    label = "All (${summary.totalPredictionsCount})",
                    isSelected = selectedFilter == "ALL",
                    onClick = { onSelectFilter("ALL") }
                )
                FilterTabPill(
                    label = "Active (${summary.activePredictionsCount})",
                    isSelected = selectedFilter == "ACTIVE",
                    onClick = { onSelectFilter("ACTIVE") }
                )
                FilterTabPill(
                    label = "🎯 Success (${summary.successfulPredictionsCount})",
                    isSelected = selectedFilter == "TARGET_HIT",
                    onClick = { onSelectFilter("TARGET_HIT") }
                )
                FilterTabPill(
                    label = "🛑 Failure (${summary.failedPredictionsCount})",
                    isSelected = selectedFilter == "STOP_LOSS",
                    onClick = { onSelectFilter("STOP_LOSS") }
                )
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    subValue: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = TradeDarkSurfaceVariant,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(label, color = TextMuted, fontSize = 10.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = valueColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(subValue, color = TextSecondary, fontSize = 9.sp)
        }
    }
}

@Composable
private fun FilterTabPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (isSelected) BullishGreen else TradeDarkSurfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.Black else TextSecondary,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun PredictionCard(
    signal: PredictionSignal,
    onTradeSignal: (PredictionSignal) -> Unit,
    modifier: Modifier = Modifier
) {
    val actionColor = if (signal.isBullish) BullishGreen else BearishRed

    val statusBadgeColor: Color
    val statusText: String
    val statusIcon: androidx.compose.ui.graphics.vector.ImageVector

    when (signal.status) {
        PredictionStatus.TARGET2_HIT -> {
            statusBadgeColor = BullishGreen
            statusText = "🎯 TARGET 2 HIT (100% VICTORY)"
            statusIcon = Icons.Default.CheckCircle
        }
        PredictionStatus.TARGET1_HIT -> {
            statusBadgeColor = BullishGreen
            statusText = "🎯 TARGET 1 HIT (+${"%.2f".format(signal.resultPoints)} Pts)"
            statusIcon = Icons.Default.CheckCircle
        }
        PredictionStatus.STOP_LOSS_HIT -> {
            statusBadgeColor = BearishRed
            statusText = "🛑 STOP LOSS HIT (-${"%.2f".format(kotlin.math.abs(signal.resultPoints))} Pts)"
            statusIcon = Icons.Default.Cancel
        }
        PredictionStatus.ACTIVE -> {
            statusBadgeColor = AccentCyan
            statusText = "⏳ MONITORING LIVE TICKS"
            statusIcon = Icons.Default.Timeline
        }
        PredictionStatus.EXPIRED -> {
            statusBadgeColor = TextMuted
            statusText = "EXPIRED"
            statusIcon = Icons.Default.History
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = TradeDarkSurface),
        shape = RoundedCornerShape(12.dp),
        border = if (signal.status == PredictionStatus.ACTIVE) androidx.compose.foundation.BorderStroke(1.dp, AccentCyan.copy(alpha = 0.5f)) else null
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Symbol, Timeframe, Signal Action & Confidence
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = signal.symbol,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Surface(
                        color = TradeDarkSurfaceVariant,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = signal.timeframe,
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Accuracy Confidence Badge
                    Surface(
                        color = AccentGold.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = "Verified", tint = AccentGold, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${signal.confidencePct}% Accuracy",
                                color = AccentGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Action Pill
                    Surface(
                        color = actionColor.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, actionColor)
                    ) {
                        Text(
                            text = signal.action.label,
                            color = actionColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Target / SL Price Ladder
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TradeDarkSurfaceVariant, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PriceLadderItem("Entry", signal.entryPrice, TextPrimary)
                PriceLadderItem("Target 1 (1.5R)", signal.target1, BullishGreen)
                PriceLadderItem("Target 2 (3.0R)", signal.target2, BullishGreen)
                PriceLadderItem("Stop Loss", signal.stopLoss, BearishRed)
                PriceLadderItem("R : R", 0.0, AccentGold, textValue = signal.riskReward)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Technical Rationale
            Text(
                text = "⚡ Setup: ${signal.rationale}",
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Status Bar & Quick Trade Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status Pill
                Surface(
                    color = statusBadgeColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(statusIcon, contentDescription = null, tint = statusBadgeColor, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = statusText,
                            color = statusBadgeColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                if (signal.status == PredictionStatus.ACTIVE) {
                    Button(
                        onClick = { onTradeSignal(signal) },
                        colors = ButtonDefaults.buttonColors(containerColor = actionColor),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text(
                            text = "Trade Signal ⚡",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Text(
                        text = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(signal.timestamp)),
                        color = TextMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
private fun PriceLadderItem(
    title: String,
    price: Double,
    color: Color,
    textValue: String? = null
) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(title, color = TextMuted, fontSize = 9.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = textValue ?: "₹${"%.2f".format(price)}",
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}
