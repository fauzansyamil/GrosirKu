package com.example.grosirku.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stock_history")
data class StockHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productId: Long,
    val productName: String,
    val type: String, // "IN" for stock increase, "OUT" for stock decrease
    val quantity: Int,
    val previousStock: Int,
    val newStock: Int,
    val reason: String, // e.g., "Restock", "Sale", "Damaged", "Expired", "Correction"
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val date: String, // formatted date for display
    val time: String  // formatted time for display
)
