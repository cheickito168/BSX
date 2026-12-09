package com.bsx.app

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class GitHubDeviceAuthorization(
    val deviceCode: String,
    val userCode: String,
    val verificationUri: String,
    val expiresInSeconds: Int,
    val intervalSeconds: Int
)

sealed class GitHubTokenPollResult {
    data class Authorized(val accessToken: String) : GitHubTokenPollResult()
    object Pending : GitHubTokenPollResult()
    data class SlowDown(val extraSeconds: Int = 5) : GitHubTokenPollResult()
    object Expired : GitHubTokenPollResult()
    object Denied : GitHubTokenPollResult()
    data class Failed(val message: String) : GitHubTokenPollResult()
}

/**
 * GitHub OAuth device flow. Requires an OAuth App with Device Flow enabled.
 * The client ID is public; the resulting access token is stored separately in
 * CredentialVault and must never be logged or displayed.
 */
class GitHubDeviceFlow(private val clientId: String) {
    fun requestDeviceAuthorization(): GitHubDeviceAuthorization {
        require(clientId.isNotBlank()) { "GitHub OAuth Client ID manquant." }
        val json = post(
            "https://github.com/login/device/code",
            mapOf("client_id" to clientId, "scope" to "repo read:user")
        )
        return GitHubDeviceAuthorization(
            deviceCode = json.getString("device_code"),
            userCode = json.getString("user_code"),
            verificationUri = json.getString("verification_uri"),
            expiresInSeconds = json.optInt("expires_in", 900),
            intervalSeconds = json.optInt("interval", 5)
        )
    }

    fun pollForToken(deviceCode: String): GitHubTokenPollResult {
        return try {
            val json = post(
                "https://github.com/login/oauth/access_token",
                mapOf(
                    "client_id" to clientId,
                    "device_code" to deviceCode,
                    "grant_type" to "urn:ietf:params:oauth:grant-type:device_code"
                )
            )
            val token = json.optString("access_token")
            if (token.isNotBlank()) return GitHubTokenPollResult.Authorized(token)
            when (json.optString("error")) {
                "authorization_pending" -> GitHubTokenPollResult.Pending
                "slow_down" -> GitHubTokenPollResult.SlowDown()
                "expired_token" -> GitHubTokenPollResult.Expired
                "access_denied" -> GitHubTokenPollResult.Denied
                else -> GitHubTokenPollResult.Failed(
                    json.optString("error_description", "Réponse OAuth GitHub non reconnue.")
                )
            }
        } catch (error: Exception) {
            GitHubTokenPollResult.Failed(error.message ?: "Erreur de connexion à GitHub.")
        }
    }

    private fun post(endpoint: String, values: Map<String, String>): JSONObject {
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 15_000
            doOutput = true
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
        }
        try {
            val body = values.entries.joinToString("&") { (key, value) ->
                "${encode(key)}=${encode(value)}"
            }
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val stream = if (connection.responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (connection.responseCode !in 200..299) {
                throw IllegalStateException("GitHub OAuth HTTP ${connection.responseCode}: $response")
            }
            return JSONObject(response)
        } finally {
            connection.disconnect()
        }
    }

    private fun encode(value: String): String =
        URLEncoder.encode(value, Charsets.UTF_8.name())
}
