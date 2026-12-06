# Obsidian Research — Local Data Model

**Status:** Initial local-first baseline  
**Database:** Room (SQLite)

The first release stores conversation history on the device. Cloud sync is intentionally deferred until identity, retention, export and deletion requirements are settled.

## 1. Entities

### Conversation

- `id`: stable UUID primary key.
- `title`: user-visible title, nullable until generated.
- `created_at`: UTC epoch milliseconds.
- `updated_at`: UTC epoch milliseconds.
- `is_archived`: Boolean.
- `is_pinned`: Boolean.

### Message

- `id`: stable UUID primary key.
- `conversation_id`: foreign key to Conversation.
- `role`: system, user, assistant or tool (system/tool content is not necessarily user-visible).
- `content_markdown`: canonical display content.
- `created_at`: UTC epoch milliseconds.
- `status`: pending, streaming, complete, failed or cancelled.
- `model_id`: stable internal model ID, nullable.
- `request_id`: optional opaque correlation ID.
- `sort_index`: deterministic order within conversation.

### Citation

- `id`: stable UUID primary key.
- `message_id`: foreign key to Message.
- `title`: source title.
- `url`: canonical source URL.
- `domain`: source domain.
- `retrieved_at`: UTC epoch milliseconds.
- `excerpt`: optional short supporting excerpt, subject to source and copyright constraints.

### SavedDocument

- `id`: stable UUID primary key.
- `title`: display title.
- `mime_type`: detected MIME type.
- `local_uri`: optional persisted Storage Access Framework URI.
- `created_at`: UTC epoch milliseconds.
- `updated_at`: UTC epoch milliseconds.
- `source_conversation_id`: optional relation to originating conversation.
- `export_format`: optional format of a generated export.

### AppPreference

Small preference values belong in DataStore rather than relational tables: theme, selected model ID, onboarding completion and user interface preferences. Do not store secrets here.

## 2. Relationships and indexes

- Conversation 1:N Message.
- Message 1:N Citation.
- Conversation 0:N SavedDocument.

Indexes:
- Message(conversation_id, sort_index).
- Conversation(updated_at).
- Conversation(title) for local search where supported.
- Citation(message_id).

Foreign keys should use explicit deletion behaviour. Deleting a conversation should delete its messages and citations; saved documents should follow a deliberate retention decision rather than being silently removed.

## 3. Persistence rules

- Persist user messages before dispatching network requests.
- Persist streaming assistant content incrementally at a controlled cadence, not on every token.
- Mark interrupted generations as cancelled or failed.
- Do not create duplicate assistant messages on retry.
- Use database transactions for multi-entity updates.
- Keep large binary files out of Room; store metadata and use Android document URIs or app-private file storage.

## 4. Search

Initial search can use indexed conversation titles and message text. Evaluate SQLite FTS for larger histories. Search must remain local and must not upload chat contents to a third party without explicit disclosure.

## 5. Migration policy

- Version every Room schema.
- Write and test migrations for released schemas.
- Do not use destructive migrations for production user data.
- Include migration tests with representative old database fixtures.

## 6. Deletion and export

- Provide conversation deletion.
- Provide document deletion.
- Provide clear-all-local-data action with confirmation.
- Ensure deletion removes related citation records and local files where appropriate.
- Export must not mutate the source conversation.
