package com.example.grosirku

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.grosirku.database.Product
import com.example.grosirku.database.ProductRepository
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LowStockFragment : Fragment() {

    private lateinit var rvLowStock: RecyclerView
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var tvLowStockSummary: TextView

    private lateinit var adapter: LowStockAdapter
    private lateinit var repository: ProductRepository
    private var lowStockProducts: List<Product> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_low_stock, container, false)

        initViews(view)
        setupRecyclerView()
        loadLowStockProducts()

        return view
    }

    override fun onResume() {
        super.onResume()
        loadLowStockProducts()
    }

    private fun initViews(view: View) {
        rvLowStock = view.findViewById(R.id.rvLowStock)
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState)
        tvLowStockSummary = view.findViewById(R.id.tvLowStockSummary)

        repository = ProductRepository(requireContext())
    }

    private fun setupRecyclerView() {
        adapter = LowStockAdapter(
            products = emptyList(),
            onAdjustStockClick = { product ->
                showStockAdjustmentDialog(product)
            }
        )

        rvLowStock.layoutManager = LinearLayoutManager(requireContext())
        rvLowStock.adapter = adapter
    }

    private fun loadLowStockProducts() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val products = withContext(Dispatchers.IO) {
                    repository.getLowStockProducts()
                }
                val criticalCount = withContext(Dispatchers.IO) {
                    repository.getCriticalStockCount()
                }

                // Update UI - already on Main dispatcher
                lowStockProducts = products
                adapter.updateData(products)

                if (products.isEmpty()) {
                    layoutEmptyState.visibility = View.VISIBLE
                    rvLowStock.visibility = View.GONE
                    tvLowStockSummary.text = "Semua stok aman"
                } else {
                    layoutEmptyState.visibility = View.GONE
                    rvLowStock.visibility = View.VISIBLE

                    val summaryText = if (criticalCount > 0) {
                        "${products.size} produk perlu restock ($criticalCount kritis)"
                    } else {
                        "${products.size} produk perlu restock"
                    }
                    tvLowStockSummary.text = summaryText
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Error loading low stock products: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showStockAdjustmentDialog(product: Product) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_stock_adjustment, null)

        val tvCurrentStock = dialogView.findViewById<TextView>(R.id.tvCurrentStock)
        val etAdjustmentAmount = dialogView.findViewById<TextInputEditText>(R.id.etAdjustmentAmount)
        val rgAdjustmentType = dialogView.findViewById<RadioGroup>(R.id.rgAdjustmentType)

        tvCurrentStock.text = "Stok saat ini: ${product.stock} ${product.unit}"

        AlertDialog.Builder(requireContext())
            .setTitle("Adjust Stock: ${product.name}")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val amount = etAdjustmentAmount.text.toString().toIntOrNull()
                if (amount == null || amount <= 0) {
                    Toast.makeText(
                        requireContext(),
                        "Masukkan jumlah yang valid",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                val isAddition = rgAdjustmentType.checkedRadioButtonId == R.id.rbAdd
                val newStock = if (isAddition) {
                    product.stock + amount
                } else {
                    maxOf(0, product.stock - amount)
                }

                updateProductStock(product, newStock)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateProductStock(product: Product, newStock: Int) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val updatedProduct = product.copy(stock = newStock)
                withContext(Dispatchers.IO) {
                    repository.update(updatedProduct)
                }

                Toast.makeText(
                    requireContext(),
                    "Stok berhasil diupdate",
                    Toast.LENGTH_SHORT
                ).show()
                loadLowStockProducts()

                // Refresh badge in DashboardActivity
                (activity as? DashboardActivity)?.updateLowStockBadge()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Error updating stock: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
