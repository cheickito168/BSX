package com.bsx.app

enum class ConnectorId {
    GITHUB, GOOGLE_DRIVE, SUPABASE, VERCEL, CLOUDFLARE
}

data class ConnectorDescriptor(
    val id: ConnectorId,
    val name: String,
    val description: String,
    val available: Boolean
)

object ConnectorCatalog {
    fun all(): List<ConnectorDescriptor> = listOf(
        ConnectorDescriptor(ConnectorId.GITHUB, "GitHub", "Dépôts, branches, fichiers et pull requests", true),
        ConnectorDescriptor(ConnectorId.GOOGLE_DRIVE, "Google Drive", "Fichiers et documents", false),
        ConnectorDescriptor(ConnectorId.SUPABASE, "Supabase", "Base de données et services backend", false),
        ConnectorDescriptor(ConnectorId.VERCEL, "Vercel", "Projets et déploiements", false),
        ConnectorDescriptor(ConnectorId.CLOUDFLARE, "Cloudflare", "DNS, réseau et services cloud", false)
    )
}

enum class ConnectorAction {
    READ, WRITE, DELETE, DEPLOY, SPEND
}

object AccessPolicy {
    /**
     * Read-only tasks are eligible for autonomous execution after account connection.
     * Writes require an explicit user grant. Destructive, deployment and financial
     * operations always require a fresh confirmation.
     */
    fun requiresConfirmation(action: ConnectorAction): Boolean = when (action) {
        ConnectorAction.READ -> false
        ConnectorAction.WRITE,
        ConnectorAction.DELETE,
        ConnectorAction.DEPLOY,
        ConnectorAction.SPEND -> true
    }
}
