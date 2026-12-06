# Obsidian Research

**A focused AI workspace for research, technical writing and documentation.**  
**Powered by LX Obsidian Labs.**

Obsidian Research is an Android-first AI assistant with a native Kotlin/Jetpack Compose client and a Cloudflare Worker gateway to NVIDIA NIM.

## Implemented foundation

- Native Android chat interface using Jetpack Compose and Material 3.
- Streaming responses using Server-Sent Events (SSE).
- New-chat action and request cancellation.
- Runtime configuration for Worker URL, app bearer token and model ID.
- Cloudflare Worker API with authentication, input validation and NVIDIA NIM proxying.
- GitHub Actions workflow that builds a debug APK artifact.

## Architecture

```
Android app (Kotlin + Jetpack Compose)
  | HTTPS + app bearer token
  v
Cloudflare Worker: obsidian-research-api
  | NVIDIA_API_KEY (Cloudflare Worker Secret)
  v
NVIDIA NIM Chat Completions API
```

## Repository layout

```
app/                         Android application
backend/worker/              Cloudflare Worker source and Wrangler config
docs/                        Product, architecture, security and deployment specs
.github/workflows/           Android APK CI
```

## Build the Android app

Open this repository in Android Studio, sync Gradle and run the `app` configuration. GitHub Actions also builds `app-debug.apk` on pushes to `main`. Download it from the workflow run's **Artifacts** section.

## Backend setup

The Worker has been deployed to:

`https://obsidian-research-api.feedpatelmusic.workers.dev`

Before chat requests can succeed, add these two values under Cloudflare Dashboard → Workers & Pages → `obsidian-research-api` → Settings → Variables and Secrets:

- `NVIDIA_API_KEY` — add as a Secret. Re-enter the NVIDIA key used by your existing NVIDIA-enabled Worker; Cloudflare secrets are write-only and cannot be copied back out.
- `APP_API_TOKEN` — add as a Secret. Generate a separate random token locally, for example with `openssl rand -hex 32`.

The Android app's Settings screen needs the Worker URL and the exact same `APP_API_TOKEN` value. The default model is `meta/llama-3.1-8b-instruct`; select a model enabled for your NVIDIA account.

See [Cloudflare deployment instructions](docs/CLOUDFLARE_DEPLOYMENT.md).

## Security and release constraints

- Never commit provider keys, app tokens, signing keys or personal data.
- NVIDIA credentials are only read from Cloudflare Worker Secrets; they are not included in Android code or the APK.
- The shared bearer-token approach is for controlled testing only. Before Play Store release, add per-user authentication, rate limits, quotas, abuse monitoring and a privacy/data-retention policy.
- Confirm NVIDIA model access and commercial-use entitlement before serving production users. Developer/prototyping access does not automatically grant commercial production rights.

## Ownership

Obsidian Research is a product of LX Obsidian Labs. All rights reserved.
