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
    fun complete(
        messages: List<ModelChatMessage>,
        tools: JSONArray? = null,
        toolExecutor: ((String, JSONObject) -> String)? = null
    ): String {
        require(baseUrl.startsWith("https://")) { "L'URL du fournisseur doit utiliser HTTPS." }
        require(apiKey.isNotBlank()) { "Clé API manquante." }
        require(model.isNotBlank()) { "Nom du modèle manquant." }

        val conversation = JSONArray()
        messages.forEach { message ->
            conversation.put(
                JSONObject()
                    .put("role", message.role)
                    .put("content", message.content)
            )
        }

        repeat(MAX_TOOL_ROUNDS) {
            val payload = JSONObject()
                .put("model", model)
                .put("messages", conversation)
                .put("temperature", 0.4)
            if (tools != null && toolExecutor != null) {
                payload.put("tools", tools)
                payload.put("tool_choice", "auto")
            }

            val response = post(payload)
            val message = response.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
            val toolCalls = message.optJSONArray("tool_calls")
            if (toolCalls == null || toolCalls.length() == 0) {
                return message.optString("content")
                    .takeIf { it.isNotBlank() }
                    ?: "Le fournisseur IA a renvoyé une réponse vide."
            }

            if (toolExecutor == null) {
                return message.optString("content").ifBlank { "Le modèle a demandé un outil non configuré." }
            }

            conversation.put(message)
            for (index in 0 until toolCalls.length()) {
                val call = toolCalls.getJSONObject(index)
                val function = call.getJSONObject("function")
                val name = function.getString("name")
                val arguments = JSONObject(function.optString("arguments", "{}"))
                val result = try {
                    toolExecutor(name, arguments)
                } catch (error: Exception) {
                    JSONObject().put("error", error.message ?: "Échec de l'outil").toString()
                }
                conversation.put(
                    JSONObject()
                        .put("role", "tool")
                        .put("tool_call_id", call.getString("id"))
                        .put("content", result)
                )
            }
        }
        return "La limite d'appels d'outils de cette réponse a été atteinte. Tu peux demander à BSX de continuer."
    }

    private fun post(payload: JSONObject): JSONObject {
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
            return JSONObject(body)
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val MAX_TOOL_ROUNDS = 4
    }
}
