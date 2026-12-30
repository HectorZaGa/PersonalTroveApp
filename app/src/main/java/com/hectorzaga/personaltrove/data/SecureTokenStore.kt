package com.hectorzaga.personaltrove.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Almacenamiento seguro del Fine-Grained Personal Access Token (PAT) de GitHub
 * usando cifrado autenticado AES-256-GCM respaldado por Android Keystore.
 * El token nunca se escribe en texto plano ni en logs.
 */
class SecureTokenStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveToken(rawToken: String) {
        val trimmed = rawToken.trim()
        if (trimmed.isEmpty()) {
            clearToken()
            return
        }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(trimmed.toByteArray(Charsets.UTF_8))

        val payload = ByteArray(1 + iv.size + encrypted.size)
        payload[0] = iv.size.toByte()
        System.arraycopy(iv, 0, payload, 1, iv.size)
        System.arraycopy(encrypted, 0, payload, 1 + iv.size, encrypted.size)

        val encoded = Base64.encodeToString(payload, Base64.NO_WRAP)
        prefs.edit().putString(KEY_ENCRYPTED_PAT, encoded).apply()
    }

    fun getToken(): String? {
        val encoded = prefs.getString(KEY_ENCRYPTED_PAT, null) ?: return null
        return try {
            val payload = Base64.decode(encoded, Base64.NO_WRAP)
            if (payload.size < 2) return null
            val ivLength = payload[0].toInt() and 0xFF
            if (payload.size <= 1 + ivLength) return null
            val iv = payload.copyOfRange(1, 1 + ivLength)
            val cipherText = payload.copyOfRange(1 + ivLength, payload.size)

            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(cipherText), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    fun hasToken(): Boolean = !getToken().isNullOrBlank()

    fun getMaskedPreview(): String? {
        val token = getToken() ?: return null
        if (token.length <= 10) return "••••••••"
        val prefix = token.take(10)
        val suffix = token.takeLast(4)
        return "$prefix••••$suffix"
    }

    fun clearToken() {
        prefs.edit().remove(KEY_ENCRYPTED_PAT).apply()
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "personal_trove_github_pat_aes_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128
        private const val PREFS_NAME = "personal_trove_secure_prefs"
        private const val KEY_ENCRYPTED_PAT = "github_pat_enc_v1"
    }
}
