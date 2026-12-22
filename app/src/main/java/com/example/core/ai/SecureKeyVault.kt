package com.example.core.ai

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
 * Abstract interface allowing safe JVM unit testing without hardware Keystore.
 */
interface ApiKeyVault {
    fun saveKey(provider: AIProviderType, key: String)
    fun getKey(provider: AIProviderType): String?
    fun removeKey(provider: AIProviderType)
    fun hasKey(provider: AIProviderType): Boolean
    fun maskedKey(provider: AIProviderType): String?
    fun clearAll()
}

fun maskSecretKey(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    val trimmed = raw.trim()
    if (trimmed.length <= 8) return "••••" + trimmed.takeLast(2)
    return trimmed.take(4) + "••••••" + trimmed.takeLast(4)
}

/**
 * Hardware-backed Android Keystore AES-256-GCM encrypted key vault.
 * Keys are stored ONLY inside `ml_forge_secure_keys` SharedPreferences (excluded from Auto Backup
 * and cloud device transfer in backup_rules.xml & data_extraction_rules.xml).
 * Keys are NEVER logged, placed in Room DB, or exported in backups.
 */
class AndroidSecureKeyVault(context: Context) : ApiKeyVault {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun saveKey(provider: AIProviderType, key: String) {
        val trimmed = key.trim()
        if (trimmed.isEmpty()) {
            removeKey(provider)
            return
        }
        val encrypted = encrypt(trimmed)
        prefs.edit().putString(prefKey(provider), encrypted).apply()
    }

    override fun getKey(provider: AIProviderType): String? {
        val blob = prefs.getString(prefKey(provider), null) ?: return null
        return runCatching { decrypt(blob) }.getOrNull()
    }

    override fun removeKey(provider: AIProviderType) {
        prefs.edit().remove(prefKey(provider)).apply()
    }

    override fun hasKey(provider: AIProviderType): Boolean =
        !prefs.getString(prefKey(provider), null).isNullOrBlank()

    override fun maskedKey(provider: AIProviderType): String? =
        maskSecretKey(getKey(provider))

    override fun clearAll() {
        prefs.edit().clear().apply()
    }

    private fun prefKey(provider: AIProviderType) = "enc_key_${provider.id}"

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
        if (existing != null) return existing.secretKey

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private fun encrypt(plaintext: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
        val ctB64 = Base64.encodeToString(ciphertext, Base64.NO_WRAP)
        return "$ivB64:$ctB64"
    }

    private fun decrypt(payload: String): String {
        val parts = payload.split(":")
        require(parts.size == 2) { "Corrupted key entry" }
        val iv = Base64.decode(parts[0], Base64.NO_WRAP)
        val ciphertext = Base64.decode(parts[1], Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(ciphertext), Charsets.UTF_8)
    }

    companion object {
        const val PREFS_NAME = "ml_forge_secure_keys"
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "ml_forge_api_key_master"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}

/** In-memory vault strictly for unit tests. */
class InMemoryApiKeyVault : ApiKeyVault {
    private val map = mutableMapOf<AIProviderType, String>()
    override fun saveKey(provider: AIProviderType, key: String) {
        val t = key.trim()
        if (t.isEmpty()) map.remove(provider) else map[provider] = t
    }
    override fun getKey(provider: AIProviderType): String? = map[provider]
    override fun removeKey(provider: AIProviderType) { map.remove(provider) }
    override fun hasKey(provider: AIProviderType): Boolean = map.containsKey(provider)
    override fun maskedKey(provider: AIProviderType): String? = maskSecretKey(map[provider])
    override fun clearAll() { map.clear() }
}
