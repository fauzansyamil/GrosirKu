package com.example.grosirku.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Transaction::class, Product::class, Customer::class, User::class],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun productDao(): ProductDao
    abstract fun customerDao(): CustomerDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Migration from version 2 to 3: Add payment fields
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Add new payment columns with default values
                database.execSQL("""
                    ALTER TABLE transactions
                    ADD COLUMN paymentMethod TEXT NOT NULL DEFAULT 'Cash'
                """)
                database.execSQL("""
                    ALTER TABLE transactions
                    ADD COLUMN amountPaid REAL NOT NULL DEFAULT 0.0
                """)
                database.execSQL("""
                    ALTER TABLE transactions
                    ADD COLUMN change REAL NOT NULL DEFAULT 0.0
                """)
                database.execSQL("""
                    ALTER TABLE transactions
                    ADD COLUMN paymentStatus TEXT NOT NULL DEFAULT 'Lunas'
                """)

                // Update existing records: set amountPaid = total for existing transactions
                database.execSQL("""
                    UPDATE transactions
                    SET amountPaid = total, paymentMethod = 'Cash', change = 0.0, paymentStatus = 'Lunas'
                """)
            }
        }

        // Migration from version 3 to 4: Add stock management fields
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Add stock management columns to products table
                database.execSQL("""
                    ALTER TABLE products
                    ADD COLUMN stock INTEGER NOT NULL DEFAULT 0
                """)
                database.execSQL("""
                    ALTER TABLE products
                    ADD COLUMN minStock INTEGER NOT NULL DEFAULT 10
                """)
                database.execSQL("""
                    ALTER TABLE products
                    ADD COLUMN unit TEXT NOT NULL DEFAULT 'pcs'
                """)
            }
        }

        // Migration from version 4 to 5: Add customers table
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Create customers table
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS customers (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        phone TEXT NOT NULL,
                        address TEXT NOT NULL DEFAULT '',
                        notes TEXT NOT NULL DEFAULT '',
                        isActive INTEGER NOT NULL DEFAULT 1,
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
            }
        }

        // Migration from version 5 to 6: Add customer fields to transactions
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Add customer fields to transactions table
                database.execSQL("ALTER TABLE transactions ADD COLUMN customerId INTEGER DEFAULT NULL")
                database.execSQL("ALTER TABLE transactions ADD COLUMN customerName TEXT DEFAULT NULL")
            }
        }

        // Migration from version 6 to 7: Add enhanced discount tracking fields
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Add new discount columns with default values
                database.execSQL("""
                    ALTER TABLE transactions
                    ADD COLUMN discountType TEXT NOT NULL DEFAULT 'none'
                """)
                database.execSQL("""
                    ALTER TABLE transactions
                    ADD COLUMN discountValue REAL NOT NULL DEFAULT 0.0
                """)
                database.execSQL("""
                    ALTER TABLE transactions
                    ADD COLUMN discountAmount REAL NOT NULL DEFAULT 0.0
                """)
                database.execSQL("""
                    ALTER TABLE transactions
                    ADD COLUMN finalTotal REAL NOT NULL DEFAULT 0.0
                """)

                // Migrate existing promo transactions (discount > 0)
                // Assumes 10% discount based on current hardcoded logic
                database.execSQL("""
                    UPDATE transactions
                    SET discountType = 'percentage',
                        discountValue = 10.0,
                        discountAmount = discount,
                        finalTotal = total
                    WHERE discount > 0
                """)

                // Migrate existing non-promo transactions (discount = 0)
                database.execSQL("""
                    UPDATE transactions
                    SET discountType = 'none',
                        discountValue = 0.0,
                        discountAmount = 0.0,
                        finalTotal = total
                    WHERE discount = 0
                """)
            }
        }

        // Migration from version 7 to 8: Add users table for authentication.
        // The table is only created here; the default admin account is seeded at
        // runtime via UserRepository.ensureDefaultUser() so the password hash stays
        // consistent with the app's PasswordHasher and works for fresh installs too.
        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        username TEXT NOT NULL,
                        passwordHash TEXT NOT NULL,
                        salt TEXT NOT NULL,
                        fullName TEXT NOT NULL DEFAULT '',
                        role TEXT NOT NULL DEFAULT 'Kasir',
                        isActive INTEGER NOT NULL DEFAULT 1,
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_users_username ON users (username)"
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "grosirku_database"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
                    .fallbackToDestructiveMigration() // DEVELOPMENT ONLY: Auto-reset DB if migration fails
                    // TODO: Remove fallbackToDestructiveMigration before production release
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}