# Cloudflare Worker deployment

## 1. Deploy the Worker

From `backend/worker` using Wrangler:

```bash
npm install --global wrangler
wrangler login
wrangler deploy
```

The Worker name is `obsidian-research-api`. The Worker exposes:

- `GET /health` — health status; does not reveal secret values.
- `GET /v1/capabilities` — supported chat capabilities and configured default model.
- `POST /v1/chat/completions` — authenticated NVIDIA NIM streaming proxy.

## 2. Add secrets

In Cloudflare Dashboard → Workers & Pages → `obsidian-research-api` → Settings → Variables and Secrets, add:

- `NVIDIA_API_KEY` as a **Secret**. Use the NVIDIA API key from the NVIDIA developer portal.
- `APP_API_TOKEN` as a **Secret**. Generate a separate, high-entropy random token for controlled testing.

For example, generate a token locally with:

```bash
openssl rand -hex 32
```

Do not put either value in Git, Android source, Gradle properties, app resources or the APK. Do not reuse a credential that is already exposed to another app. The NVIDIA key currently used by another Worker cannot be copied by reading it back; secrets are write-only, so enter it separately into this Worker.

## 3. Configure the Android app

Open the app → Settings and enter:

- Worker URL, including `https://` and excluding a trailing slash.
- The `APP_API_TOKEN` value.
- An NVIDIA model ID enabled for the NVIDIA account.

Save, then send a test prompt.

## 4. Verify

Open `https://YOUR-WORKER-URL/health`. It should return JSON with `status: ok`.

Then check `/v1/capabilities`. A chat request without a bearer token should return HTTP 401. With valid secrets and token, the app should receive an SSE stream from NVIDIA.

## Security before public release

The shared app token is only a temporary controlled-testing gate. It can be extracted from a device once entered there. Before Play Store distribution, implement per-user authentication, short-lived access tokens, per-user quotas, abuse monitoring and a privacy/data-retention policy. Add Cloudflare rate limiting and cost controls before inviting external testers.

NVIDIA developer API availability and permitted use depend on the specific account, model and NVIDIA terms. Confirm commercial entitlement before production use.
