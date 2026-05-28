# YGO Deck Builder — Android App

A feature-rich **Yu-Gi-Oh! companion app** built with Kotlin + Jetpack Compose + Material You (Material 3).

---

## Architecture

| Layer | Tech |
|---|---|
| UI | Jetpack Compose + Material 3 |
| Navigation | Navigation Compose |
| State | ViewModel + StateFlow |
| DI | Hilt |
| Local DB | Room |
| Network | Retrofit 2 + OkHttp |
| Image Loading | Coil |
| Background Sync | WorkManager |
| Preferences | DataStore |

Package structure: `liacake.carpedivem`

```
├── data/
│   ├── api/          YGOPRODeck Retrofit service
│   ├── db/           Room database, DAOs, entities
│   ├── model/        API response data classes
│   └── repository/   CardRepository, DeckRepository
├── di/               Hilt modules
├── ui/
│   ├── navigation/   NavHost + route definitions
│   ├── screens/
│   │   ├── card/     CardSearchScreen, CardDetailScreen + VMs
│   │   ├── deck/     DeckListScreen, DeckEditorScreen + VMs
│   │   └── tools/    ToolsScreen (LP calc, dice, counters, coin)
│   └── theme/        Material 3 color scheme + typography
└── worker/           CardSyncWorker (15-min cooldown)
```

---

## Features

### Card Database
- Full-text search of the YGOPRODeck card database (14 000+ cards)
- Grid card browser with card art thumbnails
- Detailed card view: stats, description, banlist status, set info, prices

### Offline Caching
- All cards stored in Room via `CachedCardEntity`
- `CardSyncWorker` enforces a 15-minute cooldown before re-pulling from the API
- `WorkManager` periodic sync keeps the cache fresh

### Deck Builder
- Create, rename, and delete decks
- Main / Extra / Side deck zones with copy-limit enforcement
- **YDK export** — compatible with EDOPro, YGO Omega, etc.
- **YDK import** — parse existing `.ydk` files (wire up a file picker to `DeckRepository.parseYdk`)

### Tools
| Tool | Description |
|---|---|
| LP Calculator | Dual-player life point tracker with damage, gain, halve, reset |
| Dice Roller | 6-sided or d20 roll |
| Counters | Named counters with increment/decrement |
| Coin Flip | Heads or Tails |

---

## Getting Started

1. Open the project in **Android Studio Iguana** (or later).
2. Let Gradle sync — all dependencies are pulled automatically.
3. Run on an emulator or device with API 26+.
4. Tap **Sync Now** (⟳ icon) on the Cards screen to populate the offline cache.

---

## Extending the App

### Banlist Editor
Implement `BanlistRepository` and a new screen. Format doc:
<https://www.ygoprog.com/BanlistBuilder>

### Card Maker
Add a `CardMakerScreen` that lets the user fill a custom card form and renders it with Canvas / Compose `drawBehind`.

### Mini Games (Wordle, Art Guesser)
- Leverage `CardRepository.searchCards` to pick a random card each day.
- Build game logic in a dedicated ViewModel using a seeded `Random` keyed to today's date.

### Online Drafting
Add a backend (e.g., Firebase Realtime Database or Ktor WebSockets) and a `DraftRepository`.

---

## API Reference

- Base URL: `https://db.ygoprodeck.com/api/v7/`
- Full guide: <https://ygoprodeck.com/api-guide/>
