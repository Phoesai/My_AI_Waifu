# Project Waifu — Web-to-Android Parity & Integration Guide

> **Source Audit:** `Phoesai/Project_Waifu` (LifeOS Web App — `WAIFU_SPEC.md`, `package.json`, `src/index.css`, `src/components/HudTelemetryPanel.tsx`, and `src/`, `server/`, `supabase/` directory structures)  
> **Target App:** `Phoesai/My_AI_Waifu` (Kotlin + Jetpack Compose Android App)  
> **Companions:** [`PROJECT_WAIFU_FRONTEND_SPEC.md`](./PROJECT_WAIFU_FRONTEND_SPEC.md) · [`PROJECT_WAIFU_UI_SKILLS.md`](./PROJECT_WAIFU_UI_SKILLS.md)

---

## 1. Signature Visual Identity (Compose-Native Port)

Preserve **Project Waifu**'s Sci-Fi Cockpit / LifeOS aesthetic natively in Jetpack Compose (`Canvas`, `Modifier`, `GenericShape`, Haze blur, AGSL `RuntimeShader`) with zero WebView/React imports:

| Visual Element | Web Reference (`Phoesai/Project_Waifu`) | Android Native Adaptation (`Phoesai/My_AI_Waifu`) |
| :--- | :--- | :--- |
| **Dual-Scale Vector Grid** | `48px` primary grid over `12px` fine grid + top radial glow (`.hud-schematic-bg` in `src/index.css`) | Draw a lightweight Compose `Canvas` backdrop over **OLED True Black `#05070D`** using `WaifuThemeTokens.MidnightGrid` / `CrimsonGrid` and a subtle top radial glow. |
| **Chamfered Angled Corners** | `14px–16px` cut corners (`.clip-chamfer-tl-br`, `.clip-chamfer-tr-bl`, `.clip-tech-box`) + `16px` blur glass | Add a reusable Compose `GenericShape` chamfered shape helper and pass it directly into `MikaGlass` in `ui/components/Glass.kt` (preserving API 33+ AGSL refraction and Haze fallback). |
| **Typography Pairing** | `Rajdhani` (body), `Orbitron` / `Chakra Petch` (HUD labels), `JetBrains Mono` (code/telemetry); no Myanmar font declared | Use HUD geometric display/mono styling for English labels and always wrap Myanmar Unicode text with `TextStyle.withBurmeseLineHeight()` (`ui/theme/BurmeseTypography.kt`) paired with **Pyidaungsu** / **Noto Sans Myanmar**. |
| **Telemetry Gauges & Bars** | 4-column circular arc gauges + 12-segment stepped bars (`HudTelemetryPanel.tsx`) | Reuse **visual shape only** (arc gauges + 12-segment bars) inside the Bento Grid dashboard. Bind strictly to **real runtime state** (measured latency ms, voice link state, real heap memory). **Do not** copy Web placeholder constants (`SYNC 99.8%`, `SYS ACTIVE 99%`, `coreTemp 320°K`). |
| **Primary Floating Overlay** | `AiCoreVisualizer.tsx` (3D Cube + radar sweep + pulse energy) | **Prioritize `FloatingWaifuAvatarHud.kt`** (selected character's uploaded profile photo + counter-rotating Sci-Fi rings) driven by real mic/TTS RMS amplitude. Keep `FloatingCubeHud.kt` strictly as an optional legacy fallback. |
| **Reduced Motion** | CSS infinite keyframes (`spin-slow`, `radar-sweep`, `pulse-glow`) | Gate every ring rotation, pulse, shimmer, and glow animation behind `MikaTheme.reduceMotion`. |

---

## 2. Color Palette Reconciliation

Standardize on the unified **Task 1 (PR #27)** OLED palette in `WaifuThemeTokens.kt` and `WaifuThemeModifiers.kt`:

| Persona / Surface | Legacy Web (`src/index.css`) | Unified Android (`WaifuThemeTokens.kt`, PR #27) | Notes |
| :--- | :--- | :--- | :--- |
| **Base Background** | Alice `#050b14` · Zero Two `#140508` · Mikasa `#0d1117` | **OLED True Black `#05070D`** (`OledBackground`) | Single OLED-optimized dark cockpit base across all personas. |
| **Alice (Golden Integrity)** | `#06b6d4` / `#e5b842` | **`#F59E0B` (Gold) / `#06B6D4` (Cyan)** | `GoldenIntegrityDarkColors` |
| **Zero Two (Crimson Darling)** | `#ff6b35` orange / `#ffa043` amber (switcher card `#ff3366`) | **`#F43F5E` (Crimson) / `#06B6D4` (Cyan)** | `CrimsonDarlingDarkColors` (resolves Web orange vs red/pink mismatch). |
| **Mikasa (Cyan Steel)** | `#cbd5e1` / `#94a3b8` | **`#06B6D4` (Cyan) / `#94A3B8` (Slate)** | `MikasaCyanSteelDarkColors` (replaces conflicting `#CBD5E1` slate). |

---

## 3. Feature, Tool & Workflow Parity Table

| Web Feature (`Phoesai/Project_Waifu`) | Web Files | Android Status (`Phoesai/My_AI_Waifu`) | Adaptation / Caveat |
| :--- | :--- | :--- | :--- |
| **3-Persona Switcher & Profile** | `src/data/characters.ts`, `HudHeader.tsx` | **Partial** (`PersonaStore.kt`; PR #22/#23 merged on `main`) | Wire dynamic display name + uploaded avatar photo + accent pair across all UI via **`WaifuProfileStore`** (Task 2) and keep `FloatingWaifuAvatarHud.kt` as primary overlay. |
| **Persona Delegation Card** | `WaifuDelegationCard.tsx` | **Missing** | Build native Compose handoff card (Accept switches persona & resends). **Bug to avoid:** Web Cancel button calls the approve handler — ensure explicit separate `onAccept` / `onCancel` callbacks on Android. |
| **Action Proposal Card** | `ActionProposalCard.tsx`, `ToolPermissionGate.ts` | **Partial** (`ApprovalControl.kt`, `ApprovalStore.kt`) | Port the visual **`READ → SUGGEST → ASK → EXECUTE`** stage stepper and gold-bordered confirmation card onto Android's existing approval gate (do not duplicate execution like the Web card/`App.tsx` bug). |
| **6-Tier Memory Inspector** | `MemoryInspector.tsx`, `BrainView.tsx` | **Partial** (`memory/`, `EncryptedMemoryFile.kt`) | Keep Android's encrypted local memory (stronger than Web). Adopt the 6 tier filter chips and colors: **Working** `#06b6d4`, **Long-Term** `#e5b842`, **Episodic** `#38bdf8`, **Semantic** `#a855f7`, **Project** `#f59e0b`, **Relationship** `#ec4899`. |
| **2D Knowledge Graph** | `KnowledgeGraphSVG.tsx`, `KnowledgeGraph2D.tsx` | **Exists** (`ui/components/MemoryGraphView.kt`) | Style existing `MemoryGraphView.kt` with OLED `#05070D` and persona accent tokens. |
| **Task Manager** | `AssistantView.tsx` | **Partial** (`task/`, `assistant/`) | Port status chips (`Inbox`, `Planned`, `In Progress`, `Blocked`, `Completed`, `Cancelled`, `Archived`), priority badges (`High`, `Medium`, `Low`), and English/Burmese quick-add UX. |
| **HUD Telemetry Panel** | `HudTelemetryPanel.tsx`, `SystemHealthIndicator.tsx` | **Missing** | Implement 4-arc gauge + 12-segment bar layout in Bento Grid (Task 7) backed by real metrics only. |
| **Workflow & Trigger Cards** | `WorkflowBuilder.tsx`, `AutomationTriggerManager.tsx`, `ReminderDaemon.ts` | **Partial** (`proactive/`, `skills/`) | Present hourly weather / daily brief / sleep reminder schedules as compact native cards backed by Android scheduling. |
| **Google Workspace Panel** | `GoogleWorkspacePanel.tsx`, `GoogleDriveBrowser.tsx` | **Partial** (`mcp/`, `files/`, `browser/`) | Prefer authenticated MCP servers over Web's incomplete OAuth scopes (Web lacked `gmail.send` and `drive.file`). |
| **Code Editor, GitHub & Vercel** | `WorkspaceView.tsx`, `StudioCodeEditor.tsx`, `server/routes/github.ts`, `vercel.ts` | **Partial** (`terminal/`, `sandbox/`, `mcp/`) | Keep GitHub/Vercel actions behind explicit approval gates (Web deploy buttons bypassed approval). |
| **YouTube Studio & MP3→MP4** | `YouTubeStudio.tsx`, `server/routes/youtube.ts` | **Missing** | Keep optional / out of core frontend scope; consider a separate `miniapp/` or MCP bridge later. |
| **Key Vault & Connected Accounts** | `ApiKeyManager.tsx`, `ConnectedAccountsManager.tsx`, `keyVault.ts` | **Exists** (`KeyCipher.kt`, `ProviderKeys.kt`, `ProviderAccounts.kt`) | Android local encrypted vault is already stronger; keep existing backend untouched. |
| **Web Search / Analyze / Download** | `WebSearchService.ts`, `server/routes/web.ts` | **Exists** (`web/`, `download/`, `browser/`) | Already present natively on Android. |
| **Burmese STT + CJK Guard** | Chat `my-MM` input | **Exists** (`voice/BurmeseVoiceSupport.kt`) | `BurmeseSttHelper` already handles `my-MM` intent and CJK hallucination warnings. |
| **5-Tab Bottom Bar** | `BottomNavBar.tsx` (`Chat`, `Assistant`, `Workspace`, `Brain`, `Control`) | **Different** (`Navigation.kt` stack + drawer) | Map those 5 logical destinations into the Floating Icon Rail / compact floating panel (Task 7). |

---

## 4. Voice & Cloud Bridge Notes

### 4.1 TTS Bridge (Existing Foundation)

`app/src/main/java/com/phoesai/projectwaifu/voice/CloudTtsBridge.kt` **already exists** on `main` with `VoiceProviderKind`:
- `LOCAL_ANDROID`
- `EDGE_TTS` (default Myanmar voice: **`my-MM-NilarNeural`**)
- `FISH_AUDIO`
- `CUSTOM_CLONE_ENDPOINT`

**Reference Fish Audio Persona Voice IDs (from `Phoesai/Project_Waifu` `WAIFU_SPEC.md`):**
- **Alice:** `a0113102b5ce454593e6e526d68a8508`
- **Zero Two:** `c2af7257be2045b8904bde5d9a419dcf`
- **Mikasa:** `081fa967894f456684ff22008a87fd43`

*(Always preserve `LOCAL_ANDROID` fallback and honest `VoiceSynthesisResult.Unavailable` reporting when no external endpoint/key is configured.)*

### 4.2 Critical Security Warning — Do NOT Connect Web `/api/*` As-Is

Per `Phoesai/Project_Waifu`'s `WAIFU_SPEC.md` (Section 10):
- **No login authentication on `/api/*`:** Unauthenticated callers could read Gmail, push to GitHub, overwrite stored tokens, and delete records.
- **Database RLS gap on `messages`:** The Supabase `anon` role can still read, modify, and delete `messages` (and read preferences, decisions, files, logs).

**Rule:** Do **not** connect `My_AI_Waifu` to `Project_Waifu` Web cloud sync endpoints until JWT authentication and strict Supabase RLS policies are fixed and verified on the Web repo.

---

## 5. Prioritized Implementation Roadmap

### Phase 1 — Quick Visual Wins (Frontend-Only)
1. **Task 1 (PR #27):** Unify OLED `#05070D` and Alice / Zero Two / Mikasa palettes in `WaifuThemeTokens.kt` & `WaifuThemeModifiers.kt`.
2. **Task 2:** Verify/wire `WaifuProfileStore` (dynamic display name + uploaded avatar photo + accent pair) across all UI surfaces.
3. **Task 3:** Extend `Glass.kt` with Chamfered `14–16px` `GenericShape` helpers + Dual-Scale `48px / 12px` Grid `Canvas` backdrop.
4. **Task 4:** Upgrade `FloatingWaifuAvatarHud.kt` with `WaifuProfileStore` binding, real RMS amplitude state, and `MikaTheme.reduceMotion` guard.

### Phase 2 — Interactive Companion UX (Frontend-Only / Local Flows)
5. **Task 5:** Build `AI State Orbs` (`Thinking Orb`, `Listening Sphere`, `Speaking Particle Mesh`).
6. **Task 6:** Build Button (`03 Neon Glow`, `07 Shimmer`, `06 Border Draw`, `08 Morphing Arrow`) and Text (`Scramble Decode`, `Typewriter`/`Word Stagger`, `Blur In`, `CountUp`) primitives with `reduceMotion` and Burmese script safety.
7. **Task 7:** Build Bento Grid telemetry (4-arc gauges + 12-segment bars on real state), Floating Icon Rail, Giant Type headers, `ActionProposalCard` (`READ → SUGGEST → ASK → EXECUTE`), `WaifuDelegationCard` (separate Accept/Cancel handlers), and 6-tier memory color chips.

### Phase 3 — Optional Cloud & Voice Bridges (Separate Backend/Integration Scope)
8. **Concrete `CloudTtsBridge` HTTP Implementations:** Wire Edge TTS (`my-MM-NilarNeural`) and Fish Audio persona voice IDs (with `LOCAL_ANDROID` fallback).
9. **Secured Sync / MCP Bridge:** Only after `Project_Waifu` Web fixes `/api/*` auth and Supabase `messages` RLS, optionally bridge cloud sync, Workspace, GitHub, Vercel, or YouTube Studio via authenticated MCP servers.
