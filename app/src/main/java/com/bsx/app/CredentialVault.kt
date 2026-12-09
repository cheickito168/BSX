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
 * Small encrypted token vault backed by an Android Keystore AES key.
 * Tokens are never written to logs or stored as plaintext preferences.
 */
class CredentialVault(context: Context) {
    private val preferences = context.getSharedPreferences("bsx_secure_credentials", Context.MODE_PRIVATE)

    fun saveGitHubToken(token: String) {
        require(token.isNotBlank()) { "Token GitHub vide." }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val ciphertext = cipher.doFinal(token.toByteArray(Charsets.UTF_8))
        val encoded = Base64.encodeToString(ciphertext, Base64.NO_WRAP)
        val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
        check(preferences.edit().putString(TOKEN_KEY, encoded).putString(IV_KEY, iv).commit()) {
            "Impossible d'enregistrer le jeton GitHub."
        }
    }

    fun readGitHubToken(): String? {
        val encoded = preferences.getString(TOKEN_KEY, null) ?: return null
        val encodedIv = preferences.getString(IV_KEY, null) ?: return null
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                getOrCreateKey(),
                GCMParameterSpec(128, Base64.decode(encodedIv, Base64.NO_WRAP))
            )
            String(cipher.doFinal(Base64.decode(encoded, Base64.NO_WRAP)), Charsets.UTF_8)
        } catch (_: Exception) {
            clearGitHubToken()
            null
        }
    }

    fun clearGitHubToken() {
        preferences.edit().remove(TOKEN_KEY).remove(IV_KEY).apply()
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
        const val KEY_ALIAS = "bsx_github_token_v1"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val TOKEN_KEY = "github_token_ciphertext"
        const val IV_KEY = "github_token_iv"
    }
}
