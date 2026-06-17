package com.example.grosirku

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.grosirku.database.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvForgotPassword: TextView

    private lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        userRepository = UserRepository(applicationContext)

        initViews()
        setupListeners()
        seedDefaultUser()
    }

    private fun initViews() {
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvForgotPassword = findViewById(R.id.tvForgotPassword)
    }

    private fun setupListeners() {
        btnLogin.setOnClickListener {
            handleLogin()
        }

        tvForgotPassword.setOnClickListener {
            navigateToForgotPassword()
        }
    }

    /** Creates the default admin account on first run so the user can sign in. */
    private fun seedDefaultUser() {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                userRepository.ensureDefaultUser()
            }
        }
    }

    private fun handleLogin() {
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, getString(R.string.msg_empty_field), Toast.LENGTH_SHORT).show()
            return
        }

        btnLogin.isEnabled = false
        lifecycleScope.launch {
            val user = withContext(Dispatchers.IO) {
                userRepository.authenticate(username, password)
            }

            btnLogin.isEnabled = true

            if (user != null) {
                Toast.makeText(
                    this@LoginActivity,
                    getString(R.string.msg_login_success),
                    Toast.LENGTH_SHORT
                ).show()
                navigateToDashboard()
            } else {
                etPassword.text?.clear()
                Toast.makeText(
                    this@LoginActivity,
                    getString(R.string.msg_login_failed),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun navigateToForgotPassword() {
        val intent = Intent(this, ForgotPasswordActivity::class.java)
        startActivity(intent)
    }

    private fun navigateToDashboard() {
        val intent = Intent(this, DashboardActivity::class.java)
        startActivity(intent)
        finish()
    }
}
