package com.cst.richard.vppassword

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object CryptoUtils {
    private const val GCM_ALGORITHM = "AES/GCM/NoPadding"
    private const val LEGACY_ALGORITHM = "AES/CBC/PKCS5Padding"
    private const val V2_PREFIX = "V2:"
    private const val SALT_SIZE = 16
    private const val IV_SIZE = 12
    private const val TAG_LENGTH_BITS = 128
    private const val PBKDF2_ITERATIONS = 100_000

    private fun deriveKeyPBKDF2(password: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return SecretKeySpec(factory.generateSecret(spec).encoded, "AES")
    }

    private fun deriveLegacyKey(password: String): SecretKeySpec {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return SecretKeySpec(bytes, "AES")
    }

    fun encrypt(data: String, password: String): String {
        val random = SecureRandom()
        val salt = ByteArray(SALT_SIZE).apply { random.nextBytes(this) }
        val iv = ByteArray(IV_SIZE).apply { random.nextBytes(this) }
        val key = deriveKeyPBKDF2(password, salt)

        val cipher = Cipher.getInstance(GCM_ALGORITHM)
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_LENGTH_BITS, iv))
        val encrypted = cipher.doFinal(data.toByteArray(Charsets.UTF_8))

        val combined = ByteArray(SALT_SIZE + IV_SIZE + encrypted.size)
        System.arraycopy(salt, 0, combined, 0, SALT_SIZE)
        System.arraycopy(iv, 0, combined, SALT_SIZE, IV_SIZE)
        System.arraycopy(encrypted, 0, combined, SALT_SIZE + IV_SIZE, encrypted.size)
        return V2_PREFIX + Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    fun decrypt(encryptedData: String, password: String): String {
        val trimmed = encryptedData.trim()
        return if (trimmed.startsWith(V2_PREFIX)) {
            val combined = Base64.decode(trimmed.removePrefix(V2_PREFIX), Base64.NO_WRAP)
            val salt = combined.copyOfRange(0, SALT_SIZE)
            val iv = combined.copyOfRange(SALT_SIZE, SALT_SIZE + IV_SIZE)
            val cipherBytes = combined.copyOfRange(SALT_SIZE + IV_SIZE, combined.size)
            val key = deriveKeyPBKDF2(password, salt)

            val cipher = Cipher.getInstance(GCM_ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_LENGTH_BITS, iv))
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        } else {
            // Backward compatibility with legacy V1 backups
            val cipher = Cipher.getInstance(LEGACY_ALGORITHM)
            val iv = IvParameterSpec(ByteArray(16))
            cipher.init(Cipher.DECRYPT_MODE, deriveLegacyKey(password), iv)
            val decoded = Base64.decode(trimmed, Base64.DEFAULT)
            String(cipher.doFinal(decoded), Charsets.UTF_8)
        }
    }
}
