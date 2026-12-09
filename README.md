# BSX AI

BSX AI is an Android-first general-purpose assistant foundation. It is designed to combine a configurable language-model provider with service connectors and a local workspace.

## Current Android MVP

- Android Kotlin application, SDK 34, JDK 17.
- Configurable OpenAI-compatible HTTPS chat endpoint.
- API keys encrypted at rest with Android Keystore.
- GitHub OAuth Device Flow; the user authorizes access in GitHub without entering a password into BSX.
- GitHub account and repository listing through the GitHub REST API.
- Model-driven, read-only GitHub tools for account identity, repository listing and reading text files.
- Connector catalog for GitHub, Google Drive, Supabase, Vercel and Cloudflare. Only GitHub is implemented in this MVP; the others are placeholders.
- Explicit permission policy: read operations may run autonomously after connection; writes require a user grant; deletion, deployment and spending require fresh confirmation.

## Configure an AI provider

Open **Configurer IA** in the app and enter:
- an HTTPS OpenAI-compatible API base URL (default: `https://api.openai.com/v1`);
- a model name supported by that provider;
- an API key.

Provider usage may incur charges. The API key is encrypted using Android Keystore. The Android app is the client; model inference currently runs at the configured provider, not locally on the phone.

## Configure GitHub

1. Create a GitHub OAuth App in your GitHub account settings.
2. Enable Device Flow for that OAuth App.
3. Copy its Client ID into BSX AI.
4. Select **Connect GitHub**, open GitHub's verification page and approve the requested scopes.
5. BSX stores the returned token encrypted using Android Keystore.

The current connector supports account identity and repository listing. Model-driven repository file reading is implemented. File updates can be enabled through an explicit write grant in Connectors; deleting files, deploying and spending are not exposed as autonomous tools. Never enter a GitHub password or OAuth client secret into BSX.

## Build

Every push to `main` or `feature/**`, pull request to `main`, and manual workflow dispatch runs Android CI.

The workflow executes unit tests, builds a debug APK and uploads it as the `BSX-AI-debug` artifact.

## Security model

BSX AI operates independently from third-party games and does not inspect or modify their processes, files, inventories or online sessions. Connected services are accessed through their documented APIs and user-authorized OAuth permissions.

Autonomy is deliberately scoped:
- read-only operations can run after connection;
- code or configuration changes require an explicit write grant;
- destructive actions, deployments and financial actions require confirmation at the time of execution.
