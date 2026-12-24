# Project Waifu — Frontend UI Coding Guidelines

> Companion to [`PROJECT_WAIFU_FRONTEND_SPEC.md`](./PROJECT_WAIFU_FRONTEND_SPEC.md). Follow these rules on every frontend PR (Tasks 1–9).

---

## 1. Android & Jetpack Compose Best Practices (*Android Skills*)

- **State Hoisting:** Keep composables stateless where practical. Read `WaifuProfileStore` at screen/container boundaries and pass plain immutable values (`characterName`, `avatarFilePath`, `primaryColor`, `secondaryColor`) into leaves like `FloatingWaifuAvatarHud`.
- **Recomposition Hygiene:**
  - Mark state data classes `@Immutable` or `@Stable`.
  - Wrap file I/O (like `BitmapFactory.decodeFile`) with `remember(avatarFilePath)` and prefer off-main-thread decoding or downsampling for large uploaded photos in follow-up tasks.
  - Read frequently animated floats inside `Modifier.graphicsLayer { ... }` or `Canvas { ... }` draw phases to avoid recomposing the whole tree every frame.
- **API-Level Fallbacks:** Guard `RuntimeShader` and `RenderEffect.createBlurEffect` with `Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU` (API 33) / `S` (API 31). Fall back cleanly to Haze or translucent solid fills on older devices.
- **Accessibility & Motion:** Check `MikaTheme.reduceMotion` before starting any `rememberInfiniteTransition`, blur reveal, or repeating pulse. Keep meaningful `contentDescription` strings (`"$characterName avatar"`).
- **Burmese Script Safety:** Call `style.withBurmeseLineHeight(text)` from `ui/theme/BurmeseTypography.kt` on text that may contain Myanmar Unicode. Never scramble or slice Myanmar code points mid-grapheme.

---

## 2. Spec-Driven Scoping (*Spec Kit*)

- **One Task, One PR:** Implement strictly against the active task number (Tasks 0–9) in `PROJECT_WAIFU_FRONTEND_SPEC.md`.
- **Frontend Only:** Do not touch backend packages (`core`, `mcp`, `memory`, `voice`, `settings/PersonaStore.kt`) unless a task explicitly authorizes it.
- **Real Data Binding Only:** Bind waveforms, latencies, and pulses to live app state. Do not mock fake telemetry in production UI.
- **Mandatory Product Constraints:**
  1. Always use **Project Waifu** (never legacy third-party assistant brand names).
  2. Always prioritize **`FloatingWaifuAvatarHud.kt`** over `FloatingCubeHud.kt`.
  3. Always route dynamic name + uploaded photo + accent pair (**Alice**, **Zero Two**, **Mikasa**) through **`WaifuProfileStore`**.

---

## 3. Engineering Discipline (*Karpathy* + *Ponytail*)

- **Think Before Coding:** Inspect existing files (`Glass.kt`, `WaifuThemeTokens.kt`, `WaifuThemeModifiers.kt`, `FloatingWaifuAvatarHud.kt`, `BurmeseTypography.kt`) before adding helpers. Extend what exists instead of creating duplicate utilities.
- **Minimal Diffs:** Touch only the lines required for the current task. Do not reformat unrelated files, rename unrelated packages, or clean up unrelated legacy comments.
- **Delete Nothing Prematurely:** Keep `FloatingCubeHud.kt` intact as an unprioritized fallback until explicitly scheduled for removal.
- **Honest Verification:** State clearly what was verified (read/compiled/tested) and what was not run locally.

---

## 4. Natural UX Copywriting (*Humanizer* — No AI Slop)

- **Short, Clear, Specific:** Prefer direct labels (`Listening`, `Thinking`, `Switch persona`, `Upload photo`) over hype or filler (`Unleash next-gen AI magic`).
- **Persona-Respectful, Not Cringey:** Use the user's configured character name from `WaifuProfileStore`. Avoid fabricated lore quotes or forced catchphrases in system chrome.
- **Consistent Language:** Keep UI strings concise and natural in both English and Burmese. Never drop placeholder strings (`TODO`, `TBD`, `Lorem ipsum`) into user-facing screens.

---

## 5. Repository Test Invariants

| Test | Rule | How to Keep It Green |
| :--- | :--- | :--- |
| **`RepoRulesTest`** | Repo root holds only known tracked entries (`repoRootHoldsOnlyKnownEntries`). | Never add spec files, notes, or scripts to the repo root. Keep developer docs inside `docs/dev/`. |
| **`ReadmeTranslationsTest`** | `README.md` 12-char SHA-256 fingerprint must match `docs/readme/README.*.md`. | Do **not** edit `README.md` during frontend redesign tasks unless updating all translated READMEs in the same PR. |
