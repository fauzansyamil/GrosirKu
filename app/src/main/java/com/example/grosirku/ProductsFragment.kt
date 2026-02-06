package com.example.grosirku

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.grosirku.database.ImportManager
import com.example.grosirku.database.Product
import com.example.grosirku.database.ProductRepository
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProductsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var tvProductCount: TextView
    private lateinit var tvActiveCount: TextView
    private lateinit var fabAddProduct: FloatingActionButton
    private lateinit var btnImportProducts: Button

    private lateinit var adapter: ProductAdapter
    private lateinit var repository: ProductRepository
    private lateinit var importManager: ImportManager
    private var products: List<Product> = emptyList()

    private val filePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        result.data?.data?.let { uri ->
            handleFileImport(uri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_products, container, false)

        initViews(view)
        setupRecyclerView()
        setupListeners()
        loadProducts()

        return view
    }

    override fun onResume() {
        super.onResume()
        loadProducts()
    }

    private fun initViews(view: View) {
        recyclerView = view.findViewById(R.id.recyclerView)
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState)
        tvProductCount = view.findViewById(R.id.tvProductCount)
        tvActiveCount = view.findViewById(R.id.tvActiveCount)
        fabAddProduct = view.findViewById(R.id.fabAddProduct)
        btnImportProducts = view.findViewById(R.id.btnImportProducts)

        repository = ProductRepository(requireContext())
        importManager = ImportManager(requireContext())
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(
            products = emptyList(),
            onEditClick = { product ->
                showEditDialog(product)
            },
            onDeleteClick = { product ->
                showDeleteDialog(product)
            },
            onAdjustStockClick = { product ->
                showStockAdjustmentDialog(product)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupListeners() {
        fabAddProduct.setOnClickListener {
            showAddDialog()
        }

        btnImportProducts.setOnClickListener {
            openFilePicker()
        }
    }

    private fun loadProducts() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val allProducts = withContext(Dispatchers.IO) {
                    repository.getAllProducts()
                }
                val activeProducts = allProducts.filter { it.isActive }

                // Update UI - already on Main dispatcher
                products = allProducts
                adapter.updateData(allProducts)

                tvProductCount.text = allProducts.size.toString()
                tvActiveCount.text = activeProducts.size.toString()

                if (allProducts.isEmpty()) {
                    layoutEmptyState.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    layoutEmptyState.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Error loading products: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showAddDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_edit_product, null)

        val etProductName = dialogView.findViewById<TextInputEditText>(R.id.etProductName)
        val rgProductCategory = dialogView.findViewById<RadioGroup>(R.id.rgProductCategory)
        val etProductPrice = dialogView.findViewById<TextInputEditText>(R.id.etProductPrice)
        val etProductStock = dialogView.findViewById<TextInputEditText>(R.id.etProductStock)
        val etProductMinStock = dialogView.findViewById<TextInputEditText>(R.id.etProductMinStock)
        val spinnerUnit = dialogView.findViewById<Spinner>(R.id.spinnerProductUnit)

        // Setup unit spinner
        val units = arrayOf("pcs", "kg", "liter", "box", "pack", "lusin", "karton", "botol", "kaleng")
        val unitAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, units)
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerUnit.adapter = unitAdapter

        AlertDialog.Builder(requireContext())
            .setTitle("➕ Tambah Produk")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                saveNewProduct(dialogView)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun saveNewProduct(dialogView: View) {
        val etProductName = dialogView.findViewById<TextInputEditText>(R.id.etProductName)
        val rgProductCategory = dialogView.findViewById<RadioGroup>(R.id.rgProductCategory)
        val etProductPrice = dialogView.findViewById<TextInputEditText>(R.id.etProductPrice)
        val etProductStock = dialogView.findViewById<TextInputEditText>(R.id.etProductStock)
        val etProductMinStock = dialogView.findViewById<TextInputEditText>(R.id.etProductMinStock)
        val spinnerUnit = dialogView.findViewById<Spinner>(R.id.spinnerProductUnit)

        val name = etProductName.text.toString().trim()
        val price = etProductPrice.text.toString().toDoubleOrNull() ?: 0.0
        val stock = etProductStock.text.toString().toIntOrNull() ?: 0
        val minStock = etProductMinStock.text.toString().toIntOrNull() ?: 10
        val unit = spinnerUnit.selectedItem.toString()

        if (name.isEmpty() || price <= 0) {
            Toast.makeText(
                requireContext(),
                "Mohon isi nama dan harga dengan benar",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val selectedCategoryId = rgProductCategory.checkedRadioButtonId
        val category = when (selectedCategoryId) {
            R.id.rbProductSembako -> "Sembako"
            R.id.rbProductMinuman -> "Minuman"
            R.id.rbProductMakanan -> "Makanan"
            R.id.rbProductLainnya -> "Lainnya"
            else -> "Lainnya"
        }

        val product = Product(
            name = name,
            category = category,
            price = price,
            isActive = true,
            stock = stock,
            minStock = minStock,
            unit = unit
        )

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.insert(product)
                }

                Toast.makeText(
                    requireContext(),
                    "✅ Produk berhasil ditambahkan",
                    Toast.LENGTH_SHORT
                ).show()
                loadProducts()

                // Refresh badge in DashboardActivity
                (activity as? DashboardActivity)?.updateLowStockBadge()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showEditDialog(product: Product) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_edit_product, null)

        val etProductName = dialogView.findViewById<TextInputEditText>(R.id.etProductName)
        val rgProductCategory = dialogView.findViewById<RadioGroup>(R.id.rgProductCategory)
        val etProductPrice = dialogView.findViewById<TextInputEditText>(R.id.etProductPrice)
        val etProductStock = dialogView.findViewById<TextInputEditText>(R.id.etProductStock)
        val etProductMinStock = dialogView.findViewById<TextInputEditText>(R.id.etProductMinStock)
        val spinnerUnit = dialogView.findViewById<Spinner>(R.id.spinnerProductUnit)

        // Setup unit spinner
        val units = arrayOf("pcs", "kg", "liter", "box", "pack", "lusin", "karton", "botol", "kaleng")
        val unitAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, units)
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerUnit.adapter = unitAdapter

        // Pre-fill data
        etProductName.setText(product.name)
        etProductPrice.setText(product.price.toInt().toString())
        etProductStock.setText(product.stock.toString())
        etProductMinStock.setText(product.minStock.toString())

        // Set unit spinner selection
        val unitPosition = units.indexOf(product.unit)
        if (unitPosition >= 0) {
            spinnerUnit.setSelection(unitPosition)
        }

        when (product.category) {
            "Sembako" -> rgProductCategory.check(R.id.rbProductSembako)
            "Minuman" -> rgProductCategory.check(R.id.rbProductMinuman)
            "Makanan" -> rgProductCategory.check(R.id.rbProductMakanan)
            "Lainnya" -> rgProductCategory.check(R.id.rbProductLainnya)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("✏️ Edit Produk")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                updateProduct(product, dialogView)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateProduct(oldProduct: Product, dialogView: View) {
        val etProductName = dialogView.findViewById<TextInputEditText>(R.id.etProductName)
        val rgProductCategory = dialogView.findViewById<RadioGroup>(R.id.rgProductCategory)
        val etProductPrice = dialogView.findViewById<TextInputEditText>(R.id.etProductPrice)
        val etProductStock = dialogView.findViewById<TextInputEditText>(R.id.etProductStock)
        val etProductMinStock = dialogView.findViewById<TextInputEditText>(R.id.etProductMinStock)
        val spinnerUnit = dialogView.findViewById<Spinner>(R.id.spinnerProductUnit)

        val name = etProductName.text.toString().trim()
        val price = etProductPrice.text.toString().toDoubleOrNull() ?: 0.0
        val stock = etProductStock.text.toString().toIntOrNull() ?: 0
        val minStock = etProductMinStock.text.toString().toIntOrNull() ?: 10
        val unit = spinnerUnit.selectedItem.toString()

        if (name.isEmpty() || price <= 0) {
            Toast.makeText(
                requireContext(),
                "Mohon isi nama dan harga dengan benar",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val selectedCategoryId = rgProductCategory.checkedRadioButtonId
        val category = when (selectedCategoryId) {
            R.id.rbProductSembako -> "Sembako"
            R.id.rbProductMinuman -> "Minuman"
            R.id.rbProductMakanan -> "Makanan"
            R.id.rbProductLainnya -> "Lainnya"
            else -> "Lainnya"
        }

        val updatedProduct = oldProduct.copy(
            name = name,
            category = category,
            price = price,
            stock = stock,
            minStock = minStock,
            unit = unit
        )

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.update(updatedProduct)
                }

                Toast.makeText(
                    requireContext(),
                    "✅ Produk berhasil diupdate",
                    Toast.LENGTH_SHORT
                ).show()
                loadProducts()

                // Refresh badge in DashboardActivity
                (activity as? DashboardActivity)?.updateLowStockBadge()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showDeleteDialog(product: Product) {
        AlertDialog.Builder(requireContext())
            .setTitle("⚠️ Hapus Produk")
            .setMessage("Yakin ingin menghapus produk \"${product.name}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteProduct(product)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteProduct(product: Product) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.delete(product)
                }

                Toast.makeText(
                    requireContext(),
                    "✅ Produk berhasil dihapus",
                    Toast.LENGTH_SHORT
                ).show()
                loadProducts()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // ========== IMPORT FUNCTIONALITY ==========

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "*/*"
        intent.putExtra(
            Intent.EXTRA_MIME_TYPES, arrayOf(
                "application/vnd.ms-excel",  // .xls files
                "text/csv",
                "text/comma-separated-values"
            )
        )
        intent.addCategory(Intent.CATEGORY_OPENABLE)

        try {
            filePickerLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(
                requireContext(),
                "Error membuka file picker: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun handleFileImport(fileUri: Uri) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Get file name and extension
                val fileName = getFileName(fileUri)
                val fileExtension = fileName.substringAfterLast(".", "")

                // Import based on file type
                val result = when (fileExtension.lowercase()) {
                    "xls" -> withContext(Dispatchers.IO) {
                        importManager.importFromExcel(fileUri)
                    }
                    "csv" -> withContext(Dispatchers.IO) {
                        importManager.importFromCSV(fileUri)
                    }
                    "xlsx" -> {
                        Toast.makeText(
                            requireContext(),
                            "File .xlsx tidak didukung. Silakan Save As ke format .xls (Excel 97-2003) atau .csv",
                            Toast.LENGTH_LONG
                        ).show()
                        return@launch
                    }
                    else -> {
                        Toast.makeText(
                            requireContext(),
                            "Format file tidak didukung. Gunakan Excel .xls (Excel 97-2003) atau CSV",
                            Toast.LENGTH_LONG
                        ).show()
                        return@launch
                    }
                }

                // Show confirmation - already on Main dispatcher
                if (result.products.isEmpty() && result.errors.isNotEmpty()) {
                    // All rows failed
                    showErrorDialog(result.errors)
                } else {
                    // Show confirmation dialog
                    showImportConfirmationDialog(result)
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Error membaca file: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun getFileName(uri: Uri): String {
        var fileName = "unknown"
        context?.contentResolver?.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) {
                fileName = cursor.getString(nameIndex)
            }
        }
        return fileName
    }

    private fun showImportConfirmationDialog(result: com.example.grosirku.database.ImportResult) {
        val message = buildString {
            append("${result.successCount} produk siap diimport\n\n")

            if (result.errorCount > 0) {
                append("${result.errorCount} baris gagal divalidasi\n\n")
            }

            append("Lanjutkan import?")
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Konfirmasi Import")
            .setMessage(message)
            .setPositiveButton("Lanjutkan") { _, _ ->
                importProducts(result)
            }
            .setNegativeButton("Batal", null)
            .setNeutralButton("Lihat Error") { _, _ ->
                if (result.errors.isNotEmpty()) {
                    showErrorDialog(result.errors)
                }
            }
            .apply {
                // Hide "Lihat Error" button if no errors
                if (result.errorCount == 0) {
                    setNeutralButton(null, null)
                }
            }
            .show()
    }

    private fun showErrorDialog(errors: List<String>) {
        val errorMessage = errors.take(10).joinToString("\n")
        val additionalErrors = if (errors.size > 10) "\n\n... dan ${errors.size - 10} error lainnya" else ""

        AlertDialog.Builder(requireContext())
            .setTitle("Error Import")
            .setMessage(errorMessage + additionalErrors)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun importProducts(result: com.example.grosirku.database.ImportResult) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Insert all validated products
                withContext(Dispatchers.IO) {
                    repository.insertAll(result.products)
                }

                val message = if (result.errorCount > 0) {
                    "${result.successCount} produk berhasil diimport, ${result.errorCount} gagal"
                } else {
                    "✅ ${result.successCount} produk berhasil diimport"
                }

                Toast.makeText(
                    requireContext(),
                    message,
                    Toast.LENGTH_LONG
                ).show()

                // Refresh product list
                loadProducts()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Error menyimpan produk: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // ========== STOCK ADJUSTMENT ==========

    private fun showStockAdjustmentDialog(product: Product) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_stock_adjustment, null)

        val tvProductInfo = dialogView.findViewById<TextView>(R.id.tvProductInfo)
        val tvCurrentStock = dialogView.findViewById<TextView>(R.id.tvCurrentStock)
        val rgAdjustmentType = dialogView.findViewById<RadioGroup>(R.id.rgAdjustmentType)
        val rbAdd = dialogView.findViewById<RadioButton>(R.id.rbAdd)
        val etAdjustmentAmount = dialogView.findViewById<TextInputEditText>(R.id.etAdjustmentAmount)
        val spinnerReason = dialogView.findViewById<Spinner>(R.id.spinnerReason)
        val tvNewStock = dialogView.findViewById<TextView>(R.id.tvNewStock)

        // Set product info
        tvProductInfo.text = "Produk: ${product.name}"
        tvCurrentStock.text = "Stock Saat Ini: ${product.stock} ${product.unit}"

        // Setup reason spinner
        val reasons = arrayOf("Restock", "Rusak", "Kadaluarsa", "Koreksi", "Lainnya")
        val reasonAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, reasons)
        reasonAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerReason.adapter = reasonAdapter

        // Calculate new stock preview
        val calculateNewStock = {
            val adjustmentAmount = etAdjustmentAmount.text.toString().toIntOrNull() ?: 0
            val isAdd = rbAdd.isChecked
            val newStock = if (isAdd) {
                product.stock + adjustmentAmount
            } else {
                product.stock - adjustmentAmount
            }

            tvNewStock.text = "Stock Baru: $newStock ${product.unit}"

            // Color coding for new stock
            when {
                newStock < 0 -> {
                    tvNewStock.setTextColor(android.graphics.Color.parseColor("#F44336"))
                }
                newStock <= product.minStock -> {
                    tvNewStock.setTextColor(android.graphics.Color.parseColor("#FF9800"))
                }
                else -> {
                    tvNewStock.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                }
            }
        }

        // Listeners for real-time calculation
        rgAdjustmentType.setOnCheckedChangeListener { _, _ ->
            calculateNewStock()
        }

        etAdjustmentAmount.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                calculateNewStock()
            }
        })

        AlertDialog.Builder(requireContext())
            .setTitle("📦 Penyesuaian Stock")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                adjustStock(product, dialogView)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun adjustStock(product: Product, dialogView: View) {
        val rgAdjustmentType = dialogView.findViewById<RadioGroup>(R.id.rgAdjustmentType)
        val rbAdd = dialogView.findViewById<RadioButton>(R.id.rbAdd)
        val etAdjustmentAmount = dialogView.findViewById<TextInputEditText>(R.id.etAdjustmentAmount)
        val spinnerReason = dialogView.findViewById<Spinner>(R.id.spinnerReason)
        val etNotes = dialogView.findViewById<TextInputEditText>(R.id.etNotes)

        val adjustmentAmount = etAdjustmentAmount.text.toString().toIntOrNull() ?: 0

        if (adjustmentAmount <= 0) {
            Toast.makeText(
                requireContext(),
                "Mohon isi jumlah penyesuaian dengan benar",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val isAdd = rbAdd.isChecked
        val newStock = if (isAdd) {
            product.stock + adjustmentAmount
        } else {
            product.stock - adjustmentAmount
        }

        // Validate new stock
        if (newStock < 0) {
            Toast.makeText(
                requireContext(),
                "⚠️ Stock tidak boleh negatif! Stock saat ini: ${product.stock}",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val updatedProduct = product.copy(stock = newStock)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.update(updatedProduct)
                }

                val adjustmentType = if (isAdd) "ditambah" else "dikurangi"
                val message = "✅ Stock ${product.name} $adjustmentType $adjustmentAmount ${product.unit}\n" +
                        "Stock baru: $newStock ${product.unit}"

                Toast.makeText(
                    requireContext(),
                    message,
                    Toast.LENGTH_LONG
                ).show()
                loadProducts()

                // Refresh badge in DashboardActivity
                (activity as? DashboardActivity)?.updateLowStockBadge()

                // Show alert if low stock
                if (newStock <= product.minStock && newStock > 0) {
                    Toast.makeText(
                        requireContext(),
                        "⚠️ Peringatan: Stock ${product.name} di bawah minimum ($newStock <= ${product.minStock})",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
