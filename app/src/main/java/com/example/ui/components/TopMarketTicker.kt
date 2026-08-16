package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.InstrumentSegment
import com.example.data.model.MarketInstrument
import com.example.data.model.MarketSessionInfo
import com.example.data.model.MarketStatusType
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun TopMarketTicker(
    instruments: List<MarketInstrument>,
    selectedSymbol: String?,
    sessionInfo: MarketSessionInfo,
    forcedStatus: MarketStatusType? = null,
    onSetForcedStatus: (MarketStatusType?) -> Unit = {},
    onSelectIndex: (MarketInstrument) -> Unit,
    modifier: Modifier = Modifier
) {
    var showHoursDialog by remember { mutableStateOf(false) }

    val indices = instruments.filter { it.segment == InstrumentSegment.INDICES }
    val equities = instruments.filter { it.segment == InstrumentSegment.EQUITY }

    val advances = equities.count { it.isPositive }
    val declines = equities.count { !it.isPositive }

    val badgeColor = Color(sessionInfo.status.badgeColorHex)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(TradeDarkSurface)
            .padding(vertical = 5.dp)
    ) {
        // Market Status & Clock Bar (Clickable to open Market Open/Close hours sheet)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Clickable Market Open / Close Pill
            Surface(
                color = if (sessionInfo.isMarketOpen) Color(0xFF0F1E19) else Color(0xFF261215),
                shape = RoundedCornerShape(6.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, badgeColor.copy(alpha = 0.4f)),
                modifier = Modifier.clickable { showHoursDialog = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(badgeColor)
                    )
                    Text(
                        text = sessionInfo.status.label,
                        color = badgeColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = if (sessionInfo.isMarketOpen) "• Close 15:30" else "• Open 09:15",
                        color = TextMuted,
                        fontSize = 9.5.sp
                    )
                }
            }

            // Advances / Declines & IST Clock
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Adv: $advances",
                    color = BullishGreen,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Dec: $declines",
                    color = BearishRed,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold
                )
                Surface(
                    color = TradeDarkSurfaceVariant,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.clickable { showHoursDialog = true }
                ) {
                    Text(
                        text = sessionInfo.currentIstTime,
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Horizontal scrolling ticker of Indian Indices
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            indices.forEach { index ->
                val isSelected = index.symbol == selectedSymbol
                Surface(
                    color = if (isSelected) TradeDarkSurfaceVariant else Color(0xFF0E1320),
                    shape = RoundedCornerShape(8.dp),
                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, BullishGreen) else null,
                    modifier = Modifier.clickable { onSelectIndex(index) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column {
                            Text(
                                text = index.symbol,
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "₹${"%.2f".format(index.ltp)}",
                                color = if (index.isPositive) BullishGreen else BearishRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Surface(
                            color = if (index.isPositive) Color(0x2200D09C) else Color(0x22FF4B4B),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "${if (index.isPositive) "+" else ""}${"%.2f".format(index.changePercent)}%",
                                color = if (index.isPositive) BullishGreen else BearishRed,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showHoursDialog) {
        MarketHoursDetailDialog(
            sessionInfo = sessionInfo,
            forcedStatus = forcedStatus,
            onSetForcedStatus = onSetForcedStatus,
            onDismiss = { showHoursDialog = false }
        )
    }
}
