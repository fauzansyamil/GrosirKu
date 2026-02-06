package com.example.grosirku.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val itemName: String,
    val quantity: Int,
    val price: Double,
    val category: String,
    val isPromo: Boolean,
    val subtotal: Double,
    val discount: Double,
    val total: Double,
    val cashierMode: Boolean,
    val printReceipt: Boolean,
    val date: String,
    val time: String,
    val timestamp: Long = System.currentTimeMillis(),

    // Payment fields
    val paymentMethod: String = "Cash",
    val amountPaid: Double = 0.0,
    val change: Double = 0.0,
    val paymentStatus: String = "Lunas",

    // Customer fields (optional)
    val customerId: Long? = null,
    val customerName: String? = null,

    // Enhanced discount tracking fields
    /**
     * Type of discount applied: "none", "percentage", or "fixed"
     */
    val discountType: String = "none",

    /**
     * Input discount value:
     * - For percentage: the percentage number (e.g., 10 for 10%)
     * - For fixed: the rupiah amount (e.g., 5000 for Rp5000)
     * - For none: 0.0
     */
    val discountValue: Double = 0.0,

    /**
     * Calculated discount amount in rupiah
     */
    val discountAmount: Double = 0.0,

    /**
     * Final total after discount (same as total field for clarity)
     */
    val finalTotal: Double = 0.0
)
// Data class untuk sales by category
data class CategorySales(
    val category: String,
    val total: Double,
    val count: Int
)

// Data class untuk top products
data class ProductSales(
    val itemName: String,
    val totalQuantity: Int,
    val totalSales: Double,
    val count: Int
)