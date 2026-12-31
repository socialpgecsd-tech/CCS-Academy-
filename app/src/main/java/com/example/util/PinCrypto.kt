package com.example.util

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Cryptographic helper for the admin-only customizable PIN.
 * Stores only a salted SHA-256 hex digest in Firestore; no PIN is ever hardcoded in the app.
 */
object PinCrypto {
    private val secureRandom = SecureRandom()

    fun generateSaltHex(byteLength: Int = 16): String {
        val bytes = ByteArray(byteLength)
        secureRandom.nextBytes(bytes)
        return bytes.toHex()
    }

    fun hashPin(pin: String, saltHex: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$saltHex:$pin".toByteArray(Charsets.UTF_8)
        return digest.digest(input).toHex()
    }

    fun verifyPin(candidatePin: String, saltHex: String, expectedHashHex: String): Boolean {
        if (candidatePin.isBlank() || saltHex.length < 16 || expectedHashHex.length != 64) {
            return false
        }
        val actualHash = hashPin(candidatePin, saltHex)
        return MessageDigest.isEqual(
            actualHash.toByteArray(Charsets.US_ASCII),
            expectedHashHex.lowercase().toByteArray(Charsets.US_ASCII),
        )
    }

    fun isValidPinFormat(pin: String): Boolean {
        return pin.length in 4..8 && pin.all { it in '0'..'9' }
    }

    private fun ByteArray.toHex(): String = joinToString(separator = "") { byte ->
        "%02x".format(byte)
    }
}
