package com.example.grosirku

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.grosirku.database.Transaction
import com.example.grosirku.database.TransactionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class HistoryActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnDeleteAll: ImageView
    private lateinit var tvTotalSales: TextView
    private lateinit var tvTransactionCount: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var layoutEmptyState: LinearLayout

    private lateinit var repository: TransactionRepository
    private lateinit var adapter: TransactionAdapter
    private var transactions: List<Transaction> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        initViews()
        setupRecyclerView()
        setupListeners()
        loadData()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnDeleteAll = findViewById(R.id.btnDeleteAll)
        tvTotalSales = findViewById(R.id.tvTotalSales)
        tvTransactionCount = findViewById(R.id.tvTransactionCount)
        recyclerView = findViewById(R.id.recyclerView)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)

        repository = TransactionRepository(this)
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter(
            transactions = emptyList(),
            onItemClick = { transaction ->
                showDetailDialog(transaction)
            },
            onItemLongClick = { transaction ->
                showDeleteDialog(transaction)
            },
            onEditClick = { transaction ->
                showEditDialog(transaction)
            },
            onDeleteClick = { transaction ->
                showDeleteDialog(transaction)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnDeleteAll.setOnClickListener {
            showDeleteAllDialog()
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            try {
                // Get all transactions
                val allTransactions = withContext(Dispatchers.IO) {
                    repository.getAllTransactions()
                }

                // Get today's date
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val today = dateFormat.format(Date())

                // Get today's summary
                val totalSales = withContext(Dispatchers.IO) {
                    repository.getTotalSalesToday(today)
                }
                val transactionCount = withContext(Dispatchers.IO) {
                    repository.getTransactionCountToday(today)
                }

                // Update UI - already on Main dispatcher
                transactions = allTransactions
                adapter.updateData(allTransactions)

                // Update summary
                val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
                tvTotalSales.text = formatRupiah.format(totalSales)
                tvTransactionCount.text = transactionCount.toString()

                // Show/hide empty state
                if (allTransactions.isEmpty()) {
                    layoutEmptyState.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    layoutEmptyState.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@HistoryActivity,
                    "Error loading data: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showDetailDialog(transaction: Transaction) {
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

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
            
            Mode Kasir: ${if (transaction.cashierMode) "Aktif" else "Tidak Aktif"}
            Cetak Struk: ${if (transaction.printReceipt) "Ya" else "Tidak"}
            Tanggal: ${transaction.date}
            Waktu: ${transaction.time}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("💰 Detail Transaksi")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .setNegativeButton("Hapus") { _, _ ->
                showDeleteDialog(transaction)
            }
            .show()
    }

    private fun showEditDialog(transaction: Transaction) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_transaction, null)

        val etItemName = dialogView.findViewById<android.widget.EditText>(R.id.etEditItemName)
        val etQuantity = dialogView.findViewById<android.widget.EditText>(R.id.etEditQuantity)
        val etPrice = dialogView.findViewById<android.widget.EditText>(R.id.etEditPrice)
        val rgCategory = dialogView.findViewById<android.widget.RadioGroup>(R.id.rgEditCategory)
        val cbPromo = dialogView.findViewById<android.widget.CheckBox>(R.id.cbEditPromo)

        etItemName.setText(transaction.itemName)
        etQuantity.setText(transaction.quantity.toString())
        etPrice.setText(transaction.price.toString())
        cbPromo.isChecked = transaction.isPromo

        when (transaction.category) {
            "Sembako" -> rgCategory.check(R.id.rbEditSembako)
            "Minuman" -> rgCategory.check(R.id.rbEditMinuman)
            "Makanan" -> rgCategory.check(R.id.rbEditMakanan)
            "Lainnya" -> rgCategory.check(R.id.rbEditLainnya)
        }

        AlertDialog.Builder(this)
            .setTitle("✏️ Edit Transaksi")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                updateTransaction(transaction, dialogView)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateTransaction(oldTransaction: Transaction, dialogView: View) {
        val etItemName = dialogView.findViewById<android.widget.EditText>(R.id.etEditItemName)
        val etQuantity = dialogView.findViewById<android.widget.EditText>(R.id.etEditQuantity)
        val etPrice = dialogView.findViewById<android.widget.EditText>(R.id.etEditPrice)
        val rgCategory = dialogView.findViewById<android.widget.RadioGroup>(R.id.rgEditCategory)
        val cbPromo = dialogView.findViewById<android.widget.CheckBox>(R.id.cbEditPromo)

        val itemName = etItemName.text.toString().trim()
        val quantity = etQuantity.text.toString().toIntOrNull() ?: 0
        val price = etPrice.text.toString().toDoubleOrNull() ?: 0.0

        if (itemName.isEmpty() || quantity <= 0 || price <= 0) {
            Toast.makeText(
                this,
                "Mohon isi semua field dengan benar",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val selectedCategoryId = rgCategory.checkedRadioButtonId
        val category = when (selectedCategoryId) {
            R.id.rbEditSembako -> "Sembako"
            R.id.rbEditMinuman -> "Minuman"
            R.id.rbEditMakanan -> "Makanan"
            R.id.rbEditLainnya -> "Lainnya"
            else -> "Lainnya"
        }

        val isPromo = cbPromo.isChecked
        val subtotal = quantity * price
        val discount = if (isPromo) subtotal * 0.1 else 0.0
        val total = subtotal - discount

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

        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.update(updatedTransaction)
                }

                Toast.makeText(
                    this@HistoryActivity,
                    "✅ Transaksi berhasil diupdate",
                    Toast.LENGTH_SHORT
                ).show()
                loadData()
            } catch (e: Exception) {
                Toast.makeText(
                    this@HistoryActivity,
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showDeleteDialog(transaction: Transaction) {
        AlertDialog.Builder(this)
            .setTitle("⚠️ Hapus Transaksi")
            .setMessage("Yakin ingin menghapus transaksi \"${transaction.itemName}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteTransaction(transaction)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showDeleteAllDialog() {
        if (transactions.isEmpty()) {
            Toast.makeText(this, "Tidak ada transaksi untuk dihapus", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("⚠️ Hapus Semua Transaksi")
            .setMessage("Yakin ingin menghapus SEMUA transaksi? Aksi ini tidak dapat dibatalkan!")
            .setPositiveButton("Hapus Semua") { _, _ ->
                deleteAllTransactions()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteTransaction(transaction: Transaction) {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.delete(transaction)
                }

                Toast.makeText(
                    this@HistoryActivity,
                    "✅ Transaksi berhasil dihapus",
                    Toast.LENGTH_SHORT
                ).show()
                loadData() // Reload data
            } catch (e: Exception) {
                Toast.makeText(
                    this@HistoryActivity,
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun deleteAllTransactions() {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.deleteAll()
                }

                Toast.makeText(
                    this@HistoryActivity,
                    "✅ Semua transaksi berhasil dihapus",
                    Toast.LENGTH_SHORT
                ).show()
                loadData() // Reload data
            } catch (e: Exception) {
                Toast.makeText(
                    this@HistoryActivity,
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}