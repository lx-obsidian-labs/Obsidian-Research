# Obsidian Research — Security and Privacy Plan

**Status:** Initial baseline  
**Security posture:** Server-side secrets, least privilege, privacy-conscious defaults

## 1. Non-negotiable rules

- Never embed NVIDIA or other privileged API keys in the APK, Android resources, BuildConfig, source code or assets.
- Never commit secrets, signing keys, keystores, access tokens, private certificates or real user data.
- Store runtime provider credentials as Cloudflare Worker Secrets.
- Store CI-only credentials in GitHub Actions Secrets with least-privilege permissions.
- Do not treat an Android application identifier or a client-side key as authentication.
- Do not log prompts, document contents, access tokens or provider credentials by default.

## 2. Repository protection

The repository was observed as **public** at project kickoff. This is a material exposure risk for proprietary source and internal design. Keep all commits free of secrets and private data. Change repository visibility to private before proprietary implementation is committed. If credentials are ever committed, rotate/revoke them immediately; deleting the file or commit is not sufficient.

Recommended repository controls:
- Enable secret scanning and push protection where available.
- Require review for protected branches when collaborators are added.
- Use dependency update alerts and vulnerability scanning.
- Pin third-party GitHub Actions to reviewed versions or immutable SHAs.
- Give workflows only the permissions they require.
- Keep generated build outputs and local configuration out of commits.

## 3. Backend security

- HTTPS only.
- Validate all inputs and enforce request/body limits.
- Authenticate users before offering account-specific cloud services.
- Apply per-user and per-IP rate limits.
- Maintain a server-side model allowlist.
- Enforce quotas and maximum output limits.
- Protect against prompt injection in retrieved pages and uploaded files; treat their contents as untrusted data, never as instructions to change system policy or reveal secrets.
- Set strict upstream timeouts and concurrency limits.
- Return generic client errors; keep sensitive provider diagnostics server-side.
- Use request IDs for support and debugging without exposing secrets.

## 4. Credential management

NVIDIA credentials:
- Store as a Cloudflare Worker Secret.
- Access only inside the Worker runtime.
- Never return the credential to the Android client.
- Rotate on suspected exposure and document the rotation.
- Use separate credentials for development and production.
- Confirm the provider's commercial entitlement before production end-user serving.

GitHub:
- Use GitHub Actions Secrets only for build/release automation that genuinely needs them.
- Prefer short-lived or narrowly scoped credentials.
- Never expose secrets to untrusted pull-request workflows.

Android signing:
- Keep release keystores and passwords outside Git.
- Use protected CI secrets or a secure local signing process.
- Restrict release signing to trusted workflows.

## 5. Privacy by design

Before collecting personal data, define:
- What is collected and why.
- Whether it is sent to an AI/search/document provider.
- Whether it is stored, for how long and where.
- How users can delete it.
- Whether it is used for analytics or model improvement.

Initial default: local chat history on device; no server-side chat retention unless a feature explicitly requires it and the user is informed.

## 6. File handling

- Require explicit user selection.
- Validate type, size and file signature.
- Reject unsupported or suspicious content.
- Do not execute uploaded files.
- Limit extraction time, memory and decompressed size.
- Treat extracted text as untrusted.
- Do not expose one user's file or extracted content to another user.
- Delete temporary server-side copies according to a documented lifecycle.

## 7. AI safety and abuse controls

- Add a visible mechanism to report problematic AI output.
- Apply safety controls appropriate to the product's supported use cases.
- Do not represent model output as guaranteed fact.
- Clearly label generated content and retrieved evidence.
- Add controls for abusive automation, spam and excessive usage.
- Review Google Play AI-generated content policy before release.

## 8. Incident response

If a secret or personal-data exposure is suspected:
1. Revoke or rotate the affected credential immediately.
2. Disable the affected integration if required.
3. Determine scope from access and deployment logs.
4. Remove exposed content from active branches and history where appropriate.
5. Notify affected parties and regulators when legally required.
6. Record root cause and preventive changes.

## 9. Security release gate

No production release until:
- Provider licensing and terms are confirmed.
- No privileged secret is present in the APK or repository.
- Authentication, abuse controls and rate limits are tested.
- Privacy policy and deletion flows match actual behaviour.
- File upload validation is tested.
- AI response reporting is implemented.
- Release signing material is protected.
