package com.example.grosirku.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val category: String,
    val price: Double,
    val isActive: Boolean = true,
    val stock: Int = 0,
    val minStock: Int = 10,
    val unit: String = "pcs"
)
