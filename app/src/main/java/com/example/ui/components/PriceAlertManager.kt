package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AlertCondition
import com.example.data.model.MarketInstrument
import com.example.data.model.PriceAlert
import com.example.ui.theme.BearishRed
import com.example.ui.theme.BullishGreen
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PriceAlertManagerDialog(
    selectedInstrument: MarketInstrument?,
    allInstruments: List<MarketInstrument>,
    alerts: List<PriceAlert>,
    onAddAlert: (PriceAlert) -> Unit,
    onDeleteAlert: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Create Alert, 1: Active Alerts, 2: Triggered History
    var chosenInstrument by remember { mutableStateOf(selectedInstrument ?: allInstruments.firstOrNull()) }
    var condition by remember { mutableStateOf(AlertCondition.CROSSES_ABOVE) }
    var targetPriceText by remember(chosenInstrument) {
        mutableStateOf(
            if (chosenInstrument != null) String.format(Locale.US, "%.2f", chosenInstrument!!.ltp * 1.01) else ""
        )
    }
    var noteText by remember { mutableStateOf("") }
    var isInstrumentDropdownOpen by remember { mutableStateOf(false) }

    val activeAlerts = alerts.filter { !it.isTriggered }
    val triggeredAlerts = alerts.filter { it.isTriggered }

    val timeFormatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(8.dp)
                .testTag("price_alert_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 12.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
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
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Price Alerts Center",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${activeAlerts.size} Active • ${triggeredAlerts.size} Triggered",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Tab Selector
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    contentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Set Alert", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Active", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                if (activeAlerts.isNotEmpty()) {
                                    Badge(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.Black) {
                                        Text("${activeAlerts.size}", fontSize = 9.sp)
                                    }
                                }
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("History", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                when (selectedTab) {
                    0 -> {
                        // Create Alert Form
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Instrument Selector
                            Text("Target Instrument", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { isInstrumentDropdownOpen = true },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = chosenInstrument?.symbol ?: "Select Instrument",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                            Text(
                                                text = "LTP: ₹${String.format(Locale.US, "%.2f", chosenInstrument?.ltp ?: 0.0)}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                    }
                                }

                                DropdownMenu(
                                    expanded = isInstrumentDropdownOpen,
                                    onDismissRequest = { isInstrumentDropdownOpen = false }
                                ) {
                                    allInstruments.take(15).forEach { inst ->
                                        DropdownMenuItem(
                                            text = {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(inst.symbol, fontWeight = FontWeight.Bold)
                                                    Spacer(modifier = Modifier.width(16.dp))
                                                    Text("₹${String.format(Locale.US, "%.2f", inst.ltp)}", fontFamily = FontFamily.Monospace)
                                                }
                                            },
                                            onClick = {
                                                chosenInstrument = inst
                                                targetPriceText = String.format(Locale.US, "%.2f", inst.ltp * 1.01)
                                                isInstrumentDropdownOpen = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Trigger Condition
                            Text("Trigger Condition", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AlertCondition.values().forEach { cond ->
                                    val isSelected = condition == cond
                                    val condColor = if (cond == AlertCondition.CROSSES_ABOVE) BullishGreen else BearishRed
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                condition = cond
                                                val ltp = chosenInstrument?.ltp ?: 100.0
                                                targetPriceText = if (cond == AlertCondition.CROSSES_ABOVE) {
                                                    String.format(Locale.US, "%.2f", ltp * 1.01)
                                                } else {
                                                    String.format(Locale.US, "%.2f", ltp * 0.99)
                                                }
                                            },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) condColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                        border = BorderStroke(1.dp, if (isSelected) condColor else Color.Transparent)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = if (cond == AlertCondition.CROSSES_ABOVE) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                                contentDescription = null,
                                                tint = if (isSelected) condColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (cond == AlertCondition.CROSSES_ABOVE) "Crosses Above" else "Crosses Below",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) condColor else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            // Target Price Input
                            Text("Target Price (₹)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            OutlinedTextField(
                                value = targetPriceText,
                                onValueChange = { targetPriceText = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("alert_target_price_input"),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                leadingIcon = {
                                    Text("₹", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                            )

                            // Quick Offset Presets (+1%, +2%, -1%, -2%)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(+0.5, +1.0, +2.0, -1.0, -2.0).forEach { offset ->
                                    val ltp = chosenInstrument?.ltp ?: 0.0
                                    AssistChip(
                                        onClick = {
                                            if (ltp > 0) {
                                                val newTarget = ltp * (1.0 + offset / 100.0)
                                                targetPriceText = String.format(Locale.US, "%.2f", newTarget)
                                                condition = if (offset > 0) AlertCondition.CROSSES_ABOVE else AlertCondition.CROSSES_BELOW
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = "${if (offset > 0) "+" else ""}$offset%",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (offset > 0) BullishGreen else BearishRed
                                            )
                                        }
                                    )
                                }
                            }

                            // Optional Note
                            OutlinedTextField(
                                value = noteText,
                                onValueChange = { noteText = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                placeholder = { Text("Add custom note (e.g. Resistance breakout, SL level)", fontSize = 11.sp) },
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            // Submit Button
                            Button(
                                onClick = {
                                    val inst = chosenInstrument ?: return@Button
                                    val targetPrice = targetPriceText.toDoubleOrNull() ?: return@Button
                                    val alert = PriceAlert(
                                        id = UUID.randomUUID().toString().take(8),
                                        symbol = inst.symbol,
                                        targetPrice = targetPrice,
                                        condition = condition,
                                        initialPrice = inst.ltp,
                                        note = noteText.ifBlank { "${condition.label} ₹${String.format(Locale.US, "%.2f", targetPrice)}" }
                                    )
                                    onAddAlert(alert)
                                    selectedTab = 1
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("create_alert_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.Black
                                ),
                                enabled = chosenInstrument != null && (targetPriceText.toDoubleOrNull() ?: 0.0) > 0.0
                            ) {
                                Icon(Icons.Default.AddAlert, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Create Real-Time Alert", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    1 -> {
                        // Active Alerts List
                        if (activeAlerts.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsNone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "No active price alerts",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = { selectedTab = 0 },
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Set a New Alert", fontSize = 12.sp)
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(activeAlerts, key = { it.id }) { alert ->
                                    val inst = allInstruments.find { it.symbol == alert.symbol }
                                    val currentLtp = inst?.ltp ?: alert.initialPrice
                                    val distancePct = if (alert.initialPrice > 0) {
                                        ((alert.targetPrice - currentLtp) / currentLtp) * 100.0
                                    } else 0.0

                                    OutlinedCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.outlinedCardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = alert.symbol,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = if (alert.condition == AlertCondition.CROSSES_ABOVE) BullishGreen.copy(alpha = 0.2f) else BearishRed.copy(alpha = 0.2f)
                                                    ) {
                                                        Text(
                                                            text = if (alert.condition == AlertCondition.CROSSES_ABOVE) "≥ ABOVE" else "≤ BELOW",
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (alert.condition == AlertCondition.CROSSES_ABOVE) BullishGreen else BearishRed,
                                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "Target: ₹${String.format(Locale.US, "%.2f", alert.targetPrice)} • Current: ₹${String.format(Locale.US, "%.2f", currentLtp)}",
                                                    fontSize = 11.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (alert.note.isNotBlank()) {
                                                    Text(
                                                        text = "“${alert.note}”",
                                                        fontSize = 10.sp,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "${if (distancePct > 0) "+" else ""}${String.format(Locale.US, "%.1f", distancePct)}%",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Monospace,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                IconButton(
                                                    onClick = { onDeleteAlert(alert.id) },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.DeleteOutline,
                                                        contentDescription = "Delete Alert",
                                                        tint = BearishRed,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // Triggered History
                        if (triggeredAlerts.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No alerts have been triggered yet",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(triggeredAlerts.reversed(), key = { it.id }) { alert ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = BullishGreen,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Column {
                                                    Text(
                                                        text = "${alert.symbol} Triggered!",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp
                                                    )
                                                    Text(
                                                        text = "Target ₹${String.format(Locale.US, "%.2f", alert.targetPrice)} breached at ₹${String.format(Locale.US, "%.2f", alert.triggeredPrice ?: alert.targetPrice)}",
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        fontFamily = FontFamily.Monospace
                                                    )
                                                }
                                            }

                                            Text(
                                                text = if (alert.triggeredAt != null) timeFormatter.format(Date(alert.triggeredAt)) else "Just now",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
