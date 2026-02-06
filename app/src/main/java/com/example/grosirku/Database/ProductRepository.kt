package com.example.grosirku.database

import android.content.Context

class ProductRepository(context: Context) {

    private val productDao: ProductDao = AppDatabase.getDatabase(context.applicationContext).productDao()

    // Insert product
    suspend fun insert(product: Product): Long {
        return productDao.insert(product)
    }

    // Insert multiple products
    suspend fun insertAll(products: List<Product>) {
        productDao.insertAll(products)
    }

    // Update product
    suspend fun update(product: Product) {
        productDao.update(product)
    }

    // Delete product
    suspend fun delete(product: Product) {
        productDao.delete(product)
    }

    // Get all active products
    suspend fun getAllActiveProducts(): List<Product> {
        return productDao.getAllActiveProducts()
    }

    // Get all products (including inactive)
    suspend fun getAllProducts(): List<Product> {
        return productDao.getAllProducts()
    }

    // Search products by name
    suspend fun searchProducts(query: String): List<Product> {
        return productDao.searchProducts(query)
    }

    // Get products by category
    suspend fun getProductsByCategory(category: String): List<Product> {
        return productDao.getProductsByCategory(category)
    }

    // Get product count
    suspend fun getProductCount(): Int {
        return productDao.getProductCount()
    }

    // Delete all products
    suspend fun deleteAll() {
        productDao.deleteAll()
    }

    // Get low stock products (stock <= minStock)
    suspend fun getLowStockProducts(): List<Product> {
        return productDao.getLowStockProducts()
    }

    // Get critical stock products (stock < 5)
    suspend fun getCriticalStockProducts(): List<Product> {
        return productDao.getCriticalStockProducts()
    }

    // Get count of low stock products
    suspend fun getLowStockCount(): Int {
        return productDao.getLowStockCount()
    }

    // Get count of critical stock products
    suspend fun getCriticalStockCount(): Int {
        return productDao.getCriticalStockCount()
    }
}
