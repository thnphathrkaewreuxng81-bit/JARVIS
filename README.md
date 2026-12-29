# JARVIS

Personal Android AI assistant project.

## Current milestone: Android app foundation

- Native Android application using Kotlin.
- Online-first architecture; no local model required for the first version.
- Dark blue interface foundation.
- Screen awareness and accessibility control are planned as separate, user-authorized capabilities.
- No credentials or API keys belong in this repository.

## Build

Open this repository in Android Studio, or use the included GitHub Actions workflow to compile a debug APK.

## Roadmap

1. Android app foundation.
2. User-consented screen capture using MediaProjection.
3. Accessibility service for supported UI interaction.
4. AI gateway and task planning.
5. Action verification, memory, and voice.

## Privacy and safety

Screen capture must be explicitly started by the user and remain visibly controllable. Sensitive or irreversible actions require confirmation. Android and individual apps may restrict what can be captured or controlled.
