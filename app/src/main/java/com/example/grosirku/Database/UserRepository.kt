package com.example.grosirku.database

import android.content.Context

class UserRepository(context: Context) {
    private val userDao: UserDao =
        AppDatabase.getDatabase(context.applicationContext).userDao()

    /**
     * Ensures at least one account exists. On a fresh install (or after a
     * destructive migration) this seeds the default admin so the user can log in.
     * Default credentials: admin / admin123 (should be changed after first login).
     */
    suspend fun ensureDefaultUser() {
        if (userDao.getUserCount() == 0) {
            createUser(
                username = DEFAULT_ADMIN_USERNAME,
                password = DEFAULT_ADMIN_PASSWORD,
                fullName = "Administrator",
                role = "Admin"
            )
        }
    }

    suspend fun createUser(
        username: String,
        password: String,
        fullName: String = "",
        role: String = "Kasir"
    ): Long {
        val salt = PasswordHasher.generateSalt()
        val user = User(
            username = username.trim(),
            passwordHash = PasswordHasher.hash(password, salt),
            salt = salt,
            fullName = fullName,
            role = role
        )
        return userDao.insert(user)
    }

    /** Returns the matching user when the credentials are valid, otherwise null. */
    suspend fun authenticate(username: String, password: String): User? {
        val user = userDao.getByUsername(username.trim()) ?: return null
        return if (PasswordHasher.verify(password, user.salt, user.passwordHash)) {
            user
        } else {
            null
        }
    }

    companion object {
        const val DEFAULT_ADMIN_USERNAME = "admin"
        const val DEFAULT_ADMIN_PASSWORD = "admin123"
    }
}
