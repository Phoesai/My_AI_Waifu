# Project Waifu — Two-Stage Master Plan & Mandatory Guardrails

> **Status:** Active Execution Plan  
> **Strategy:** Complete all **Stage 1 (Frontend-Only Redesign)** tasks cleanly first, then execute **Stage 2 (`Project_Waifu` Web Full Merge — Backend + Frontend)**.  
> **Companions:** [`PROJECT_WAIFU_FRONTEND_SPEC.md`](./PROJECT_WAIFU_FRONTEND_SPEC.md) · [`PROJECT_WAIFU_UI_SKILLS.md`](./PROJECT_WAIFU_UI_SKILLS.md) · [`PROJECT_WAIFU_WEB_PARITY.md`](./PROJECT_WAIFU_WEB_PARITY.md)

---

## Mandatory Rules & Guardrails (Enforced on Every PR)

1. **No Duplicates — Always Extend Existing Modules:**  
   Do not rebuild modules that already exist in `Phoesai/My_AI_Waifu`. Extend and wire these verified foundations directly:
   - `WaifuProfileStore` (merged via PR #22 & #23)
   - `voice/CloudTtsBridge.kt` (`LOCAL_ANDROID`, `EDGE_TTS`, `FISH_AUDIO`, `CUSTOM_CLONE_ENDPOINT`)
   - `voice/BurmeseVoiceSupport.kt` (`BurmeseSttHelper` with `my-MM` CJK guard + `LocalBurmeseTtsCheck`)
   - `memory/EncryptedMemoryFile.kt` (local encrypted memory storage)
   - `ui/components/MemoryGraphView.kt` (interactive knowledge graph)
   - `settings/KeyCipher.kt` (local encrypted secret storage)
   - `ui/components/FloatingWaifuAvatarHud.kt` (primary floating overlay; `FloatingCubeHud.kt` remains legacy fallback only)
   - `ui/components/Glass.kt` (`MikaGlass` + Haze blur + Android 13+ AGSL refraction)
   - `ui/theme/BurmeseTypography.kt` (`withBurmeseLineHeight` + `withProjectWaifuBurmeseTypography`)

2. **No Web Bugs & No Fake Telemetry:**  
   Never copy known bugs or placeholder readouts from `Phoesai/Project_Waifu` Web:
   - **Avoid `WaifuDelegationCard` Cancel bug:** Always wire separate explicit `onAccept` and `onCancel` handlers.
   - **Avoid `ActionProposalCard` double-execution bug:** Execute approved actions exactly once through Android's `ApprovalControl` / `ApprovalStore`.
   - **No approval-bypass deploy buttons:** Keep GitHub, Vercel, and destructive external actions behind explicit user confirmation.
   - **Real data only:** Never hardcode placeholder readouts such as `SYNC 99.8%`, `SYS ACTIVE 99%`, or `coreTemp 320°K`. Bind gauges, bars, waveforms, and latency badges exclusively to real runtime state.

3. **Web Security Fix Before Any Cloud Sync (Stage 2C Gate):**  
   Do **not** connect `My_AI_Waifu` to `Project_Waifu` Web `/api/*` or Supabase cloud sync until **both** security gaps in the Web repo are fixed and verified:
   - Add proper login/JWT authentication on all `/api/*` routes.
   - Lock down Supabase RLS policies (especially removing `anon` read/write/delete access on `messages`).

4. **Product & Repo Invariants:**
   - Always use **Project Waifu** (never legacy third-party assistant brand names).
   - Keep `README.md` untouched (`ReadmeTranslationsTest`) and add zero stray files in repo root (`RepoRulesTest`).
   - Keep all animations and HUD ring rotations gated by `MikaTheme.reduceMotion`.

---

## Stage 1 — Frontend-Only Redesign *(Backend Zero-Touch)*

Focus: Complete the OLED True Black `#05070D` + Liquid Glass + **Alice / Zero Two / Mikasa** native Jetpack Compose redesign without changing backend logic.

| Task | Status | Scope |
| :--- | :--- | :--- |
| **Task 0** | ✅ Merged (PR #26) | `PROJECT_WAIFU_FRONTEND_SPEC.md` and `PROJECT_WAIFU_UI_SKILLS.md` under `docs/dev/`. |
| **Task 1** | ✅ Merged (PR #27, #29) | Unified OLED `#05070D` tokens & 3 persona palettes (**Alice** `#F59E0B`/`#06B6D4`, **Zero Two** `#F43F5E`/`#06B6D4`, **Mikasa** `#06B6D4`/`#94A3B8`). |
| **Task 2** | ✅ Merged (PR #22, #23) | `WaifuProfileStore` + photo picker UI wired to `FloatingWaifuAvatarHud.kt`. |
| **Task 3** | ✅ Merged (PR #30) | `Glass.kt` chamfered HUD shapes, optional persona `accentColor`, and `hudSchematicGrid` (`48.dp / 12.dp` OLED grid + top glow). |
| **Task 4** | ✅ Merged (PR #32) | `FloatingWaifuAvatarHud.kt`: add `MikaTheme.reduceMotion` guard + real active/RMS amplitude state binding. |
| **Task 5** | ✅ Merged (PR #33) | `AI State Orbs`: `Thinking Orb`, `Listening Sphere`, `Speaking Particle Mesh`, real-state latency & tool-call pulse. |
| **Task 6** | ✅ Merged (PR #34) | Reusable Button (`03 Neon Glow`, `07 Shimmer`, `06 Border Draw`, `08 Morphing Arrow`) and Text (`Scramble Decode` [Burmese-safe], `Typewriter`/`Word Stagger`, `Blur In`, `CountUp`) primitives. |
| **Task 7** | ✅ Merged (PR #35) | Bento Grid status dashboard (`WaifuBentoDashboard.kt`, 4-arc gauges + 12-segment bars on real state), `FloatingIconRail.kt`, and Giant Type headers wired to `FloatingWaifuAvatarHud`. |
| **Task 8** | ✅ Merged (PR #35) | Burmese typography helper (`withProjectWaifuBurmeseTypography` + `preferredMyanmarFontFamily` hook) and line-height coverage across new HUD/cockpit surfaces. |
| **Task 9** | ✅ Done | Stage 1 QA & CI closeout: `MikaTheme.reduceMotion` guard verified across Tasks 4–7, zero legacy brand references found, and PR #35 CI passed (`run 51601006387`). |

### Task 9 Closeout Notes
- **PR Chain Merged on `main`:** #22, #23, #26, #27, #28, #29, #30, #31, #32, #33, #34, #35.
- **CI Verification:** PR #35 CI (`51601006387`) completed with `success` (push run `51605965470` on `main` triggered at `2026-12-24T14:35:30Z`).
- **Safety & Brand Audit:** Zero matches for legacy third-party assistant names via repo code search; `README.md` and repo root untouched (`RepoRulesTest` & `ReadmeTranslationsTest` invariants preserved).

---

## Stage 2 — `Project_Waifu` Web Full Merge *(Backend + Frontend)*

Start **only after Stage 1 is complete and green on `main`**.

### Phase 2A — Voice & Persona Backend
- Implement concrete HTTP bridges inside existing `voice/CloudTtsBridge.kt` (keeping `LOCAL_ANDROID` fallback and honest `Unavailable` status):
  - **Edge TTS:** `my-MM-NilarNeural`
  - **Fish Audio:** Alice (`a0113102b5ce454593e6e526d68a8508`), Zero Two (`c2af7257be2045b8904bde5d9a419dcf`), Mikasa (`081fa967894f456684ff22008a87fd43`)

### Phase 2B — Interactive Workflows, Memory & Tasks (UI + Local Logic)
- **`ActionProposalCard`:** `READ → SUGGEST → ASK → EXECUTE` stage stepper backed by `ApprovalControl` / `ApprovalStore` (single execution only).
- **`WaifuDelegationCard`:** Keyword-based persona handoff card with distinct `onAccept` / `onCancel` callbacks.
- **6-Tier Memory Chips:** Color-coded tier filters over existing `EncryptedMemoryFile.kt` (**Working** `#06b6d4`, **Long-Term** `#e5b842`, **Episodic** `#38bdf8`, **Semantic** `#a855f7`, **Project** `#f59e0b`, **Relationship** `#ec4899`).
- **Task Manager UX:** Status (`Inbox`..`Archived`) and priority (`High`/`Medium`/`Low`) chips + English/Burmese quick-add.
- **Proactive Trigger Cards:** Daily brief / reminder schedule cards connected to `proactive/`.

### Phase 2C — Secured Cloud Sync & External Integrations
- **Prerequisite Gate:** Confirm `Project_Waifu` Web `/api/*` JWT authentication and Supabase `messages` RLS lockdown are merged and verified.
- Connect optional cloud sync and external tools (GitHub, Vercel, Google Workspace, optional YouTube Studio `miniapp/`) through authenticated **MCP servers (`mcp/`)** or secured HTTP bridges with explicit user approval gates.
