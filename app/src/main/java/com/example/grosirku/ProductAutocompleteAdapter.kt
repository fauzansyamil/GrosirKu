package com.example.grosirku

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView
import com.example.grosirku.database.Product
import java.text.NumberFormat
import java.util.*

class ProductAutocompleteAdapter(
    context: Context,
    private var products: List<Product>
) : ArrayAdapter<Product>(context, 0, products), Filterable {

    private var filteredProducts: List<Product> = products
    private val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    override fun getCount(): Int = filteredProducts.size

    override fun getItem(position: Int): Product? = filteredProducts.getOrNull(position)

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(
            R.layout.item_product_dropdown,
            parent,
            false
        )

        val product = getItem(position)

        val tvProductName = view.findViewById<TextView>(R.id.tvProductName)
        val tvProductInfo = view.findViewById<TextView>(R.id.tvProductInfo)

        tvProductName.text = product?.name ?: ""

        // Display category, price, and stock info
        val stockInfo = if (product != null) {
            val stockIndicator = when {
                product.stock == 0 -> "❌ Habis"
                product.stock <= product.minStock -> "⚠️ ${product.stock} ${product.unit}"
                else -> "✓ ${product.stock} ${product.unit}"
            }
            "${product.category} • ${formatRupiah.format(product.price)} • $stockIndicator"
        } else {
            ""
        }

        tvProductInfo.text = stockInfo

        // Color coding for stock in dropdown
        if (product != null) {
            when {
                product.stock == 0 -> tvProductInfo.setTextColor(android.graphics.Color.parseColor("#F44336"))
                product.stock <= product.minStock -> tvProductInfo.setTextColor(android.graphics.Color.parseColor("#FF9800"))
                else -> tvProductInfo.setTextColor(android.graphics.Color.parseColor("#757575"))
            }
        }

        return view
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val results = FilterResults()

                if (constraint.isNullOrEmpty()) {
                    results.values = products
                    results.count = products.size
                } else {
                    val query = constraint.toString().lowercase()
                    val filtered = products.filter { product ->
                        product.name.lowercase().contains(query) && product.isActive
                    }
                    results.values = filtered
                    results.count = filtered.size
                }

                return results
            }

            @Suppress("UNCHECKED_CAST")
            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                filteredProducts = (results?.values as? List<Product>) ?: emptyList()
                notifyDataSetChanged()
            }
        }
    }

    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        filteredProducts = newProducts
        notifyDataSetChanged()
    }
}
