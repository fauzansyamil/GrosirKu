package com.example.grosirku.database

import android.content.Context
import android.net.Uri
import jxl.Workbook
import java.io.BufferedReader
import java.io.InputStreamReader

data class ImportResult(
    val successCount: Int,
    val errorCount: Int,
    val errors: List<String>,
    val products: List<Product>
)

class ImportManager(private val context: Context) {

    companion object {
        private val VALID_CATEGORIES = listOf("Sembako", "Minuman", "Makanan", "Lainnya")
    }

    /**
     * Import products from Excel file (.xls)
     * Expected columns: Nama Produk, Kategori, Harga, Stock (optional), MinStock (optional), Satuan (optional)
     * Note: JXL library supports .xls format (Excel 97-2003), not .xlsx
     */
    fun importFromExcel(fileUri: Uri): ImportResult {
        val products = mutableListOf<Product>()
        val errors = mutableListOf<String>()
        var rowNumber = 0

        try {
            context.contentResolver.openInputStream(fileUri)?.use { inputStream ->
                val workbook = Workbook.getWorkbook(inputStream)
                val sheet = workbook.getSheet(0)

                // Skip header row (row 0)
                for (i in 1 until sheet.rows) {
                    rowNumber = i + 1

                    try {
                        // Read required cells
                        val nameCell = sheet.getCell(0, i)
                        val categoryCell = sheet.getCell(1, i)
                        val priceCell = sheet.getCell(2, i)

                        // Extract values
                        val name = nameCell.contents?.trim() ?: ""
                        val category = categoryCell.contents?.trim() ?: ""
                        val priceStr = priceCell.contents?.trim() ?: ""

                        // Read optional stock cells (columns 3, 4, 5)
                        val stockStr = if (sheet.columns > 3) sheet.getCell(3, i).contents?.trim() ?: "" else ""
                        val minStockStr = if (sheet.columns > 4) sheet.getCell(4, i).contents?.trim() ?: "" else ""
                        val unit = if (sheet.columns > 5) sheet.getCell(5, i).contents?.trim() ?: "pcs" else "pcs"

                        // Skip empty rows
                        if (name.isEmpty() && category.isEmpty() && priceStr.isEmpty()) {
                            continue
                        }

                        // Validate and create product
                        val validationError = validateProduct(name, category, priceStr)
                        if (validationError != null) {
                            errors.add("Baris $rowNumber: $validationError")
                            continue
                        }

                        val price = priceStr.toDoubleOrNull() ?: 0.0
                        val stock = stockStr.toIntOrNull() ?: 0
                        val minStock = minStockStr.toIntOrNull() ?: 10

                        products.add(
                            Product(
                                name = name,
                                category = category,
                                price = price,
                                isActive = true,
                                stock = stock,
                                minStock = minStock,
                                unit = unit
                            )
                        )
                    } catch (e: Exception) {
                        errors.add("Baris $rowNumber: ${e.message}")
                    }
                }

                workbook.close()
            }
        } catch (e: Exception) {
            errors.add("Error membaca file Excel: ${e.message}")
        }

        return ImportResult(
            successCount = products.size,
            errorCount = errors.size,
            errors = errors,
            products = products
        )
    }

    /**
     * Import products from CSV file
     * Expected columns: Nama Produk, Kategori, Harga, Stock (optional), MinStock (optional), Satuan (optional)
     */
    fun importFromCSV(fileUri: Uri): ImportResult {
        val products = mutableListOf<Product>()
        val errors = mutableListOf<String>()
        var rowNumber = 0

        try {
            context.contentResolver.openInputStream(fileUri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    // Skip header row
                    reader.readLine()
                    rowNumber = 1

                    var line: String? = reader.readLine()
                    while (line != null) {
                        rowNumber++
                        try {
                            val parts = line.split(",")
                            if (parts.size < 3) {
                                errors.add("Baris $rowNumber: Format tidak lengkap (minimal: Nama, Kategori, Harga)")
                                line = reader.readLine()
                                continue
                            }

                            val name = parts[0].trim()
                            val category = parts[1].trim()
                            val priceStr = parts[2].trim()

                            // Optional stock columns
                            val stockStr = if (parts.size > 3) parts[3].trim() else ""
                            val minStockStr = if (parts.size > 4) parts[4].trim() else ""
                            val unit = if (parts.size > 5) parts[5].trim() else "pcs"

                            // Validate and create product
                            val validationError = validateProduct(name, category, priceStr)
                            if (validationError != null) {
                                errors.add("Baris $rowNumber: $validationError")
                                line = reader.readLine()
                                continue
                            }

                            val price = priceStr.toDoubleOrNull() ?: 0.0
                            val stock = stockStr.toIntOrNull() ?: 0
                            val minStock = minStockStr.toIntOrNull() ?: 10

                            products.add(
                                Product(
                                    name = name,
                                    category = category,
                                    price = price,
                                    isActive = true,
                                    stock = stock,
                                    minStock = minStock,
                                    unit = if (unit.isEmpty()) "pcs" else unit
                                )
                            )
                        } catch (e: Exception) {
                            errors.add("Baris $rowNumber: ${e.message}")
                        }

                        line = reader.readLine()
                    }
                }
            }
        } catch (e: Exception) {
            errors.add("Error membaca file CSV: ${e.message}")
        }

        return ImportResult(
            successCount = products.size,
            errorCount = errors.size,
            errors = errors,
            products = products
        )
    }

    /**
     * Validate product data
     * Returns error message if invalid, null if valid
     */
    private fun validateProduct(name: String, category: String, priceStr: String): String? {
        if (name.isEmpty()) {
            return "Nama produk tidak boleh kosong"
        }

        if (category.isEmpty()) {
            return "Kategori tidak boleh kosong"
        }

        if (!VALID_CATEGORIES.contains(category)) {
            return "Kategori tidak valid. Gunakan: ${VALID_CATEGORIES.joinToString(", ")}"
        }

        val price = priceStr.toDoubleOrNull()
        if (price == null || price <= 0) {
            return "Harga harus lebih dari 0"
        }

        return null
    }
}
