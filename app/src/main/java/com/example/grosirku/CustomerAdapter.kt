package com.example.grosirku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.grosirku.database.Customer
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.*

class CustomerAdapter(
    private var customers: List<Customer>,
    private val onEditClick: (Customer) -> Unit,
    private val onDeleteClick: (Customer) -> Unit,
    private val onItemClick: (Customer) -> Unit
) : RecyclerView.Adapter<CustomerAdapter.CustomerViewHolder>() {

    private val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    class CustomerViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCustomerName: TextView = view.findViewById(R.id.tvCustomerName)
        val tvPhone: TextView = view.findViewById(R.id.tvPhone)
        val tvTransactionCount: TextView = view.findViewById(R.id.tvTransactionCount)
        val tvTotalSpending: TextView = view.findViewById(R.id.tvTotalSpending)
        val btnEdit: MaterialButton = view.findViewById(R.id.btnEdit)
        val btnDelete: MaterialButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_customer, parent, false)
        return CustomerViewHolder(view)
    }

    override fun onBindViewHolder(holder: CustomerViewHolder, position: Int) {
        val customer = customers[position]

        holder.tvCustomerName.text = customer.name
        holder.tvPhone.text = "📱 ${customer.phone}"

        // Transaction stats (will be implemented in Phase 3)
        holder.tvTransactionCount.text = "0 transaksi"
        holder.tvTotalSpending.text = formatRupiah.format(0)

        holder.itemView.setOnClickListener {
            onItemClick(customer)
        }

        holder.btnEdit.setOnClickListener {
            onEditClick(customer)
        }

        holder.btnDelete.setOnClickListener {
            onDeleteClick(customer)
        }
    }

    override fun getItemCount(): Int = customers.size

    fun updateData(newCustomers: List<Customer>) {
        customers = newCustomers
        notifyDataSetChanged()
    }
}
