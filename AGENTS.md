# Froggy Blitz — Agent Guide

Compact reference of core architecture, progression rules, and workflows. Keep this file small and accurate after changes.

## Core Architecture
- **Stack:** Kotlin, Jetpack Compose (Material 3), Room (`AppDatabase` v12 with `MIGRATION_11_12`, local-only offline kids app), `NumberSproutViewModel` (`AndroidViewModel` + `StateFlow`), custom PCM `SoundEffectsPlayer` + `UkSpeechEngine`.
- **Single-Activity Routing:** `MainActivity.kt` hosts Compose screen state (`NavHost`) with `BackHandler` on secondary screens, `ON_RESUME` seasonal refresh, daily reward gating on `canClaimToday` (`StartupRouteDecision.OpenHome` when already claimed), and `PersistentStarHudOverlay` (hidden on `ROUTE_CREATE_FROG`, `"Pond Total"` label on `ROUTE_PROFILES`, width broadcast via `LocalTopRightHudWidth`).
- **UX & Feel Helpers:** `FroggyHaptics` (`rememberFroggyHaptics()`) for tactile feedback, `QuestionHintEngine` (pre-mistake Frog Tip hints + eliminated choices), `MultiRewardCelebrationOverlay` (batches 2+ same-turn unlocks), split `soundEnabled` / `ttsEnabled` toggles, and focused topic practice (`startPracticeSession(subject, focusedCategoryId)` launched from `StatsScreen`).
- **Transactional Persistence:** `MathsRepository` wraps multi-table writes in `db.withTransaction` (`autosaveTurn`, encounter reward appliers, `applyBirthdayGift`, `claimDailyBonus`, pet care bond level-ups).
  - `autosaveTurn(...)` returns `AutosaveTurnResult(sessionId, newlyCompletedSets)` and **atomically grants the mapped `CollectedStampEntity`** + evaluates `StampSetBonusEngine` whenever any achievement unlocks.

## Curriculum & Adaptive Engine
- **82 UK Primary Topics (Reception–Year 6, ages 4–11):** 42 Maths (`CurriculumRegistry.categories`) + 40 English (`EnglishCurriculumRegistry.categories`), each with 5 levels and intra-level difficulty phasing (`DifficultyPhasing`).
- **Learning Age:** `AdaptiveEngine` tracks Maths Age, English Age, and combined Frog Learning Age (4y 6m = 54m → 11y 6m = 138m). Crossing whole years 5–11 triggers `FrogBirthdayEngine` (+15 bonus ★ + Birthday Balloon Pop with 5 guaranteed free gifts).
- **Daily Mini-Goal (`DailyMiniGoalEngine`):** Answer 10 questions/day for `+10 ★` & `1 Key`, shown on Home pill & `SessionSummaryScreen` alongside effort-aware 1–3 star ribbon and `"Found This Session"` loot strip.

## Progression Balance (Level 5,000 Cap)
All long-term rewards scale cleanly across `levelsCompleted` from Level 1 to **Level 5,000**:
- **Frog Customiser:** 88 traits across 8 tabs (`FrogAppearanceUnlocks`), scaling to Lvl 5,000.
- **Pond World:** 16 Pond Pets (`PondCollectibleCatalog.MAX_PET_UNLOCK_LEVEL = 5000`, `needsCare` badges + Bond level-up bonus ★ via `PetCareEngine.detectBondLevelUp`), 5 core + 17 seasonal biomes (22 total), 4 rare frog skins, 18 unlockable specialty pet foods (`PetFoodCatalog`), and rarity-gated Mystery Pond Shop gear (`AccessoryCatalog`).
- **Global & UK Seasonal System (17 Holidays + Classic Pond):** Non-overlapping `SeasonalCalendar` covers New Year's, Chinese New Year, Valentine's, Ramadan, St. Patrick's Day, Holi, Easter, Summer Solstice, Heart-aversary (20–30 Jun), Summer Carnival, Mid-Autumn, Halloween, Bonfire Night, Diwali, Thanksgiving, Winter Solstice, and Christmas — each with Light/Dark M3 theme, animated Pond Biome backdrop (`PondBiomeGlobalSeasonalRenderer.kt`), 3 distinct-slot frog accessories (`AccessoryGlobalSeasonalRenderer.kt`, 51 total), and a unique interactive `SeasonalSurprise` minigame (`SeasonalEncounterEngine` + `SeasonalSurpriseGlobalArtwork.kt`).
- **Unified 40-Stamp Book & Achievements (50/50 Split):**
  - `FrogStampCatalog.all` has **40 stamps (`#01..#40`)**, 10 per rarity tier (`COMMON`, `RARE`, `EPIC`, `MYTHIC`), with **exact 5 Encounter + 5 Achievement in every tier** (`StampSource.ENCOUNTER` / `StampSource.ACHIEVEMENT`).
  - `CurriculumRegistry.achievements` contains **only the 20 stamp-mapped achievements** (strict 1-to-1 bijection via `achievement.stampId` ↔ `stamp.achievementId`), balanced from Level 1 to Level 5,000 (10 level milestones: 50, 150, 400, 800, 1500, 2500, 3250, 4000, 4500, 5000 + 10 skill/streak/mastery milestones).
  - **No separate legacy achievement/trophy screen:** `StampBookScreen` is the unified **Stamp Book & Achievements** hub with Source Filter tabs (`All`, `Achievements`, `Encounters`), Rarity filters, drop-source hints on locked encounters, and live progress bars (`AdaptiveEngine.evaluateAchievementProgress`). Unlocking an achievement plays `StampBookAddAnimationOverlay` in Achievement Stamp mode (+5 ★ + stamp slam).
  - **Encounter Cadence & Rolls:** Random pond encounters (`WorldEncounterEngine.shouldTriggerEncounter`) average **~10 correct answers** (min gap 7, ramping 10%→55%); **9 regular encounters** with **`WorldEncounter.PondShop` as the most common** random encounter (no fixed 10-level countdown); `TadpoleWheel` triggers every 15-streak. `FrogStampCatalog.rollStamp(...)` rolls **exclusively from `StampSource.ENCOUNTER`** (20 stamps) with 92% unowned preference and 85% cross-tier redirect when the rolled tier is full. Boosted drop rates across Slot (14%), Chests (18%/26%/35%), Lucky Lily Pads (12%/32% boosted), Frog Hop Step 3 (32%), Tadpole Wheel (weight 14), and Seasonal Surprises (20%).
  - **Audio:** `FrogCroakSynthesizer` has 40 distinct species PCM croak profiles; `SoundEffectsPlayer.MAX_CROAK_CACHE = 40`.
  - **Set Bonuses:** `StampSetBonusEngine` awards bonus stars + exclusive `isSetBonusExclusive` gear on completing each 10-stamp rarity tier (both Encounter + Achievement stamps count).

## Dev QA, Testing & Release Checklist
- **Dev QA (`ui/dev/`):** Always add new visuals/screens/overlays to `DevVisualsCycler.kt` & `DevVisualsGalleries.kt` (gated strictly to debug + emulator + non-Play install via `DevEnvironment`).
- **Unit & Robolectric Tests:** Always run `./gradlew :app:testDebugUnitTest` after changes (never run `adb` or instrumented tests).
- **Play Store Assets (`play-store/`):** Compile concise release notes in `play-store/whatsnew/whatsnew-en-GB` and `play-store/whatsnew/whatsnew-en-US` (≤ 500 chars) on changes; update `play-store/listings/*/full_description.txt` when major features/counts change.
