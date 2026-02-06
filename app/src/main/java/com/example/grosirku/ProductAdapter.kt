package com.example.grosirku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.grosirku.database.Product
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.*

class ProductAdapter(
    private var products: List<Product>,
    private val onEditClick: (Product) -> Unit,
    private val onDeleteClick: (Product) -> Unit,
    private val onAdjustStockClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    private val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvProductName: TextView = view.findViewById(R.id.tvProductName)
        val tvCategory: TextView = view.findViewById(R.id.tvCategory)
        val tvStock: TextView = view.findViewById(R.id.tvStock)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val btnAdjustStock: MaterialButton = view.findViewById(R.id.btnAdjustStock)
        val btnEdit: MaterialButton = view.findViewById(R.id.btnEdit)
        val btnDelete: MaterialButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]

        holder.tvProductName.text = product.name
        holder.tvCategory.text = product.category
        holder.tvPrice.text = formatRupiah.format(product.price)

        // Display stock with color indicators
        val stockText = "Stock: ${product.stock} ${product.unit}"
        holder.tvStock.text = stockText

        // Color coding based on stock levels
        when {
            product.stock == 0 -> {
                // Out of stock - Red
                holder.tvStock.setTextColor(android.graphics.Color.parseColor("#F44336"))
                holder.tvStock.text = "$stockText ❌"
            }
            product.stock <= product.minStock -> {
                // Low stock - Orange
                holder.tvStock.setTextColor(android.graphics.Color.parseColor("#FF9800"))
                holder.tvStock.text = "$stockText ⚠️"
            }
            else -> {
                // Normal stock - Green
                holder.tvStock.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                holder.tvStock.text = "$stockText ✓"
            }
        }

        holder.btnAdjustStock.setOnClickListener {
            onAdjustStockClick(product)
        }

        holder.btnEdit.setOnClickListener {
            onEditClick(product)
        }

        holder.btnDelete.setOnClickListener {
            onDeleteClick(product)
        }
    }

    override fun getItemCount(): Int = products.size

    fun updateData(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }
}
