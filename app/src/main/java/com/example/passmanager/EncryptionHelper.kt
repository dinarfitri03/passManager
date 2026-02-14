package com.example.passmanager

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object EncryptionHelper {
    private const val SECRET_KEY = "1234567890123456"

    private fun getCipher(mode: Int): Cipher {
        val cipher = Cipher.getInstance("AES")
        val keySpec = SecretKeySpec(SECRET_KEY.toByteArray(), "AES")
        cipher.init(mode, keySpec)
        return cipher
    }
    fun encrypt(text: String): String {
        val cipher = getCipher(Cipher.ENCRYPT_MODE)
        val encryptedBytes = cipher.doFinal(text.toByteArray())
        val encoded = Base64.encodeToString(encryptedBytes, Base64.DEFAULT)
        return "ENC:$encoded"
    }
    fun decrypt(text: String): String {
        val cleanText = text.removePrefix("ENC:")
        val cipher = getCipher(Cipher.DECRYPT_MODE)
        val decodedBytes = Base64.decode(cleanText, Base64.DEFAULT)
        val decryptedBytes = cipher.doFinal(decodedBytes)
        return String(decryptedBytes)
    }
}