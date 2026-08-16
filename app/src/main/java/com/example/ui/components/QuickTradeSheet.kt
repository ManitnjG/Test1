package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MarketInstrument
import com.example.data.model.OrderSide
import com.example.data.model.OrderType
import com.example.data.model.ProductType
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickTradeSheet(
    isOpen: Boolean,
    instrument: MarketInstrument?,
    side: OrderSide,
    productType: ProductType,
    orderType: OrderType,
    quantity: Int,
    priceText: String,
    targetText: String,
    stopLossText: String,
    availableBalance: Double,
    onSideChange: (OrderSide) -> Unit,
    onProductChange: (ProductType) -> Unit,
    onOrderTypeChange: (OrderType) -> Unit,
    onQuantityChange: (Int) -> Unit,
    onPriceChange: (String) -> Unit,
    onTargetChange: (String) -> Unit,
    onStopLossChange: (String) -> Unit,
    onExecute: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen || instrument == null) return

    val themeActionColor = if (side == OrderSide.BUY) BullishGreen else BearishRed
    val curLtp = instrument.ltp
    val effectivePrice = priceText.toDoubleOrNull() ?: curLtp

    val requiredMargin = (effectivePrice * quantity) / productType.leverageMultiplier

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = TradeDarkSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .background(TextMuted, RoundedCornerShape(2.dp))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .navigationBarsPadding()
        ) {
            // Header: Symbol, LTP & Side Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${instrument.symbol} (${instrument.exchange})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "LTP: ₹${"%.2f".format(instrument.ltp)} (${if (instrument.isPositive) "+" else ""}${"%.2f".format(instrument.changePercent)}%)",
                        color = if (instrument.isPositive) BullishGreen else BearishRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // BUY / SELL Segmented Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TradeDarkSurfaceVariant, RoundedCornerShape(8.dp))
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (side == OrderSide.BUY) BullishGreen else Color.Transparent, RoundedCornerShape(6.dp))
                        .clickable { onSideChange(OrderSide.BUY) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "BUY",
                        color = if (side == OrderSide.BUY) Color.Black else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (side == OrderSide.SELL) BearishRed else Color.Transparent, RoundedCornerShape(6.dp))
                        .clickable { onSideChange(OrderSide.SELL) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "SELL",
                        color = if (side == OrderSide.SELL) Color.White else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Product Type Tabs (MIS Intraday vs CNC Delivery vs NRML F&O)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProductTypePill(
                    label = "Intraday MIS (5x)",
                    isSelected = productType == ProductType.MIS,
                    onClick = { onProductChange(ProductType.MIS) },
                    modifier = Modifier.weight(1f)
                )
                ProductTypePill(
                    label = "Longterm CNC",
                    isSelected = productType == ProductType.CNC,
                    onClick = { onProductChange(ProductType.CNC) },
                    modifier = Modifier.weight(1f)
                )
                ProductTypePill(
                    label = "F&O NRML",
                    isSelected = productType == ProductType.NRML,
                    onClick = { onProductChange(ProductType.NRML) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Order Type (Market vs Limit vs SL)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OrderTypePill(
                    label = "Market",
                    isSelected = orderType == OrderType.MARKET,
                    onClick = { onOrderTypeChange(OrderType.MARKET) },
                    modifier = Modifier.weight(1f)
                )
                OrderTypePill(
                    label = "Limit",
                    isSelected = orderType == OrderType.LIMIT,
                    onClick = { onOrderTypeChange(OrderType.LIMIT) },
                    modifier = Modifier.weight(1f)
                )
                OrderTypePill(
                    label = "SL-Limit",
                    isSelected = orderType == OrderType.SL_LIMIT,
                    onClick = { onOrderTypeChange(OrderType.SL_LIMIT) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quantity & Quick Lot Selectors
            Text("Quantity (Lot size: ${instrument.lotSize})", color = TextSecondary, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = quantity.toString(),
                    onValueChange = { onQuantityChange(it.toIntOrNull() ?: 1) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1.5f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeActionColor,
                        unfocusedBorderColor = TradeDarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                // Quick Lot Adders
                val lot = instrument.lotSize
                QuickLotButton("+1 Lot (${lot})", onClick = { onQuantityChange(quantity + lot) })
                QuickLotButton("+5 Lots (${lot * 5})", onClick = { onQuantityChange(quantity + (lot * 5)) })
            }

            // Limit Price Input (if limit order)
            if (orderType != OrderType.MARKET) {
                Spacer(modifier = Modifier.height(10.dp))
                Text("Limit Price", color = TextSecondary, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = priceText,
                    onValueChange = onPriceChange,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeActionColor,
                        unfocusedBorderColor = TradeDarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bracket Target & Stop Loss Inputs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Target (Optional)", color = BullishGreen, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = targetText,
                        onValueChange = onTargetChange,
                        placeholder = { Text("e.g. ${"%.2f".format(curLtp * 1.02)}", color = TextMuted, fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BullishGreen,
                            unfocusedBorderColor = TradeDarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text("Stop Loss (Optional)", color = BearishRed, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = stopLossText,
                        onValueChange = onStopLossChange,
                        placeholder = { Text("e.g. ${"%.2f".format(curLtp * 0.99)}", color = TextMuted, fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BearishRed,
                            unfocusedBorderColor = TradeDarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Margin & Ultra-low Latency Gateway Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Required Margin", color = TextMuted, fontSize = 10.sp)
                    Text(
                        text = "₹${"%.2f".format(requiredMargin)}",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Available Capital", color = TextMuted, fontSize = 10.sp)
                    Text(
                        text = "₹${"%,.2f".format(availableBalance)}",
                        color = AccentCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Execute Instant Order Button
            Button(
                onClick = onExecute,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("execute_order_button"),
                colors = ButtonDefaults.buttonColors(containerColor = themeActionColor),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = if (side == OrderSide.BUY) Color.Black else Color.White)
                    Text(
                        text = "EXECUTE INSTANT ${side.label} ORDER ⚡",
                        color = if (side == OrderSide.BUY) Color.Black else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "⚡ Low-Latency Direct Market Access Gateway • <15ms Execution",
                color = TextMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun ProductTypePill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (isSelected) AccentCyan.copy(alpha = 0.2f) else TradeDarkSurfaceVariant,
        shape = RoundedCornerShape(6.dp),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, AccentCyan) else null,
        modifier = modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = if (isSelected) AccentCyan else TextSecondary,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun OrderTypePill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (isSelected) AccentGold.copy(alpha = 0.2f) else TradeDarkSurfaceVariant,
        shape = RoundedCornerShape(6.dp),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, AccentGold) else null,
        modifier = modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = if (isSelected) AccentGold else TextSecondary,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun QuickLotButton(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        color = TradeDarkSurfaceVariant,
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
        )
    }
}
