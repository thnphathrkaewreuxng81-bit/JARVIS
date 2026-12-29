# JARVIS Architecture

## Principle
Android owns device permissions and local actions. An AI service may reason and propose actions, but it must not bypass Android permission boundaries.

## Components
- Android app: user interface, session controls, settings and status.
- Screen awareness: MediaProjection session started only after Android's system consent dialog.
- Interaction bridge: AccessibilityService for supported UI elements and actions.
- AI gateway: authenticated network client; credentials must not be stored in source control.
- Task engine: converts a request into small steps and tracks outcomes.
- Verification: checks observable results and asks before sensitive or irreversible actions.
- Memory: local, user-visible records with deletion controls.

## Safety boundaries
- Screen capture is visibly active and can be stopped by the user.
- Never attempt to capture secure windows or bypass app restrictions.
- Never collect passwords, payment details, or authentication codes.
- Require confirmation before sending, deleting, purchasing, or changing security settings.
- Network transmission of screen content must be opt-in and disclosed.

## Milestones
1. App foundation and reproducible build.
2. Screen capture permission flow and visible session state.
3. Local frame analysis and privacy filters.
4. Accessibility bridge with user-controlled enablement.
5. AI gateway, planning and action verification.
6. Voice and memory.
