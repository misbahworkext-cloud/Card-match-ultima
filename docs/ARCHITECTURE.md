# MATCH CARD: ULTIMA — Architecture

This document explains how the game is put together, in simple language.
It grows with the stages, so new features always have an obvious home.

## Big picture (MVVM)

```
Screens (Compose UI)  ←— observe —  ViewModels (StateFlow)  ←— observe —  Repositories
        │                                                                    │
        └———————————— user actions (button clicks, taps) ————————————→ Repositories
                                                                               │
                                                        Room (progress/profile)  +  DataStore (settings)
```

- **Screens** only draw and forward clicks. They contain no game rules.
- **ViewModels** hold the UI state as `StateFlow`. The screen redraws
  automatically whenever the state changes.
- **Repositories** are the single source of truth for data. Screens never
  talk to the database directly.
- Later, the **game engine** (levels, matching logic) will also live in the
  logic layer, fully unit-testable without any Android UI.

## Package layout

```
com.ultima.matchcard
├── MainActivity.kt              # the one Activity; hosts all Compose UI
├── UltimaApplication.kt         # shared singletons: database, repositories
├── navigation/
│   ├── UltimaDestinations.kt    # route name for every screen
│   └── UltimaNavGraph.kt        # which screen follows which
├── core/
│   ├── model/                   # clean data classes the whole app shares
│   │   ├── Difficulty.kt        #   Easy/Normal/Hard + start levels
│   │   ├── Mascot.kt            #   the six characters
│   │   └── PlayerProfile.kt     #   nickname, coins, difficulty
│   ├── data/
│   │   ├── local/               # Room: database, entities, DAOs
│   │   ├── settings/            # DataStore: volumes, toggles, onboarding
│   │   └── ProfileRepository.kt # one door to the player profile
│   └── designsystem/
│       ├── UltimaColors.kt      # brand palette
│       ├── UltimaTypography.kt  # text styles
│       ├── UltimaTheme.kt       # Material 3 theme
│       ├── MascotArt.kt         # mascots drawn as vector-style Canvas art
│       └── components/          # UltimaButton, CoinBadge, StarRating
└── ui/
    ├── splash/  welcome/  difficulty/  home/   # one folder per screen
```

## How new things get added

| Want to add…             | Do this                                                                 |
|--------------------------|-------------------------------------------------------------------------|
| A new screen             | route in `UltimaDestinations` + `composable(...)` in `UltimaNavGraph` + folder in `ui/` |
| A new mechanic/level     | a data definition in the level system (Stage 1/2) — never a new UI file per level |
| A new power-up/coin rule | logic in the game/economy layer + entry in the shop data (Stage 3)      |
| A new setting            | a key + setter in `SettingsRepository`, toggle in the Settings screen   |

## Storage plan

- **Room (`ultima_database`)**: player profile (nickname, coins, difficulty)
  and per-level progress (stars, best score). More tables come with stages
  (power-up inventory, achievements, saved in-progress level).
- **DataStore (`ultima_settings`)**: small user preferences — music/SFX
  volume, vibration, animations, onboarding flag.
- Everything works **offline**; Firebase sync (Stage 6) will only add an
  optional layer on top.

## Rules we follow

1. Levels are data, not code-per-level.
2. Coins can never go negative; rewards are granted once.
3. Buttons always do something real; unfinished features say which stage
   they arrive in.
4. Accessibility: large touch targets, readable text, meaning never carried
   by color alone.
