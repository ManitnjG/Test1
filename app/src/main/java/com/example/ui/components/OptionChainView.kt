package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.OptionChainData
import com.example.data.model.OptionStrike
import com.example.data.model.OrderSide
import com.example.ui.theme.*

@Composable
fun OptionChainView(
    data: OptionChainData?,
    onTradeOption: (strike: Double, type: String, side: OrderSide, ltp: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    if (data == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(TradeDarkSurface),
            contentAlignment = Alignment.Center
        ) {
            Text("Select an F&O instrument to view Option Chain", color = TextSecondary)
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TradeDarkBackground)
            .padding(8.dp)
    ) {
        // Option Chain Header Analytics Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = TradeDarkSurface),
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${data.underlyingSymbol} OPTION CHAIN",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Spot: ₹${"%.2f".format(data.underlyingPrice)}",
                        color = AccentCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("PCR (Put/Call)", color = TextMuted, fontSize = 10.sp)
                        Text(
                            text = "%.2f".format(data.pcr),
                            color = if (data.pcr >= 1.0) BullishGreen else BearishRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = if (data.pcr >= 1.2) "Bullish" else if (data.pcr <= 0.8) "Bearish" else "Neutral",
                            color = if (data.pcr >= 1.2) BullishGreen else if (data.pcr <= 0.8) BearishRed else AccentGold,
                            fontSize = 9.sp
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("Max Pain", color = TextMuted, fontSize = 10.sp)
                        Text(
                            text = "₹${"%.0f".format(data.maxPain)}",
                            color = AccentGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text("Expiry Strike", color = TextMuted, fontSize = 9.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Column Titles Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TradeDarkSurfaceVariant, RoundedCornerShape(6.dp))
                .padding(vertical = 6.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // CALLS (CE)
            Text("CALLS (CE)", color = BullishGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.8f), textAlign = TextAlign.Center)
            Text("OI (L)", color = TextMuted, fontSize = 9.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.End, fontFamily = FontFamily.Monospace)
            Text("LTP", color = TextPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.1f), textAlign = TextAlign.End, fontFamily = FontFamily.Monospace)

            // STRIKE
            Text("STRIKE", color = AccentGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f), textAlign = TextAlign.Center, fontFamily = FontFamily.Monospace)

            // PUTS (PE)
            Text("LTP", color = TextPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.1f), textAlign = TextAlign.Start, fontFamily = FontFamily.Monospace)
            Text("OI (L)", color = TextMuted, fontSize = 9.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Start, fontFamily = FontFamily.Monospace)
            Text("PUTS (PE)", color = BearishRed, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.8f), textAlign = TextAlign.Center)
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Strike Rows
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            items(data.strikes) { strike ->
                OptionStrikeRow(
                    strike = strike,
                    onTradeCall = { onTradeOption(strike.strikePrice, "CE", OrderSide.BUY, strike.callLtp) },
                    onTradePut = { onTradeOption(strike.strikePrice, "PE", OrderSide.BUY, strike.putLtp) }
                )
            }
        }
    }
}

@Composable
private fun OptionStrikeRow(
    strike: OptionStrike,
    onTradeCall: () -> Unit,
    onTradePut: () -> Unit
) {
    val rowBg = when {
        strike.isAtm -> Color(0xFF26324D)
        else -> TradeDarkSurface
    }

    val callBg = if (strike.isItmCall) Color(0x1800D09C) else Color.Transparent
    val putBg = if (strike.isItmPut) Color(0x18FF4B4B) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg, RoundedCornerShape(4.dp))
            .border(
                width = if (strike.isAtm) 1.dp else 0.dp,
                color = if (strike.isAtm) AccentGold else Color.Transparent,
                shape = RoundedCornerShape(4.dp)
            )
            .padding(vertical = 4.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // CALL Side
        Row(
            modifier = Modifier
                .weight(3.9f)
                .background(callBg, RoundedCornerShape(4.dp))
                .clickable { onTradeCall() }
                .padding(vertical = 4.dp, horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Quick Buy Button
            Surface(
                color = BullishGreen.copy(alpha = 0.2f),
                shape = RoundedCornerShape(3.dp)
            ) {
                Text(
                    text = "B",
                    color = BullishGreen,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${"%.1f".format(strike.callOi / 100000.0)}L",
                color = TextSecondary,
                fontSize = 10.sp,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "₹${"%.2f".format(strike.callLtp)}",
                color = BullishGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1.2f),
                textAlign = TextAlign.End,
                fontFamily = FontFamily.Monospace
            )
        }

        // Central Strike Pill
        Box(
            modifier = Modifier
                .weight(1.4f)
                .padding(horizontal = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = if (strike.isAtm) AccentGold.copy(alpha = 0.2f) else TradeDarkSurfaceVariant,
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "${"%.0f".format(strike.strikePrice)}",
                    color = if (strike.isAtm) AccentGold else TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp)
                )
            }
        }

        // PUT Side
        Row(
            modifier = Modifier
                .weight(3.9f)
                .background(putBg, RoundedCornerShape(4.dp))
                .clickable { onTradePut() }
                .padding(vertical = 4.dp, horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "₹${"%.2f".format(strike.putLtp)}",
                color = BearishRed,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1.2f),
                textAlign = TextAlign.Start,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${"%.1f".format(strike.putOi / 100000.0)}L",
                color = TextSecondary,
                fontSize = 10.sp,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Start,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.width(4.dp))

            // Quick Buy Button
            Surface(
                color = BearishRed.copy(alpha = 0.2f),
                shape = RoundedCornerShape(3.dp)
            ) {
                Text(
                    text = "B",
                    color = BearishRed,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}
