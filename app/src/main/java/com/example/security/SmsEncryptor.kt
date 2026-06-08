package com.example.security

import android.util.Base64
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object SmsEncryptor {
    private const val ALGORITHM = "AES/CBC/PKCS5Padding"

    fun encrypt(plainText: String, keyPhrase: String): String {
        if (keyPhrase.isEmpty()) return plainText
        return try {
            val keyBytes = getSecretKeySpec(keyPhrase)
            val cipher = Cipher.getInstance(ALGORITHM)
            val iv = ByteArray(16)
            // Cryptographically secure random initialization vector
            val secureRandom = java.security.SecureRandom()
            secureRandom.nextBytes(iv)
            val ivSpec = IvParameterSpec(iv)

            cipher.init(Cipher.ENCRYPT_MODE, keyBytes, ivSpec)
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

            // Prepend IV to ciphertext so decryption can extract it
            val combined = ByteArray(iv.size + encryptedBytes.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(encryptedBytes, 0, combined, iv.size, encryptedBytes.size)

            Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    fun decrypt(encryptedText: String, keyPhrase: String): String {
        if (keyPhrase.isEmpty()) return encryptedText
        return try {
            val combined = Base64.decode(encryptedText, Base64.NO_WRAP)
            if (combined.size < 16) return "[Decryption Failed]"

            val iv = ByteArray(16)
            System.arraycopy(combined, 0, iv, 0, 16)

            val encryptedBytes = ByteArray(combined.size - 16)
            System.arraycopy(combined, 16, encryptedBytes, 0, encryptedBytes.size)

            val keyBytes = getSecretKeySpec(keyPhrase)
            val cipher = Cipher.getInstance(ALGORITHM)
            val ivSpec = IvParameterSpec(iv)
            cipher.init(Cipher.DECRYPT_MODE, keyBytes, ivSpec)

            val decryptedBytes = cipher.doFinal(encryptedBytes)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            "[Decryption Error: Invalid Phrase]"
        }
    }

    private fun getSecretKeySpec(keyPhrase: String): SecretKeySpec {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(keyPhrase.toByteArray(Charsets.UTF_8))
        return SecretKeySpec(hash, "AES")
    }
}
