package com.bsx.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.Executors

class AssistantActivity : Activity() {
    private val orange = Color.rgb(255, 112, 40)
    private val backgroundColor = Color.rgb(10, 14, 22)
    private val panelColor = Color.rgb(22, 29, 42)
    private val executor = Executors.newSingleThreadExecutor()
    private val chatHistory = mutableListOf<ModelChatMessage>()
    private lateinit var vault: CredentialVault
    private lateinit var output: TextView
    private lateinit var prompt: EditText
    private lateinit var status: TextView
    private val settings by lazy { getSharedPreferences("bsx_settings", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vault = CredentialVault(this)
        buildScreen()
        refreshGitHubStatus()
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(16))
            setBackgroundColor(backgroundColor)
        }

        root.addView(TextView(this).apply {
            text = "BSX  /  AI STUDIO"
            setTextColor(Color.WHITE)
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
        })
        root.addView(TextView(this).apply {
            text = "ASSISTANT ANDROID  •  CONNECTEURS"
            setTextColor(Color.LTGRAY)
            textSize = 11f
            setPadding(0, dp(4), 0, dp(12))
        })

        status = TextView(this).apply {
            text = "Modèle IA non configuré • GitHub non connecté"
            setTextColor(orange)
            textSize = 12f
            setPadding(dp(12), dp(11), dp(12), dp(11))
            background = rounded(panelColor, 12)
        }
        root.addView(status, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })

        root.addView(TextView(this).apply {
            text = "MODULES"
            setTextColor(orange)
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
        })
        val modules = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        listOf(
            AssistantMode.CODE,
            AssistantMode.GAME_ANALYSIS,
            AssistantMode.ASSET_STUDIO,
            AssistantMode.CONNECTORS
        ).forEach { mode ->
            modules.addView(TextView(this).apply {
                text = "${mode.title}  —  ${mode.description}"
                setTextColor(Color.WHITE)
                textSize = 13f
                setPadding(dp(12), dp(10), dp(12), dp(10))
                background = rounded(panelColor, 10)
            }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(6) })
        }
        root.addView(modules)

        output = TextView(this).apply {
            text = "BSX AI\nConfigure un fournisseur de modèle pour activer les réponses génératives. Connecte GitHub pour permettre à BSX de consulter tes dépôts."
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }
        val conversation = ScrollView(this).apply {
            background = rounded(panelColor, 14)
            isFillViewport = true
            addView(output)
        }
        root.addView(conversation, LinearLayout.LayoutParams(-1, 0, 1f).apply {
            topMargin = dp(10)
            bottomMargin = dp(10)
        })

        prompt = EditText(this).apply {
            hint = "Écris une tâche pour BSX AI..."
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            textSize = 14f
            gravity = Gravity.TOP
            minLines = 2
            maxLines = 4
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = rounded(panelColor, 12)
        }
        root.addView(prompt, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(8)
        })

        root.addView(makeButton("ENVOYER À BSX AI") { sendPrompt() },
            LinearLayout.LayoutParams(-1, dp(46)).apply { bottomMargin = dp(8) })

        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(makeButton("CONFIGURER IA") { configureModel() },
            LinearLayout.LayoutParams(0, dp(44), 1f).apply { rightMargin = dp(5) })
        actions.addView(makeButton("CONNECTEURS") { openConnectors() },
            LinearLayout.LayoutParams(0, dp(44), 1f).apply { leftMargin = dp(5) })
        root.addView(actions)

        root.addView(TextView(this).apply {
            text = "Clés chiffrées avec Android Keystore • Connexions HTTPS"
            setTextColor(Color.GRAY)
            textSize = 10f
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, 0)
        })
        setContentView(root)
    }

    private fun sendPrompt() {
        val request = prompt.text?.toString()?.trim().orEmpty()
        if (request.isEmpty()) return
        val apiKey = vault.readModelApiKey()
        if (apiKey.isNullOrBlank()) {
            appendMessage("BSX AI", "Configure d'abord ton fournisseur IA avec le bouton CONFIGURER IA.")
            return
        }

        val baseUrl = settings.getString("model_base_url", "https://api.openai.com/v1").orEmpty()
        val model = settings.getString("model_name", "gpt-4o-mini").orEmpty()
        prompt.text?.clear()
        appendMessage("TOI", request)
        appendMessage("BSX AI", "Traitement en cours…")
        chatHistory.add(ModelChatMessage("user", request))
        while (chatHistory.size > 20) chatHistory.removeAt(0)

        executor.execute {
            try {
                val messages = listOf(
                    ModelChatMessage(
                        "system",
                        "Tu es BSX AI, un assistant polyvalent intégré à Android. Aide l'utilisateur à programmer, analyser des projets, créer des ressources numériques et travailler avec ses services connectés. Sois précis. Demande confirmation avant les opérations sensibles sur des comptes externes."
                    )
                ) + chatHistory.toList()
                val githubConnected = !vault.readGitHubToken().isNullOrBlank()
                val writeGrant = settings.getBoolean("github_write_enabled", false)
                val tools = if (githubConnected) githubToolDefinitions(writeGrant) else null
                val answer = OpenAiCompatibleClient(baseUrl, apiKey, model).complete(messages, tools) { name, arguments ->
                    dispatchGitHubTool(name, arguments)
                }
                chatHistory.add(ModelChatMessage("assistant", answer))
                runOnUiThread { replaceLastPendingAnswer(answer) }
            } catch (error: Exception) {
                runOnUiThread {
                    replaceLastPendingAnswer("Erreur IA : ${error.message ?: "connexion impossible"}")
                }
            }
        }
    }


    private fun githubToolDefinitions(includeWriteTools: Boolean): JSONArray {
        val tools = JSONArray()
        tools.put(
            JSONObject()
                .put("type", "function")
                .put("function", JSONObject()
                    .put("name", "github_current_user")
                    .put("description", "Read the identity of the GitHub account connected by the user.")
                    .put("parameters", JSONObject()
                        .put("type", "object")
                        .put("properties", JSONObject())
                        .put("additionalProperties", false)))
        )
        tools.put(
            JSONObject()
                .put("type", "function")
                .put("function", JSONObject()
                    .put("name", "github_list_repositories")
                    .put("description", "List repositories visible to the authenticated GitHub user.")
                    .put("parameters", JSONObject()
                        .put("type", "object")
                        .put("properties", JSONObject())
                        .put("additionalProperties", false)))
        )
        val fileProperties = JSONObject()
            .put("owner", JSONObject().put("type", "string").put("description", "GitHub repository owner"))
            .put("repository", JSONObject().put("type", "string").put("description", "Repository name"))
            .put("path", JSONObject().put("type", "string").put("description", "Path to a text file in the repository"))
        tools.put(
            JSONObject()
                .put("type", "function")
                .put("function", JSONObject()
                    .put("name", "github_read_file")
                    .put("description", "Read a text file and its current blob SHA from a repository the connected GitHub account can access.")
                    .put("parameters", JSONObject()
                        .put("type", "object")
                        .put("properties", fileProperties)
                        .put("required", JSONArray().put("owner").put("repository").put("path"))
                        .put("additionalProperties", false)))
        )
        if (includeWriteTools) {
            val writeProperties = JSONObject()
                .put("owner", JSONObject().put("type", "string"))
                .put("repository", JSONObject().put("type", "string"))
                .put("path", JSONObject().put("type", "string"))
                .put("content", JSONObject().put("type", "string"))
                .put("message", JSONObject().put("type", "string"))
                .put("sha", JSONObject().put("type", "string"))
                .put("branch", JSONObject().put("type", "string"))
            tools.put(
                JSONObject()
                    .put("type", "function")
                    .put("function", JSONObject()
                        .put("name", "github_update_file")
                        .put("description", "Update an existing text file in a repository after reading its latest SHA. This creates a Git commit.")
                        .put("parameters", JSONObject()
                            .put("type", "object")
                            .put("properties", writeProperties)
                            .put("required", JSONArray().put("owner").put("repository").put("path").put("content").put("message").put("sha"))
                            .put("additionalProperties", false)))
            )
        }
        return tools
    }

    private fun dispatchGitHubTool(name: String, arguments: JSONObject): String {
        val token = vault.readGitHubToken()
            ?: throw IllegalStateException("Connecte GitHub avant de demander une opération sur tes dépôts.")
        val github = GitHubApiClient(token)
        return when (name) {
            "github_current_user" -> {
                val user = github.currentUser()
                JSONObject().put("login", user.login).put("name", user.name).toString()
            }
            "github_list_repositories" -> {
                val repositories = JSONArray()
                github.listRepositories().forEach { repository ->
                    repositories.put(
                        JSONObject()
                            .put("full_name", repository.fullName)
                            .put("private", repository.isPrivate)
                            .put("default_branch", repository.defaultBranch)
                    )
                }
                repositories.toString()
            }
            "github_read_file" -> {
                val owner = arguments.getString("owner")
                val repository = arguments.getString("repository")
                val path = arguments.getString("path")
                val file = github.readRepositoryFileWithSha(owner, repository, path)
                JSONObject()
                    .put("path", path)
                    .put("sha", file.sha)
                    .put("content", file.content)
                    .toString()
            }
            "github_update_file" -> {
                if (!settings.getBoolean("github_write_enabled", false) ||
                    AccessPolicy.requiresConfirmation(ConnectorAction.WRITE, writeGrantEnabled = true)
                ) {
                    throw SecurityException("L'autorisation d'écriture GitHub n'est pas active.")
                }
                val commitSha = github.updateRepositoryFile(
                    owner = arguments.getString("owner"),
                    repository = arguments.getString("repository"),
                    path = arguments.getString("path"),
                    content = arguments.getString("content"),
                    message = arguments.getString("message"),
                    sha = arguments.getString("sha"),
                    branch = arguments.optString("branch").takeIf { it.isNotBlank() }
                )
                JSONObject().put("commit_sha", commitSha).toString()
            }
            else -> throw IllegalArgumentException("Outil GitHub non reconnu : $name")
        }
    }

    private fun configureModel() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        val baseUrl = field("URL API compatible OpenAI", settings.getString("model_base_url", "https://api.openai.com/v1").orEmpty())
        val model = field("Nom du modèle", settings.getString("model_name", "gpt-4o-mini").orEmpty())
        val apiKey = field("Clé API (laisser vide pour conserver l'actuelle)", "")
        apiKey.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        layout.addView(baseUrl)
        layout.addView(model)
        layout.addView(apiKey)

        AlertDialog.Builder(this)
            .setTitle("Configurer le modèle IA")
            .setMessage("BSX tourne sur Android et communique avec un fournisseur IA via HTTPS. Une clé API peut entraîner des frais selon le fournisseur.")
            .setView(layout)
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Enregistrer") { _, _ ->
                val url = baseUrl.text.toString().trim()
                val modelName = model.text.toString().trim()
                val key = apiKey.text.toString().trim()
                if (!url.startsWith("https://") || modelName.isBlank()) {
                    appendMessage("BSX AI", "URL HTTPS et nom du modèle requis.")
                    return@setPositiveButton
                }
                settings.edit().putString("model_base_url", url).putString("model_name", modelName).apply()
                if (key.isNotBlank()) vault.saveModelApiKey(key)
                updateStatus()
                appendMessage("BSX AI", "Configuration du fournisseur enregistrée.")
            }
            .show()
    }

    private fun openConnectors() {
        val connected = !vault.readGitHubToken().isNullOrBlank()
        val writeEnabled = settings.getBoolean("github_write_enabled", false)
        val items = arrayOf(
            if (connected) "GitHub — connecté" else "GitHub — connecter",
            "Afficher mes dépôts GitHub",
            "Déconnecter GitHub",
            if (writeEnabled) "Désactiver les modifications GitHub" else "Autoriser les modifications GitHub",
            "Google Drive — prochainement",
            "Supabase — prochainement",
            "Vercel — prochainement",
            "Cloudflare — prochainement"
        )
        AlertDialog.Builder(this)
            .setTitle("Connecteurs")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> if (connected) loadGitHubUser() else requestGitHubClientId()
                    1 -> loadGitHubRepositories()
                    2 -> {
                        vault.clearGitHubToken()
                        settings.edit().putBoolean("github_write_enabled", false).apply()
                        updateStatus()
                        appendMessage("BSX AI", "Compte GitHub déconnecté de cet appareil.")
                    }
                    3 -> toggleGitHubWriteGrant(writeEnabled)
                    else -> appendMessage("Connecteurs", "Cette intégration n'est pas encore activée dans cette version.")
                }
            }
            .setNegativeButton("Fermer", null)
            .show()
    }

    private fun toggleGitHubWriteGrant(currentlyEnabled: Boolean) {
        if (currentlyEnabled) {
            settings.edit().putBoolean("github_write_enabled", false).apply()
            appendMessage("GitHub", "L'autorisation de modification des fichiers a été désactivée.")
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Autoriser les écritures GitHub ?")
            .setMessage("BSX AI pourra modifier des fichiers dans les dépôts accessibles et créer des commits sans demander une confirmation à chaque fichier. Les suppressions, déploiements et dépenses resteront exclus et nécessiteront toujours une confirmation séparée.")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Autoriser") { _, _ ->
                settings.edit().putBoolean("github_write_enabled", true).apply()
                appendMessage("GitHub", "Autorisation de modification activée. Tu peux la retirer à tout moment dans Connecteurs.")
            }
            .show()
    }

    private fun requestGitHubClientId() {
        val input = field("GitHub OAuth App Client ID", settings.getString("github_client_id", "").orEmpty())
        AlertDialog.Builder(this)
            .setTitle("Configurer GitHub")
            .setMessage("Crée une OAuth App GitHub, active Device Flow, puis saisis son Client ID. N'entre jamais de Client Secret dans l'application.")
            .setView(input)
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Continuer") { _, _ ->
                val clientId = input.text.toString().trim()
                if (clientId.isBlank()) {
                    appendMessage("GitHub", "Client ID requis.")
                } else {
                    settings.edit().putString("github_client_id", clientId).apply()
                    beginGitHubAuthorization(clientId)
                }
            }
            .show()
    }

    private fun beginGitHubAuthorization(clientId: String) {
        appendMessage("GitHub", "Demande d'autorisation en cours…")
        executor.execute {
            try {
                val flow = GitHubDeviceFlow(clientId)
                val device = flow.requestDeviceAuthorization()
                runOnUiThread {
                    AlertDialog.Builder(this)
                        .setTitle("Autoriser BSX sur GitHub")
                        .setMessage(
                            "Code : ${device.userCode}\n\nOuvre GitHub, saisis ce code et autorise l'accès aux dépôts et au profil. BSX ne reçoit pas ton mot de passe."
                        )
                        .setNegativeButton("Annuler", null)
                        .setPositiveButton("Ouvrir GitHub") { _, _ ->
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(device.verificationUri)))
                            pollGitHubAuthorization(flow, device)
                        }
                        .show()
                }
            } catch (error: Exception) {
                runOnUiThread { appendMessage("GitHub", "Erreur OAuth : ${error.message}") }
            }
        }
    }

    private fun pollGitHubAuthorization(flow: GitHubDeviceFlow, device: GitHubDeviceAuthorization) {
        executor.execute {
            val deadline = System.currentTimeMillis() + device.expiresInSeconds * 1000L
            var interval = device.intervalSeconds
            var finished = false
            while (!finished && System.currentTimeMillis() < deadline && !Thread.currentThread().isInterrupted) {
                try {
                    Thread.sleep(interval * 1000L)
                } catch (_: InterruptedException) {
                    return@execute
                }
                when (val result = flow.pollForToken(device.deviceCode)) {
                    is GitHubTokenPollResult.Authorized -> {
                        vault.saveGitHubToken(result.accessToken)
                        val login = try { GitHubApiClient(result.accessToken).currentUser().login } catch (_: Exception) { "GitHub" }
                        runOnUiThread {
                            updateStatus("GitHub connecté : @$login")
                            appendMessage("GitHub", "Compte @$login connecté. Tu peux maintenant consulter tes dépôts.")
                        }
                        finished = true
                    }
                    GitHubTokenPollResult.Pending -> Unit
                    is GitHubTokenPollResult.SlowDown -> interval += result.extraSeconds
                    GitHubTokenPollResult.Expired -> {
                        runOnUiThread { appendMessage("GitHub", "Le code d'autorisation a expiré. Réessaie.") }
                        finished = true
                    }
                    GitHubTokenPollResult.Denied -> {
                        runOnUiThread { appendMessage("GitHub", "Autorisation refusée.") }
                        finished = true
                    }
                    is GitHubTokenPollResult.Failed -> {
                        runOnUiThread { appendMessage("GitHub", "Erreur : ${result.message}") }
                        finished = true
                    }
                }
            }
        }
    }

    private fun loadGitHubUser() {
        val token = vault.readGitHubToken() ?: return requestGitHubClientId()
        executor.execute {
            try {
                val user = GitHubApiClient(token).currentUser()
                runOnUiThread { appendMessage("GitHub", "Connecté en tant que @${user.login}.") }
            } catch (error: Exception) {
                runOnUiThread { appendMessage("GitHub", "Erreur : ${error.message}") }
            }
        }
    }

    private fun loadGitHubRepositories() {
        val token = vault.readGitHubToken()
        if (token.isNullOrBlank()) {
            appendMessage("GitHub", "Connecte d'abord ton compte GitHub.")
            return
        }
        appendMessage("GitHub", "Lecture des dépôts…")
        executor.execute {
            try {
                val repositories = GitHubApiClient(token).listRepositories()
                val summary = repositories.take(30).joinToString("\n") {
                    "${it.fullName}${if (it.isPrivate) "  • privé" else "  • public"}"
                }.ifBlank { "Aucun dépôt trouvé." }
                runOnUiThread { appendMessage("Dépôts GitHub", summary) }
            } catch (error: Exception) {
                runOnUiThread { appendMessage("GitHub", "Erreur : ${error.message}") }
            }
        }
    }

    private fun refreshGitHubStatus() {
        val token = vault.readGitHubToken()
        if (token.isNullOrBlank()) {
            updateStatus()
            return
        }
        executor.execute {
            try {
                val user = GitHubApiClient(token).currentUser()
                runOnUiThread { updateStatus("GitHub connecté : @${user.login}") }
            } catch (_: Exception) {
                vault.clearGitHubToken()
                runOnUiThread { updateStatus() }
            }
        }
    }

    private fun updateStatus(githubLabel: String? = null) {
        val hasModel = !vault.readModelApiKey().isNullOrBlank()
        val hasGithub = !vault.readGitHubToken().isNullOrBlank()
        val github = githubLabel ?: if (hasGithub) "GitHub connecté" else "GitHub non connecté"
        status.text = "${if (hasModel) "Modèle IA configuré" else "Modèle IA non configuré"}  •  $github"
    }

    private fun appendMessage(sender: String, message: String) {
        output.text = "${output.text}\n\n$sender\n$message"
    }

    private fun replaceLastPendingAnswer(answer: String) {
        val current = output.text.toString()
        val marker = "BSX AI\nTraitement en cours…"
        output.text = if (current.contains(marker)) {
            current.substringBeforeLast(marker) + "BSX AI\n" + answer
        } else {
            "$current\n\nBSX AI\n$answer"
        }
    }

    private fun field(hintText: String, value: String): EditText = EditText(this).apply {
        hint = hintText
        setText(value)
        setTextColor(Color.BLACK)
        textSize = 14f
        setSingleLine(true)
    }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 11f
        setTextColor(Color.WHITE)
        background = rounded(orange, 12)
        setOnClickListener { action() }
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
