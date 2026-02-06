package com.example.grosirku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.grosirku.database.Transaction
import java.text.NumberFormat
import java.util.*

class TransactionAdapter(
    private var transactions: List<Transaction>,
    private val onItemClick: (Transaction) -> Unit,
    private val onItemLongClick: (Transaction) -> Unit,
    private val onEditClick: (Transaction) -> Unit,
    private val onDeleteClick: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    inner class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvItemName: TextView = itemView.findViewById(R.id.tvItemName)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        val tvTotal: TextView = itemView.findViewById(R.id.tvTotal)
        val tvDateTime: TextView = itemView.findViewById(R.id.tvDateTime)
        val tvId: TextView = itemView.findViewById(R.id.tvId)
        val tvPromoLabel: TextView = itemView.findViewById(R.id.tvPromoLabel)
        val tvPaymentMethod: TextView = itemView.findViewById(R.id.tvPaymentMethod)
        val btnEdit: View = itemView.findViewById(R.id.btnEdit)
        val btnDelete: View = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        holder.tvItemName.text = transaction.itemName
        holder.tvCategory.text = transaction.category
        holder.tvQuantity.text = "Jumlah: ${transaction.quantity}"
        holder.tvTotal.text = formatRupiah.format(transaction.total)
        holder.tvDateTime.text = "${transaction.date} • ${transaction.time}"
        holder.tvId.text = "#${String.format("%03d", transaction.id)}"

        // Show promo label if applicable
        holder.tvPromoLabel.visibility = if (transaction.isPromo) View.VISIBLE else View.GONE

        // Show payment method badge
        holder.tvPaymentMethod.text = transaction.paymentMethod.uppercase()

        // Click listeners
        holder.itemView.setOnClickListener {
            onItemClick(transaction)
        }

        holder.itemView.setOnLongClickListener {
            onItemLongClick(transaction)
            true
        }

        holder.btnEdit.setOnClickListener {
            onEditClick(transaction)
        }

        // Button Delete listener
        holder.btnDelete.setOnClickListener {
            onDeleteClick(transaction)
        }
    }

    override fun getItemCount(): Int = transactions.size

    fun updateData(newTransactions: List<Transaction>) {
        transactions = newTransactions
        notifyDataSetChanged()
    }
}