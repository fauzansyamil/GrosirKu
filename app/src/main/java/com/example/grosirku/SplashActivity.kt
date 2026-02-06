package com.example.grosirku

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    private lateinit var ivLogo: ImageView
    private lateinit var tvAppName: TextView
    private lateinit var tvTagline: TextView

    private val handler = Handler(Looper.getMainLooper())
    private val navigationRunnable = Runnable {
        val intent = Intent(this@SplashActivity, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }

    companion object {
        private const val SPLASH_DELAY: Long = 3000
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        initViews()
        applyAnimations()
        navigateToLogin()
    }

    private fun initViews() {
        ivLogo = findViewById(R.id.ivLogo)
        tvAppName = findViewById(R.id.tvAppName)
        tvTagline = findViewById(R.id.tvTagline)
    }

    private fun applyAnimations() {
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        val scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up)

        ivLogo.startAnimation(scaleUp)
        tvAppName.startAnimation(fadeIn)
        tvTagline.startAnimation(fadeIn)
    }

    private fun navigateToLogin() {
        handler.postDelayed(navigationRunnable, SPLASH_DELAY)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(navigationRunnable)
    }
}