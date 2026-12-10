export interface Env {
  NVIDIA_API_KEY: string;
  APP_API_TOKEN: string;
  NVIDIA_MODEL?: string;
  ALLOWED_ORIGINS?: string;
}

type ChatMessage = { role: "system" | "user" | "assistant"; content: string };

const JSON_HEADERS = { "content-type": "application/json; charset=utf-8", "cache-control": "no-store" };
const MAX_REQUEST_BODY_BYTES = 100_000;

function json(data: unknown, status = 200, headers: HeadersInit = {}) {
  return new Response(JSON.stringify(data), { status, headers: { ...JSON_HEADERS, ...headers } });
}

async function readJsonBody(request: Request): Promise<{ value: unknown } | { error: "too_large" | "invalid" }> {
  if (!request.body) return { error: "invalid" };

  const reader = request.body.getReader();
  const chunks: Uint8Array[] = [];
  let size = 0;

  try {
    while (true) {
      const { done, value } = await reader.read();
      if (done) break;

      size += value.byteLength;
      if (size > MAX_REQUEST_BODY_BYTES) {
        try { await reader.cancel(); } catch { /* The size limit still applies if cancellation fails. */ }
        return { error: "too_large" };
      }
      chunks.push(value);
    }
  } catch {
    return { error: "invalid" };
  }

  const bytes = new Uint8Array(size);
  let offset = 0;
  for (const chunk of chunks) {
    bytes.set(chunk, offset);
    offset += chunk.byteLength;
  }

  try {
    return { value: JSON.parse(new TextDecoder().decode(bytes)) as unknown };
  } catch {
    return { error: "invalid" };
  }
}

function safeEqual(a: string, b: string): boolean {
  if (a.length !== b.length) return false;
  let diff = 0;
  for (let i = 0; i < a.length; i++) diff |= a.charCodeAt(i) ^ b.charCodeAt(i);
  return diff === 0;
}

function corsHeaders(request: Request, env: Env): HeadersInit {
  const origin = request.headers.get("Origin");
  const allowed = (env.ALLOWED_ORIGINS ?? "").split(",").map(v => v.trim()).filter(Boolean);
  if (!origin || !allowed.includes(origin)) return { "vary": "Origin" };
  return {
    "access-control-allow-origin": origin,
    "access-control-allow-methods": "GET, POST, OPTIONS",
    "access-control-allow-headers": "authorization, content-type, accept",
    "access-control-max-age": "86400",
    "vary": "Origin"
  };
}

function validMessages(value: unknown): value is ChatMessage[] {
  if (!Array.isArray(value) || value.length < 1 || value.length > 30) return false;
  let total = 0;
  for (const item of value) {
    if (!item || !["system", "user", "assistant"].includes(item.role) || typeof item.content !== "string") return false;
    if (!item.content.trim() || item.content.length > 16000) return false;
    total += item.content.length;
  }
  return total <= 60000;
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const cors = corsHeaders(request, env);
    const url = new URL(request.url);

    if (request.method === "OPTIONS") return new Response(null, { status: 204, headers: cors });
    if (request.method === "GET" && url.pathname === "/health") {
      return json({ status: "ok", service: "obsidian-research-api", timestamp: new Date().toISOString() }, 200, cors);
    }
    if (request.method === "GET" && url.pathname === "/v1/capabilities") {
      return json({
        service: "obsidian-research-api",
        chat: { streaming: true, maxMessages: 30, maxMessageCharacters: 16000 },
        provider: "nvidia-nim",
        defaultModel: env.NVIDIA_MODEL || "meta/llama-3.1-8b-instruct"
      }, 200, cors);
    }
    if (url.pathname !== "/v1/chat/completions" || request.method !== "POST") {
      return json({ error: { message: "Not found", type: "not_found" } }, 404, cors);
    }

    if (!env.NVIDIA_API_KEY || !env.APP_API_TOKEN) {
      return json({ error: { message: "The API is not configured. Add NVIDIA_API_KEY and APP_API_TOKEN as Worker secrets.", type: "configuration_error" } }, 503, cors);
    }

    const auth = request.headers.get("Authorization") || "";
    const supplied = auth.startsWith("Bearer ") ? auth.slice(7) : "";
    if (!safeEqual(supplied, env.APP_API_TOKEN)) {
      return json({ error: { message: "Unauthorized", type: "authentication_error" } }, 401, cors);
    }

    const length = Number(request.headers.get("Content-Length") || "0");
    if (length > MAX_REQUEST_BODY_BYTES) return json({ error: { message: "Request body is too large", type: "invalid_request_error" } }, 413, cors);

    const parsedBody = await readJsonBody(request);
    if (parsedBody.error === "too_large") {
      return json({ error: { message: "Request body is too large", type: "invalid_request_error" } }, 413, cors);
    }
    if (parsedBody.error === "invalid" || !parsedBody.value || typeof parsedBody.value !== "object" || Array.isArray(parsedBody.value)) {
      return json({ error: { message: "Expected a valid JSON object request body", type: "invalid_request_error" } }, 400, cors);
    }
    const input = parsedBody.value as Record<string, unknown>;

    if (!validMessages(input.messages)) {
      return json({ error: { message: "messages must contain 1–30 valid role/content entries (maximum 16,000 characters each)", type: "invalid_request_error" } }, 400, cors);
    }

    const model = typeof input.model === "string" && /^[a-zA-Z0-9._/-]{1,120}$/.test(input.model)
      ? input.model : (env.NVIDIA_MODEL || "meta/llama-3.1-8b-instruct");
    const payload = {
      model,
      messages: input.messages,
      stream: true,
      temperature: typeof input.temperature === "number" ? Math.min(1, Math.max(0, input.temperature)) : 0.3,
      max_tokens: typeof input.max_tokens === "number" ? Math.min(8192, Math.max(1, Math.floor(input.max_tokens))) : 2048
    };

    let upstream: Response;
    try {
      upstream = await fetch("https://integrate.api.nvidia.com/v1/chat/completions", {
        method: "POST",
        headers: {
          "authorization": `Bearer ${env.NVIDIA_API_KEY}`,
          "content-type": "application/json",
          "accept": "text/event-stream"
        },
        body: JSON.stringify(payload),
        signal: AbortSignal.timeout(90000)
      });
    } catch {
      return json({ error: { message: "Unable to reach the NVIDIA inference service. Try again shortly.", type: "upstream_connection_error" } }, 502, cors);
    }

    if (!upstream.ok) {
      const detail = (await upstream.text()).slice(0, 1200);
      return json({ error: { message: "NVIDIA inference request failed", providerStatus: upstream.status, detail, type: "upstream_error" } }, 502, cors);
    }
    if (!upstream.body) return json({ error: { message: "NVIDIA returned an empty response", type: "upstream_error" } }, 502, cors);

    return new Response(upstream.body, {
      status: 200,
      headers: {
        ...cors,
        "content-type": "text/event-stream; charset=utf-8",
        "cache-control": "no-cache, no-transform",
        "x-accel-buffering": "no"
      }
    });
  }
};
