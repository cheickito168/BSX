package com.bsx.app

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ModelChatMessage(val role: String, val content: String)

class OpenAiCompatibleClient(
    private val baseUrl: String,
    private val apiKey: String,
    private val model: String
) {
    fun complete(messages: List<ModelChatMessage>): String {
        require(baseUrl.startsWith("https://")) { "L'URL du fournisseur doit utiliser HTTPS." }
        require(apiKey.isNotBlank()) { "Clé API manquante." }
        require(model.isNotBlank()) { "Nom du modèle manquant." }

        val messageArray = JSONArray()
        messages.forEach { message ->
            messageArray.put(
                JSONObject()
                    .put("role", message.role)
                    .put("content", message.content)
            )
        }
        val payload = JSONObject()
            .put("model", model)
            .put("messages", messageArray)
            .put("temperature", 0.4)

        val endpoint = baseUrl.trimEnd('/') + "/chat/completions"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20_000
            readTimeout = 90_000
            doOutput = true
            setRequestProperty("Authorization", "Bearer $apiKey")
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
        }

        try {
            connection.outputStream.use {
                it.write(payload.toString().toByteArray(Charsets.UTF_8))
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw IllegalStateException("Fournisseur IA HTTP $code: $body")
            }
            val content = JSONObject(body)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .optString("content")
            if (content.isBlank()) throw IllegalStateException("Le fournisseur IA a renvoyé une réponse vide.")
            return content
        } finally {
            connection.disconnect()
        }
    }
}
