package com.example.grosirku

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var btnLink: Button
    private lateinit var tvWebsiteLink: TextView

    companion object {
        private const val WEBSITE_URL = "https://itts.ac.id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        etEmail = findViewById(R.id.etEmail)
        btnLink = findViewById(R.id.btnLink)
        tvWebsiteLink = findViewById(R.id.tvWebsiteLink)
    }

    private fun setupListeners() {
        btnLink.setOnClickListener {
            handleLinkEmail()
        }

        tvWebsiteLink.setOnClickListener {
            openWebsite()
        }
    }

    private fun handleLinkEmail() {
        val email = etEmail.text.toString().trim()

        if (email.isEmpty()) {
            Toast.makeText(this, getString(R.string.msg_empty_field), Toast.LENGTH_SHORT).show()
            return
        }

        if (!isValidEmail(email)) {
            Toast.makeText(this, getString(R.string.msg_invalid_email), Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(
            this,
            "Link reset password telah dikirim ke $email",
            Toast.LENGTH_LONG
        ).show()

        finish()
    }

    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun openWebsite() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(WEBSITE_URL))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Tidak dapat membuka browser: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}