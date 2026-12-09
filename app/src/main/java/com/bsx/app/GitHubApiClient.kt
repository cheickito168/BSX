package com.bsx.app

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL

data class GitHubUser(val login: String, val name: String?)
data class GitHubRepository(val fullName: String, val isPrivate: Boolean, val defaultBranch: String)
data class GitHubFile(val content: String, val sha: String)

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

    fun readRepositoryFile(owner: String, repository: String, path: String): String =
        readRepositoryFileWithSha(owner, repository, path).content

    fun readRepositoryFileWithSha(owner: String, repository: String, path: String): GitHubFile {
        require(owner.isNotBlank() && repository.isNotBlank() && path.isNotBlank()) {
            "Propriétaire, dépôt et chemin du fichier requis."
        }
        val json = get(contentsUrl(owner, repository, path))
        require(json.optString("type") == "file") { "Le chemin demandé n'est pas un fichier." }
        val encodedContent = json.optString("content")
        require(encodedContent.isNotBlank()) { "Fichier vide ou trop volumineux pour l'API Contents." }
        return GitHubFile(
            content = String(Base64.decode(encodedContent, Base64.DEFAULT), Charsets.UTF_8),
            sha = json.getString("sha")
        )
    }

    fun updateRepositoryFile(
        owner: String,
        repository: String,
        path: String,
        content: String,
        message: String,
        sha: String,
        branch: String? = null
    ): String {
        require(owner.isNotBlank() && repository.isNotBlank() && path.isNotBlank())
        require(message.isNotBlank()) { "Message de commit requis." }
        require(sha.isNotBlank()) { "SHA du fichier requis pour éviter d'écraser une version plus récente." }
        val payload = JSONObject()
            .put("message", message)
            .put("content", Base64.encodeToString(content.toByteArray(Charsets.UTF_8), Base64.NO_WRAP))
            .put("sha", sha)
        if (!branch.isNullOrBlank()) payload.put("branch", branch)
        val result = put(contentsUrl(owner, repository, path), payload)
        return result.getJSONObject("commit").getString("sha")
    }

    private fun contentsUrl(owner: String, repository: String, path: String): String {
        val encodedPath = path.split("/").joinToString("/") {
            URLEncoder.encode(it, Charsets.UTF_8.name()).replace("+", "%20")
        }
        return "https://api.github.com/repos/$owner/$repository/contents/$encodedPath"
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
            if (code !in 200..299) throw IllegalStateException("GitHub API HTTP $code: $body")
            return body
        } finally {
            connection.disconnect()
        }
    }

    private fun put(endpoint: String, payload: JSONObject): JSONObject {
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "PUT"
            connectTimeout = 15_000
            readTimeout = 30_000
            doOutput = true
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("Authorization", "Bearer $accessToken")
            setRequestProperty("User-Agent", "BSX-AI-Android")
            setRequestProperty("Content-Type", "application/json")
        }
        try {
            connection.outputStream.use {
                it.write(payload.toString().toByteArray(Charsets.UTF_8))
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw IllegalStateException("GitHub API HTTP $code: $body")
            return JSONObject(body)
        } finally {
            connection.disconnect()
        }
    }
}
