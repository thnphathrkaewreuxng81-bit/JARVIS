# External Reference Review

Review date: 2026-12-29

This document records a source-level review of two public Android automation projects. It is a design reference, not a claim that either project is safe to copy or guaranteed to work on this device.

## 1. OpenRing

Repository: https://github.com/SunZhi-Will/OpenRing

### What the inspected source shows
- Native Android/Kotlin project with minSdk 26, compileSdk 36, Java 17, and AndroidX Compose.
- Uses AccessibilityService to read the active window's UI tree and expose actions through a separate executor.
- Includes a screen-capture helper using AccessibilityService.takeScreenshot (API 30+) to produce a resized JPEG for visual analysis.
- Includes a MediaProjection foreground-service implementation with an ongoing notification and a Stop action.
- Includes a sensitive-node filtering step before returning the UI tree.
- Repository license file declares MIT.

### What JARVIS can learn
- Keep screen perception, accessibility tree parsing, and action execution as separate modules.
- Prefer structured UI data where available; use screenshots as a complementary perception path.
- Filter sensitive UI nodes before any model/network transmission.
- Make active capture visible and provide an obvious Stop control.

### Caveats found in inspected source
- The inspected MediaProjection host service returns START_STICKY. JARVIS should not copy this lifecycle behavior blindly; a restarted session must not resume without a valid user grant and explicit active task.
- The screenshot helper creates a new single-thread executor for each capture and waits synchronously for a callback. This is not a design JARVIS should reproduce without lifecycle/threading review.
- OpenRing's Gradle file disables lint tasks because of a reported tooling crash. JARVIS should keep static analysis enabled where possible rather than copying that workaround.

## 2. OnScreen-Agent

Repository: https://github.com/beingDurgesh/OnScreen-Agent

### What the inspected source shows
- Native Kotlin/Compose Android application with an AccessibilityService and MediaProjection screenshot capture.
- Uses a bounded agent loop: read UI tree and screenshot, request a model action, validate the action, then execute it.
- Accessibility IDs are attached to a single captured node dump; the same dump is passed to the action executor so IDs are not resolved against a different tree.
- Has a hard step limit and explicit stop handling.
- Uses Rust/JNI for action parsing and UI-tree trimming; Rust NDK compilation is an additional build requirement.
- Its inspected app Gradle configuration sets minSdk 35 and targets ARM64, so it is not a broad legacy Android baseline.
- README describes a bring-your-own-provider-key cloud setup; it is not fully offline.

### Important audit qualification
The repository contains an Engineering Audit dated 2026-11-12. That audit reports several security/correctness problems in the audited commit, including notification visibility, cancellation of network calls, missing result verification, and missing sensitive-field redaction. The currently inspected AgentService source appears to have since addressed some findings (for example null-intent restart handling, cancellation exception propagation, checking action execution results, and checking the API key before screenshot capture). Therefore the old audit must not be treated as a complete description of the current branch. Remaining issues need line-by-line re-verification before any code is reused.

### What JARVIS can learn
- Bound each task by a maximum number of steps and provide a user-visible Stop control.
- Keep action IDs tied to the exact UI snapshot the model received.
- Validate model output against a strict action schema before execution.
- Record whether an action actually succeeded; do not treat a model's "done" response as proof that the task is complete.
- Keep the model/provider layer replaceable.

### What JARVIS should not copy blindly
- The Rust/JNI layer adds NDK and Rust toolchain complexity. It is not justified for JARVIS's first milestone; Kotlin-only validation is sufficient initially.
- The inspected project requires API 35 or newer and ARM64. We must verify the actual device API level before choosing JARVIS minSdk/targetSdk.
- The repository's audit highlights why a functioning demo is not automatically a safe automation system. JARVIS must implement redaction, cancellation, explicit consent, and outcome verification before autonomous multi-step operation.

## 3. JARVIS decisions from this review

1. Keep the first implementation Kotlin-only. Do not add Rust/NDK yet.
2. Keep minSdk 26 unless a required Android API forces a higher minimum; gate newer APIs at runtime.
3. Implement a user-started, user-stoppable screen session before connecting a cloud model.
4. Treat the Accessibility UI tree as structured perception and screenshots as an optional complementary input.
5. Add sensitive-content filtering before network transmission. Passwords, authentication codes, payment fields, and banking/wallet screens must not be sent to the model.
6. Use strict typed action models and validate every proposed action locally.
7. Bind each action to the same UI snapshot used for planning, then verify the visible result after execution.
8. Require confirmation for sending, deleting, purchasing, or changing security settings.
9. Never resume a capture/automation session after process death without fresh user authorization.
10. Do not store provider keys in source control or plain-text settings.

## 4. Scope and limits of this review

This was a targeted source review of selected Gradle, manifest, service, capture, README, license, and audit files. It is not a full security audit, full dependency review, reproducible build, or test on the user's Galaxy A17. No third-party source code has been copied into JARVIS by this review.
