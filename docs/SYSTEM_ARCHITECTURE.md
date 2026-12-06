# Obsidian Research — System Architecture

**Status:** Initial baseline  
**Architecture style:** Native Android client + serverless API + provider adapters

## 1. High-level topology

```text
Android app (Kotlin / Compose)
        |
        | HTTPS, app-scoped session
        v
Cloudflare Worker API
        |
        +--> Authentication / abuse controls / quotas
        |
        +--> Application services
        |       +--> Chat orchestration
        |       +--> Research orchestration
        |       +--> Document processing
        |
        +--> Provider adapters
                +--> NVIDIA NIM (initial development integration)
                +--> Future inference/search providers
```

The Android application must not call privileged inference APIs directly. The Worker owns provider credentials, policy enforcement, request validation, quotas and provider-specific request translation.

## 2. Android application

### Technology

- Kotlin.
- Jetpack Compose and Material 3.
- ViewModel state holders.
- Kotlin coroutines and Flow.
- Repository pattern for data access.
- Room for durable local conversation and document metadata.
- DataStore for small preference values.
- OkHttp or Ktor client behind a network data-source interface; final dependency choice is to be pinned in the build implementation.

### Suggested modules

```text
android/
  app/
  core/
    common/
    model/
    design/
    database/
    network/
  feature/
    chat/
    history/
    research/
    documents/
    settings/
```

Start with a single application module plus clearly separated packages if that keeps the first build simpler. Split Gradle modules only when boundaries and build benefits are real.

### State flow

Compose UI observes immutable screen state from ViewModels. User actions are sent to ViewModels; ViewModels coordinate repositories and expose state through StateFlow. UI components should remain stateless where practical.

## 3. Backend

Cloudflare Worker responsibilities:
- Validate request shape and size.
- Authenticate the caller when authentication is introduced.
- Enforce per-user and per-IP rate limits.
- Apply model allowlists and usage quotas.
- Route requests through provider adapters.
- Stream responses to Android.
- Cancel upstream work when the client disconnects where supported.
- Return consistent error envelopes.
- Avoid storing message content in operational logs by default.

### Provider abstraction

Define an internal inference interface independent of NVIDIA-specific request structures. The NVIDIA adapter translates the internal request to the provider's OpenAI-compatible chat-completions interface. This makes provider substitution possible without Android changes.

### Streaming contract

Use Server-Sent Events (SSE) over HTTPS for the first streaming implementation unless a measured requirement justifies another transport.

Expected event types:
- `message_start`
- `text_delta`
- `source`
- `message_complete`
- `error`

Each event must be parseable independently. The client must tolerate connection termination, malformed frames and retryable network failures without duplicating completed content.

## 4. Research subsystem

Research is a separate orchestration capability, not simply a prompt suffix. It should:
1. Accept a research query and scope.
2. Retrieve candidate sources using a configured search provider.
3. Fetch accessible pages within size and time limits.
4. Extract relevant text and metadata.
5. Synthesize an answer grounded in retrieved material.
6. Return citations with stable URLs and source titles.

The first release should use a clearly defined search provider adapter. Do not silently scrape sites that prohibit access. Search-provider choice and commercial terms must be confirmed before production.

## 5. Document subsystem

- Android uses the Storage Access Framework for user-selected documents.
- The client uploads only files the user explicitly selects.
- Backend validates MIME type, extension, size and content signature where possible.
- Extraction runs in bounded, isolated processing paths.
- Unsupported, encrypted or malformed documents return clear errors.
- Document content is not retained beyond the declared processing/retention policy.
- The app stores document metadata and user-approved local copies as appropriate.

## 6. Data ownership and persistence

Initial release:
- Local conversations and metadata stored in Room.
- Preferences stored in DataStore.
- Backend does not persist chat content by default.
- Cloud sync is deferred until authentication, retention and deletion requirements are fully specified.

## 7. Reliability and performance

- Explicit connection, read and total request timeouts.
- Bounded retry with exponential backoff and jitter for safe retry cases.
- Never automatically retry a completed generation as if it were a new request.
- Stream partial output incrementally.
- Limit request size, context size and concurrent work.
- Use structured error codes and request correlation IDs.
- Keep secrets and personal content out of logs.

## 8. Deployment environments

- Local development.
- Non-production test Worker with development-only credentials.
- Production Worker only after provider licensing, privacy, abuse controls and release checks are complete.

Environment-specific configuration must be managed outside source control. No real credentials belong in repository files.
