# JARVIS AI Core — first implementation

## Implemented

- Provider-neutral message, request and response contracts.
- A `ModelProvider` interface so the agent layer will not depend on one vendor.
- A `ModelGateway` boundary that validates empty/oversized user input and bounds conversation history.
- A clear not-configured error instead of silently calling a paid service.

## Deliberately not implemented yet

- No provider adapter or API key.
- No network request.
- No model/tool execution loop.
- No screen image upload.
- No persistent memory.

This is intentional: a provider should be selected only after checking its current free quota, supported models, tool/vision features, privacy terms and credential handling. A secret embedded in an Android APK can be extracted, so a production provider credential must not be shipped in the client.

## Next engineering task

Build a small chat-only test adapter behind a trusted gateway. Keep the provider credential server-side, apply rate limits, and return a normalized response to Android. Add provider health/error states and tests before enabling tools.

## Safety boundary

The first model integration is chat-only. The model cannot access Android actions, files, screen captures or arbitrary shell commands. Screen data must not be uploaded until a separate explicit-consent and local-redaction path is implemented.
