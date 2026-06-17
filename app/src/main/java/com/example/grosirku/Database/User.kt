package com.example.grosirku.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * User account for authentication.
 * Passwords are never stored in plaintext: [passwordHash] holds a salted
 * SHA-256 hash (see PasswordHasher), and [salt] holds the per-user random salt.
 */
@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true)]
)
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,
    val passwordHash: String,
    val salt: String,
    val fullName: String = "",
    val role: String = "Kasir",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
