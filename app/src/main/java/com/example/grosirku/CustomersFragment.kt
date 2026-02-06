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
import com.example.grosirku.database.Customer
import com.example.grosirku.database.CustomerRepository
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CustomersFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var tvCustomerCount: TextView
    private lateinit var tvActiveCount: TextView
    private lateinit var fabAddCustomer: FloatingActionButton
    private lateinit var searchView: androidx.appcompat.widget.SearchView

    private lateinit var adapter: CustomerAdapter
    private lateinit var repository: CustomerRepository
    private var customers: List<Customer> = emptyList()
    private var filteredCustomers: List<Customer> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_customers, container, false)

        initViews(view)
        setupRecyclerView()
        setupSearchView()
        setupListeners()
        loadCustomers()

        return view
    }

    override fun onResume() {
        super.onResume()
        loadCustomers()
    }

    private fun initViews(view: View) {
        recyclerView = view.findViewById(R.id.recyclerView)
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState)
        tvCustomerCount = view.findViewById(R.id.tvCustomerCount)
        tvActiveCount = view.findViewById(R.id.tvActiveCount)
        fabAddCustomer = view.findViewById(R.id.fabAddCustomer)
        searchView = view.findViewById(R.id.searchView)

        repository = CustomerRepository(requireContext())
    }

    private fun setupRecyclerView() {
        adapter = CustomerAdapter(
            customers = emptyList(),
            onEditClick = { customer ->
                showEditDialog(customer)
            },
            onDeleteClick = { customer ->
                showDeleteDialog(customer)
            },
            onItemClick = { customer ->
                showCustomerDetail(customer)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterCustomers(newText ?: "")
                return true
            }
        })
    }

    private fun filterCustomers(query: String) {
        filteredCustomers = if (query.isEmpty()) {
            customers
        } else {
            customers.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.phone.contains(query, ignoreCase = true)
            }
        }
        adapter.updateData(filteredCustomers)
        updateEmptyState()
    }

    private fun setupListeners() {
        fabAddCustomer.setOnClickListener {
            showAddDialog()
        }
    }

    private fun loadCustomers() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val allCustomers = withContext(Dispatchers.IO) {
                    repository.getAllActiveCustomers()
                }

                customers = allCustomers
                filteredCustomers = allCustomers
                adapter.updateData(allCustomers)

                updateStats()
                updateEmptyState()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Error loading customers: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun updateStats() {
        tvCustomerCount.text = customers.size.toString()
        tvActiveCount.text = customers.size.toString()
    }

    private fun updateEmptyState() {
        if (filteredCustomers.isEmpty()) {
            layoutEmptyState.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            layoutEmptyState.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun showAddDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_edit_customer, null)

        val etCustomerName = dialogView.findViewById<TextInputEditText>(R.id.etCustomerName)
        val etCustomerPhone = dialogView.findViewById<TextInputEditText>(R.id.etCustomerPhone)
        val etCustomerAddress = dialogView.findViewById<TextInputEditText>(R.id.etCustomerAddress)
        val etCustomerNotes = dialogView.findViewById<TextInputEditText>(R.id.etCustomerNotes)

        AlertDialog.Builder(requireContext())
            .setTitle("➕ Tambah Pelanggan")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                saveNewCustomer(dialogView)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun saveNewCustomer(dialogView: View) {
        val etCustomerName = dialogView.findViewById<TextInputEditText>(R.id.etCustomerName)
        val etCustomerPhone = dialogView.findViewById<TextInputEditText>(R.id.etCustomerPhone)
        val etCustomerAddress = dialogView.findViewById<TextInputEditText>(R.id.etCustomerAddress)
        val etCustomerNotes = dialogView.findViewById<TextInputEditText>(R.id.etCustomerNotes)

        val name = etCustomerName.text.toString().trim()
        val phone = etCustomerPhone.text.toString().trim()
        val address = etCustomerAddress.text.toString().trim()
        val notes = etCustomerNotes.text.toString().trim()

        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Mohon isi nama dan nomor HP",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val customer = Customer(
            name = name,
            phone = phone,
            address = address,
            notes = notes,
            isActive = true
        )

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.insert(customer)
                }

                Toast.makeText(
                    requireContext(),
                    "✅ Pelanggan berhasil ditambahkan",
                    Toast.LENGTH_SHORT
                ).show()
                loadCustomers()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showEditDialog(customer: Customer) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_edit_customer, null)

        val etCustomerName = dialogView.findViewById<TextInputEditText>(R.id.etCustomerName)
        val etCustomerPhone = dialogView.findViewById<TextInputEditText>(R.id.etCustomerPhone)
        val etCustomerAddress = dialogView.findViewById<TextInputEditText>(R.id.etCustomerAddress)
        val etCustomerNotes = dialogView.findViewById<TextInputEditText>(R.id.etCustomerNotes)

        // Pre-fill data
        etCustomerName.setText(customer.name)
        etCustomerPhone.setText(customer.phone)
        etCustomerAddress.setText(customer.address)
        etCustomerNotes.setText(customer.notes)

        AlertDialog.Builder(requireContext())
            .setTitle("✏️ Edit Pelanggan")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                updateCustomer(customer, dialogView)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateCustomer(oldCustomer: Customer, dialogView: View) {
        val etCustomerName = dialogView.findViewById<TextInputEditText>(R.id.etCustomerName)
        val etCustomerPhone = dialogView.findViewById<TextInputEditText>(R.id.etCustomerPhone)
        val etCustomerAddress = dialogView.findViewById<TextInputEditText>(R.id.etCustomerAddress)
        val etCustomerNotes = dialogView.findViewById<TextInputEditText>(R.id.etCustomerNotes)

        val name = etCustomerName.text.toString().trim()
        val phone = etCustomerPhone.text.toString().trim()
        val address = etCustomerAddress.text.toString().trim()
        val notes = etCustomerNotes.text.toString().trim()

        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Mohon isi nama dan nomor HP",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val updatedCustomer = oldCustomer.copy(
            name = name,
            phone = phone,
            address = address,
            notes = notes
        )

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.update(updatedCustomer)
                }

                Toast.makeText(
                    requireContext(),
                    "✅ Pelanggan berhasil diupdate",
                    Toast.LENGTH_SHORT
                ).show()
                loadCustomers()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showDeleteDialog(customer: Customer) {
        AlertDialog.Builder(requireContext())
            .setTitle("⚠️ Hapus Pelanggan")
            .setMessage("Yakin ingin menghapus pelanggan \"${customer.name}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteCustomer(customer)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteCustomer(customer: Customer) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.delete(customer)
                }

                Toast.makeText(
                    requireContext(),
                    "✅ Pelanggan berhasil dihapus",
                    Toast.LENGTH_SHORT
                ).show()
                loadCustomers()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showCustomerDetail(customer: Customer) {
        val message = buildString {
            append("Nama: ${customer.name}\n")
            append("HP: ${customer.phone}\n")
            if (customer.address.isNotEmpty()) {
                append("Alamat: ${customer.address}\n")
            }
            if (customer.notes.isNotEmpty()) {
                append("Catatan: ${customer.notes}\n")
            }
            append("\n(Riwayat transaksi akan ditambahkan setelah integrasi)")
        }

        AlertDialog.Builder(requireContext())
            .setTitle("👤 Detail Pelanggan")
            .setMessage(message)
            .setPositiveButton("Edit") { _, _ ->
                showEditDialog(customer)
            }
            .setNegativeButton("Tutup", null)
            .show()
    }
}
