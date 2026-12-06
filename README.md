# MATCH CARD: ULTIMA

A colorful memory card-matching adventure for Android, starring a cast of
original mascot characters: Bolt the Sleepy Robot, Nana the Dancing Banana,
Zorb the Curious Alien, Puff the Happy Cloud, Whiskers the Winking Cat and
Gloop the Bouncing Slime.

Built with **Kotlin + Jetpack Compose (Material 3)**, following **MVVM**,
with **Room** for game progress and **DataStore** for settings.
Fully offline-first; online leaderboards/cloud sync arrive in Stage 6.

## Current status

See [DEVELOPMENT_PROGRESS.md](DEVELOPMENT_PROGRESS.md) for the stage-by-stage
state of the project. The game is developed in stages (Stage 0 → 7), and each
stage ends with a working, buildable app.

## Building

Full instructions: [docs/BUILD_INSTRUCTIONS.md](docs/BUILD_INSTRUCTIONS.md)

Quick version (Android Studio):

1. Open Android Studio → **File ▸ Open** → select this folder.
2. Wait for Gradle sync to finish.
3. Press **Run ▶** with an emulator or device connected.

Command line:

```bash
./gradlew assembleDebug
# result: app/build/outputs/apk/debug/app-debug.apk
```

## Architecture

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the module layout,
data flow and how new levels / mechanics / features plug in.
