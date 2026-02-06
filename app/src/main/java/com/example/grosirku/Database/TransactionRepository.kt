package com.example.grosirku.database

import android.content.Context

class TransactionRepository(context: Context) {

    private val transactionDao: TransactionDao

    init {
        val database = AppDatabase.getDatabase(context.applicationContext)
        transactionDao = database.transactionDao()
    }

    // Insert transaction
    suspend fun insert(transaction: Transaction): Long {
        return transactionDao.insert(transaction)
    }

    // Get all transactions
    suspend fun getAllTransactions(): List<Transaction> {
        return transactionDao.getAllTransactions()
    }

    // Get transaction by ID
    suspend fun getTransactionById(id: Long): Transaction? {
        return transactionDao.getTransactionById(id)
    }

    // Get transactions by date
    suspend fun getTransactionsByDate(date: String): List<Transaction> {
        return transactionDao.getTransactionsByDate(date)
    }

    // Delete transaction
    suspend fun delete(transaction: Transaction) {
        transactionDao.delete(transaction)
    }

    // Update transaction
    suspend fun update(transaction: Transaction) {
        transactionDao.update(transaction)
    }

    // Delete all transactions
    suspend fun deleteAll() {
        transactionDao.deleteAll()
    }

    // Get total sales today
    suspend fun getTotalSalesToday(date: String): Double {
        return transactionDao.getTotalSalesToday(date) ?: 0.0
    }

    // Get transaction count today
    suspend fun getTransactionCountToday(date: String): Int {
        return transactionDao.getTransactionCountToday(date)
    }

    // Get promo count today
    suspend fun getPromoCountToday(date: String): Int {
        return transactionDao.getPromoCountToday(date)
    }

    // Get average transaction for date range
    suspend fun getAverageTransaction(startDate: String, endDate: String): Double {
        return transactionDao.getAverageTransaction(startDate, endDate) ?: 0.0
    }

    // Get sales by category for date range
    suspend fun getSalesByCategory(startDate: String, endDate: String): List<CategorySales> {
        return transactionDao.getSalesByCategory(startDate, endDate)
    }

    // Get top products for date range
    suspend fun getTopProducts(startDate: String, endDate: String): List<ProductSales> {
        return transactionDao.getTopProducts(startDate, endDate)
    }

    // Get total sales for date range
    suspend fun getTotalSalesRange(startDate: String, endDate: String): Double {
        return transactionDao.getTotalSalesRange(startDate, endDate) ?: 0.0
    }

    // Get transaction count for date range
    suspend fun getTransactionCountRange(startDate: String, endDate: String): Int {
        return transactionDao.getTransactionCountRange(startDate, endDate)
    }

    // NEW: Timestamp-based methods for proper date range
    suspend fun getAverageTransactionByTimestamp(startTimestamp: Long, endTimestamp: Long): Double {
        return transactionDao.getAverageTransactionByTimestamp(startTimestamp, endTimestamp) ?: 0.0
    }

    suspend fun getSalesByCategoryByTimestamp(startTimestamp: Long, endTimestamp: Long): List<CategorySales> {
        return transactionDao.getSalesByCategoryByTimestamp(startTimestamp, endTimestamp)
    }

    suspend fun getTopProductsByTimestamp(startTimestamp: Long, endTimestamp: Long): List<ProductSales> {
        return transactionDao.getTopProductsByTimestamp(startTimestamp, endTimestamp)
    }

    suspend fun getTotalSalesRangeByTimestamp(startTimestamp: Long, endTimestamp: Long): Double {
        return transactionDao.getTotalSalesRangeByTimestamp(startTimestamp, endTimestamp) ?: 0.0
    }

    suspend fun getTransactionCountRangeByTimestamp(startTimestamp: Long, endTimestamp: Long): Int {
        return transactionDao.getTransactionCountRangeByTimestamp(startTimestamp, endTimestamp)
    }
}
