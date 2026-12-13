package com.kipon.app.data.engine

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale

object AuthSecurity {
    private val secureRandom = SecureRandom()

    val SECURITY_QUESTIONS: List<String> = listOf(
        "What is your favorite local dish or merienda?",
        "What is the name of your first school?",
        "What city or town were you born in?",
        "What is your pet's name?",
        "What is your mother's maiden name?"
    )

    fun normalizeEmail(email: String): String = email.trim().lowercase(Locale.US)

    fun isValidEmail(email: String): Boolean {
        val clean = normalizeEmail(email)
        return clean.contains("@") && clean.contains(".") && clean.length >= 6 && !clean.contains(" ")
    }

    fun generateSaltHex(): String {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hashSecret(secret: String, saltHex: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val input = "$saltHex:$secret".toByteArray(Charsets.UTF_8)
        return md.digest(input).joinToString("") { "%02x".format(it) }
    }

    fun verifySecret(secret: String, saltHex: String, expectedHash: String): Boolean {
        return hashSecret(secret, saltHex).equals(expectedHash, ignoreCase = true)
    }

    fun normalizeAnswer(answer: String): String = answer.trim().lowercase(Locale.US)

    fun generateRecoveryCode(): String {
        val num = 100000 + secureRandom.nextInt(900000)
        return num.toString()
    }
}
