package com.example.grosirku

import android.app.Dialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Window
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import java.text.NumberFormat
import java.util.*

class PaymentInfoDialog(
    context: Context,
    private val paymentMethod: String,
    private val totalAmount: Double,
    private val onPaymentConfirmed: () -> Unit,
    private val onPaymentCancelled: () -> Unit
) : Dialog(context) {

    private lateinit var tvTitle: TextView
    private lateinit var tvInstruction: TextView
    private lateinit var layoutPaymentInfo: LinearLayout
    private lateinit var tvTotal: TextView
    private lateinit var btnConfirm: Button
    private lateinit var btnCancel: Button

    private val prefs: SharedPreferences = context.getSharedPreferences("PaymentSettings", Context.MODE_PRIVATE)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(R.layout.dialog_payment_info)

        initViews()
        setupPaymentInfo()
        setupListeners()
    }

    private fun initViews() {
        tvTitle = findViewById(R.id.tvDialogTitle)
        tvInstruction = findViewById(R.id.tvInstruction)
        layoutPaymentInfo = findViewById(R.id.layoutPaymentInfo)
        tvTotal = findViewById(R.id.tvTotal)
        btnConfirm = findViewById(R.id.btnConfirm)
        btnCancel = findViewById(R.id.btnCancel)
    }

    private fun setupPaymentInfo() {
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        tvTotal.text = "Total: ${formatRupiah.format(totalAmount)}"

        when (paymentMethod) {
            "Transfer" -> {
                tvTitle.text = "Pembayaran via Transfer Bank"
                tvInstruction.text = "Minta customer transfer ke salah satu rekening:"
                showBankAccounts()
            }
            "QRIS" -> {
                tvTitle.text = "Pembayaran via QRIS"
                tvInstruction.text = "Scan QR Code berikut:"
                showQRISInfo()
            }
            "E-Wallet" -> {
                tvTitle.text = "Pembayaran via E-Wallet"
                tvInstruction.text = "Transfer ke nomor E-Wallet:"
                showEWalletInfo()
            }
            else -> {
                tvTitle.text = "Informasi Pembayaran"
                tvInstruction.text = "Metode pembayaran tidak dikenal"
            }
        }
    }

    private fun showBankAccounts() {
        layoutPaymentInfo.removeAllViews()

        // Get saved bank accounts or use dummy data
        val bcaAccount = prefs.getString("bca_account", "1234567890") ?: "1234567890"
        val mandiriAccount = prefs.getString("mandiri_account", "0987654321") ?: "0987654321"
        val accountHolder = prefs.getString("account_holder", "Toko GrosirKu") ?: "Toko GrosirKu"

        // BCA Card
        addAccountCard("Bank BCA", bcaAccount, accountHolder)

        // Mandiri Card
        addAccountCard("Bank Mandiri", mandiriAccount, accountHolder)
    }

    private fun addAccountCard(bankName: String, accountNumber: String, holderName: String) {
        val cardView = LayoutInflater.from(context).inflate(R.layout.item_bank_account, null) as CardView

        val tvBankName = cardView.findViewById<TextView>(R.id.tvBankName)
        val tvAccountNumber = cardView.findViewById<TextView>(R.id.tvAccountNumber)
        val tvAccountHolder = cardView.findViewById<TextView>(R.id.tvAccountHolder)

        tvBankName.text = bankName
        tvAccountNumber.text = accountNumber
        tvAccountHolder.text = "a.n. $holderName"

        layoutPaymentInfo.addView(cardView)
    }

    private fun showQRISInfo() {
        layoutPaymentInfo.removeAllViews()

        val qrisView = LayoutInflater.from(context).inflate(R.layout.item_qris_info, null)
        val tvQRISInfo = qrisView.findViewById<TextView>(R.id.tvQRISInfo)

        tvQRISInfo.text = """
            📱 QRIS DUMMY

            Toko GrosirKu

            Scan QR Code untuk pembayaran
            (Fitur QR Code akan ditambahkan)
        """.trimIndent()

        layoutPaymentInfo.addView(qrisView)
    }

    private fun showEWalletInfo() {
        layoutPaymentInfo.removeAllViews()

        // Get saved e-wallet numbers or use dummy data
        val gopayNumber = prefs.getString("gopay_number", "0812-3456-7890") ?: "0812-3456-7890"
        val ovoNumber = prefs.getString("ovo_number", "0812-3456-7890") ?: "0812-3456-7890"
        val danaNumber = prefs.getString("dana_number", "0812-3456-7890") ?: "0812-3456-7890"

        addEWalletCard("GoPay", gopayNumber)
        addEWalletCard("OVO", ovoNumber)
        addEWalletCard("DANA", danaNumber)
    }

    private fun addEWalletCard(walletName: String, phoneNumber: String) {
        val cardView = LayoutInflater.from(context).inflate(R.layout.item_ewallet_info, null) as CardView

        val tvWalletName = cardView.findViewById<TextView>(R.id.tvWalletName)
        val tvPhoneNumber = cardView.findViewById<TextView>(R.id.tvPhoneNumber)

        tvWalletName.text = walletName
        tvPhoneNumber.text = phoneNumber

        layoutPaymentInfo.addView(cardView)
    }

    private fun setupListeners() {
        btnConfirm.setOnClickListener {
            onPaymentConfirmed()
            dismiss()
        }

        btnCancel.setOnClickListener {
            onPaymentCancelled()
            dismiss()
        }
    }
}
