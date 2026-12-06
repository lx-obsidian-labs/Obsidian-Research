# Obsidian Research — Product Specification

**Status:** Initial baseline  
**Product:** Obsidian Research  
**Platform:** Android first  
**Publisher:** LX Obsidian Labs  
**Attribution:** Powered by LX Obsidian Labs

## 1. Product vision

Obsidian Research is a research-focused AI assistant built around a clean, familiar conversational experience. Users should be able to ask questions, investigate topics, analyse their own documents, and turn findings into useful professional documents without moving between disconnected tools.

The primary experience is a conversation. Research, files, saved work and settings support that conversation rather than competing with it.

## 2. Target use cases

1. Everyday question answering and brainstorming.
2. Web-assisted research with traceable source links.
3. Reading, summarising and comparing user-provided documents.
4. Technical research, programming explanations and code review assistance.
5. Creating structured reports, briefs and other professional documents.
6. Returning to previous conversations and saved research.

## 3. Core user experience

### 3.1 Home and conversation

- Start a new conversation immediately.
- Show a concise welcome state and suggested example prompts without turning the home screen into a dashboard.
- Provide a persistent message composer with attachment, mode/model selection and send controls.
- Support streaming output, stop generation, retry and clear error states.
- Keep the latest response visible when the keyboard opens and restore scroll position when navigating history.

### 3.2 Navigation

A navigation drawer or equivalent compact navigation surface provides:
- New chat.
- Search conversations.
- Recent conversations.
- Research library / saved research.
- Saved documents.
- Settings and account controls.

### 3.3 Message capabilities

- Render Markdown, headings, lists, tables, links, block quotes and fenced code.
- Provide copy, regenerate and share actions where applicable.
- Display research citations as distinct source references, not decorative footnotes.
- Clearly label generated content, retrieved sources and uploaded-document references.
- Allow users to report problematic AI output.

### 3.4 Research mode

Research mode may retrieve external information, synthesise findings and return a structured answer with source links. It must:
- Show which claims are supported by which sources where practical.
- Preserve source titles, domains and URLs.
- Indicate retrieval failures or insufficient evidence.
- Avoid fabricating citations.
- Distinguish current web findings from model-only answers.
- Respect website access controls, robots policies, copyright and provider terms.

### 3.5 Document workflows

- Accept supported user-selected files through Android's Storage Access Framework.
- Show file name, type, size and processing status.
- Extract supported text for analysis.
- Allow summarisation, question answering and comparison.
- Save generated documents separately from chat messages.
- Export supported formats: PDF, DOCX and TXT.
- Make export failures recoverable and never silently overwrite user files.

## 4. Visual and interaction direction

### Brand palette

| Token | Value | Use |
|---|---|---|
| Background | #10131B | Main app background |
| Surface | #1D2330 | Cards, composer and panels |
| Accent | #76B900 | Primary action and restrained highlights |
| Primary text | #FFFFFF | Main content |
| Secondary text | #A6ADBB | Supporting content |

Use the green accent selectively. Maintain accessible contrast, readable type sizes, clear focus/pressed states and dark-theme consistency. The interface must use original LX Obsidian Labs identity and must not imitate third-party logos or trade dress.

### Experience principles

- Minimal, calm, content-first layout.
- Chat-first navigation and familiar interaction patterns.
- Responsive phone and tablet layouts.
- No unnecessary feature-card grid on the main screen.
- Avoid excessive animation; motion must communicate state.
- Support system font scaling and accessibility services.

## 5. Functional requirements

### Must-have foundation
- New chat and local conversation persistence.
- Streaming assistant responses.
- Cancellation and retry.
- Markdown and code rendering.
- Model selector driven by backend capabilities.
- Network, empty, loading and error states.
- Local settings and theme support.
- User feedback/report action for AI output.

### Research release
- Web search and page retrieval.
- Source extraction and citation metadata.
- Research synthesis with source list.
- Clear source-open action.
- Document upload and analysis.

### Productivity release
- Saved research library.
- Document editor/drafting workflow.
- PDF, DOCX and TXT export.
- Conversation and document search.

## 6. Non-functional requirements

- Security: no privileged provider keys in the client.
- Reliability: bounded retries, timeouts, cancellation and recoverable failures.
- Performance: incremental rendering for streaming output and large messages.
- Offline resilience: cached conversation history remains readable offline.
- Privacy: clear retention, deletion and data-use disclosures.
- Maintainability: modular app layers and provider-independent backend contracts.
- Observability: operational metrics without logging message contents or secrets by default.

## 7. Out of scope for the first Android release

- iOS application.
- Public social network or community feed.
- Unnecessary gamification.
- Claims of guaranteed factual correctness.
- Production deployment using a provider entitlement that does not permit commercial end-user serving.

## 8. Acceptance criteria

The initial app foundation is acceptable when:
- The project builds reproducibly from a clean checkout.
- The app launches into a usable chat-first screen.
- A user can create, persist, reopen and delete a local conversation.
- The composer handles keyboard and scrolling correctly.
- Network calls are routed through the backend, never directly with privileged provider credentials.
- Streaming, cancellation, errors and retry are represented in the UI.
- Automated tests cover core state transitions and repository behaviour.
