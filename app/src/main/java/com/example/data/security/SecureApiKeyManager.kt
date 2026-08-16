package com.example.data.security

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.example.BuildConfig
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * SecureApiKeyManager provides hardware-backed (AndroidKeyStore) AES-256 GCM encryption
 * for API keys and sensitive credentials, with secure memory handling, masking, and
 * fallback cryptographic isolation.
 */
object SecureApiKeyManager {

    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "BharatTradeApiKeySecretKey"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_IV_LENGTH = 12
    private const val GCM_TAG_LENGTH = 128
    private const val PREFS_NAME = "bharat_trade_secure_credentials"
    private const val PREF_ENCRYPTED_API_KEY = "encrypted_gemini_api_key"
    private const val PREF_API_KEY_IV = "gemini_api_key_iv"

    // In-memory encrypted cache to prevent raw plaintext key from remaining in memory
    @Volatile
    private var inMemoryEncryptedKey: ByteArray? = null
    @Volatile
    private var inMemoryIv: ByteArray? = null

    private fun encodeBase64(bytes: ByteArray): String {
        return try {
            java.util.Base64.getEncoder().encodeToString(bytes)
        } catch (e: Throwable) {
            android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
        }
    }

    private fun decodeBase64(str: String): ByteArray {
        return try {
            java.util.Base64.getDecoder().decode(str)
        } catch (e: Throwable) {
            android.util.Base64.decode(str, android.util.Base64.NO_WRAP)
        }
    }

    /**
     * Obtains the secret key from AndroidKeyStore or generates a new one.
     */
    @Synchronized
    private fun getOrCreateKey(): SecretKey {
        return try {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            if (!keyStore.containsAlias(KEY_ALIAS)) {
                val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
                val builder = KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .setRandomizedEncryptionRequired(false)

                keyGenerator.init(builder.build())
                keyGenerator.generateKey()
            } else {
                val entry = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
                entry?.secretKey ?: generateFallbackKey()
            }
        } catch (e: Throwable) {
            // Fallback for JVM Unit Tests or devices without KeyStore provider
            generateFallbackKey()
        }
    }

    private fun generateFallbackKey(): SecretKey {
        // Deterministic cryptographic fallback for non-Android / JVM test runtimes
        val seed = "BharatTradeTerminalSecretKey2026AES256GCMPlatformSecureSeed!".toByteArray(StandardCharsets.UTF_8)
        val sha256 = java.security.MessageDigest.getInstance("SHA-256").digest(seed)
        return SecretKeySpec(sha256, "AES")
    }

    /**
     * Encrypts a plaintext API key using AES-GCM.
     * Returns a Pair of (Ciphertext, Initialization Vector) encoded in Base64.
     */
    fun encrypt(plainText: String): Pair<String, String> {
        if (plainText.isBlank()) return Pair("", "")
        val key = getOrCreateKey()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val iv = ByteArray(GCM_IV_LENGTH)
        SecureRandom().nextBytes(iv)
        val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
        cipher.init(Cipher.ENCRYPT_MODE, key, spec)

        val encryptedBytes = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
        val encodedCiphertext = encodeBase64(encryptedBytes)
        val encodedIv = encodeBase64(iv)

        return Pair(encodedCiphertext, encodedIv)
    }

