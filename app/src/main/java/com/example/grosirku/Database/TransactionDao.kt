package com.example.grosirku.database

import androidx.room.*

@Dao
interface TransactionDao {

    // Insert transaction
    @Insert
    suspend fun insert(transaction: Transaction): Long

    // Insert multiple transactions
    @Insert
    suspend fun insertAll(transactions: List<Transaction>)

    // Update transaction
    @Update
    suspend fun update(transaction: Transaction)

    // Delete transaction
    @Delete
    suspend fun delete(transaction: Transaction)

    // Delete all transactions
    @Query("DELETE FROM transactions")
    suspend fun deleteAll()

    // Get all transactions (descending by timestamp - newest first)
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    suspend fun getAllTransactions(): List<Transaction>

    // Get transaction by ID
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Long): Transaction?

    // Get transactions by date
    @Query("SELECT * FROM transactions WHERE date = :date ORDER BY timestamp DESC")
    suspend fun getTransactionsByDate(date: String): List<Transaction>

    // Get total sales today
    @Query("SELECT SUM(total) FROM transactions WHERE date = :date")
    suspend fun getTotalSalesToday(date: String): Double?

    // Get transaction count today
    @Query("SELECT COUNT(*) FROM transactions WHERE date = :date")
    suspend fun getTransactionCountToday(date: String): Int

    // Get promo items count today
    @Query("SELECT COUNT(*) FROM transactions WHERE date = :date AND isPromo = 1")
    suspend fun getPromoCountToday(date: String): Int

    // Get average transaction value for date range
    @Query("SELECT AVG(total) FROM transactions WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getAverageTransaction(startDate: String, endDate: String): Double?

    // Get sales by category for date range
    @Query("""
        SELECT category, SUM(total) as total, COUNT(*) as count
        FROM transactions 
        WHERE date BETWEEN :startDate AND :endDate 
        GROUP BY category
        ORDER BY total DESC
    """)
    suspend fun getSalesByCategory(startDate: String, endDate: String): List<CategorySales>

    // Get top products for date range
    @Query("""
        SELECT itemName, SUM(quantity) as totalQuantity, SUM(total) as totalSales, COUNT(*) as count
        FROM transactions 
        WHERE date BETWEEN :startDate AND :endDate 
        GROUP BY itemName
        ORDER BY totalQuantity DESC
        LIMIT 5
    """)
    suspend fun getTopProducts(startDate: String, endDate: String): List<ProductSales>

    // Get total sales for date range
    @Query("SELECT SUM(total) FROM transactions WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getTotalSalesRange(startDate: String, endDate: String): Double?

    // Get transaction count for date range
    @Query("SELECT COUNT(*) FROM transactions WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getTransactionCountRange(startDate: String, endDate: String): Int

    // NEW: Timestamp-based queries for proper date range filtering
    @Query("SELECT AVG(total) FROM transactions WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp")
    suspend fun getAverageTransactionByTimestamp(startTimestamp: Long, endTimestamp: Long): Double?

    @Query("""
        SELECT category, SUM(total) as total, COUNT(*) as count
        FROM transactions
        WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp
        GROUP BY category
        ORDER BY total DESC
    """)
    suspend fun getSalesByCategoryByTimestamp(startTimestamp: Long, endTimestamp: Long): List<CategorySales>

    @Query("""
        SELECT itemName, SUM(quantity) as totalQuantity, SUM(total) as totalSales, COUNT(*) as count
        FROM transactions
        WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp
        GROUP BY itemName
        ORDER BY totalQuantity DESC
        LIMIT 5
    """)
    suspend fun getTopProductsByTimestamp(startTimestamp: Long, endTimestamp: Long): List<ProductSales>

    @Query("SELECT SUM(total) FROM transactions WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp")
    suspend fun getTotalSalesRangeByTimestamp(startTimestamp: Long, endTimestamp: Long): Double?

    @Query("SELECT COUNT(*) FROM transactions WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp")
    suspend fun getTransactionCountRangeByTimestamp(startTimestamp: Long, endTimestamp: Long): Int

    // Customer-related queries
    @Query("SELECT * FROM transactions WHERE customerId = :customerId ORDER BY timestamp DESC")
    suspend fun getTransactionsByCustomer(customerId: Long): List<Transaction>

    @Query("SELECT COUNT(*) FROM transactions WHERE customerId = :customerId")
    suspend fun getTransactionCountByCustomer(customerId: Long): Int

    @Query("SELECT SUM(total) FROM transactions WHERE customerId = :customerId")
    suspend fun getTotalSpendingByCustomer(customerId: Long): Double?

    // Discount analytics queries
    @Query("SELECT SUM(discountAmount) FROM transactions WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getTotalDiscountsGiven(startDate: String, endDate: String): Double?

    @Query("SELECT SUM(discountAmount) FROM transactions WHERE timestamp >= :startTimestamp AND timestamp <= :endTimestamp")
    suspend fun getTotalDiscountsGivenByTimestamp(startTimestamp: Long, endTimestamp: Long): Double?

    @Query("SELECT * FROM transactions WHERE discountType = :type ORDER BY timestamp DESC")
    suspend fun getTransactionsByDiscountType(type: String): List<Transaction>

    @Query("SELECT COUNT(*) FROM transactions WHERE discountType != 'none' AND date = :date")
    suspend fun getDiscountedTransactionCount(date: String): Int

    @Query("SELECT COUNT(*) FROM transactions WHERE discountType != 'none' AND timestamp >= :startTimestamp AND timestamp <= :endTimestamp")
    suspend fun getDiscountedTransactionCountByTimestamp(startTimestamp: Long, endTimestamp: Long): Int
}
