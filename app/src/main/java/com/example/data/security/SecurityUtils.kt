package com.example.data.security

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Cryptographic, validation, privacy-masking, and fraud-prevention utilities.
 * Explicitly never accepts, hashes, logs, or stores UPI PINs or OTPs.
 */
object SecurityUtils {

    private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val UID_REGEX = Regex("^[0-9]{8,12}$")
    private val PHONE_REGEX = Regex("^[0-9]{10,13}$")
    private val UPI_VPA_REGEX = Regex("^[a-zA-Z0-9._-]{2,256}@[a-zA-Z]{2,64}$")
    private val UTR_REGEX = Regex("^[A-Za-z0-9]{8,24}$")

    private val secureRandom = SecureRandom()

    fun generateSalt(): String {
        val salt = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(salt)
        return Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    fun hashPassword(password: String, saltBase64: String): String {
        val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM)
            val hash = factory.generateSecret(spec).encoded
            Base64.encodeToString(hash, Base64.NO_WRAP)
        } finally {
            spec.clearPassword()
        }
    }

    fun verifyPassword(password: String, saltBase64: String, expectedHashBase64: String): Boolean {
        val computed = hashPassword(password, saltBase64)
        val a = Base64.decode(computed, Base64.NO_WRAP)
        val b = Base64.decode(expectedHashBase64, Base64.NO_WRAP)
        return MessageDigest.isEqual(a, b)
    }

    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email.trim())

    fun isValidFreeFireUid(uid: String): Boolean = UID_REGEX.matches(uid.trim())

    fun isValidInGameName(ign: String): Boolean = ign.trim().length in 3..20

    fun isValidPhone(phone: String): Boolean {
        val digits = phone.replace("[^0-9]".toRegex(), "")
        return digits.isEmpty() || PHONE_REGEX.matches(digits)
    }

    fun isValidPassword(password: String): Boolean = password.length >= 8

    fun isValidUpiVpa(vpa: String): Boolean = UPI_VPA_REGEX.matches(vpa.trim())

    fun isValidUtr(utr: String): Boolean = UTR_REGEX.matches(utr.trim())

    fun sanitizeDisplayText(input: String, maxLen: Int = 120): String {
        return input.trim()
            .replace("\u0000", "")
            .replace("<", "")
            .replace(">", "")
            .take(maxLen)
    }

    fun generateTransactionRef(): String {
        val suffix = ByteArray(4)
        secureRandom.nextBytes(suffix)
        val hex = suffix.joinToString("") { "%02X".format(it) }
        return "ETX${System.currentTimeMillis().toString().takeLast(6)}$hex"
    }

    fun maskUpiVpa(vpa: String): String {
        val clean = vpa.trim()
        val atIdx = clean.indexOf('@')
        if (atIdx <= 1) return clean
        val handle = clean.substring(0, atIdx)
        val bank = clean.substring(atIdx)
        val visible = handle.take(2)
        return "$visible****$bank"
    }

    fun maskUid(uid: String): String {
        val clean = uid.trim()
        if (clean.length <= 4) return clean
        return "****${clean.takeLast(4)}"
    }

    fun formatInr(amountPaise: Long): String {
        val rupees = amountPaise / 100.0
        val fmt = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        return fmt.format(rupees)
    }

    fun formatDateTime(epochMs: Long): String {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        return sdf.format(Date(epochMs))
    }

    fun formatShortDate(epochMs: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(epochMs))
    }
}
