package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountSummary
import com.example.data.model.PredictionSignal
import com.example.ui.components.PredictionAccuracyHeader
import com.example.ui.components.PredictionCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TradeDarkBackground

@Composable
fun PredictionsScreen(
    summary: AccountSummary,
    predictions: List<PredictionSignal>,
    selectedFilter: String,
    onSelectFilter: (String) -> Unit,
    onRunNewPrediction: () -> Unit,
    onTradeSignal: (PredictionSignal) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TradeDarkBackground)
            .padding(10.dp)
    ) {
        // AI Quant Performance & Win-Rate Header
        PredictionAccuracyHeader(
            summary = summary,
            selectedFilter = selectedFilter,
            onSelectFilter = onSelectFilter,
            onRunNewPrediction = onRunNewPrediction
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Predictions List
        if (predictions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Psychology, contentDescription = null, tint = TextMuted, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No signals in this filter category", color = TextSecondary, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(predictions, key = { it.id }) { signal ->
                    PredictionCard(
                        signal = signal,
                        onTradeSignal = onTradeSignal
                    )
                }
            }
        }
    }
}
