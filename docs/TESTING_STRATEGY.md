# Obsidian Research — Testing Strategy

**Status:** Initial baseline

## 1. Test layers

### Unit tests
- ViewModel state transitions.
- Repository behaviour and error mapping.
- SSE frame parsing and event ordering.
- Request validation and model capability handling.
- Conversation title and ordering logic.
- Database mapping and migration logic.

### Integration tests
- Room database relations and transactions.
- Worker request validation and response envelopes.
- Provider adapter contract using mocked upstream responses.
- Streaming and cancellation behaviour.
- Document type/size validation and extraction failure paths.

### UI tests
- First launch and new conversation.
- Send message and receive streaming response.
- Stop generation.
- Retry a failed response.
- Open and search history.
- Keyboard, scrolling and rotation behaviour.
- Large Markdown tables and code blocks.
- Accessibility labels and font scaling.
- Report AI output.

### End-to-end tests
- Android test build connected to a non-production Worker.
- Capabilities retrieval.
- Chat stream completion and cancellation.
- Research source rendering.
- Document upload and analysis.
- Local persistence after app restart.

## 2. Quality gates

Every change should pass:
- Clean Gradle build.
- Kotlin compilation and lint.
- Unit tests.
- Relevant instrumentation/UI tests.
- Dependency vulnerability review.
- Secret scanning.

Release candidates additionally require:
- Supported Android version/device matrix.
- Phone and tablet layout checks.
- Network loss and slow-network tests.
- Low-memory and process-recreation tests.
- Accessibility review.
- Privacy and data deletion verification.
- APK/AAB inspection for accidental secrets and debug configuration.

## 3. Streaming-specific cases

Test:
- Split SSE frames across network chunks.
- Multiple events in one chunk.
- UTF-8 characters split across chunks.
- Empty deltas and heartbeat comments.
- Unknown event types.
- Stream ending without completion event.
- Cancellation while upstream is active.
- Duplicate completion and malformed JSON.
- App background/foreground during generation.

## 4. Performance

Measure:
- Cold start.
- Time to first rendered frame.
- Time to first streamed token.
- Scrolling performance with long conversations.
- Memory use with large Markdown/code content.
- Document extraction time and memory.

Avoid fixed performance claims until measured on representative devices.

## 5. Definition of done

A feature is done when its acceptance criteria are testable, errors are handled, accessibility is considered, secrets are absent, documentation is updated and tests pass.
