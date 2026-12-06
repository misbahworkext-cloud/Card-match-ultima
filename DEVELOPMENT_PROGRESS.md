# DEVELOPMENT PROGRESS — MATCH CARD: ULTIMA

## Current stage: **STAGE 0 — Foundation** (awaiting approval)

## Stage 0 scope
Foundation: project structure, Compose/Material 3 theme, navigation skeleton,
reusable UI components, Room + DataStore setup, mascot character art, and the
first four screens (Splash, Welcome, Difficulty selection, Home).

## Completed tasks
- [x] Gradle project (version catalog, AGP 8.7.3, Kotlin 2.0.21, Compose plugin)
- [x] minSdk 26 / target+compileSdk 35, portrait-locked single-Activity app
- [x] Material 3 theme: brand palette, typography, dark/light schemes
- [x] Navigation skeleton: Splash → Welcome → Difficulty → Home
- [x] Room database: `player_profile` + `level_progress` tables, DAOs
- [x] Profile seeding on first run: generated nickname + 500 starting coins
- [x] DataStore settings: volumes, vibration, animations, onboarding flag
- [x] Difficulty selection with full explanations, persisted to profile
- [x] Home screen: profile header, live coin balance, all main menu buttons
- [x] Six mascots (Bolt, Nana, Zorb, Puff, Whiskers, Gloop) as Canvas vector art
- [x] Reusable components: UltimaButton (press animation), CoinBadge, StarRating, MascotAvatar
- [x] Adaptive launcher icon
- [x] Docs: README, ARCHITECTURE, BUILD_INSTRUCTIONS, this file

## Pending (next stages)
- Stage 1: core playable game — classic matching, flip animations, timer/moves/score,
  success/failure, pause/resume, save/restore, first 10 levels (data-driven)
- Stage 2: all mechanics + 100 levels + level map + two-player mode
- Stage 3: coin economy + power-up shop (6 power-ups)
- Stage 4: achievements + daily challenges
- Stage 5: audio + visual polish + accessibility pass
- Stage 6: Firebase leaderboards + cloud save
- Stage 7: testing + release prep

## Known issues
- None known at this stage.
- Home menu buttons for features not yet built show an honest snackbar naming
  the stage in which they arrive (deliberate: no fake functionality).

## Tests performed
- `./gradlew assembleDebug` full build passes in the development sandbox.
- Manual smoke checks pending on your machine (see stage report).

## Build status
- ✅ `assembleDebug` — SUCCESS
- Command-line SDK used for CI-style verification: platform 35, build-tools 35.0.0

## Required external configuration
- None yet. Firebase (Stage 6) will require you to create your own Firebase
  project; no credentials are ever embedded in the repo.
