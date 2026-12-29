# OpenJarvis Integration Review for JARVIS Android

Date: 2026-12-30
Status: Architecture decision; no OpenJarvis runtime code copied or embedded yet.

## Executive decision

Use OpenJarvis as an architectural reference and selectively adapt its agent concepts. Do **not** install the complete OpenJarvis Python/Rust/TypeScript application inside the Android app.

The upstream project is a local-first personal AI framework, not a single model. Its current README lists Linux, macOS, WSL2 and native Windows installation paths; it does not list Android as a supported installation target. Its Python package requires Python >=3.11,<3.14 and has a broad dependency set, optional Rust/PyO3 components, desktop/frontend components and multiple inference backends. This is not a suitable direct dependency for a Kotlin Android APK.

Upstream license: Apache-2.0. Any future code reuse must preserve applicable license and NOTICE requirements and be reviewed file-by-file.

## What to adapt

| OpenJarvis concept | JARVIS adaptation | Decision |
|---|---|---|
| Agent abstraction / AgentResult | Kotlin interfaces for request, context, result and cancellation | Adapt concept, write Android-native implementation |
| Orchestrator tool loop | Bounded plan -> tool request -> result -> final response loop | Adopt after model gateway |
| Engine abstraction | Provider-neutral ModelProvider interface | Adopt |
| Memory backend abstraction | Room/SQLite local memory with search and deletion | Adopt concept; keep local |
| Tool registry / executor | Allowlisted Android tool registry with typed schemas | Adopt concept; never expose arbitrary shell |
| Event bus / traces | Local lifecycle events and privacy-safe diagnostics | Adapt selectively |
| Learning / training / Rust extensions | Not needed for first Android version | Defer |

## Proposed JARVIS brain architecture

1. **Model Gateway (Kotlin):** a provider-neutral HTTPS client. Model/provider selection is configuration, not hard-coded into the agent.
2. **Agent Orchestrator (Kotlin):** bounded multi-turn loop. It can request only registered tools; it cannot directly execute arbitrary model-generated code.
3. **Context & Memory (Room):** user-approved preferences and conversation summaries stored locally, searchable and deletable.
4. **Perception Adapter:** accepts a user-authorized screen snapshot or structured Accessibility snapshot. Sensitive fields are filtered locally before any optional cloud request.
5. **Tool Registry:** typed, allowlisted capabilities such as screen summary, open approved app, scroll, calculator and web lookup. Each tool validates arguments and permissions.
6. **Policy & Confirmation Gate:** deny by default for unknown tools; ask before sending, deleting, purchasing, sharing data or changing security settings.
7. **Verification:** compare observable post-action state with the intended result; report uncertainty instead of claiming success.

## Free-model strategy

"Free" must be treated as a constraint, not a promise of unlimited service.

- **Local inference:** no per-request API fee, but model weights, memory, speed and battery are limited by the phone. The current device's reported ~3 GB available RAM makes a capable general-purpose local model unsuitable as the first brain. Do not download a large model or run it continuously on this phone.
- **Hosted free tiers:** potentially better reasoning, but quotas, model availability, rate limits and terms can change. No provider is selected as permanently free or "best" without checking its current terms and testing its tool-calling/vision support.
- **Recommended first implementation:** provider-neutral gateway with a replaceable provider adapter. Start with a genuinely available free tier only after checking its current official limits. Keep the API credential out of source control and never place a provider secret in the APK.
- **Fallback:** if no free hosted tier is available, JARVIS should clearly report that AI is unavailable rather than silently incur charges.

## Model selection criteria

Do not rank models by benchmark claims alone. Evaluate:
- Thai-language instruction following;
- multi-turn reasoning reliability;
- structured JSON/tool-call accuracy;
- vision support if screen images are needed;
- context-window limits;
- latency and rate limits;
- current free-tier terms and data-retention/privacy terms.

The best choice may be a small/fast model for routine chat plus a stronger model for difficult tasks, but only if both are available within the user's no-cost constraint.

## Security and privacy requirements

- Never send passwords, OTPs, payment details, banking/wallet screens or secure-window content to a model.
- Screen upload must be explicitly enabled for that session and clearly disclosed.
- Do not retain raw screenshots by default.
- Use strict JSON schemas, argument validation, tool allowlists, timeouts, turn limits and cancellation.
- Require user confirmation for sensitive or irreversible actions.
- No auto-resume of screen capture after process death without fresh Android consent.
- Store only user-visible memory; provide edit/delete controls.
- No arbitrary shell, unrestricted file access, or model-controlled installation of skills/tools.

## Implementation sequence

1. Add the provider-neutral ModelProvider interface and typed request/response models.
2. Add a local chat-only AI test path with no device-control tools.
3. Add bounded orchestrator and safe tool registry.
4. Add local Room memory and explicit memory controls.
5. Add perception adapter with local redaction and a separate opt-in cloud-vision path.
6. Add action planning, confirmation and verification only after the above tests pass.

## Upstream references reviewed

- https://github.com/open-jarvis/OpenJarvis
- https://github.com/open-jarvis/OpenJarvis/blob/main/README.md
- https://github.com/open-jarvis/OpenJarvis/blob/main/pyproject.toml
- https://github.com/open-jarvis/OpenJarvis/blob/main/docs/architecture/agents.md
- https://github.com/open-jarvis/OpenJarvis/blob/main/docs/architecture/engine.md
- https://github.com/open-jarvis/OpenJarvis/blob/main/docs/architecture/memory.md
- https://github.com/open-jarvis/OpenJarvis/blob/main/src/openjarvis/agents/orchestrator.py

This is a targeted architecture/source review, not a complete security audit, model benchmark, Android compatibility test, or proof that any hosted model is currently free.
