# OpenUltron Integration Review

Review date: 2027-01-02
Status: Source and documentation review. No third-party application code or APK has been merged into JARVIS.

## Decision

Keep JARVIS as the existing native Kotlin Android application. Use OpenUltron as a feature and UX reference, and selectively port only small, reviewed capabilities where the implementation is compatible with JARVIS. Do not replace JARVIS with the full OpenUltron repository.

Why:
- JARVIS is already structured as a Kotlin/Gradle Android project with its own privacy and safety architecture.
- OpenUltron's Android client is built through Tauri, a web frontend and Rust/NDK tooling. It is not a drop-in Kotlin library.
- OpenUltron is explicitly a test/pre-release Android app. The release page for 1.0.12 says that version was tested in an emulator, so the exact release must be tested on the target phone before relying on it.
- Copying a whole assistant creates duplicate UI, model routing, memory, permission handling and task orchestration.

## Candidate projects and roles

| Project | Useful role | Decision |
|---|---|---|
| OpenUltron (Apache-2.0; includes separately credited upstream code) | Android voice assistant, instant commands, routines, accessibility-based Pilot, local Gemma option | Primary Android feature reference; optionally test its official APK separately |
| OpenJarvis (Apache-2.0) | Agent abstractions, orchestrator patterns, tool registry, memory and provider abstractions | Architecture reference; do not embed its desktop/Python stack in the Android app |
| OpenPhoneUse (MIT) | Underlying Android UI automation ideas used by OpenUltron Pilot | Inspect only for a narrowly scoped accessibility adapter if needed; preserve MIT notice |
| Existing JARVIS Kotlin code | App shell, permissions, model gateway contracts and project-specific privacy policy | Remains the integration target and source of truth |

## Capabilities worth adapting

1. **Instant device commands** — deterministic local commands for flashlight, volume, timers, alarms, opening apps and supported system pages. These should not need an LLM.
2. **Routines** — user-defined sequences composed only of allowlisted local commands. Validate every step and keep routines editable/deletable.
3. **Accessibility Pilot** — read the Android accessibility node tree, propose one bounded action at a time, validate the target against the same UI snapshot, execute only supported actions, and verify the result. Keep an always-visible STOP control and a hard step limit.
4. **Voice input/output** — use Android speech services and TTS initially; Thai speech quality and command coverage must be tested separately.
5. **Local memory** — user-visible facts stored locally with review and delete controls. Do not store passwords, OTPs, payment data or notification contents.
6. **Offline model option** — investigate on-device inference only after a memory, latency and battery test on the actual Galaxy A17.

## Privacy constraints for this JARVIS project

The project requirement is that screenshots must not be sent to a cloud service.

OpenUltron's Android Pilot documentation says it sends the words exposed by the active screen to the selected AI; it says card numbers and one-time codes are filtered. This is still screen-derived personal data. Therefore:
- Do not connect JARVIS screen or accessibility content to a cloud model.
- If Pilot is tested, use an on-device model only, or run a local-only deterministic command path.
- Keep screen snapshots, accessibility text and OCR results on the phone.
- Do not assume that redaction is perfect; block sensitive app categories and sensitive fields before any model sees the content.
- Camera/image questions must also remain local if the no-cloud-image requirement applies.
- Web lookup is a separate online feature and must not silently upload screen context.

## Device and compatibility notes

Target device context: Samsung Galaxy A17, ARM64, Android 17; the user previously reported about 3 GB of currently available RAM.

OpenUltron's Android guide states:
- Android 7+ for the basic app and Android 11+ for Pilot.
- On-device Gemma download is about 2.5 GB and is described as best on phones with 6 GB memory or more.
- The guide warns that Gemma may be slow or close on phones with too little memory.
- The 1.0.12 Android release is marked as a test/pre-release. Its release notes say it was tested in an emulator; the general Android README also describes use on real devices. Treat real-device compatibility of that exact build as unverified until tested.

The phone's ARM64 architecture and Android version meet the stated platform minimums. This does not prove that the app, Pilot accessibility service, or local model will perform reliably on this exact phone. With only around 3 GB reported available RAM, do not assume the 2.5 GB local model will run smoothly alongside Android and other apps.

## Language notes

The OpenUltron Android guide currently lists English, Hindi, Brazilian Portuguese, Spanish and Italian for its documented voice-language settings; Thai is not listed. Do not promise Thai voice support. JARVIS should keep a Thai-first UI and test Android's Thai speech recognition/TTS independently.

## License and attribution

- OpenUltron identifies Apache License 2.0.
- Its Android credits identify OpenPhoneUse (MIT) as the basis for Pilot and another upstream project for instant commands.
- If code is copied, retain the relevant license text, copyright notices, NOTICE and upstream attribution. Track the exact files and their origins in a JARVIS third-party notices file.
- This review does not grant rights beyond the licenses and is not a full legal or security audit.

## Recommended integration sequence

1. Keep JARVIS's Kotlin app and current model-provider boundary.
2. Implement a small deterministic command registry first; no AI needed for basic device actions.
3. Add local routines using only the command registry.
4. Implement voice input/output with Android APIs and test Thai separately.
5. Add accessibility reading/action behind explicit user enablement, visible STOP, bounded steps and post-action verification.
6. Keep all screen-derived content local. Add on-device model inference only after a measured device test.
7. Add local memory after its retention and deletion controls are ready.
8. Consider camera vision and web research as separate opt-in modules, never silently coupling them to screen control.

## References reviewed

- OpenUltron repository: https://github.com/codeWithNitish01/OpenUltron
- OpenUltron Android guide: https://github.com/codeWithNitish01/OpenUltron/blob/main/docs/getting-started/android.md
- OpenUltron Android implementation notes: https://github.com/codeWithNitish01/OpenUltron/blob/main/android/README.md
- OpenUltron Android credits: https://github.com/codeWithNitish01/OpenUltron/blob/main/android/CREDITS.md
- OpenUltron 1.0.12 Android test release: https://github.com/codeWithNitish01/OpenUltron/releases/tag/android-v1.0.12-test
- OpenJarvis: https://github.com/open-jarvis/OpenJarvis
- OpenPhoneUse: https://github.com/joungminsung/OpenPhoneUse

This is a targeted documentation/source review, not a complete code audit, reproducible build, performance benchmark, or test on the user's phone.
