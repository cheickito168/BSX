package com.bsx.app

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
 * Encrypted credential storage backed by an AES key held in Android Keystore.
 * Secrets are encrypted at rest and are never written to logs.
 */
class CredentialVault(context: Context) {
    private val preferences = context.getSharedPreferences("bsx_secure_credentials", Context.MODE_PRIVATE)

    fun saveGitHubToken(token: String) = saveSecret(GITHUB_TOKEN_KEY, GITHUB_IV_KEY, token)
    fun readGitHubToken(): String? = readSecret(GITHUB_TOKEN_KEY, GITHUB_IV_KEY)
    fun clearGitHubToken() = clearSecret(GITHUB_TOKEN_KEY, GITHUB_IV_KEY)

    fun saveModelApiKey(key: String) = saveSecret(MODEL_KEY, MODEL_IV_KEY, key)
    fun readModelApiKey(): String? = readSecret(MODEL_KEY, MODEL_IV_KEY)
    fun clearModelApiKey() = clearSecret(MODEL_KEY, MODEL_IV_KEY)

    private fun saveSecret(valueKey: String, ivKey: String, value: String) {
        require(value.isNotBlank()) { "Valeur secrète vide." }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val ciphertext = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        val encoded = Base64.encodeToString(ciphertext, Base64.NO_WRAP)
        val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        check(preferences.edit().putString(valueKey, encoded).putString(ivKey, iv).commit()) {
            "Impossible d'enregistrer le secret."
        }
    }

    private fun readSecret(valueKey: String, ivKey: String): String? {
        val encoded = preferences.getString(valueKey, null) ?: return null
        val encodedIv = preferences.getString(ivKey, null) ?: return null
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                getOrCreateKey(),
                GCMParameterSpec(128, Base64.decode(encodedIv, Base64.NO_WRAP))
            )
            String(cipher.doFinal(Base64.decode(encoded, Base64.NO_WRAP)), Charsets.UTF_8)
        } catch (_: Exception) {
            clearSecret(valueKey, ivKey)
            null
        }
    }

    private fun clearSecret(valueKey: String, ivKey: String) {
        preferences.edit().remove(valueKey).remove(ivKey).apply()
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private companion object {
        const val KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "bsx_credentials_v1"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GITHUB_TOKEN_KEY = "github_token_ciphertext"
        const val GITHUB_IV_KEY = "github_token_iv"
        const val MODEL_KEY = "model_api_key_ciphertext"
        const val MODEL_IV_KEY = "model_api_key_iv"
    }
}
