package com.example.grosirku

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment

class PaymentSettingsFragment : Fragment() {

    private lateinit var etAccountHolder: EditText
    private lateinit var etBCAAccount: EditText
    private lateinit var etMandiriAccount: EditText
    private lateinit var etGoPay: EditText
    private lateinit var etOVO: EditText
    private lateinit var etDANA: EditText
    private lateinit var btnSave: Button

    private lateinit var prefs: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_payment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        initPreferences()
        loadSavedSettings()
        setupListeners()
    }

    private fun initViews(view: View) {
        etAccountHolder = view.findViewById(R.id.etAccountHolder)
        etBCAAccount = view.findViewById(R.id.etBCAAccount)
        etMandiriAccount = view.findViewById(R.id.etMandiriAccount)
        etGoPay = view.findViewById(R.id.etGoPay)
        etOVO = view.findViewById(R.id.etOVO)
        etDANA = view.findViewById(R.id.etDANA)
        btnSave = view.findViewById(R.id.btnSave)
    }

    private fun initPreferences() {
        prefs = requireContext().getSharedPreferences("PaymentSettings", Context.MODE_PRIVATE)
    }

    private fun loadSavedSettings() {
        // Load saved values or use dummy data as default
        etAccountHolder.setText(prefs.getString("account_holder", "Toko GrosirKu"))
        etBCAAccount.setText(prefs.getString("bca_account", "1234567890"))
        etMandiriAccount.setText(prefs.getString("mandiri_account", "0987654321"))
        etGoPay.setText(prefs.getString("gopay_number", "0812-3456-7890"))
        etOVO.setText(prefs.getString("ovo_number", "0812-3456-7890"))
        etDANA.setText(prefs.getString("dana_number", "0812-3456-7890"))
    }

    private fun setupListeners() {
        btnSave.setOnClickListener {
            saveSettings()
        }
    }

    private fun saveSettings() {
        val accountHolder = etAccountHolder.text.toString().trim()
        val bcaAccount = etBCAAccount.text.toString().trim()
        val mandiriAccount = etMandiriAccount.text.toString().trim()
        val gopayNumber = etGoPay.text.toString().trim()
        val ovoNumber = etOVO.text.toString().trim()
        val danaNumber = etDANA.text.toString().trim()

        // Validation
        if (accountHolder.isEmpty()) {
            Toast.makeText(requireContext(), "Nama pemilik rekening harus diisi", Toast.LENGTH_SHORT).show()
            return
        }

        // Save to SharedPreferences
        prefs.edit().apply {
            putString("account_holder", accountHolder)
            putString("bca_account", bcaAccount.ifEmpty { "1234567890" })
            putString("mandiri_account", mandiriAccount.ifEmpty { "0987654321" })
            putString("gopay_number", gopayNumber.ifEmpty { "0812-3456-7890" })
            putString("ovo_number", ovoNumber.ifEmpty { "0812-3456-7890" })
            putString("dana_number", danaNumber.ifEmpty { "0812-3456-7890" })
            apply()
        }

        Toast.makeText(
            requireContext(),
            "✅ Pengaturan pembayaran berhasil disimpan",
            Toast.LENGTH_SHORT
        ).show()
    }
}
