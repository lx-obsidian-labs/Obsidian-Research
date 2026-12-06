# Obsidian Research — Google Play Readiness

**Status:** Initial release checklist  
**Platform:** Android

## 1. Product and policy

Before release:
- Review current Google Play Developer Program Policies, including AI-generated content and user-generated content requirements applicable to the app.
- Provide an in-app mechanism for users to report or flag problematic AI-generated output.
- Implement appropriate safeguards for the product's intended use cases.
- Do not claim the AI is always accurate or that research is exhaustive.
- Ensure store listing claims match shipped functionality.
- Review all third-party SDK and provider terms.

## 2. Privacy and data safety

- Publish an accessible privacy policy.
- Explain what data is processed by the app and external AI/search/document providers.
- Declare collection, sharing, security practices and retention accurately in Play Console.
- Provide account/data deletion mechanisms if accounts or server-side personal data are introduced.
- Ensure analytics and crash reporting do not capture prompts, files or secrets by default.
- Complete Data Safety declarations based on actual implementation, not planned features.

## 3. Android release engineering

- Confirm the current target API requirement at release time.
- Build a signed Android App Bundle (AAB).
- Protect release signing credentials.
- Verify app ID, version code and version name.
- Test upgrade paths and migrations.
- Remove debug endpoints, debug logging and test credentials.
- Run automated and manual compatibility tests.

## 4. Store assets

Prepare:
- Original app icon.
- Phone screenshots showing real shipped features.
- Tablet screenshots if tablet support is advertised.
- Short and full descriptions.
- Feature graphic where required.
- Support contact and privacy policy URL.
- Accurate content rating and app access declarations.

## 5. Testing track

- Internal testing with a small trusted group.
- Resolve crashes, data loss and major usability defects.
- Closed testing if required by the current account/policy conditions.
- Production rollout only after policy, provider licensing and privacy gates are met.

## 6. Provider and commercial readiness

NVIDIA developer access may be restricted to development, prototyping and research use. Confirm production commercial licensing before enabling public end-user traffic. If production entitlement is not available, switch the backend adapter to a provider whose terms permit the intended deployment.

## 7. Release gate

Do not submit until:
- The app's AI reporting flow works.
- Privacy policy and Data Safety declarations are accurate.
- User data deletion is implemented for all data the service stores.
- Target API requirement is verified for the submission date.
- No privileged credentials are present in the APK.
- Provider rights and costs are confirmed.
- Store listing and screenshots reflect the actual app.
