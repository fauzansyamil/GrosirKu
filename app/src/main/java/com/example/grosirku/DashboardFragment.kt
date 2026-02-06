package com.example.grosirku

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import java.io.File
import java.text.NumberFormat
import java.util.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.grosirku.database.Transaction
import com.example.grosirku.database.TransactionRepository
import com.example.grosirku.database.ProductRepository
import com.example.grosirku.database.DummyData
import com.example.grosirku.database.ReceiptGenerator

class DashboardFragment : Fragment() {

    // Deklarasi Views
    private lateinit var ivTransactionIcon: ImageView
    private lateinit var tvTransactionTitle: TextView
    private lateinit var etItemName: AutoCompleteTextView
    private lateinit var etQuantity: EditText
    private lateinit var etPrice: EditText
    private lateinit var tvSubtotal: TextView
    private lateinit var tvDiscount: TextView
    private lateinit var tvTotal: TextView
    private lateinit var rgCategory: RadioGroup
    private lateinit var rbSembako: RadioButton
    private lateinit var rbMinuman: RadioButton
    private lateinit var rbMakanan: RadioButton
    private lateinit var rbLainnya: RadioButton
    private lateinit var cbPromo: CheckBox
    private lateinit var toggleCashierMode: ToggleButton
    private lateinit var switchPrint: Switch
    private lateinit var datePicker: DatePicker
    private lateinit var timePicker: TimePicker
    private lateinit var btnProcess: Button

    // Discount views
    private lateinit var rgDiscountType: RadioGroup
    private lateinit var rbDiscountNone: RadioButton
    private lateinit var rbDiscountPercentage: RadioButton
    private lateinit var rbDiscountFixed: RadioButton
    private lateinit var tilDiscountValue: com.google.android.material.textfield.TextInputLayout
    private lateinit var etDiscountValue: com.google.android.material.textfield.TextInputEditText
    private lateinit var tvDiscountPreview: TextView

    // Payment views
    private lateinit var rgPaymentMethod: RadioGroup
    private lateinit var rbCash: RadioButton
    private lateinit var rbTransfer: RadioButton
    private lateinit var rbQRIS: RadioButton
    private lateinit var rbEWallet: RadioButton
    private lateinit var layoutAmountPaid: ViewGroup
    private lateinit var etAmountPaid: EditText
    private lateinit var tvChange: TextView

    // Repository
    private lateinit var repository: TransactionRepository
    private lateinit var productRepository: ProductRepository
    private lateinit var customerRepository: com.example.grosirku.database.CustomerRepository

    // Product Adapter
    private lateinit var productAdapter: ProductAutocompleteAdapter
    private var selectedProduct: com.example.grosirku.database.Product? = null

    // Customer selection
    private lateinit var actvCustomer: AutoCompleteTextView
    private var selectedCustomer: com.example.grosirku.database.Customer? = null

