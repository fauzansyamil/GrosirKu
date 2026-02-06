package com.example.grosirku.database

import android.content.Context
import android.os.Environment
import com.example.grosirku.database.Transaction
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.kernel.geom.PageSize
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class ReceiptGenerator(private val context: Context) {

    companion object {
        // Store information (dummy data as requested)
        private const val STORE_NAME = "TOKO GROSIRKU"
        private const val STORE_ADDRESS = "Jl. Contoh No. 123, Depok"
        private const val STORE_PHONE = "0812-3456-7890"
        private const val STORE_EMAIL = "grosirku@example.com"

        // Receipt size (80mm thermal printer width, converted to points)
        // 80mm = ~226 points (at 72 DPI)
        private const val RECEIPT_WIDTH = 226f
        private const val RECEIPT_HEIGHT = 600f // Auto-adjust based on content
    }

    /**
     * Generate PDF receipt for a transaction
     * @param transaction The transaction to generate receipt for
     * @return File path of the generated PDF
     */
    fun generateReceipt(transaction: Transaction): String {
        // Create receipts directory
        val receiptsDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
            "GrosirKu/receipts"
        )
        if (!receiptsDir.exists()) {
            receiptsDir.mkdirs()
        }

        // Generate filename: struk_YYYYMMDD_HHMMSS_#ID.pdf
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val filename = "struk_${timestamp}_#${String.format("%03d", transaction.id)}.pdf"
        val file = File(receiptsDir, filename)

        // Create PDF
        val writer = PdfWriter(file)
        val pdfDoc = PdfDocument(writer)
        val document = Document(pdfDoc, PageSize(RECEIPT_WIDTH, RECEIPT_HEIGHT))

        // Set margins (small for receipt)
        document.setMargins(10f, 10f, 10f, 10f)

        // Create receipt content
        addHeader(document)
        addTransactionInfo(document, transaction)
        addItemsTable(document, transaction)
        addPaymentInfo(document, transaction)
        addFooter(document)

        document.close()

        return file.absolutePath
    }

    private fun addHeader(document: Document) {
        // Store name (bold, centered)
        val storeName = Paragraph(STORE_NAME)
            .setFontSize(14f)
            .setBold()
            .setTextAlignment(TextAlignment.CENTER)
        document.add(storeName)

        // Store address
        val address = Paragraph(STORE_ADDRESS)
            .setFontSize(8f)
            .setTextAlignment(TextAlignment.CENTER)
        document.add(address)

        // Store phone
        val phone = Paragraph(STORE_PHONE)
            .setFontSize(8f)
            .setTextAlignment(TextAlignment.CENTER)
        document.add(phone)

        // Store email
        val email = Paragraph(STORE_EMAIL)
            .setFontSize(8f)
            .setTextAlignment(TextAlignment.CENTER)
        document.add(email)

        // Separator line
        document.add(Paragraph("================================")
            .setFontSize(8f)
            .setTextAlignment(TextAlignment.CENTER))
    }

    private fun addTransactionInfo(document: Document, transaction: Transaction) {
        // Transaction ID
        val transId = Paragraph("STRUK #${String.format("%03d", transaction.id)}")
            .setFontSize(10f)
            .setBold()
            .setTextAlignment(TextAlignment.CENTER)
        document.add(transId)

        // Date & Time
        val dateTime = Paragraph("${transaction.date} ${transaction.time}")
            .setFontSize(8f)
            .setTextAlignment(TextAlignment.CENTER)
        document.add(dateTime)

        // Separator
        document.add(Paragraph("--------------------------------")
            .setFontSize(8f)
            .setTextAlignment(TextAlignment.CENTER))
    }

    private fun addItemsTable(document: Document, transaction: Transaction) {
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        // Item details
        document.add(Paragraph("Nama Barang:")
            .setFontSize(8f))
        document.add(Paragraph(transaction.itemName)
            .setFontSize(9f)
            .setBold())

        // Quantity and price
        val qtyPrice = "${transaction.quantity} x ${formatRupiah.format(transaction.price)}"
        document.add(Paragraph(qtyPrice)
            .setFontSize(8f))

        // Category
        document.add(Paragraph("Kategori: ${transaction.category}")
            .setFontSize(8f))

        // Separator
        document.add(Paragraph("--------------------------------")
            .setFontSize(8f)
            .setTextAlignment(TextAlignment.CENTER))

        // Subtotal
        val subtotal = createRow("Subtotal:", formatRupiah.format(transaction.subtotal))
        document.add(subtotal)

        // Promo indicator and discount
        if (transaction.isPromo) {
            val promo = createRow("Promo (10%):", "-${formatRupiah.format(transaction.discount)}")
            document.add(promo)
        }

        // Separator
        document.add(Paragraph("--------------------------------")
            .setFontSize(8f)
            .setTextAlignment(TextAlignment.CENTER))

        // Total (bold)
        val total = Paragraph()
            .setFontSize(10f)
            .setBold()
        total.add("TOTAL:  ")
        total.add(formatRupiah.format(transaction.total))
        document.add(total)

        // Separator
        document.add(Paragraph("================================")
            .setFontSize(8f)
            .setTextAlignment(TextAlignment.CENTER))
    }

    private fun addPaymentInfo(document: Document, transaction: Transaction) {
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        // Payment method
        document.add(createRow("Pembayaran:", transaction.paymentMethod))

        // If cash, show amount paid and change
        if (transaction.paymentMethod == "Cash") {
            document.add(createRow("Dibayar:", formatRupiah.format(transaction.amountPaid)))
            document.add(createRow("Kembalian:", formatRupiah.format(transaction.change)))
        }

        // Payment status
        document.add(createRow("Status:", transaction.paymentStatus))

        // Separator
        document.add(Paragraph("--------------------------------")
            .setFontSize(8f)
            .setTextAlignment(TextAlignment.CENTER))
    }

    private fun addFooter(document: Document) {
        // Thank you message
        val thankYou = Paragraph("Terima Kasih")
            .setFontSize(10f)
            .setBold()
            .setTextAlignment(TextAlignment.CENTER)
        document.add(thankYou)

        // Policy
        val policy = Paragraph("Barang yang sudah dibeli\ntidak dapat ditukar/dikembalikan")
            .setFontSize(7f)
            .setTextAlignment(TextAlignment.CENTER)
            .setItalic()
        document.add(policy)

        // Spacing
        document.add(Paragraph("\n"))
    }

    /**
     * Helper function to create a row with label and value
     */
    private fun createRow(label: String, value: String): Paragraph {
        val row = Paragraph()
            .setFontSize(8f)

        // Create a simple two-column layout using tabs/spaces
        // Label (left-aligned)
        val formattedLabel = label.padEnd(15, ' ')
        row.add(formattedLabel)
        row.add(value)

        return row
    }

    /**
     * Delete old receipts (optional cleanup function)
     * @param daysOld Delete receipts older than this many days
     */
    fun cleanupOldReceipts(daysOld: Int = 30) {
        val receiptsDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
            "GrosirKu/receipts"
        )

        if (!receiptsDir.exists()) return

        val cutoffTime = System.currentTimeMillis() - (daysOld * 24 * 60 * 60 * 1000L)

        receiptsDir.listFiles()?.forEach { file ->
            if (file.lastModified() < cutoffTime) {
                file.delete()
            }
        }
    }
}
