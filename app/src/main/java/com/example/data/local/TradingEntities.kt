package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "predictions")
data class PredictionEntity(
    @PrimaryKey val id: String,
    val symbol: String,
    val timestamp: Long,
    val timeframe: String,
    val action: String, // "STRONG_BUY", "BUY", "SELL", "STRONG_SELL"
    val entryPrice: Double,
    val target1: Double,
    val target2: Double,
    val stopLoss: Double,
    val confidencePct: Int,
    val riskReward: String,
    val rationale: String,
    val triggers: String, // comma separated
    val status: String, // "ACTIVE", "TARGET1_HIT", "TARGET2_HIT", "STOP_LOSS_HIT", "EXPIRED"
    val resultPoints: Double = 0.0,
    val resultPct: Double = 0.0,
    val resolvedAt: Long? = null
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val symbol: String,
    val side: String, // BUY / SELL
    val orderType: String, // MARKET, LIMIT, SL_LIMIT, SL_MARKET
    val productType: String, // MIS, CNC, NRML
    val quantity: Int,
    val price: Double,
    val executedPrice: Double,
    val status: String,
    val latencyMs: Long,
    val timestamp: Long,
    val message: String
)

@Entity(tableName = "positions")
data class PositionEntity(
    @PrimaryKey val id: String,
    val symbol: String,
    val side: String, // BUY / SELL
    val productType: String, // MIS, CNC, NRML
    val quantity: Int,
    val buyAvgPrice: Double,
    val realizedPnl: Double = 0.0
)

@Entity(tableName = "watchlist")
data class WatchlistEntity(
    @PrimaryKey val symbol: String,
    val isPinned: Boolean = true,
    val addedAt: Long = System.currentTimeMillis()
)