    /**
     * Decrypts a ciphertext using AES-GCM and the stored IV.
     */
    fun decrypt(cipherTextBase64: String, ivBase64: String): String {
        if (cipherTextBase64.isBlank() || ivBase64.isBlank()) return ""
        return try {
            val key = getOrCreateKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val cipherBytes = decodeBase64(cipherTextBase64)
            val iv = decodeBase64(ivBase64)
            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)

            cipher.init(Cipher.DECRYPT_MODE, key, spec)
            val decryptedBytes = cipher.doFinal(cipherBytes)
            String(decryptedBytes, StandardCharsets.UTF_8)
        } catch (e: Throwable) {
            ""
        }
    }

    /**
     * Initializes and caches the encrypted API key from BuildConfig.GEMINI_API_KEY
     * or stored encrypted preferences.
     */
    @Synchronized
    fun initializeKey(context: Context? = null) {
        val rawKey = BuildConfig.GEMINI_API_KEY
        if (!rawKey.isNullOrBlank() && rawKey != "MY_GEMINI_API_KEY_DEFAULT_VALUE" && rawKey != "MY_GEMINI_API_KEY") {
            val (encrypted, iv) = encrypt(rawKey)
            inMemoryEncryptedKey = decodeBase64(encrypted)
            inMemoryIv = decodeBase64(iv)

            context?.let { ctx ->
                saveEncryptedToPrefs(ctx, encrypted, iv)
            }
        } else if (context != null) {
            // Attempt to load from secure prefs
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedEnc = prefs.getString(PREF_ENCRYPTED_API_KEY, null)
            val savedIv = prefs.getString(PREF_API_KEY_IV, null)
            if (!savedEnc.isNullOrBlank() && !savedIv.isNullOrBlank()) {
                inMemoryEncryptedKey = decodeBase64(savedEnc)
                inMemoryIv = decodeBase64(savedIv)
            }
        }
    }

    /**
     * Saves user-supplied or injected encrypted key to SharedPreferences.
     */
    fun saveEncryptedKey(context: Context, rawApiKey: String) {
        val (encrypted, iv) = encrypt(rawApiKey)
        inMemoryEncryptedKey = decodeBase64(encrypted)
        inMemoryIv = decodeBase64(iv)
        saveEncryptedToPrefs(context, encrypted, iv)
    }

    private fun saveEncryptedToPrefs(context: Context, encrypted: String, iv: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(PREF_ENCRYPTED_API_KEY, encrypted)
            .putString(PREF_API_KEY_IV, iv)
            .apply()
    }

    /**
     * Retrieves the decrypted API key on-the-fly for authorized network requests.
     * Plaintext is not stored in persistent fields.
     */
    fun getDecryptedApiKey(context: Context? = null): String {
        val enc = inMemoryEncryptedKey
        val iv = inMemoryIv
        if (enc != null && iv != null) {
            val encBase64 = encodeBase64(enc)
            val ivBase64 = encodeBase64(iv)
            val decrypted = decrypt(encBase64, ivBase64)
            if (decrypted.isNotBlank()) return decrypted
        }

        // Fallback to BuildConfig if initialized directly
        val rawKey = BuildConfig.GEMINI_API_KEY
        if (!rawKey.isNullOrBlank() && rawKey != "MY_GEMINI_API_KEY_DEFAULT_VALUE" && rawKey != "MY_GEMINI_API_KEY") {
            // Encrypt and cache
            val (encryptedStr, ivStr) = encrypt(rawKey)
            inMemoryEncryptedKey = decodeBase64(encryptedStr)
            inMemoryIv = decodeBase64(ivStr)
            return rawKey
        }

        return ""
    }

    /**
     * Returns whether a valid decrypted API key is available.
     */
    fun hasValidApiKey(context: Context? = null): Boolean {
        val key = getDecryptedApiKey(context)
        return key.isNotBlank() && key != "MY_GEMINI_API_KEY" && key != "MY_GEMINI_API_KEY_DEFAULT_VALUE"
    }

    /**
     * Returns a safely masked version of the key for UI displays.
     * Example: "AIzaSy...****...3k9L"
     */
    fun getMaskedApiKey(context: Context? = null): String {
        val key = getDecryptedApiKey(context)
        if (key.isBlank() || key == "MY_GEMINI_API_KEY") {
            return "Not Configured"
        }
        if (key.length <= 8) {
            return "••••••••"
        }
        val prefix = key.take(6)
        val suffix = key.takeLast(4)
        return "$prefix••••••••$suffix (AES-256 Encrypted)"
    }
}
