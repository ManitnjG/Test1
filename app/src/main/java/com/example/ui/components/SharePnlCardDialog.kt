package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AccountSummary
import com.example.data.model.Position
import com.example.ui.theme.BearishRed
import com.example.ui.theme.BullishGreen
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SharePnlCardDialog(
    position: Position? = null,
    accountSummary: AccountSummary? = null,
    onDismiss: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    val isSinglePosition = position != null
    val pnlAmount = if (isSinglePosition) position!!.mtmPnl else accountSummary?.todaysPnL ?: 0.0
    val isProfit = pnlAmount >= 0
    val pnlColor = if (isProfit) BullishGreen else BearishRed
    val returnPct = if (isSinglePosition) {
        position!!.pnlPercent
    } else {
        val cap = accountSummary?.availableBalance ?: 1000000.0
        if (cap > 0) (pnlAmount / cap) * 100 else 0.0
    }

    val title = if (isSinglePosition) position!!.symbol else "Today's Verified P&L"
    val subtitle = if (isSinglePosition) "${position!!.productType.label} • Qty: ${position.quantity}" else "Bharat Trade Terminal Pro"

    val shareText = buildString {
        appendLine("🚀 Bharat Trade Terminal - Verified Trading Report")
        appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━")
        appendLine("Asset: $title ($subtitle)")
        appendLine("P&L: ${if (isProfit) "+₹" else "-₹"}${String.format(Locale.US, "%,.2f", kotlin.math.abs(pnlAmount))} (${String.format(Locale.US, "%+.2f", returnPct)}%)")
        if (!isSinglePosition && accountSummary != null) {
            appendLine("Win Rate: ${String.format(Locale.US, "%.1f", accountSummary.winRatePercent)}%")
            appendLine("Capital: ${currencyFormatter.format(accountSummary.netWorth)}")
        }
        appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━")
        appendLine("Traded on Bharat Trade Terminal Pro ⚡")
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 12.dp,
            border = BorderStroke(1.dp, pnlColor.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = "VERIFIED PERFORMANCE",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // The Card Itself (High aesthetic shareable widget)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    pnlColor.copy(alpha = 0.18f),
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                    Color(0xFF0F172A)
                                )
                            )
                        )
                        .border(
                            BorderStroke(1.5.dp, pnlColor.copy(alpha = 0.6f)),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = title,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = subtitle,
                                    fontSize = 11.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = pnlColor.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, pnlColor.copy(alpha = 0.8f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isProfit) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                        contentDescription = null,
                                        tint = pnlColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${if (returnPct >= 0) "+" else ""}${String.format(Locale.US, "%.2f", returnPct)}%",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = pnlColor,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Large PnL Value
                        Text(
                            text = if (isProfit) "TOTAL PROFIT" else "TOTAL LOSS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF94A3B8),
                            letterSpacing = 1.5.sp
                        )

                        Text(
                            text = "${if (isProfit) "+₹" else "-₹"}${String.format(Locale.US, "%,.2f", kotlin.math.abs(pnlAmount))}",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black,
                            color = pnlColor,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Stats Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.35f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            if (isSinglePosition) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Buy Avg", fontSize = 9.sp, color = Color(0xFF94A3B8))
                                    Text(
                                        "₹${String.format(Locale.US, "%.2f", position!!.buyAvgPrice)}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("LTP", fontSize = 9.sp, color = Color(0xFF94A3B8))
                                    Text(
                                        "₹${String.format(Locale.US, "%.2f", position!!.ltp)}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Side", fontSize = 9.sp, color = Color(0xFF94A3B8))
                                    Text(
                                        position!!.side.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (position.side.name == "BUY") BullishGreen else BearishRed
                                    )
                                }
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Win Rate", fontSize = 9.sp, color = Color(0xFF94A3B8))
                                    Text(
                                        "${String.format(Locale.US, "%.1f", accountSummary?.winRatePercent ?: 0.0)}%",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BullishGreen,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Net Capital", fontSize = 9.sp, color = Color(0xFF94A3B8))
                                    Text(
                                        "₹${String.format(Locale.US, "%,.0f", accountSummary?.netWorth ?: 1000000.0)}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Trades", fontSize = 9.sp, color = Color(0xFF94A3B8))
                                    Text(
                                        "${accountSummary?.totalPredictionsCount ?: 0}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF38BDF8),
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Watermark Footer
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "BHARAT TRADE TERMINAL",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                letterSpacing = 1.sp
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(10.dp)
                                )
                                Text(
                                    text = "AI QUANT POWERED",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(shareText))
                            onShowToast("📋 Performance report copied to clipboard!")
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Text", fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, shareText)
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Share Bharat Trade PnL")
                            context.startActivity(shareIntent)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.Black
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Card", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
