package com.example.grosirku.database

import android.content.Context
import android.os.Environment
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

/**
 * BackupManager handles exporting and importing app data to/from JSON files
 */
class BackupManager(private val context: Context) {

    private val database = AppDatabase.getDatabase(context)
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    companion object {
        private const val BACKUP_FOLDER = "GrosirKu"
        private const val BACKUP_PREFIX = "backup_"
        private const val BACKUP_EXTENSION = ".json"
    }

    /**
     * Legacy Transaction (version 1) - without payment fields
     */
    private data class LegacyTransaction(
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
        val timestamp: Long = System.currentTimeMillis()
    )

    /**
     * Data class to hold all backup data
     */
    data class BackupData(
        val timestamp: Long,
        val backupDate: String,
        val transactions: List<Transaction>,
        val products: List<Product>,
        val version: Int = 2 // Updated to version 2
    )

    /**
     * Export all data to JSON file in Documents/GrosirKu/
     * @return File path of the backup file
     * @throws Exception if export fails
     */
    suspend fun exportToJson(): String = withContext(Dispatchers.IO) {
        try {
            // Get all data from database
            val transactions = database.transactionDao().getAllTransactions()
            val products = database.productDao().getAllProducts()

            val timestamp = System.currentTimeMillis()
            val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
            val dateString = dateFormat.format(Date(timestamp))

            // Create backup data object
            val backupData = BackupData(
                timestamp = timestamp,
                backupDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(timestamp)),
                transactions = transactions,
                products = products
            )

            // Create backup directory
            val documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            val backupDir = File(documentsDir, BACKUP_FOLDER)

            if (!backupDir.exists()) {
                backupDir.mkdirs()
            }

            // Create backup file
            val fileName = "$BACKUP_PREFIX$dateString$BACKUP_EXTENSION"
            val backupFile = File(backupDir, fileName)

            // Write JSON to file
            FileWriter(backupFile).use { writer ->
                gson.toJson(backupData, writer)
            }

            backupFile.absolutePath

        } catch (e: Exception) {
            throw Exception("Backup failed: ${e.message}", e)
        }
    }

    /**
     * Import data from JSON backup file
     * @param file The backup file to import from
     * @throws Exception if import fails
     */
    suspend fun importFromJson(file: File): Unit = withContext(Dispatchers.IO) {
        try {
            if (!file.exists()) {
                throw Exception("Backup file not found")
            }

            // Read JSON to detect version
            val jsonString = file.readText()
            val jsonObject = JsonParser.parseString(jsonString).asJsonObject
            val backupVersion = jsonObject.get("version")?.asInt ?: 1

            val transactions: List<Transaction> = if (backupVersion == 1) {
                // Old backup format - convert legacy transactions
                val legacyData = gson.fromJson(jsonString, LegacyBackupData::class.java)
                legacyData.transactions.map { legacy ->
                    Transaction(
                        id = legacy.id,
                        itemName = legacy.itemName,
                        quantity = legacy.quantity,
                        price = legacy.price,
                        category = legacy.category,
                        isPromo = legacy.isPromo,
                        subtotal = legacy.subtotal,
                        discount = legacy.discount,
                        total = legacy.total,
                        cashierMode = legacy.cashierMode,
                        printReceipt = legacy.printReceipt,
                        date = legacy.date,
                        time = legacy.time,
                        timestamp = legacy.timestamp,
                        // Add default payment values for old transactions
                        paymentMethod = "Cash",
                        amountPaid = legacy.total,
                        change = 0.0,
                        paymentStatus = "Lunas"
                    )
                }
            } else {
                // New backup format - use directly
                val backupData = gson.fromJson(jsonString, BackupData::class.java)
                backupData.transactions
            }

            val products = if (backupVersion == 1) {
                val legacyData = gson.fromJson(jsonString, LegacyBackupData::class.java)
                legacyData.products
            } else {
                val backupData = gson.fromJson(jsonString, BackupData::class.java)
                backupData.products
            }

            // Clear existing data
            database.transactionDao().deleteAll()
            database.productDao().deleteAll()

            // Insert backup data
            if (products.isNotEmpty()) {
                database.productDao().insertAll(products)
            }

            if (transactions.isNotEmpty()) {
                database.transactionDao().insertAll(transactions)
            }

        } catch (e: Exception) {
            throw Exception("Restore failed: ${e.message}", e)
        }
    }

    /**
     * Legacy backup data structure (version 1)
     */
    private data class LegacyBackupData(
        val timestamp: Long,
        val backupDate: String,
        val transactions: List<LegacyTransaction>,
        val products: List<Product>,
        val version: Int = 1
    )

    /**
     * Get list of available backup files
     * @return List of backup files sorted by date (newest first)
     */
    fun getBackupFiles(): List<File> {
        val documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
        val backupDir = File(documentsDir, BACKUP_FOLDER)

        if (!backupDir.exists()) {
            return emptyList()
        }

        return backupDir.listFiles { file ->
            file.isFile && file.name.startsWith(BACKUP_PREFIX) && file.name.endsWith(BACKUP_EXTENSION)
        }?.sortedByDescending { it.lastModified() } ?: emptyList()
    }

    /**
     * Get the timestamp of the last backup
     * @return Timestamp in milliseconds, or null if no backups exist
     */
    fun getLastBackupTimestamp(): Long? {
        val backupFiles = getBackupFiles()
        return backupFiles.firstOrNull()?.lastModified()
    }

    /**
     * Delete a backup file
     * @param file The backup file to delete
     * @return true if deleted successfully
     */
    fun deleteBackupFile(file: File): Boolean {
        return file.delete()
    }
}
