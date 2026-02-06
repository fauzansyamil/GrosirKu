package com.example.grosirku

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.grosirku.database.Transaction
import com.example.grosirku.database.TransactionRepository
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class HistoryFragment : Fragment() {

    private lateinit var btnDeleteAll: ImageView
    private lateinit var btnExportCSV: ImageView
    private lateinit var tvTotalSales: TextView
    private lateinit var tvTransactionCount: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var layoutEmptyState: LinearLayout

    // Search and Filter Views
    private lateinit var searchView: SearchView
    private lateinit var chipGroupCategory: ChipGroup
    private lateinit var chipAll: Chip
    private lateinit var chipSembako: Chip
    private lateinit var chipMinuman: Chip
    private lateinit var chipMakanan: Chip
    private lateinit var chipLainnya: Chip
    private lateinit var chipDateFilter: Chip

    // Payment Status Filter Views
    private lateinit var chipGroupPaymentStatus: ChipGroup
    private lateinit var chipStatusAll: Chip
    private lateinit var chipStatusLunas: Chip
    private lateinit var chipStatusPending: Chip
    private lateinit var chipStatusCancelled: Chip

    private lateinit var repository: TransactionRepository
    private lateinit var adapter: TransactionAdapter
    private lateinit var exportManager: com.example.grosirku.database.ExportManager
    private var allTransactions: List<Transaction> = emptyList()

    // Filter state
    private var searchQuery: String = ""
    private var selectedCategory: String = ""
    private var selectedPaymentStatus: String = ""
    private var dateStart: String? = null
    private var dateEnd: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_history, container, false)

        initViews(view)
        setupRecyclerView()
        setupListeners()
        loadData()

        return view
    }

    override fun onResume() {
        super.onResume()
        loadData() // Refresh data saat kembali ke fragment ini
    }

    private fun initViews(view: View) {
        btnDeleteAll = view.findViewById(R.id.btnDeleteAll)
        btnExportCSV = view.findViewById(R.id.btnExportCSV)
        tvTotalSales = view.findViewById(R.id.tvTotalSales)
        tvTransactionCount = view.findViewById(R.id.tvTransactionCount)
        recyclerView = view.findViewById(R.id.recyclerView)
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState)

        // Search and Filter Views
        searchView = view.findViewById(R.id.searchView)
        chipGroupCategory = view.findViewById(R.id.chipGroupCategory)
        chipAll = view.findViewById(R.id.chipAll)
        chipSembako = view.findViewById(R.id.chipSembako)
        chipMinuman = view.findViewById(R.id.chipMinuman)
        chipMakanan = view.findViewById(R.id.chipMakanan)
        chipLainnya = view.findViewById(R.id.chipLainnya)
        chipDateFilter = view.findViewById(R.id.chipDateFilter)

        // Payment Status Filter Views
        chipGroupPaymentStatus = view.findViewById(R.id.chipGroupPaymentStatus)
        chipStatusAll = view.findViewById(R.id.chipStatusAll)
        chipStatusLunas = view.findViewById(R.id.chipStatusLunas)
        chipStatusPending = view.findViewById(R.id.chipStatusPending)
        chipStatusCancelled = view.findViewById(R.id.chipStatusCancelled)

        repository = TransactionRepository(requireContext())
        exportManager = com.example.grosirku.database.ExportManager(requireContext())

        // Configure SearchView
        setupSearchView()
    }

    private fun setupSearchView() {
        searchView.isIconified = false
        searchView.isFocusable = true
        searchView.isClickable = true
        searchView.queryHint = "Cari nama barang..."
        searchView.clearFocus() // Don't auto-focus on load

        // Make the search EditText inside SearchView visible and editable
        val searchEditText = searchView.findViewById<android.widget.EditText>(androidx.appcompat.R.id.search_src_text)
        searchEditText?.apply {
            setTextColor(android.graphics.Color.BLACK)
            setHintTextColor(android.graphics.Color.GRAY)
            textSize = 14f
        }
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter(
            transactions = emptyList(),
            onItemClick = { transaction ->
                showDetailDialog(transaction)
            },
            onItemLongClick = { transaction ->
                showLongPressMenu(transaction)
            },
            onEditClick = { transaction ->
                showEditDialog(transaction)
            },
            onDeleteClick = { transaction ->
                showDeleteDialog(transaction)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupListeners() {
        btnDeleteAll.setOnClickListener {
            showDeleteAllDialog()
        }

        // SearchView listener
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                searchQuery = newText?.trim() ?: ""
                filterTransactions()
                return true
            }
        })

        // Category filter listeners
        chipAll.setOnClickListener {
            selectedCategory = ""
            filterTransactions()
        }

        chipSembako.setOnClickListener {
            selectedCategory = "Sembako"
            filterTransactions()
        }

        chipMinuman.setOnClickListener {
            selectedCategory = "Minuman"
            filterTransactions()
        }

        chipMakanan.setOnClickListener {
            selectedCategory = "Makanan"
            filterTransactions()
        }

        chipLainnya.setOnClickListener {
            selectedCategory = "Lainnya"
            filterTransactions()
        }

        // Payment Status filter listeners
        chipStatusAll.setOnClickListener {
            selectedPaymentStatus = ""
            filterTransactions()
        }

        chipStatusLunas.setOnClickListener {
            selectedPaymentStatus = "Lunas"
            filterTransactions()
        }

        chipStatusPending.setOnClickListener {
            selectedPaymentStatus = "Pending"
            filterTransactions()
        }

        chipStatusCancelled.setOnClickListener {
            selectedPaymentStatus = "Cancelled"
            filterTransactions()
        }

        // Date filter listener
        chipDateFilter.setOnClickListener {
            showDateRangePicker()
        }

        // Export button listener
        btnExportCSV.setOnClickListener {
            showExportDateRangePicker()
        }
    }

    private fun loadData() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val transactions = withContext(Dispatchers.IO) {
                    repository.getAllTransactions()
                }

                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val today = dateFormat.format(Date())

                val totalSales = withContext(Dispatchers.IO) {
                    repository.getTotalSalesToday(today)
                }
                val transactionCount = withContext(Dispatchers.IO) {
                    repository.getTransactionCountToday(today)
                }

                // Update UI - already on Main dispatcher
                allTransactions = transactions

                val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
                tvTotalSales.text = formatRupiah.format(totalSales)
                tvTransactionCount.text = transactionCount.toString()

                // Apply filters
                filterTransactions()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Error loading data: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun filterTransactions() {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

        val filtered = allTransactions.filter { transaction ->
            // Search filter
            val matchesSearch = searchQuery.isEmpty() ||
                transaction.itemName.contains(searchQuery, ignoreCase = true)

            // Category filter
            val matchesCategory = selectedCategory.isEmpty() ||
                transaction.category == selectedCategory

            // Payment Status filter
            val matchesPaymentStatus = selectedPaymentStatus.isEmpty() ||
                transaction.paymentStatus == selectedPaymentStatus

            // Date filter
            val matchesDate = try {
                if (dateStart == null || dateEnd == null) {
                    true
                } else {
                    val transDate = dateFormat.parse(transaction.date)
                    val startDate = dateFormat.parse(dateStart!!)
                    val endDate = dateFormat.parse(dateEnd!!)

                    transDate != null && startDate != null && endDate != null &&
                        !transDate.before(startDate) && !transDate.after(endDate)
                }
            } catch (e: Exception) {
                true
            }

            matchesSearch && matchesCategory && matchesPaymentStatus && matchesDate
        }

        adapter.updateData(filtered)

        if (filtered.isEmpty()) {
            layoutEmptyState.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            layoutEmptyState.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun showDateRangePicker() {
        val dateRangePicker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText("Pilih Rentang Tanggal")
            .build()

        dateRangePicker.addOnPositiveButtonClickListener { selection ->
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

            dateStart = dateFormat.format(Date(selection.first))
            dateEnd = dateFormat.format(Date(selection.second))

            // Update chip text to show selected date range
            chipDateFilter.text = "📅 $dateStart - $dateEnd"

            // Add close icon to clear filter
            chipDateFilter.isCloseIconVisible = true
            chipDateFilter.setOnCloseIconClickListener {
                dateStart = null
                dateEnd = null
                chipDateFilter.text = "📅 Filter Tanggal"
                chipDateFilter.isCloseIconVisible = false
                filterTransactions()
            }

            filterTransactions()
        }

        dateRangePicker.show(parentFragmentManager, "date_range_picker")
    }

    private fun showLongPressMenu(transaction: Transaction) {
        val options = arrayOf("📤 Kirim Struk", "🗑️ Hapus Transaksi")

        AlertDialog.Builder(requireContext())
            .setTitle("Pilih Aksi")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> shareReceipt(transaction) // Share Struk
                    1 -> showDeleteDialog(transaction) // Delete
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showDetailDialog(transaction: Transaction) {
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        val paymentInfo = if (transaction.paymentMethod == "Cash") {
            """
            Metode Pembayaran: ${transaction.paymentMethod}
            Jumlah Dibayar: ${formatRupiah.format(transaction.amountPaid)}
            Kembalian: ${formatRupiah.format(transaction.change)}
            Status: ${transaction.paymentStatus}
            """.trimIndent()
        } else {
            """
            Metode Pembayaran: ${transaction.paymentMethod}
            Status: ${transaction.paymentStatus}
            """.trimIndent()
        }

        val message = """
            DETAIL TRANSAKSI #${String.format("%03d", transaction.id)}
            ═══════════════════════════

            Nama Barang: ${transaction.itemName}
            Jumlah: ${transaction.quantity}
            Harga Satuan: ${formatRupiah.format(transaction.price)}
            Kategori: ${transaction.category}

            ───────────────────────────
            Subtotal: ${formatRupiah.format(transaction.subtotal)}
            Barang Promo: ${if (transaction.isPromo) "Ya (Diskon 10%)" else "Tidak"}
            Diskon: ${formatRupiah.format(transaction.discount)}
            ───────────────────────────
            TOTAL BAYAR: ${formatRupiah.format(transaction.total)}
            ═══════════════════════════

            $paymentInfo

            Mode Kasir: ${if (transaction.cashierMode) "Aktif" else "Tidak Aktif"}
            Cetak Struk: ${if (transaction.printReceipt) "Ya" else "Tidak"}
            Tanggal: ${transaction.date}
            Waktu: ${transaction.time}
        """.trimIndent()

        AlertDialog.Builder(requireContext())
            .setTitle("💰 Detail Transaksi")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .setNeutralButton("📤 Share Struk") { _, _ ->
                shareReceipt(transaction)
            }
            .setNegativeButton("Hapus") { _, _ ->
                showDeleteDialog(transaction)
            }
            .show()
    }

    private fun shareReceipt(transaction: Transaction) {
        // Show loading toast
        Toast.makeText(requireContext(), "Membuat struk...", Toast.LENGTH_SHORT).show()

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Generate receipt PDF
                val filePath = withContext(Dispatchers.IO) {
                    val receiptGenerator = com.example.grosirku.database.ReceiptGenerator(requireContext())
                    receiptGenerator.generateReceipt(transaction)
                }

                // Share the receipt - already on Main dispatcher
                shareReceiptFile(filePath)
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "❌ Gagal membuat struk: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun shareReceiptFile(filePath: String) {
        try {
            val file = File(filePath)
            if (!file.exists()) {
                Toast.makeText(
                    requireContext(),
                    "File struk tidak ditemukan",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            val uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Struk Pembelian - Toko GrosirKu")
                putExtra(Intent.EXTRA_TEXT, "Terlampir struk pembelian dari Toko GrosirKu")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(Intent.createChooser(shareIntent, "Kirim Struk Via"))
        } catch (e: Exception) {
            Toast.makeText(
                requireContext(),
                "❌ Gagal membagikan struk: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showEditDialog(transaction: Transaction) {
        // Inflate custom layout untuk edit dialog
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_edit_transaction, null)

        // Get views dari dialog
        val etItemName = dialogView.findViewById<android.widget.EditText>(R.id.etEditItemName)
        val etQuantity = dialogView.findViewById<android.widget.EditText>(R.id.etEditQuantity)
        val etPrice = dialogView.findViewById<android.widget.EditText>(R.id.etEditPrice)
        val rgCategory = dialogView.findViewById<android.widget.RadioGroup>(R.id.rgEditCategory)
        val cbPromo = dialogView.findViewById<android.widget.CheckBox>(R.id.cbEditPromo)

        // Pre-fill data dari transaction
        etItemName.setText(transaction.itemName)
        etQuantity.setText(transaction.quantity.toString())
        etPrice.setText(transaction.price.toString())
        cbPromo.isChecked = transaction.isPromo

        // Set radio button sesuai kategori
        when (transaction.category) {
            "Sembako" -> rgCategory.check(R.id.rbEditSembako)
            "Minuman" -> rgCategory.check(R.id.rbEditMinuman)
            "Makanan" -> rgCategory.check(R.id.rbEditMakanan)
            "Lainnya" -> rgCategory.check(R.id.rbEditLainnya)
        }

        // Show dialog
        AlertDialog.Builder(requireContext())
            .setTitle("✏️ Edit Transaksi")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                updateTransaction(transaction, dialogView)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateTransaction(oldTransaction: Transaction, dialogView: View) {
        // Get updated values
        val etItemName = dialogView.findViewById<android.widget.EditText>(R.id.etEditItemName)
        val etQuantity = dialogView.findViewById<android.widget.EditText>(R.id.etEditQuantity)
        val etPrice = dialogView.findViewById<android.widget.EditText>(R.id.etEditPrice)
        val rgCategory = dialogView.findViewById<android.widget.RadioGroup>(R.id.rgEditCategory)
        val cbPromo = dialogView.findViewById<android.widget.CheckBox>(R.id.cbEditPromo)

        val itemName = etItemName.text.toString().trim()
        val quantity = etQuantity.text.toString().toIntOrNull() ?: 0
        val price = etPrice.text.toString().toDoubleOrNull() ?: 0.0

        // Validasi
        if (itemName.isEmpty() || quantity <= 0 || price <= 0) {
            Toast.makeText(
                requireContext(),
                "Mohon isi semua field dengan benar",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Get kategori
        val selectedCategoryId = rgCategory.checkedRadioButtonId
        val category = when (selectedCategoryId) {
            R.id.rbEditSembako -> "Sembako"
            R.id.rbEditMinuman -> "Minuman"
            R.id.rbEditMakanan -> "Makanan"
            R.id.rbEditLainnya -> "Lainnya"
            else -> "Lainnya"
        }

        val isPromo = cbPromo.isChecked

        // Hitung ulang
        val subtotal = quantity * price
        val discount = if (isPromo) subtotal * 0.1 else 0.0
        val total = subtotal - discount

        // Create updated transaction (keep same ID, date, time)
        val updatedTransaction = oldTransaction.copy(
            itemName = itemName,
            quantity = quantity,
            price = price,
            category = category,
            isPromo = isPromo,
            subtotal = subtotal,
            discount = discount,
            total = total
        )

        // Update ke database
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.update(updatedTransaction)
                }

                Toast.makeText(
                    requireContext(),
                    "✅ Transaksi berhasil diupdate",
                    Toast.LENGTH_SHORT
                ).show()
                loadData()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showDeleteDialog(transaction: Transaction) {
        AlertDialog.Builder(requireContext())
            .setTitle("⚠️ Hapus Transaksi")
            .setMessage("Yakin ingin menghapus transaksi \"${transaction.itemName}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteTransaction(transaction)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showDeleteAllDialog() {
        if (allTransactions.isEmpty()) {
            Toast.makeText(requireContext(), "Tidak ada transaksi untuk dihapus", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(requireContext())
            .setTitle("⚠️ Hapus Semua Transaksi")
            .setMessage("Yakin ingin menghapus SEMUA transaksi? Aksi ini tidak dapat dibatalkan!")
            .setPositiveButton("Hapus Semua") { _, _ ->
                deleteAllTransactions()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteTransaction(transaction: Transaction) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.delete(transaction)
                }

                Toast.makeText(
                    requireContext(),
                    "✅ Transaksi berhasil dihapus",
                    Toast.LENGTH_SHORT
                ).show()
                loadData()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun deleteAllTransactions() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.deleteAll()
                }

                Toast.makeText(
                    requireContext(),
                    "✅ Semua transaksi berhasil dihapus",
                    Toast.LENGTH_SHORT
                ).show()
                loadData()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showExportDateRangePicker() {
        if (allTransactions.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Tidak ada transaksi untuk diekspor",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val dateRangePicker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText("Pilih Periode Laporan")
            .build()

        dateRangePicker.addOnPositiveButtonClickListener { selection ->
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val startDate = dateFormat.format(Date(selection.first))
            val endDate = dateFormat.format(Date(selection.second))

            // Filter transactions by date range
            val filtered = allTransactions.filter { transaction ->
                try {
                    val transDate = dateFormat.parse(transaction.date)
                    val start = dateFormat.parse(startDate)
                    val end = dateFormat.parse(endDate)

                    transDate != null && start != null && end != null &&
                        !transDate.before(start) && !transDate.after(end)
                } catch (e: Exception) {
                    false
                }
            }

            if (filtered.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "Tidak ada transaksi pada periode tersebut",
                    Toast.LENGTH_SHORT
                ).show()
                return@addOnPositiveButtonClickListener
            }

            // Perform export
            performExport(filtered, startDate, endDate)
        }

        dateRangePicker.show(parentFragmentManager, "export_date_range_picker")
    }

    private fun performExport(
        transactions: List<Transaction>,
        startDate: String,
        endDate: String
    ) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val filePath = withContext(Dispatchers.IO) {
                    exportManager.exportToCSV(transactions, startDate, endDate)
                }

                // Show success dialog with share option - already on Main dispatcher
                AlertDialog.Builder(requireContext())
                    .setTitle("✅ Ekspor Berhasil")
                    .setMessage(
                        "Laporan CSV berhasil diekspor!\n\n" +
                        "Lokasi: $filePath\n\n" +
                        "Total transaksi: ${transactions.size}\n" +
                        "Periode: $startDate - $endDate\n\n" +
                        "File CSV dapat dibuka di Excel, Google Sheets, atau aplikasi spreadsheet lainnya."
                    )
                    .setPositiveButton("Bagikan") { _, _ ->
                        shareFile(filePath)
                    }
                    .setNegativeButton("Tutup", null)
                    .show()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "❌ Gagal ekspor: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun shareFile(filePath: String) {
        try {
            val file = File(filePath)
            if (!file.exists()) {
                Toast.makeText(
                    requireContext(),
                    "File tidak ditemukan",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            val uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Laporan Penjualan GrosirKu")
                putExtra(Intent.EXTRA_TEXT, "Terlampir laporan penjualan GrosirKu dalam format CSV")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(Intent.createChooser(shareIntent, "Bagikan Laporan CSV"))
        } catch (e: Exception) {
            Toast.makeText(
                requireContext(),
                "❌ Gagal membagikan file: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}