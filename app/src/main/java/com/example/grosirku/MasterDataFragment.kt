package com.example.grosirku

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment

class MasterDataFragment : Fragment() {

    private lateinit var cardProducts: CardView
    private lateinit var cardCustomers: CardView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_master_data, container, false)

        cardProducts = view.findViewById(R.id.cardProducts)
        cardCustomers = view.findViewById(R.id.cardCustomers)

        setupListeners()

        return view
    }

    private fun setupListeners() {
        cardProducts.setOnClickListener {
            navigateToProducts()
        }

        cardCustomers.setOnClickListener {
            navigateToCustomers()
        }
    }

    private fun navigateToProducts() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, ProductsFragment())
            .addToBackStack(null)
            .commit()
    }

    private fun navigateToCustomers() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, CustomersFragment())
            .addToBackStack(null)
            .commit()
    }
}
