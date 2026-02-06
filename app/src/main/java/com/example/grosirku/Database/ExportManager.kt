package com.example.grosirku.database

import android.content.Context
import android.os.Environment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

/**
 * ExportManager handles exporting transaction data to CSV format
 */
class ExportManager(private val context: Context) {

    companion object {
        private const val EXPORT_FOLDER = "GrosirKu/exports"
        private const val FILE_PREFIX = "laporan_"
        private const val CSV_EXTENSION = ".csv"
    }

    /**
     * Export transactions to CSV format (.csv)
     * @param transactions List of transactions to export
     * @param startDate Start date for report (dd/MM/yyyy)
     * @param endDate End date for report (dd/MM/yyyy)
     * @return File path of the exported CSV file
     */
    suspend fun exportToCSV(
        transactions: List<Transaction>,
        startDate: String,
        endDate: String
    ): String = withContext(Dispatchers.IO) {
        try {
            // Create export directory
            val documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            val exportDir = File(documentsDir, EXPORT_FOLDER)
            if (!exportDir.exists()) {
                exportDir.mkdirs()
            }

            // Create filename
            val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
            val timestamp = dateFormat.format(Date())
            val fileName = "$FILE_PREFIX${timestamp}$CSV_EXTENSION"
            val file = File(exportDir, fileName)

            // Write CSV
            FileWriter(file).use { writer ->
                // Write header
                writer.append("LAPORAN PENJUALAN GROSIRKU\n")
                writer.append("Periode: $startDate - $endDate\n")
                writer.append("Tanggal Export: ${SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())}\n")
                writer.append("\n")

                // Write transaction data header
                writer.append("ID,Tanggal,Waktu,Nama Barang,Kategori,Qty,Harga,Subtotal,Promo,Diskon,Total,Metode Bayar,Jumlah Dibayar,Kembalian,Status\n")

                // Write data rows
                transactions.forEach { transaction ->
                    writer.append("${transaction.id},")
                    writer.append("${transaction.date},")
                    writer.append("${transaction.time},")
                    writer.append("\"${transaction.itemName}\",")
                    writer.append("${transaction.category},")
                    writer.append("${transaction.quantity},")
                    writer.append("${transaction.price},")
                    writer.append("${transaction.subtotal},")
                    writer.append("${if (transaction.isPromo) "Ya" else "Tidak"},")
                    writer.append("${transaction.discount},")
                    writer.append("${transaction.total},")
                    writer.append("${transaction.paymentMethod},")
                    writer.append("${transaction.amountPaid},")
                    writer.append("${transaction.change},")
                    writer.append("${transaction.paymentStatus}\n")
                }

                // Add summary section
                writer.append("\n")
                writer.append("RINGKASAN\n")
                writer.append("Total Penjualan,Rp ${String.format("%,.0f", transactions.sumOf { it.total })}\n")
                writer.append("Jumlah Transaksi,${transactions.size}\n")

                val avgTransaction = if (transactions.isNotEmpty()) {
                    transactions.sumOf { it.total } / transactions.size
                } else 0.0
                writer.append("Rata-rata Transaksi,Rp ${String.format("%,.0f", avgTransaction)}\n")

                // Sales by category
                writer.append("\n")
                writer.append("PENJUALAN PER KATEGORI\n")
                writer.append("Kategori,Total Penjualan,Jumlah Transaksi\n")
                val categoryStats = transactions.groupBy { it.category }
                categoryStats.forEach { (category, txList) ->
                    val total = txList.sumOf { it.total }
                    val count = txList.size
                    writer.append("$category,Rp ${String.format("%,.0f", total)},$count\n")
                }

                // Sales by payment method
                writer.append("\n")
                writer.append("PENJUALAN PER METODE PEMBAYARAN\n")
                writer.append("Metode Pembayaran,Total Penjualan,Jumlah Transaksi\n")
                val paymentStats = transactions.groupBy { it.paymentMethod }
                paymentStats.forEach { (method, txList) ->
                    val total = txList.sumOf { it.total }
                    val count = txList.size
                    writer.append("$method,Rp ${String.format("%,.0f", total)},$count\n")
                }

                // Sales by payment status
                writer.append("\n")
                writer.append("PENJUALAN PER STATUS\n")
                writer.append("Status,Total Penjualan,Jumlah Transaksi\n")
                val statusStats = transactions.groupBy { it.paymentStatus }
                statusStats.forEach { (status, txList) ->
                    val total = txList.sumOf { it.total }
                    val count = txList.size
                    writer.append("$status,Rp ${String.format("%,.0f", total)},$count\n")
                }

                // Top selling items
                writer.append("\n")
                writer.append("BARANG TERLARIS (TOP 10)\n")
                writer.append("Nama Barang,Total Terjual (Qty),Total Penjualan\n")
                val itemStats = transactions.groupBy { it.itemName }
                    .map { (name, txList) ->
                        Triple(name, txList.sumOf { it.quantity }, txList.sumOf { it.total })
                    }
                    .sortedByDescending { it.second }
                    .take(10)

                itemStats.forEach { (name, qty, total) ->
                    writer.append("\"$name\",$qty,Rp ${String.format("%,.0f", total)}\n")
                }
            }

            file.absolutePath

        } catch (e: Exception) {
            throw Exception("Export to CSV failed: ${e.message}", e)
        }
    }
}
