package com.example.grosirku.database

import androidx.room.*

@Dao
interface ProductDao {

    @Insert
    suspend fun insert(product: Product): Long

    @Insert
    suspend fun insertAll(products: List<Product>)

    @Update
    suspend fun update(product: Product)

    @Delete
    suspend fun delete(product: Product)

    @Query("SELECT * FROM products WHERE isActive = 1 ORDER BY name ASC")
    suspend fun getAllActiveProducts(): List<Product>

    @Query("SELECT * FROM products ORDER BY name ASC")
    suspend fun getAllProducts(): List<Product>

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' AND isActive = 1 ORDER BY name ASC")
    suspend fun searchProducts(query: String): List<Product>

    @Query("SELECT * FROM products WHERE category = :category AND isActive = 1 ORDER BY name ASC")
    suspend fun getProductsByCategory(category: String): List<Product>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCount(): Int

    @Query("DELETE FROM products")
    suspend fun deleteAll()

    // Get low stock products (stock <= minStock), ordered by urgency
    @Query("SELECT * FROM products WHERE stock <= minStock AND isActive = 1 ORDER BY (stock * 1.0 / minStock) ASC")
    suspend fun getLowStockProducts(): List<Product>

    // Get critical stock products (stock < 5 or stock = 0)
    @Query("SELECT * FROM products WHERE stock < 5 AND isActive = 1 ORDER BY stock ASC")
    suspend fun getCriticalStockProducts(): List<Product>

    // Get count of low stock products
    @Query("SELECT COUNT(*) FROM products WHERE stock <= minStock AND isActive = 1")
    suspend fun getLowStockCount(): Int

    // Get count of critical stock products
    @Query("SELECT COUNT(*) FROM products WHERE stock < 5 AND isActive = 1")
    suspend fun getCriticalStockCount(): Int
}
