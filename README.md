# Obsidian Research

**Obsidian Research** is an Android-first AI research and productivity assistant by **LX Obsidian Labs**.

It combines a familiar conversational interface with web research, source-backed answers, document analysis, and professional document workflows.

> Powered by LX Obsidian Labs

## Product principles

- Conversation-first: the chat is the primary workspace, not a dashboard of feature cards.
- Research you can verify: distinguish model knowledge from retrieved evidence and show clickable sources.
- Private by design: privileged provider credentials stay on the server; user data handling is explicit.
- Android-first: native Kotlin and Jetpack Compose, with responsive layouts for phones and tablets.
- Provider-independent: the backend abstracts inference providers so the app is not coupled to one vendor.

## Planned capabilities

- Streaming AI chat, conversation history, search, model selection and response actions.
- Web research with source links, citations and structured research reports.
- Document upload, extraction, analysis and summarisation.
- Technical research and code assistance.
- Saved research and document drafting.
- Export to PDF, DOCX and TXT.

## Technology direction

| Layer | Initial choice |
|---|---|
| Android | Kotlin, Jetpack Compose, Material 3 |
| App architecture | ViewModels, repositories, coroutines and Flow |
| Local persistence | Room; DataStore for preferences |
| Backend | Cloudflare Workers |
| Initial inference integration | NVIDIA NIM, subject to permitted-use and production licensing |
| Secrets | Cloudflare Worker Secrets; GitHub Actions Secrets for CI only |

## Repository layout

```text
android/                 Native Android application
backend/cloudflare-worker/ Server-side API and provider integrations
docs/                    Product, architecture, security and release documentation
.github/workflows/        CI workflows
```

## Development status

This repository is in the foundation and implementation stage. See [docs/](docs/) for the current engineering specifications.

## Security notice

Never commit API keys, tokens, signing keys, private certificates, user data, or production credentials. NVIDIA privileged credentials must remain in Cloudflare Worker Secrets and must never be packaged in the Android application.

## Licensing and service constraints

NVIDIA developer access is suitable for eligible prototyping and development use. Before serving production end users, confirm the applicable NVIDIA commercial entitlement or replace the inference provider through the backend abstraction. Do not assume free developer access grants production rights.

## Ownership

Obsidian Research is a product of LX Obsidian Labs.