    // Last saved transaction ID
    private var lastTransactionId: Long = 0


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_dashboard, container, false)

        // Init repository
        repository = TransactionRepository(requireContext())
        productRepository = ProductRepository(requireContext())
        customerRepository = com.example.grosirku.database.CustomerRepository(requireContext())

        initViews(view)
        setupListeners()

        // Initialize dummy data on first run
        initializeDummyData()

        // Setup autocomplete
        setupAutoComplete()
        setupCustomerAutoComplete()

        return view
    }

    private fun initViews(view: View) {
        ivTransactionIcon = view.findViewById(R.id.ivTransactionIcon)
        tvTransactionTitle = view.findViewById(R.id.tvTransactionTitle)
        etItemName = view.findViewById(R.id.etItemName)
        etQuantity = view.findViewById(R.id.etQuantity)
        etPrice = view.findViewById(R.id.etPrice)
        tvSubtotal = view.findViewById(R.id.tvSubtotal)
        tvDiscount = view.findViewById(R.id.tvDiscount)
        tvTotal = view.findViewById(R.id.tvTotal)
        rgCategory = view.findViewById(R.id.rgCategory)
        rbSembako = view.findViewById(R.id.rbSembako)
        rbMinuman = view.findViewById(R.id.rbMinuman)
        rbMakanan = view.findViewById(R.id.rbMakanan)
        rbLainnya = view.findViewById(R.id.rbLainnya)
        cbPromo = view.findViewById(R.id.cbPromo)
        toggleCashierMode = view.findViewById(R.id.toggleCashierMode)
        switchPrint = view.findViewById(R.id.switchPrint)
        datePicker = view.findViewById(R.id.datePicker)
        timePicker = view.findViewById(R.id.timePicker)
        btnProcess = view.findViewById(R.id.btnProcess)

        // Discount views
        rgDiscountType = view.findViewById(R.id.rgDiscountType)
        rbDiscountNone = view.findViewById(R.id.rbDiscountNone)
        rbDiscountPercentage = view.findViewById(R.id.rbDiscountPercentage)
        rbDiscountFixed = view.findViewById(R.id.rbDiscountFixed)
        tilDiscountValue = view.findViewById(R.id.tilDiscountValue)
        etDiscountValue = view.findViewById(R.id.etDiscountValue)
        tvDiscountPreview = view.findViewById(R.id.tvDiscountPreview)

        // Payment views
        rgPaymentMethod = view.findViewById(R.id.rgPaymentMethod)
        rbCash = view.findViewById(R.id.rbCash)
        rbTransfer = view.findViewById(R.id.rbTransfer)
        rbQRIS = view.findViewById(R.id.rbQRIS)
        rbEWallet = view.findViewById(R.id.rbEWallet)
        layoutAmountPaid = view.findViewById(R.id.layoutAmountPaid)
        etAmountPaid = view.findViewById(R.id.etAmountPaid)
        tvChange = view.findViewById(R.id.tvChange)

        // Customer selection (optional)
        actvCustomer = view.findViewById(R.id.actvCustomer)

        // Fix DatePicker and TimePicker text colors
        fixDateTimePickerColors()
    }

    private fun fixDateTimePickerColors() {
        // Fix DatePicker text color
        setTextColorRecursively(datePicker, android.graphics.Color.BLACK)

        // Fix TimePicker text color
        setTextColorRecursively(timePicker, android.graphics.Color.BLACK)
    }

    private fun setTextColorRecursively(view: View, color: Int) {
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                setTextColorRecursively(view.getChildAt(i), color)
            }
        } else if (view is TextView) {
            view.setTextColor(color)
        } else if (view is EditText) {
            view.setTextColor(color)
        }
    }

    private fun setupListeners() {
        // Auto calculate saat user ketik
        val textWatcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                calculateTotal()
            }
        }

        etQuantity.addTextChangedListener(textWatcher)
        etPrice.addTextChangedListener(textWatcher)

        // Listener untuk checkbox promo
        cbPromo.setOnCheckedChangeListener { _, _ ->
            calculateTotal()
        }

        // Discount type listener
        rgDiscountType.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbDiscountNone -> {
                    tilDiscountValue.visibility = View.GONE
                    tvDiscountPreview.visibility = View.GONE
                    etDiscountValue.text?.clear()
                }
                R.id.rbDiscountPercentage -> {
                    tilDiscountValue.visibility = View.VISIBLE
                    tilDiscountValue.hint = "Nilai % (contoh: 10 untuk 10%)"
                    etDiscountValue.text?.clear()
                }
                R.id.rbDiscountFixed -> {
                    tilDiscountValue.visibility = View.VISIBLE
                    tilDiscountValue.hint = "Jumlah Rupiah (contoh: 5000)"
                    etDiscountValue.text?.clear()
                }
            }
            calculateTotal()
        }

        // Discount value listener
        etDiscountValue.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                calculateTotal()
            }
        })

        // Payment method listener
        rgPaymentMethod.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbCash -> {
                    layoutAmountPaid.visibility = View.VISIBLE
                }
                else -> {
                    layoutAmountPaid.visibility = View.GONE
                    etAmountPaid.text.clear()
                    tvChange.text = "Rp 0"
                }
            }
        }

        // Amount paid listener (calculate change)
        etAmountPaid.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                calculateChange()
            }
        })

        // Button proses
        btnProcess.setOnClickListener {
            processTransaction()
        }
    }

    private fun calculateTotal() {
        val quantity = etQuantity.text.toString().toIntOrNull() ?: 0
        val price = etPrice.text.toString().toDoubleOrNull() ?: 0.0

        // 1. Calculate base subtotal
        val subtotal = quantity * price

        // 2. Apply promo discount if checked (existing 10% logic)
        val promoDiscount = if (cbPromo.isChecked) {
            subtotal * 0.1 // 10% promo discount
        } else {
            0.0
        }

        // 3. Apply additional discount based on type
        var additionalDiscount = 0.0
        var discountError: String? = null

        when (rgDiscountType.checkedRadioButtonId) {
            R.id.rbDiscountPercentage -> {
                val discountValue = etDiscountValue.text.toString().toDoubleOrNull() ?: 0.0
                if (discountValue > 0) {
                    // Validate percentage range
                    if (discountValue > 100) {
                        discountError = "Diskon tidak boleh lebih dari 100%"
                        additionalDiscount = 0.0
                    } else {
                        additionalDiscount = subtotal * (discountValue / 100.0)
                    }
                }
            }
            R.id.rbDiscountFixed -> {
                val discountValue = etDiscountValue.text.toString().toDoubleOrNull() ?: 0.0
                if (discountValue > 0) {
                    // Validate fixed amount doesn't exceed subtotal
                    if (discountValue > subtotal) {
                        discountError = "Potongan tidak boleh lebih dari subtotal"
                        additionalDiscount = subtotal // Max out at subtotal
                    } else {
                        additionalDiscount = discountValue
                    }
                }
            }
            R.id.rbDiscountNone -> {
                additionalDiscount = 0.0
            }
        }

        // Show or hide error
        if (discountError != null) {
            tilDiscountValue.error = discountError
        } else {
            tilDiscountValue.error = null
        }

        // 4. Calculate total discount amount
        val totalDiscountAmount = promoDiscount + additionalDiscount

        // 5. Calculate final total
        val finalTotal = subtotal - totalDiscountAmount

        // Format ke Rupiah
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        // Update UI
        tvSubtotal.text = formatRupiah.format(subtotal)
        tvDiscount.text = formatRupiah.format(totalDiscountAmount)
        tvTotal.text = formatRupiah.format(finalTotal)

        // Update discount preview
        if (additionalDiscount > 0) {
            tvDiscountPreview.visibility = View.VISIBLE
            tvDiscountPreview.text = "Hemat: ${formatRupiah.format(additionalDiscount)}"
        } else {
            tvDiscountPreview.visibility = View.GONE
        }

        // Recalculate change if cash payment
        if (rbCash.isChecked) {
            calculateChange()
        }
    }

    private fun calculateChange() {
        val amountPaid = etAmountPaid.text.toString().toDoubleOrNull() ?: 0.0
        val totalText = tvTotal.text.toString()
            .replace("Rp", "")
            .replace(".", "")
            .replace(",", ".")
            .trim()
        val total = totalText.toDoubleOrNull() ?: 0.0

        val change = amountPaid - total

        // Format ke Rupiah
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        tvChange.text = formatRupiah.format(if (change > 0) change else 0.0)
    }

    private fun processTransaction() {
        val itemName = etItemName.text.toString().trim()
        val quantity = etQuantity.text.toString().trim()
        val price = etPrice.text.toString().trim()

        // Validasi
        if (itemName.isEmpty() || quantity.isEmpty() || price.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Mohon isi Nama Barang, Jumlah, dan Harga",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Get payment method
        val paymentMethod = when (rgPaymentMethod.checkedRadioButtonId) {
            R.id.rbCash -> "Cash"
            R.id.rbTransfer -> "Transfer"
            R.id.rbQRIS -> "QRIS"
            R.id.rbEWallet -> "E-Wallet"
            else -> "Cash"
        }

        // Show payment info dialog for non-cash payments
        if (paymentMethod != "Cash") {
            // Get total amount
            val totalText = tvTotal.text.toString()
                .replace("Rp", "")
                .replace(".", "")
                .replace(",", ".")
                .trim()
            val total = totalText.toDoubleOrNull() ?: 0.0

            // Show payment info dialog
            val dialog = PaymentInfoDialog(
                requireContext(),
                paymentMethod,
                total,
                onPaymentConfirmed = {
                    // Customer has paid, continue processing
                    continueProcessTransaction()
                },
                onPaymentCancelled = {
                    // Transaction cancelled
                    Toast.makeText(
                        requireContext(),
                        "Transaksi dibatalkan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
            dialog.show()
            return
        }

        // Validate cash payment
        if (paymentMethod == "Cash") {
            val amountPaidStr = etAmountPaid.text.toString().trim()
            if (amountPaidStr.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "Mohon isi Jumlah Dibayar untuk pembayaran Cash",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            val amountPaid = amountPaidStr.toDoubleOrNull() ?: 0.0
            val totalText = tvTotal.text.toString()
                .replace("Rp", "")
                .replace(".", "")
                .replace(",", ".")
                .trim()
            val total = totalText.toDoubleOrNull() ?: 0.0

            if (amountPaid < total) {
                Toast.makeText(
                    requireContext(),
                    "Jumlah dibayar kurang dari total!",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        }

        // Continue with normal processing for Cash
        continueProcessTransaction()
    }

    private fun continueProcessTransaction() {
        val itemName = etItemName.text.toString().trim()
        val quantity = etQuantity.text.toString().trim()
        val price = etPrice.text.toString().trim()

        // Check stock availability before processing
        val quantityInt = quantity.toIntOrNull() ?: 0
        if (selectedProduct != null && quantityInt > 0) {
            // Validate stock for selected product
            if (selectedProduct!!.stock < quantityInt) {
                Toast.makeText(
                    requireContext(),
                    "⚠️ Stock tidak cukup!\nStock tersedia: ${selectedProduct!!.stock} ${selectedProduct!!.unit}\nDiminta: $quantityInt ${selectedProduct!!.unit}",
                    Toast.LENGTH_LONG
                ).show()
                return
            }
        }

        // Get payment method
        val paymentMethod = when (rgPaymentMethod.checkedRadioButtonId) {
            R.id.rbCash -> "Cash"
            R.id.rbTransfer -> "Transfer"
            R.id.rbQRIS -> "QRIS"
            R.id.rbEWallet -> "E-Wallet"
            else -> "Cash"
        }

        // Ambil data lainnya
        val selectedCategoryId = rgCategory.checkedRadioButtonId
        val selectedCategory = when (selectedCategoryId) {
            R.id.rbSembako -> "Sembako"
            R.id.rbMinuman -> "Minuman"
            R.id.rbMakanan -> "Makanan"
            R.id.rbLainnya -> "Lainnya"
            else -> "Tidak ada kategori"
        }

        val isPromo = cbPromo.isChecked
        val promoStatus = if (isPromo) "Ya (Diskon 10%)" else "Tidak"

        val cashierMode = toggleCashierMode.isChecked
        val cashierModeStatus = if (cashierMode) "Aktif" else "Tidak Aktif"

        val printReceipt = switchPrint.isChecked
        val printStatus = if (printReceipt) "Ya" else "Tidak"

        val day = datePicker.dayOfMonth
        val month = datePicker.month + 1
        val year = datePicker.year
        val selectedDate = String.format("%02d/%02d/%04d", day, month, year)

        val hour = if (android.os.Build.VERSION.SDK_INT >= 23) {
            timePicker.hour
        } else {
            timePicker.currentHour
        }
        val minute = if (android.os.Build.VERSION.SDK_INT >= 23) {
            timePicker.minute
        } else {
            timePicker.currentMinute
        }
        val selectedTime = String.format("%02d:%02d", hour, minute)

        // Ambil nilai total dari TextView
        val subtotal = tvSubtotal.text.toString()
        val discount = tvDiscount.text.toString()
        val total = tvTotal.text.toString()

        // Calculate payment details
        val amountPaid = if (paymentMethod == "Cash") {
            etAmountPaid.text.toString().toDoubleOrNull() ?: 0.0
        } else {
            // For non-cash, amount paid equals total
            val totalText = tvTotal.text.toString()
                .replace("Rp", "")
                .replace(".", "")
                .replace(",", ".")
                .trim()
            totalText.toDoubleOrNull() ?: 0.0
        }

        val changeText = tvChange.text.toString()
        val change = if (paymentMethod == "Cash") {
            changeText.replace("Rp", "")
                .replace(".", "")
                .replace(",", ".")
                .trim()
                .toDoubleOrNull() ?: 0.0
        } else {
            0.0
        }

        // Simpan ke database (will auto-deduct stock if product selected)
        saveToDatabase(
            itemName,
            quantity.toInt(),
            price.toDouble(),
            selectedCategory,
            isPromo,
            cashierMode,
            printReceipt,
            selectedDate,
            selectedTime,
            paymentMethod,
            amountPaid,
            change
        )

        showTransactionSummary(
            itemName,
            quantity,
            price,
            selectedCategory,
            promoStatus,
            cashierModeStatus,
            printStatus,
            selectedDate,
            selectedTime,
            subtotal,
            discount,
            total,
            paymentMethod,
            if (paymentMethod == "Cash") NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(amountPaid) else "-",
            if (paymentMethod == "Cash") changeText else "-"
        )
    }

    private fun showTransactionSummary(
        itemName: String,
        quantity: String,
        price: String,
        category: String,
        promo: String,
        cashierMode: String,
        print: String,
        date: String,
        time: String,
        subtotal: String,
        discount: String,
        total: String,
        paymentMethod: String,
        amountPaid: String,
        change: String
    ) {
        val message = """
            DETAIL TRANSAKSI
            ═══════════════════════════

            Nama Barang: $itemName
            Jumlah: $quantity
            Harga Satuan: Rp $price
            Kategori: $category

            ───────────────────────────
            Subtotal: $subtotal
            Barang Promo: $promo
            Diskon: $discount
            ───────────────────────────
            TOTAL BAYAR: $total
            ═══════════════════════════

            Metode Pembayaran: $paymentMethod
            Jumlah Dibayar: $amountPaid
            Kembalian: $change

            Mode Kasir: $cashierMode
            Cetak Struk: $print
            Tanggal: $date
            Waktu: $time
        """.trimIndent()

        AlertDialog.Builder(requireContext())
            .setTitle("💰 Data Transaksi")
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                resetForm()
            }
            .setNeutralButton("📤 Kirim Struk") { _, _ ->
                // Generate and share receipt for the last transaction
                shareLastReceipt()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }

    private fun resetForm() {
        etItemName.text.clear()
        etQuantity.text.clear()
        etPrice.text.clear()
        rgCategory.check(R.id.rbSembako)
        cbPromo.isChecked = false
        toggleCashierMode.isChecked = false
        switchPrint.isChecked = false

        // Reset discount fields
        rgDiscountType.check(R.id.rbDiscountNone)
        etDiscountValue.text?.clear()
        tilDiscountValue.visibility = View.GONE
        tvDiscountPreview.visibility = View.GONE
        tilDiscountValue.error = null

        // Reset payment fields
        rgPaymentMethod.check(R.id.rbCash)
        etAmountPaid.text.clear()
        tvChange.text = "Rp 0"
        layoutAmountPaid.visibility = View.VISIBLE

        // Reset customer selection
        actvCustomer.text.clear()
        selectedCustomer = null

        // Reset display total
        tvSubtotal.text = "Rp 0"
        tvDiscount.text = "Rp 0"
        tvTotal.text = "Rp 0"

        val currentDate = Calendar.getInstance()
        datePicker.updateDate(
            currentDate.get(Calendar.YEAR),
            currentDate.get(Calendar.MONTH),
            currentDate.get(Calendar.DAY_OF_MONTH)
        )
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            timePicker.hour = currentDate.get(Calendar.HOUR_OF_DAY)
            timePicker.minute = currentDate.get(Calendar.MINUTE)
        } else {
            timePicker.currentHour = currentDate.get(Calendar.HOUR_OF_DAY)
            timePicker.currentMinute = currentDate.get(Calendar.MINUTE)
        }

        Toast.makeText(requireContext(), "Form direset", Toast.LENGTH_SHORT).show()
    }

    private fun saveToDatabase(
        itemName: String,
        quantity: Int,
        price: Double,
        category: String,
        isPromo: Boolean,
        cashierMode: Boolean,
        printReceipt: Boolean,
        date: String,
        time: String,
        paymentMethod: String,
        amountPaid: Double,
        change: Double
    ) {
        // Calculate values for saving
        val subtotal = quantity * price

        // Calculate promo discount (10%)
        val promoDiscount = if (isPromo) subtotal * 0.1 else 0.0

        // Calculate additional discount based on type
        var additionalDiscount = 0.0
        var discountType = "none"
        var discountValue = 0.0

        when (rgDiscountType.checkedRadioButtonId) {
            R.id.rbDiscountPercentage -> {
                discountType = "percentage"
                discountValue = etDiscountValue.text.toString().toDoubleOrNull() ?: 0.0
                if (discountValue > 0 && discountValue <= 100) {
                    additionalDiscount = subtotal * (discountValue / 100.0)
                }
            }
            R.id.rbDiscountFixed -> {
                discountType = "fixed"
                discountValue = etDiscountValue.text.toString().toDoubleOrNull() ?: 0.0
                if (discountValue > 0) {
                    additionalDiscount = kotlin.math.min(discountValue, subtotal)
                }
            }
            R.id.rbDiscountNone -> {
                discountType = "none"
                discountValue = 0.0
                additionalDiscount = 0.0
            }
        }

        // Calculate total discount amount
        val totalDiscountAmount = promoDiscount + additionalDiscount

        // Calculate final total
        val finalTotal = subtotal - totalDiscountAmount

        // Legacy discount field for backward compatibility (keep promo discount only)
        val legacyDiscount = promoDiscount

        // Buat object Transaction
        val transaction = Transaction(
            itemName = itemName,
            quantity = quantity,
            price = price,
            category = category,
            isPromo = isPromo,
            subtotal = subtotal,
            discount = legacyDiscount, // Legacy field - keep promo discount for backward compatibility
            total = finalTotal, // Total after all discounts
            cashierMode = cashierMode,
            printReceipt = printReceipt,
            date = date,
            time = time,
            paymentMethod = paymentMethod,
            amountPaid = amountPaid,
            change = change,
            paymentStatus = "Lunas",
            customerId = selectedCustomer?.id,
            customerName = selectedCustomer?.name,
            // New discount fields
            discountType = discountType,
            discountValue = discountValue,
            discountAmount = totalDiscountAmount,
            finalTotal = finalTotal
        )

        // Save ke database (async dengan coroutine)
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val id = withContext(Dispatchers.IO) {
                    repository.insert(transaction)
                }

                // Store the transaction ID for receipt generation
                lastTransactionId = id

                // Auto-deduct stock if product was selected
                if (selectedProduct != null) {
                    val newStock = selectedProduct!!.stock - quantity
                    val updatedProduct = selectedProduct!!.copy(stock = newStock)
                    withContext(Dispatchers.IO) {
                        productRepository.update(updatedProduct)
                    }

                    // Check if stock is low after deduction
                    val stockWarning = if (newStock <= selectedProduct!!.minStock && newStock > 0) {
                        "\n⚠️ Stock ${selectedProduct!!.name} tersisa $newStock ${selectedProduct!!.unit} (di bawah minimum)"
                    } else if (newStock == 0) {
                        "\n❌ Stock ${selectedProduct!!.name} habis!"
                    } else {
                        ""
                    }

                    // Update UI - already on Main dispatcher
                    Toast.makeText(
                        requireContext(),
                        "✅ Transaksi berhasil disimpan! (ID: $id)\n📦 Stock dikurangi: $quantity ${selectedProduct!!.unit}$stockWarning",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    // No product selected, just save transaction
                    Toast.makeText(
                        requireContext(),
                        "✅ Transaksi berhasil disimpan! (ID: $id)",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "❌ Error menyimpan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun initializeDummyData() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Check if products already exist
                val productCount = withContext(Dispatchers.IO) {
                    productRepository.getProductCount()
                }

                if (productCount == 0) {
                    // Insert dummy products
                    val dummyProducts = DummyData.getProducts()
                    withContext(Dispatchers.IO) {
                        productRepository.insertAll(dummyProducts)
                    }

                    Toast.makeText(
                        requireContext(),
                        "✅ ${dummyProducts.size} produk berhasil dimuat",
                        Toast.LENGTH_SHORT
                    ).show()
                    // Reload autocomplete after inserting dummy data
                    loadProductsForAutocomplete()
                } else {
                    // Products already exist, just load them
                    loadProductsForAutocomplete()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "❌ Error loading products: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun setupAutoComplete() {
        // Initialize adapter with empty list
        productAdapter = ProductAutocompleteAdapter(requireContext(), emptyList())
        etItemName.setAdapter(productAdapter)

        // Handle item selection
        etItemName.setOnItemClickListener { parent, _, position, _ ->
            val product = parent.getItemAtPosition(position) as com.example.grosirku.database.Product
            selectedProduct = product

            // Auto-fill price
            etPrice.setText(product.price.toInt().toString())

            // Auto-fill category
            when (product.category) {
                "Sembako" -> rgCategory.check(R.id.rbSembako)
                "Minuman" -> rgCategory.check(R.id.rbMinuman)
                "Makanan" -> rgCategory.check(R.id.rbMakanan)
                "Lainnya" -> rgCategory.check(R.id.rbLainnya)
            }

            // Set item name to product name
            etItemName.setText(product.name)
            etItemName.setSelection(product.name.length)

            // Calculate total automatically
            calculateTotal()
        }

        // Clear selected product when user types manually
        etItemName.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // If text doesn't match selected product, clear it
                if (selectedProduct != null && s.toString() != selectedProduct?.name) {
                    selectedProduct = null
                }
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun setupCustomerAutoComplete() {
        viewLifecycleOwner.lifecycleScope.launch {
            val customers = withContext(Dispatchers.IO) {
                customerRepository.getAllActiveCustomers()
            }
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                customers.map { it.name }
            )
            actvCustomer.setAdapter(adapter)
            actvCustomer.setOnItemClickListener { parent, _, position, _ ->
                val customerName = parent.getItemAtPosition(position) as String
                selectedCustomer = customers.find { it.name == customerName }
            }

            // Clear selected customer when user types manually
            actvCustomer.addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (selectedCustomer != null && s.toString() != selectedCustomer?.name) {
                        selectedCustomer = null
                    }
                }
                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }
    }

    private fun shareLastReceipt() {
        if (lastTransactionId == 0L) {
            Toast.makeText(
                requireContext(),
                "Tidak ada transaksi untuk dibagikan",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Show loading toast
        Toast.makeText(requireContext(), "Membuat struk...", Toast.LENGTH_SHORT).show()

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Get the transaction from database
                val transaction = withContext(Dispatchers.IO) {
                    repository.getTransactionById(lastTransactionId)
                }

                if (transaction == null) {
                    Toast.makeText(
                        requireContext(),
                        "Transaksi tidak ditemukan",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }

                // Generate receipt PDF
                val filePath = withContext(Dispatchers.IO) {
                    val receiptGenerator = ReceiptGenerator(requireContext())
                    receiptGenerator.generateReceipt(transaction)
                }

                // Share the receipt - already on Main dispatcher
                shareReceiptFile(filePath)
                // Reset form after sharing
                resetForm()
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

    private fun loadProductsForAutocomplete() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val products = withContext(Dispatchers.IO) {
                    productRepository.getAllActiveProducts()
                }
                productAdapter.updateProducts(products)
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Error loading products: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}