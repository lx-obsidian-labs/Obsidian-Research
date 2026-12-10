# Obsidian Research — Backend API Specification

**Status:** Initial contract baseline  
**Base path:** `/v1`  
**Transport:** HTTPS  
**Streaming:** Server-Sent Events (SSE)

This document defines the first client/backend boundary. Provider-specific payloads must not leak into the Android app.

## 1. Common conventions

- UTF-8 JSON request/response bodies unless SSE is specified.
- Timestamps use ISO 8601 UTC.
- Every response should include a request correlation ID.
- Errors use a stable machine-readable code and safe user-facing message.
- Enforce server-side request and response limits.

### Error envelope

```json
{
  "error": {
    "code": "RATE_LIMITED",
    "message": "Please wait before trying again.",
    "request_id": "opaque-correlation-id",
    "retryable": true
  }
}
```

The request ID above is illustrative, not a credential or production identifier.

## 2. Capabilities

### GET `/v1/capabilities`

Returns enabled capabilities and models available to the current environment.

Response fields:
- `api_version`
- `models[]`: stable app model ID, display name, capability flags and availability
- `features`: streaming, research and document-analysis availability

The backend, not the client, is authoritative for model availability.

## 3. Chat completion

### POST `/v1/chat/completions`

Request:
- `conversation_id`: client-generated opaque identifier
- `model_id`: model ID from capabilities
- `messages[]`: role and content
- `stream`: must be true for the initial streaming path
- `options`: bounded generation options supported by the backend

The server validates roles, content length, message count, model availability and quotas.
The Worker rejects request bodies larger than 100,000 bytes, including requests without a `Content-Length` header.

### SSE events

Each event has a JSON data payload.

- `message_start`: generated message ID and accepted model ID.
- `text_delta`: incremental text fragment.
- `source`: citation metadata when research is enabled.
- `message_complete`: final usage metadata and completion status.
- `error`: safe error code and message.

The client should append deltas in order, support cancellation, and persist only the final local conversation state. A dropped connection must not create a duplicate assistant turn on automatic retry.

## 4. Research

### POST `/v1/research`

Request:
- `query`
- `depth`: bounded enum such as `standard` or `deep`
- `source_preferences`: optional domain include/exclude preferences, subject to policy
- `conversation_context`: optional bounded context

Response/stream includes:
- Research summary.
- Key findings.
- Citation records: title, URL, domain, retrieved timestamp and claim references where available.
- Limitations or retrieval warnings.

Do not return a citation unless a corresponding source was actually retrieved.

## 5. Document analysis

### POST `/v1/documents/analyse`

Initial implementation may use a staged upload endpoint followed by analysis. Requirements:
- Explicit user-selected file.
- Upload size and MIME restrictions.
- Opaque upload/document ID.
- Processing status.
- User-visible errors for unsupported, encrypted or malformed files.

Never accept a client-supplied filesystem path as proof of file identity.

## 6. Cancellation

### POST `/v1/generations/{generation_id}/cancel`

Cancels active generation where supported. Cancellation must be idempotent. The client must also close its local stream immediately.

## 7. Health

### GET `/v1/health`

Returns a minimal service status. It must not expose secrets, environment variables, provider credentials or internal infrastructure details.

## 8. Versioning and compatibility

- Additive optional fields are preferred.
- Breaking changes require a versioned contract and coordinated client support.
- The app must handle unknown optional fields and unknown error codes safely.
- Provider model names remain server-side; the app uses stable internal IDs.

## 9. Security requirements

Authentication and rate limits are enforced at the Worker. Never trust client-supplied usage, entitlement, user ID or model permissions. Provider credentials remain server-side.
