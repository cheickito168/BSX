package com.bsx.app

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class GitHubUser(val login: String, val name: String?)
data class GitHubRepository(val fullName: String, val isPrivate: Boolean, val defaultBranch: String)

class GitHubApiClient(private val accessToken: String) {
    init {
        require(accessToken.isNotBlank()) { "Jeton GitHub manquant." }
    }

    fun currentUser(): GitHubUser {
        val json = get("https://api.github.com/user")
        return GitHubUser(json.getString("login"), json.optString("name").takeIf { it.isNotBlank() })
    }

    fun listRepositories(): List<GitHubRepository> {
        val json = JSONArray(getText("https://api.github.com/user/repos?per_page=100&sort=updated"))
        return buildList {
            for (index in 0 until json.length()) {
                val item = json.getJSONObject(index)
                add(
                    GitHubRepository(
                        fullName = item.getString("full_name"),
                        isPrivate = item.optBoolean("private"),
                        defaultBranch = item.optString("default_branch", "main")
                    )
                )
            }
        }
    }

    private fun get(endpoint: String): JSONObject = JSONObject(getText(endpoint))

    private fun getText(endpoint: String): String {
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("Authorization", "Bearer $accessToken")
            setRequestProperty("User-Agent", "BSX-AI-Android")
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw IllegalStateException("GitHub API HTTP $code: $body")
            }
            return body
        } finally {
            connection.disconnect()
        }
    }
}
