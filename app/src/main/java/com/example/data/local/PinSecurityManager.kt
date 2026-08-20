package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest

sealed class PinAuthResult {
    object Success : PinAuthResult()
    data class IncorrectPin(val remainingAttempts: Int) : PinAuthResult()
    data class LockedOut(val waitSeconds: Long) : PinAuthResult()
}

sealed class PinChangeResult {
    object Success : PinChangeResult()
    object InvalidOldPin : PinChangeResult()
    data class InvalidFormat(val reason: String) : PinChangeResult()
}

/**
 * Local persistent storage manager for PIN-based authentication.
 * Uses Android SharedPreferences with SHA-256 hashing to securely protect payment entry features.
 */
class PinSecurityManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "coop_security_pin_store"
        private const val KEY_PIN_HASH = "key_pin_hash"
        private const val KEY_PIN_SALT = "key_pin_salt"
        private const val KEY_FAILED_ATTEMPTS = "key_failed_attempts"
        private const val KEY_LOCKOUT_TIMESTAMP = "key_lockout_timestamp"
        private const val KEY_IS_CUSTOM_PIN = "key_is_custom_pin"
        private const val KEY_LAST_UNLOCK_TIME = "key_last_unlock_time"

        const val DEFAULT_PIN = "1234"
        const val MAX_FAILED_ATTEMPTS = 5
        const val LOCKOUT_DURATION_MS = 30_000L // 30 seconds lockout
        private const val DEFAULT_SALT = "SupphanimitCoop2026SecureSalt"
    }

    init {
        // Initialize default PIN if not set yet
        if (!prefs.contains(KEY_PIN_HASH)) {
            val defaultHash = hashPin(DEFAULT_PIN, DEFAULT_SALT)
            prefs.edit()
                .putString(KEY_PIN_HASH, defaultHash)
                .putString(KEY_PIN_SALT, DEFAULT_SALT)
                .putInt(KEY_FAILED_ATTEMPTS, 0)
                .putBoolean(KEY_IS_CUSTOM_PIN, false)
                .apply()
        }
    }

    private fun hashPin(pin: String, salt: String): String {
        val input = "$salt:$pin"
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun isLockedOut(): Pair<Boolean, Long> {
        val lockoutTime = prefs.getLong(KEY_LOCKOUT_TIMESTAMP, 0L)
        val now = System.currentTimeMillis()
        if (lockoutTime > now) {
            val remainingSeconds = (lockoutTime - now) / 1000L
            return Pair(true, remainingSeconds)
        }
        return Pair(false, 0L)
    }

    fun verifyPin(inputPin: String): PinAuthResult {
        val (lockedOut, remainingSec) = isLockedOut()
        if (lockedOut) {
            return PinAuthResult.LockedOut(remainingSec)
        }

        val storedHash = prefs.getString(KEY_PIN_HASH, null) ?: ""
        val salt = prefs.getString(KEY_PIN_SALT, DEFAULT_SALT) ?: DEFAULT_SALT
        val inputHash = hashPin(inputPin, salt)

        if (inputHash == storedHash) {
            // Reset failed attempts on success
            prefs.edit()
                .putInt(KEY_FAILED_ATTEMPTS, 0)
                .putLong(KEY_LOCKOUT_TIMESTAMP, 0L)
                .putLong(KEY_LAST_UNLOCK_TIME, System.currentTimeMillis())
                .apply()
            return PinAuthResult.Success
        } else {
            val currentAttempts = prefs.getInt(KEY_FAILED_ATTEMPTS, 0) + 1
            val editor = prefs.edit()
            editor.putInt(KEY_FAILED_ATTEMPTS, currentAttempts)

            if (currentAttempts >= MAX_FAILED_ATTEMPTS) {
                val lockoutUntil = System.currentTimeMillis() + LOCKOUT_DURATION_MS
                editor.putLong(KEY_LOCKOUT_TIMESTAMP, lockoutUntil)
                editor.apply()
                return PinAuthResult.LockedOut(LOCKOUT_DURATION_MS / 1000L)
            } else {
                editor.apply()
                val remaining = MAX_FAILED_ATTEMPTS - currentAttempts
                return PinAuthResult.IncorrectPin(remaining)
            }
        }
    }

    fun changePin(oldPin: String, newPin: String): PinChangeResult {
        if (newPin.length !in 4..6 || !newPin.all { it.isDigit() }) {
            return PinChangeResult.InvalidFormat("รหัส PIN ต้องเป็นตัวเลขความยาว 4 ถึง 6 หลัก")
        }

        val storedHash = prefs.getString(KEY_PIN_HASH, null) ?: ""
        val salt = prefs.getString(KEY_PIN_SALT, DEFAULT_SALT) ?: DEFAULT_SALT
        val oldHash = hashPin(oldPin, salt)

        if (oldHash != storedHash) {
            return PinChangeResult.InvalidOldPin
        }

        val newHash = hashPin(newPin, salt)
        prefs.edit()
            .putString(KEY_PIN_HASH, newHash)
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putBoolean(KEY_IS_CUSTOM_PIN, true)
            .putLong(KEY_LAST_UNLOCK_TIME, System.currentTimeMillis())
            .apply()

        return PinChangeResult.Success
    }

    fun resetToDefaultPin(): Boolean {
        val defaultHash = hashPin(DEFAULT_PIN, DEFAULT_SALT)
        prefs.edit()
            .putString(KEY_PIN_HASH, defaultHash)
            .putString(KEY_PIN_SALT, DEFAULT_SALT)
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_TIMESTAMP, 0L)
            .putBoolean(KEY_IS_CUSTOM_PIN, false)
            .apply()
        return true
    }

    fun hasCustomPin(): Boolean {
        return prefs.getBoolean(KEY_IS_CUSTOM_PIN, false)
    }

    fun getFailedAttempts(): Int {
        return prefs.getInt(KEY_FAILED_ATTEMPTS, 0)
    }
}
