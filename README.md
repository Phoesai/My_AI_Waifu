\# Project Waifu — My AI Waifu (`com.phoesai.projectwaifu`)



A personalized Kotlin \& Jetpack Compose Android AI assistant forked and customized for \*\*Xiaomi HyperOS\*\* devices (tested on \*\*Xiaomi Civi 2\*\*, arm64).



\---



\## Features



\- \*\*Personas:\*\* Built-in support for \*\*Alice\*\*, \*\*Zero Two\*\*, and \*\*Mikasa\*\* personas.

\- \*\*UI \& Themes:\*\* Dark midnight navy grid aesthetic with \*\*Golden Integrity\*\* (`#F59E0B` gold) and \*\*Crimson Darling\*\* cyan/crimson accents (`#06B6D4`).

\- \*\*Floating 3D Cube HUD (`FloatingCubeHud`):\*\* Compact `60.dp` draggable rotating 3D cube integrated directly into the collapsed `CapsuleOverlay` (`capsule/CapsuleOverlays.kt`).

&#x20; - Honest state mapping:

&#x20;   - `talking` → `HologramState.LISTENING`

&#x20;   - `needCount > 0` → `HologramState.SPEAKING`

&#x20;   - `count > 0` → `HologramState.THINKING`

&#x20;   - default → `HologramState.STANDBY`

\- \*\*HyperOS Setup Checklist (`HyperOsSetupChecklist`):\*\* Compact guided setup checklist integrated into `WelcomeScreen` (`setup/ui/WelcomeScreen.kt`) covering:

&#x20; - Accessibility Service

&#x20; - Developer Options

&#x20; - USB / Wireless Debugging

&#x20; - Display Over Other Apps

\- \*\*Memory \& Turso (`libSQL`) Sync State Layer (`Task 3C`):\*\*

&#x20; - `MemorySyncCoordinator` and `TursoSyncBridge` wired into `MemoryRuntime` and `FileProfileBackend`.

&#x20; - Honest `SyncState` tracking: `OFFLINE`, `PENDING`, `SYNCED`, `ERROR` (no simulated telemetry; defaults to `OFFLINE` in local-only mode).

\- \*\*Safety \& Confirmation:\*\* Ask-first confirmation flow (`requiresUserConfirmation = true`) for sensitive HyperOS packages and actions.



\---



\## Project Structure



```text

app/src/main/java/com/phoesai/projectwaifu/

├── capsule/        # Floating overlay controller, CapsuleOverlays, FloatingCubeHud integration

├── memory/         # MemoryRuntime, FileProfileBackend, MemorySync (Turso libSQL bridge)

├── setup/ui/       # Onboarding, WelcomeScreen, HyperOsSetupChecklist

├── ui/components/  # FloatingCubeHud, HologramState, shared UI components

└── ui/theme/       # WaifuThemeTokens (Golden Integrity \& Crimson Darling)

Building APK (GitHub Actions CI)

No local Android Studio is required. APKs are built via GitHub Actions:



Open the Actions tab on GitHub: https://github.com/Phoesai/My\_AI\_Waifu/actions



Select ProjectWaifu Dev APK (.github/workflows/test-apk.yml).



Click Run workflow on the main branch.



Download and unzip the ProjectWaifu-Dev-<sha> artifact to install ProjectWaifu-Dev-<short-sha>.apk.



Local Setup (Windows PowerShell)

PowerShell

git clone \[https://github.com/Phoesai/My\_AI\_Waifu.git](https://github.com/Phoesai/My\_AI\_Waifu.git)

cd My\_AI\_Waifu

git pull origin main

Important: ReadmeTranslationsTest

This repository includes ReadmeTranslationsTest which checks the SHA-256 fingerprint of README.md (first 12 hex characters) and its ##  section count against the translated files in docs/readme/README.\*.md.



If you edit README.md, update the <!-- translated-from: README.md @ <hash> --> headers in docs/readme/README.\*.md accordingly so core (JVM) CI stays green.

