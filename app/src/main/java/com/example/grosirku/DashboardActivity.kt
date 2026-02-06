package com.example.grosirku

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.grosirku.database.ProductRepository
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DashboardActivity : AppCompatActivity() {

    private lateinit var tvDashboardTitle: TextView
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var productRepository: ProductRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        initViews()
        setupBottomNavigation()

        // Load default fragment (Dashboard/Transaksi)
        if (savedInstanceState == null) {
            loadFragment(DashboardFragment())
            tvDashboardTitle.text = "Transaksi"
        }

        // Load low stock badge
        updateLowStockBadge()
    }

    override fun onResume() {
        super.onResume()
        // Refresh badge when activity resumes
        updateLowStockBadge()
    }

    private fun initViews() {
        tvDashboardTitle = findViewById(R.id.tvDashboardTitle)
        bottomNavigation = findViewById(R.id.bottomNavigation)
        productRepository = ProductRepository(this)
    }

    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    loadFragment(DashboardFragment())
                    tvDashboardTitle.text = "Transaksi"
                    true
                }
                R.id.nav_analytics -> {
                    loadFragment(AnalyticsFragment())
                    tvDashboardTitle.text = "Analytics"
                    true
                }
                R.id.nav_history -> {
                    loadFragment(HistoryFragment())
                    tvDashboardTitle.text = "Riwayat"
                    true
                }
                R.id.nav_master_data -> {
                    loadFragment(MasterDataFragment())
                    tvDashboardTitle.text = "Master Data"
                    true
                }
                R.id.nav_settings -> {
                    loadFragment(SettingsFragment())
                    tvDashboardTitle.text = "Pengaturan"
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    fun updateLowStockBadge() {
        lifecycleScope.launch {
            try {
                val lowStockCount = withContext(Dispatchers.IO) {
                    productRepository.getLowStockCount()
                }

                // Update badges - already on Main dispatcher
                if (lowStockCount > 0) {
                    // Add badge to Analytics tab
                    val analyticsBadge = bottomNavigation.getOrCreateBadge(R.id.nav_analytics)
                    analyticsBadge.number = lowStockCount
                    analyticsBadge.isVisible = true

                    // Add badge to Master Data tab
                    val masterDataBadge = bottomNavigation.getOrCreateBadge(R.id.nav_master_data)
                    masterDataBadge.number = lowStockCount
                    masterDataBadge.isVisible = true
                } else {
                    // Remove badges if no low stock
                    bottomNavigation.removeBadge(R.id.nav_analytics)
                    bottomNavigation.removeBadge(R.id.nav_master_data)
                }
            } catch (e: Exception) {
                // Silently fail - badge is not critical
            }
        }
    }
}