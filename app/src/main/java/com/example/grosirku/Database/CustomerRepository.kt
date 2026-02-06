package com.example.grosirku.database

import android.content.Context

class CustomerRepository(context: Context) {
    private val customerDao: CustomerDao =
        AppDatabase.getDatabase(context.applicationContext).customerDao()

    suspend fun insert(customer: Customer): Long {
        return customerDao.insert(customer)
    }

    suspend fun update(customer: Customer) {
        customerDao.update(customer)
    }

    suspend fun delete(customer: Customer) {
        customerDao.delete(customer)
    }

    suspend fun getAllActiveCustomers(): List<Customer> {
        return customerDao.getAllActiveCustomers()
    }

    suspend fun getAllCustomers(): List<Customer> {
        return customerDao.getAllCustomers()
    }

    suspend fun searchCustomers(query: String): List<Customer> {
        return customerDao.searchCustomers(query)
    }

    suspend fun getById(id: Long): Customer? {
        return customerDao.getById(id)
    }

    suspend fun getActiveCustomerCount(): Int {
        return customerDao.getActiveCustomerCount()
    }
}
