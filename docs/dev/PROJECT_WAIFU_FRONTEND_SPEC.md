# Project Waifu — Frontend-Only Redesign Specification

> **Status:** Tasks 0–3 Completed (PR #22, #23, #26, #27, #28, #29 merged on `main`)  
> **Scope:** Frontend UI/UX only (`app/src/main/java/com/phoesai/projectwaifu/ui/**` and presentation bindings). **Zero backend changes** to prompt assembly, tools, MCP, memory storage, voice pipelines, or `PersonaStore` JSON format.

---

## 1. Non-Negotiable Principles

1. **Product Identity:** Always use **Project Waifu** across UI copy, specs, comments, and identifiers. Never use legacy third-party assistant brand names.
2. **Primary Floating Overlay:** Prioritize `FloatingWaifuAvatarHud.kt` (selected character's uploaded profile photo + counter-rotating Sci-Fi rings) over `FloatingCubeHud.kt`. Keep `FloatingCubeHud.kt` strictly as an optional legacy fallback.
3. **Dynamic Persona Profile (`WaifuProfileStore`):** Wire character display name and uploaded profile photo dynamically across every UI surface for all three personas (**Alice**, **Zero Two**, **Mikasa**).
4. **Native Jetpack Compose Only:** Web UI libraries referenced for inspiration — **Magic UI**, **Aceternity UI**, **Cuicui**, **affectUI**, **Hairline**, and **dooicons** — are **visual references only**. Rebuild every effect natively using Jetpack Compose `Canvas`, `Modifier`, `graphicsLayer`, Haze blur, and Android 13+ AGSL `RuntimeShader`. Do not introduce WebView or React wrappers.
5. **Real Telemetry Only:** Audio waveforms, latency counters, and tool-call pulses must bind strictly to real runtime state flows. Never render fake sine waves, randomized numbers, or simulated CPU/GPU gauges.
6. **Reduced Motion:** Every new animation and HUD ring rotation must honor `MikaTheme.reduceMotion` (snap or static rest state when enabled).

---

## 2. Verified Baseline Audit (`main`)

| Area | Path | Current State |
| :--- | :--- | :--- |
| Primary Floating HUD | `app/src/main/java/com/phoesai/projectwaifu/ui/components/FloatingWaifuAvatarHud.kt` | Exists and wired to `WaifuProfileStore` in capsule overlay (PR #23). Renders `avatarFilePath` in a circular frame (`size * 0.70f`) with counter-rotating dashed outer ring (`outer_ring`) and tri-arc inner ring (`inner_ring`), `isActive` speed switch (`3200/2200ms` vs `9000/6500ms`), and initial-letter fallback. **Gap:** does not yet check `MikaTheme.reduceMotion`. |
| Legacy Floating HUD | `app/src/main/java/com/phoesai/projectwaifu/ui/components/FloatingCubeHud.kt` | Exists. Deprioritize in favor of `FloatingWaifuAvatarHud.kt`. |
| Liquid Glass Engine | `app/src/main/java/com/phoesai/projectwaifu/ui/components/Glass.kt` | **Extended (Task 3).** Provides `MikaGlass` (optional `accentColor` border/glow), `chamferedCornerShape`, `chamferedPanelShape`, `Modifier.hudSchematicGrid` (`48.dp / 12.dp` OLED grid + top glow), `GlassMaterial`, `LocalGlassHaze`, `LocalGlassBackdrop`, and Android 13+ `RefractionSurface` (`GLASS_SHADER` in `RefractionShader.kt`). |
| Theme Tokens | `app/src/main/java/com/phoesai/projectwaifu/ui/theme/WaifuThemeTokens.kt` | **Unified (Task 1, PR #27 & #29).** Single source of truth for OLED True Black `#05070D` (`OledBackground` / `MidnightBg`), `MikasaSlate = #94A3B8`, `GoldenIntegrityDarkColors`, `CrimsonDarlingDarkColors`, and `MikasaCyanSteelDarkColors` (constructed directly for `MikaColors`). |
| Theme Modifiers | `app/src/main/java/com/phoesai/projectwaifu/ui/theme/WaifuThemeModifiers.kt` | **Unified (Task 1, PR #27).** `WaifuColors` and `Modifier.liquidGlass(...)` delegate directly to `WaifuThemeTokens` with zero duplicated hex values. |
| Burmese Typography | `app/src/main/java/com/phoesai/projectwaifu/ui/theme/BurmeseTypography.kt` | Exists. Provides `BurmeseTypography.containsBurmese()` and `TextStyle.withBurmeseLineHeight()` (`1.65f` minimum multiplier). |
| Navigation Transitions | `app/src/main/java/com/phoesai/projectwaifu/ui/Navigation.kt` | Exists. `NavSlide` already respects `MikaTheme.reduceMotion`. |
| Persona Persistence | `app/src/main/java/com/phoesai/projectwaifu/settings/PersonaStore.kt` | Exists (`files/settings/personas.json`). Stores prompt text, style options, and nickname. |
| `WaifuProfileStore` | Merged in PR #22 & #23 | **Already exists on `main`** (PR #22 added `WaifuProfileStore` + `WaifuPersonaProfileCard` photo picker UI, allowlisted in `RepoRulesTest` via PR #29; PR #23 wired it to `FloatingWaifuAvatarHud`). |

---

## 3. Visual System & Persona Palettes

### 3.1 OLED True Black Base & Token Unification

Standardize the dark cockpit background on **OLED True Black `#05070D`** (`WaifuThemeTokens.OledBackground`). `WaifuThemeTokens.kt` is the single source of truth referenced by `WaifuThemeModifiers.kt`:

- **Background (True Black):** `#05070D` (`OledBackground` / `MidnightBg`)
- **Surface / Panel:** `#CC0B1120` (elevated glass tint over `#05070D`)
- **Hairline Border:** `0.5.dp–1.dp` linear gradient specular border (`#33FFFFFF` midpoint + persona accent stops)

### 3.2 Three Persona Palettes

| Persona | Theme Name | Primary Accent | Secondary Accent | Usage |
| :--- | :--- | :--- | :--- | :--- |
| **Alice** | Golden Integrity | `#F59E0B` (Gold) | `#06B6D4` (Cyan) | Default persona palette |
| **Zero Two** | Crimson Darling | `#F43F5E` (Crimson) | `#06B6D4` (Cyan) | High-energy crimson/cyan variant |
| **Mikasa** | Cyan Steel | `#06B6D4` (Cyan) | `#94A3B8` (Slate) | Tactical slate/cyan variant (`MikasaCyanSteelDarkColors`) |

### 3.3 Liquid Glass Surfaces

Extend `ui/components/Glass.kt` rather than duplicating blur logic:

- **Cards / Bento Tiles:** Use `MikaGlass` with `GlassPanelMaterial`, `chamferedCornerShape` / `chamferedPanelShape`, and `accentColor` border/glow (delegating to `Modifier.liquidGlass(accentColor, cornerRadius)` where blur source is unavailable).
- **Bars / Floating Icon Rail:** Use `GlassBarMaterial` with `0.5.dp` top specular highlight.
- **Hero Status / Modals:** Use `GlassHeroMaterial` (Android 13+ AGSL `RuntimeShader` refraction via `RefractionShader.kt`, graceful Haze/solid fallback below API 33).
- **Backdrop:** Apply `Modifier.hudSchematicGrid(accentColor)` for the signature `48.dp / 12.dp` OLED vector grid and top radial glow.

---

## 4. `WaifuProfileStore` Design (Frontend State Only)

`WaifuProfileStore` (merged via PR #22 & #23) manages the active persona's display name and uploaded avatar photo across UI surfaces:

- Switching the active persona updates `MikaTheme` accents, `FloatingWaifuAvatarHud`, Bento status header, AI State Orbs, chat header, and Settings profile preview immediately.
- When `avatarFilePath` is `null` or missing on disk, components fall back cleanly to the first character monogram (matching `FloatingWaifuAvatarHud.kt`'s existing fallback).
- Keep `PersonaStore.kt` untouched; optionally map `activePersona` name/display label into the UI without changing backend prompt construction.

---

## 5. Core UI Architecture & Components

### 5.1 Primary Floating Overlay — `FloatingWaifuAvatarHud.kt`

- Keep `FloatingWaifuAvatarHud` as the default floating overlay widget.
- Feed `characterName`, `primaryColor`, `secondaryColor`, and `avatarFilePath` from `WaifuProfileStore`.
- Add `reduceMotion: Boolean = MikaTheme.reduceMotion` parameter: when `true`, hold `outerAngle` and `innerAngle` at static angles (`0f` / `360f`) and skip `rememberInfiniteTransition`.
- Drive `isActive` from real assistant states (`Listening`, `Thinking`, `Speaking`, or active tool call).
- Deprioritize `FloatingCubeHud.kt` (do not delete yet; keep behind a legacy toggle only if explicitly needed).

### 5.2 AI State Orbs & HUD (Real State Only)

Implement composable visuals inside `ui/components/ai/` using Compose `Canvas` and optional AGSL `RuntimeShader` (API 33+ fallback to radial/sweep gradients):

- **Thinking Orb:** Layered rotating gradient halo tied to active LLM request state.
- **Listening Sphere:** Concentric pulse ring whose radius scales strictly from real microphone RMS amplitude (`0f..1f`).
- **Speaking Particle Mesh:** Lightweight particle ring driven by real TTS playback amplitude/active flag.
- **Latency & Tool-Call Pulse:** Compact numeric badge showing actual measured latency (ms) and a brief border pulse when a real tool call starts/completes.

### 5.3 Bento Grid Status Dashboard

- Asymmetric responsive Bento Grid built with Compose `FlowRow` / `Row` + `Column` weights adapting to portrait phones and foldables (`AdaptiveLayout.kt` / `AdaptiveWindow.kt`).
- Tiles: Active Persona Hero (avatar + `Giant Type` display name), Real Connection/Model Status, Measured Latency / Token Rate (if available from state), Active Tool / Task indicator, and Quick Actions.

### 5.4 Floating Icon Rail & Compact Floating Panel

- Replace heavy permanent chrome on wide/compact contexts with a translucent **Floating Icon Rail** (or pill bar on narrow phones) using `GlassBarMaterial`.
- Expands into a compact floating panel for quick persona switching (**Alice / Zero Two / Mikasa**), voice toggle, and overlay controls.

### 5.5 Giant Type

- Oversized display headlines for active persona greeting, hero state word (`Listening`, `Thinking`, `Ready`), and primary KPI readouts.
- Always pass Burmese strings through `TextStyle.withBurmeseLineHeight()`.

---

## 6. Animation Pattern Catalog (Compose-Native)

All patterns live in reusable modifiers/composables and short-circuit immediately when `MikaTheme.reduceMotion == true`.

### 6.1 Button Animations (Visual Ref: Magic UI / Cuicui / Aceternity)

| Pattern | Compose Implementation | Primary Use |
| :--- | :--- | :--- |
| **03 Neon Glow** | `drawBehind` radial/outer glow alpha animated via `animateFloatAsState` on focus/press | Primary CTA, Voice Trigger |
| **07 Shimmer** | Sweeping linear gradient highlight clipped to button shape (`infiniteRepeatable` when active) | Active task / upgrade / send |
| **06 Border Draw** | `PathMeasure` + `drawPath` tracing rounded-rect perimeter from `0f..1f` | Confirm / focus ring |
| **08 Morphing Arrow** | Animated `Canvas` stroke interpolating chevron/line into arrow on press/hover | Navigation / submit action |

### 6.2 Text Animations

| Pattern | Compose Implementation | Primary Use |
| :--- | :--- | :--- |
| **Scramble Decode** | Timed glyph reveal resolving into final Latin text (**skip glyph scrambling for Burmese script** to avoid broken conjuncts; fade in instead) | Status labels, model names |
| **Typewriter / Word Stagger** | Progressive token/word reveal synced with real streaming or short entrance delay | Hero greetings, state hints |
| **Blur In** | `graphicsLayer { renderEffect = blur; alpha }` (API 31+, alpha-only fallback below) | Modal titles, persona switch |
| **CountUp** | `animateIntAsState` / `animateFloatAsState` tween on real numeric telemetry | Latency (ms), counts |

---

## 7. Burmese Typography & Localization

- **Font Stack:** Prefer system/bundled **Pyidaungsu** or **Noto Sans Myanmar** for Myanmar Unicode (`U+1000..U+109F`, `U+AA60..U+AA7F`, `U+A9E0..U+A9FF`).
- **Line Height:** Apply `style.withBurmeseLineHeight(text)` from `ui/theme/BurmeseTypography.kt` on all user-visible labels, chat bubbles, Bento tiles, and Giant Type headlines so stacked consonants and vowel marks never clip.
- **Scramble Safety:** Never split or scramble individual Myanmar code points mid-syllable.

---

## 8. Ordered Implementation Checklist (Tasks 0–9)

| Task | Status | Scope | Backend Touched? |
| :--- | :--- | :--- | :--- |
| **Task 0** | ✅ Done (PR #26) | Author `PROJECT_WAIFU_FRONTEND_SPEC.md` and `PROJECT_WAIFU_UI_SKILLS.md` under `docs/dev/`. | No |
| **Task 1** | ✅ Done (PR #27, #29) | Unify OLED True Black `#05070D` and persona palettes (**Alice / Zero Two / Mikasa**) in `WaifuThemeTokens.kt` and `WaifuThemeModifiers.kt`. | No |
| **Task 2** | ✅ Done (PR #22, #23) | `WaifuProfileStore` (frontend-only persona name + avatar photo path storage) and photo picker UI wired to `FloatingWaifuAvatarHud`. | No |
| **Task 3** | ✅ Done | Extend `Glass.kt` with persona-tinted Liquid Glass `accentColor`, chamfered shapes, and `hudSchematicGrid` (`48.dp / 12.dp` OLED grid + glow). | No |
| **Task 4** | Pending | Upgrade `FloatingWaifuAvatarHud.kt` to honor `MikaTheme.reduceMotion` and bind real assistant active/RMS states. Deprioritize `FloatingCubeHud.kt`. | No |
| **Task 5** | Pending | Build `AI State Orbs` (`Thinking Orb`, `Listening Sphere`, `Speaking Particle Mesh`) and real-state-only latency/tool-call pulse. | No |
| **Task 6** | Pending | Implement reusable Button (`03 Neon Glow`, `07 Shimmer`, `06 Border Draw`, `08 Morphing Arrow`) and Text (`Scramble Decode`, `Typewriter`/`Word Stagger`, `Blur In`, `CountUp`) primitives with `reduceMotion` guards. | No |
| **Task 7** | Pending | Build Bento Grid status dashboard, Floating Icon Rail / compact floating panel, and Giant Type headers wired to `WaifuProfileStore`. | No |
| **Task 8** | Pending | Audit Burmese typography (`Pyidaungsu` / `Noto Sans Myanmar` + `withBurmeseLineHeight`) across all redesigned surfaces. | No |
| **Task 9** | Pending | Visual QA, `MikaTheme.reduceMotion` pass, and CI checks (`RepoRulesTest`, `ReadmeTranslationsTest`, Android build/unit tests). | No |
