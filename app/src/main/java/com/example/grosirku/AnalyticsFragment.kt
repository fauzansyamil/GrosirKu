package com.example.grosirku

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.grosirku.database.TransactionRepository
import com.example.grosirku.database.ProductRepository
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class AnalyticsFragment : Fragment() {

    private lateinit var btnToday: Button
    private lateinit var btnYesterday: Button
    private lateinit var btn7Days: Button
    private lateinit var btn30Days: Button
    private lateinit var tvTotalSales: TextView
    private lateinit var tvTransactionCount: TextView
    private lateinit var tvPromoCount: TextView
    private lateinit var tvAverageTransaction: TextView
    private lateinit var tvSalesComparison: TextView
    private lateinit var barChart: BarChart
    private lateinit var layoutTopProducts: LinearLayout
    private lateinit var tvNoData: TextView
    private lateinit var cardLowStock: LinearLayout
    private lateinit var tvLowStockCount: TextView
    private lateinit var tvCriticalBadge: TextView

    private lateinit var repository: TransactionRepository
    private lateinit var productRepository: ProductRepository
    private var currentStartDate = ""
    private var currentEndDate = ""
    private var currentPeriod = "today" // Track current period: today, yesterday, 7days, 30days

    // Create new SimpleDateFormat instance each time to ensure thread-safety
    private fun getDateFormat(): SimpleDateFormat {
        return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_analytics, container, false)

        initViews(view)
        setupListeners()

        // Load today's data by default
        loadTodayData()
        loadLowStockData()

        return view
    }

    override fun onResume() {
        super.onResume()
        // Reload data when user returns to this fragment
        refreshCurrentView()
        loadLowStockData()
    }

    private fun refreshCurrentView() {
        // Reload data based on current period
        when (currentPeriod) {
            "today" -> loadTodayData()
            "yesterday" -> loadYesterdayData()
            "7days" -> load7DaysData()
            "30days" -> load30DaysData()
            else -> loadTodayData()
        }
    }

    private fun initViews(view: View) {
        btnToday = view.findViewById(R.id.btnToday)
        btnYesterday = view.findViewById(R.id.btnYesterday)
        btn7Days = view.findViewById(R.id.btn7Days)
        btn30Days = view.findViewById(R.id.btn30Days)
        tvTotalSales = view.findViewById(R.id.tvTotalSales)
        tvTransactionCount = view.findViewById(R.id.tvTransactionCount)
        tvPromoCount = view.findViewById(R.id.tvPromoCount)
        tvAverageTransaction = view.findViewById(R.id.tvAverageTransaction)
        tvSalesComparison = view.findViewById(R.id.tvSalesComparison)
        barChart = view.findViewById(R.id.barChart)
        layoutTopProducts = view.findViewById(R.id.layoutTopProducts)
        tvNoData = view.findViewById(R.id.tvNoData)
        cardLowStock = view.findViewById(R.id.cardLowStock)
        tvLowStockCount = view.findViewById(R.id.tvLowStockCount)
        tvCriticalBadge = view.findViewById(R.id.tvCriticalBadge)

        repository = TransactionRepository(requireContext())
        productRepository = ProductRepository(requireContext())
    }

    private fun setupListeners() {
        btnToday.setOnClickListener {
            currentPeriod = "today"
            setActiveButton(btnToday)
            loadTodayData()
        }

        btnYesterday.setOnClickListener {
            currentPeriod = "yesterday"
            setActiveButton(btnYesterday)
            loadYesterdayData()
        }

        btn7Days.setOnClickListener {
            currentPeriod = "7days"
            setActiveButton(btn7Days)
            load7DaysData()
        }

        btn30Days.setOnClickListener {
            currentPeriod = "30days"
            setActiveButton(btn30Days)
            load30DaysData()
        }

        cardLowStock.setOnClickListener {
            navigateToLowStockFragment()
        }
    }

    private fun setActiveButton(activeButton: Button) {
        val buttons = listOf(btnToday, btnYesterday, btn7Days, btn30Days)
        buttons.forEach { button ->
            if (button == activeButton) {
                button.setBackgroundResource(R.drawable.btn_primary)
                button.setTextColor(Color.WHITE)
            } else {
                button.setBackgroundResource(R.drawable.edit_text_bg)
                button.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_dark))
            }
        }
    }

    private fun loadTodayData() {
        val today = getDateFormat().format(Date())
        currentStartDate = today
        currentEndDate = today
        loadData(today, today, showComparison = true)
    }

    private fun loadYesterdayData() {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = getDateFormat().format(calendar.time)
        currentStartDate = yesterday
        currentEndDate = yesterday
        loadData(yesterday, yesterday, showComparison = false)
    }

    private fun load7DaysData() {
        val calendar = Calendar.getInstance()
        val endTimestamp = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR, -6)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTimestamp = calendar.timeInMillis
        loadDataByTimestamp(startTimestamp, endTimestamp, showComparison = false)
    }

    private fun load30DaysData() {
        val calendar = Calendar.getInstance()
        val endTimestamp = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR, -29)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTimestamp = calendar.timeInMillis
        loadDataByTimestamp(startTimestamp, endTimestamp, showComparison = false)
    }

    private fun loadData(startDate: String, endDate: String, showComparison: Boolean) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Get data
                val totalSales = withContext(Dispatchers.IO) {
                    repository.getTotalSalesRange(startDate, endDate)
                }
                val transactionCount = withContext(Dispatchers.IO) {
                    repository.getTransactionCountRange(startDate, endDate)
                }
                val averageTransaction = withContext(Dispatchers.IO) {
                    repository.getAverageTransaction(startDate, endDate)
                }
                val salesByCategory = withContext(Dispatchers.IO) {
                    repository.getSalesByCategory(startDate, endDate)
                }
                val topProducts = withContext(Dispatchers.IO) {
                    repository.getTopProducts(startDate, endDate)
                }

                // Get promo count (only for single day)
                val promoCount = if (startDate == endDate) {
                    withContext(Dispatchers.IO) {
                        repository.getPromoCountToday(startDate)
                    }
                } else {
                    0 // For range, we don't show promo count
                }

                // Get comparison (only for today)
                var comparisonText = ""
                if (showComparison) {
                    val calendar = Calendar.getInstance()
                    calendar.add(Calendar.DAY_OF_YEAR, -1)
                    val yesterday = getDateFormat().format(calendar.time)
                    val yesterdaySales = withContext(Dispatchers.IO) {
                        repository.getTotalSalesRange(yesterday, yesterday)
                    }

                    if (yesterdaySales > 0) {
                        val growth = ((totalSales - yesterdaySales) / yesterdaySales * 100)
                        comparisonText = if (growth >= 0) {
                            "+%.1f%% vs kemarin".format(growth)
                        } else {
                            "%.1f%% vs kemarin".format(growth)
                        }
                    }
                }

                // Update UI - already on Main dispatcher from lifecycleScope
                updateUI(
                    totalSales,
                    transactionCount,
                    promoCount,
                    averageTransaction,
                    salesByCategory,
                    topProducts,
                    comparisonText
                )
            } catch (e: Exception) {
                // Handle error - already on Main dispatcher
            }
        }
    }

    private fun loadDataByTimestamp(startTimestamp: Long, endTimestamp: Long, showComparison: Boolean) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Get data using timestamp
                val totalSales = withContext(Dispatchers.IO) {
                    repository.getTotalSalesRangeByTimestamp(startTimestamp, endTimestamp)
                }
                val transactionCount = withContext(Dispatchers.IO) {
                    repository.getTransactionCountRangeByTimestamp(startTimestamp, endTimestamp)
                }
                val averageTransaction = withContext(Dispatchers.IO) {
                    repository.getAverageTransactionByTimestamp(startTimestamp, endTimestamp)
                }
                val salesByCategory = withContext(Dispatchers.IO) {
                    repository.getSalesByCategoryByTimestamp(startTimestamp, endTimestamp)
                }
                val topProducts = withContext(Dispatchers.IO) {
                    repository.getTopProductsByTimestamp(startTimestamp, endTimestamp)
                }

                // Update UI - already on Main dispatcher
                updateUI(
                    totalSales,
                    transactionCount,
                    0, // No promo count for range
                    averageTransaction,
                    salesByCategory,
                    topProducts,
                    "" // No comparison for range
                )
            } catch (e: Exception) {
                // Handle error - already on Main dispatcher
            }
        }
    }

    private fun updateUI(
        totalSales: Double,
        transactionCount: Int,
        promoCount: Int,
        averageTransaction: Double,
        salesByCategory: List<com.example.grosirku.database.CategorySales>,
        topProducts: List<com.example.grosirku.database.ProductSales>,
        comparisonText: String
    ) {
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        // Update summary cards
        tvTotalSales.text = formatRupiah.format(totalSales)
        tvTransactionCount.text = transactionCount.toString()
        tvPromoCount.text = promoCount.toString()
        tvAverageTransaction.text = formatRupiah.format(averageTransaction)

        // Show/hide comparison
        if (comparisonText.isNotEmpty()) {
            tvSalesComparison.text = comparisonText
            tvSalesComparison.visibility = View.VISIBLE
            tvSalesComparison.setTextColor(
                if (comparisonText.startsWith("+")) {
                    ContextCompat.getColor(requireContext(), R.color.primary_green)
                } else {
                    Color.RED
                }
            )
        } else {
            tvSalesComparison.visibility = View.GONE
        }

        // Setup bar chart
        setupBarChart(salesByCategory)

        // Setup top products
        setupTopProducts(topProducts)
    }

    private fun setupBarChart(salesByCategory: List<com.example.grosirku.database.CategorySales>) {
        if (salesByCategory.isEmpty()) {
            barChart.clear()
            barChart.setNoDataText("Belum ada data")
            return
        }

        val entries = ArrayList<BarEntry>()
        val labels = ArrayList<String>()

        salesByCategory.forEachIndexed { index, category ->
            entries.add(BarEntry(index.toFloat(), category.total.toFloat()))
            labels.add(category.category)
        }

        val dataSet = BarDataSet(entries, "Penjualan per Kategori")
        dataSet.color = ContextCompat.getColor(requireContext(), R.color.primary_green)
        dataSet.valueTextColor = Color.BLACK
        dataSet.valueTextSize = 10f

        // Format values as Rupiah
        dataSet.valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return "Rp ${NumberFormat.getNumberInstance(Locale("id", "ID")).format(value.toInt())}"
            }
        }

        val barData = BarData(dataSet)
        barData.barWidth = 0.5f

        barChart.data = barData
        barChart.description.isEnabled = false
        barChart.legend.isEnabled = false
        barChart.setFitBars(true)
        barChart.animateY(1000)

        // X-Axis
        val xAxis = barChart.xAxis
        xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f
        xAxis.setDrawGridLines(false)
        xAxis.textSize = 10f

        // Y-Axis
        barChart.axisLeft.setDrawGridLines(false)
        barChart.axisRight.isEnabled = false
        barChart.axisLeft.axisMinimum = 0f

        barChart.invalidate()
    }

    private fun setupTopProducts(topProducts: List<com.example.grosirku.database.ProductSales>) {
        layoutTopProducts.removeAllViews()

        if (topProducts.isEmpty()) {
            tvNoData.visibility = View.VISIBLE
            return
        }

        tvNoData.visibility = View.GONE

        topProducts.forEachIndexed { index, product ->
            val itemView = LayoutInflater.from(requireContext())
                .inflate(android.R.layout.simple_list_item_2, layoutTopProducts, false)

            val text1 = itemView.findViewById<TextView>(android.R.id.text1)
            val text2 = itemView.findViewById<TextView>(android.R.id.text2)

            val medal = when (index) {
                0 -> "🥇"
                1 -> "🥈"
                2 -> "🥉"
                else -> "${index + 1}."
            }

            text1.text = "$medal ${product.itemName}"
            text1.textSize = 14f
            text1.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_dark))

            val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            text2.text = "${product.totalQuantity} terjual • ${formatRupiah.format(product.totalSales)}"
            text2.textSize = 12f
            text2.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_gray))

            layoutTopProducts.addView(itemView)
        }
    }

    private fun loadLowStockData() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val lowStockCount = withContext(Dispatchers.IO) {
                    productRepository.getLowStockCount()
                }
                val criticalStockCount = withContext(Dispatchers.IO) {
                    productRepository.getCriticalStockCount()
                }

                // Update UI - already on Main dispatcher
                if (lowStockCount == 0) {
                    cardLowStock.visibility = View.GONE
                } else {
                    cardLowStock.visibility = View.VISIBLE
                    tvLowStockCount.text = if (lowStockCount == 1) {
                        "1 produk perlu restock"
                    } else {
                        "$lowStockCount produk perlu restock"
                    }

                    if (criticalStockCount > 0) {
                        tvCriticalBadge.visibility = View.VISIBLE
                        tvCriticalBadge.text = if (criticalStockCount == 1) {
                            "🔴 1 Kritis"
                        } else {
                            "🔴 $criticalStockCount Kritis"
                        }
                    } else {
                        tvCriticalBadge.visibility = View.GONE
                    }
                }
            } catch (e: Exception) {
                // Handle error - already on Main dispatcher
                cardLowStock.visibility = View.GONE
            }
        }
    }

    private fun navigateToLowStockFragment() {
        val fragment = LowStockFragment()
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }
}