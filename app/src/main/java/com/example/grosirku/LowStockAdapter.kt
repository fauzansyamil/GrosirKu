package com.example.grosirku

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.grosirku.database.Product

class LowStockAdapter(
    private var products: List<Product>,
    private val onAdjustStockClick: (Product) -> Unit
) : RecyclerView.Adapter<LowStockAdapter.LowStockViewHolder>() {

    class LowStockViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvProductName: TextView = view.findViewById(R.id.tvProductName)
        val tvCurrentStock: TextView = view.findViewById(R.id.tvCurrentStock)
        val tvMinStock: TextView = view.findViewById(R.id.tvMinStock)
        val tvUnit: TextView = view.findViewById(R.id.tvUnit)
        val tvDeficit: TextView = view.findViewById(R.id.tvDeficit)
        val tvCategory: TextView = view.findViewById(R.id.tvCategory)
        val btnAdjustStock: Button = view.findViewById(R.id.btnAdjustStock)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LowStockViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_low_stock, parent, false)
        return LowStockViewHolder(view)
    }

    override fun onBindViewHolder(holder: LowStockViewHolder, position: Int) {
        val product = products[position]
        val context = holder.itemView.context

        // Calculate deficit
        val deficit = product.minStock - product.stock

        // Determine status (Critical vs Low)
        val stockPercentage = if (product.minStock > 0) {
            (product.stock.toDouble() / product.minStock.toDouble()) * 100
        } else {
            0.0
        }

        val isCritical = product.stock < 5 || stockPercentage < 25

        // Set status badge
        if (isCritical) {
            holder.tvStatus.text = "⚠️ KRITIS"
            holder.tvStatus.setTextColor(Color.parseColor("#F44336")) // Red
        } else {
            holder.tvStatus.text = "⚠️ RENDAH"
            holder.tvStatus.setTextColor(Color.parseColor("#FF9800")) // Orange
        }

        // Set product info
        holder.tvProductName.text = product.name
        holder.tvCurrentStock.text = product.stock.toString()
        holder.tvMinStock.text = product.minStock.toString()
        holder.tvUnit.text = product.unit
        holder.tvDeficit.text = "$deficit ${product.unit}"
        holder.tvCategory.text = "Kategori: ${product.category}"

        // Set stock color
        if (isCritical) {
            holder.tvCurrentStock.setTextColor(Color.parseColor("#F44336")) // Red
        } else {
            holder.tvCurrentStock.setTextColor(Color.parseColor("#FF9800")) // Orange
        }

        // Adjust stock button click
        holder.btnAdjustStock.setOnClickListener {
            onAdjustStockClick(product)
        }
    }

    override fun getItemCount(): Int = products.size

    fun updateData(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}
