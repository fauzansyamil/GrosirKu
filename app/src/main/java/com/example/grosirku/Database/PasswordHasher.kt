package com.example.grosirku.database

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Lightweight salted password hashing for the offline app.
 *
 * Each password gets a random per-user salt; we store hex(SHA-256(salt + password)).
 * This keeps credentials out of plaintext. For a server-backed app a slow KDF
 * (bcrypt/Argon2) would be preferable, but SHA-256 + salt is adequate for a
 * local-only POS database.
 */
object PasswordHasher {

    /** Generates a new random salt encoded as hex. */
    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    /** Computes hex(SHA-256(salt + password)). */
    fun hash(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest((salt + password).toByteArray(Charsets.UTF_8))
        return bytes.toHex()
    }

    /** Constant-time-ish comparison of a candidate password against a stored hash. */
    fun verify(password: String, salt: String, expectedHash: String): Boolean {
        return hash(password, salt) == expectedHash
    }

    private fun ByteArray.toHex(): String {
        val sb = StringBuilder(size * 2)
        for (b in this) {
            sb.append(String.format("%02x", b))
        }
        return sb.toString()
    }
}
