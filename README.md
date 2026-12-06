# BrainScroll

**English** · [Türkçe](README.tr.md)

Short brain games in a scrollable feed. Solve a puzzle, swipe, get the next one. A new daily puzzle, streaks, stats, and rankings against your friends.

**47 games** · **7 interface languages** · Android and iOS · No ads

Website: [playbrainscroll.com](https://playbrainscroll.com)

## What is inside

**The feed.** Games arrive in an endless vertical feed. Each page is one puzzle; finish it or skip it and the next one opens. A half-finished game is saved and picks up where you left it when you scroll back.

**The games.** Every game ships its own generator and solver inside the app. Boards have a single solution and never need guessing. Generation is a pure function of `seed`, level and language and runs in the background, so the same seed gives the same board on every device.

| Family | Games |
|---|---|
| Words | Word Puzzle, Word Ladder, Letter Swap, Word Hunt, Topic Groups |
| Logic and grids | Sudoku, Jigsaw Sudoku, Queens, Tents, Mini Nonogram, Lamps, Fences, Zeros and Ones, Lone Number, Greater-Less, Cross Sum, Axis Sum, Rectangles |
| Paths and physics | Pipes, Color Flow, Ball Slide, Color Tubes, Tower of Hanoi, Lasers, Untangle, Exit Path, Arrow Escape, Mirror, Block Out, Sliding Puzzle, Lights Out |
| Numbers and arithmetic | Target Number, Matchsticks, Fruit Equations, Fill Ratio |
| Visual and memory | Memory Match, Flash Grid, Color Sequence, Odd One Out, Dot Count, Angle Sense, Cube Fold, Code Breaker, Minesweeper |
| Maps | Find the Country, Which Country |
| Daily | One Line (same puzzle for everyone, daily ranking) |

Every game has three difficulty levels (Easy, Medium, Hard). When you get stuck, a hint explains the reason and not only the move; the solver is the source of every hint.

**For players.**
- Streaks, streak protection, badges, per-game statistics
- Favorites and game search (Turkish and English keywords)
- Friends, invite links, per-game and daily rankings
- Player reports and a blocked-word filter
- A multi-card "how to play" for every game, drawn with the real game visuals
- Pro: unlimited hints, more streak protection, badges. In-app purchase on iOS and Android
- Haptics, screen reader labels, reduce-motion support, small-screen layouts
- Selectable app icon

**Languages.** Interface: Turkish, English, German, Spanish, French, Italian, Brazilian Portuguese. The word games work in all seven with their own word lists (`shared/src/commonMain/composeResources/files/words`). The daily puzzle does not use words, so it is language independent.

## Tech

- **Kotlin Multiplatform + Compose Multiplatform**: UI and game logic in one codebase (Android, iOS, Desktop)
- **Supabase** (Postgres, anonymous sign-in with Apple/Google account linking, Row Level Security, Edge Functions): rankings, friends, daily puzzle, reports, account deletion
- Gradle version catalog: `gradle/libs.versions.toml`
- CI: GitHub Actions (`.github/workflows/ci.yml` runs tests, `ios.yml` builds iOS)

## Project layout

```
shared/        Kotlin and Compose code shared by Android, iOS and Desktop
  commonMain     games (game/), screens (ui/), stats, social layer, strings
  androidMain, iosMain, jvmMain    platform-specific parts
androidApp/    Android entry point
iosApp/        iOS entry point (Xcode project)
desktopApp/    Desktop (JVM) entry point, for development
supabase/      migrations, Edge Functions, SQL tests
site/          static site for playbrainscroll.com
tools/         content and asset tools (see below)
docs/          decisions, plans, store texts (in Turkish)
```

Each game lives in `shared/src/commonMain/kotlin/com/mehmtcan/brainscroll/game/<game>/` with its own model, generator, solver and `...Round` class. Its screen is in `ui/<game>/` and its how-to cards are in `ui/howto/`.

## Running

```powershell
./gradlew :desktopApp:run                  # Desktop (fastest dev loop)
./gradlew :desktopApp:hotRun --auto        # with hot reload
./gradlew :androidApp:assembleDebug        # Android debug APK
./gradlew :shared:jvmTest                  # shared tests
./gradlew :shared:testAndroidHostTest      # Android host tests
```

iOS builds only on macOS with Xcode (`iosApp/`); here it goes through CI.

For Supabase migrations and SQL tests see [supabase/README.md](supabase/README.md).

## Tools (`tools/`)

| Folder | Purpose |
|---|---|
| `wordlists/` | Builds the answer, valid-word and ladder lists for the seven languages |
| `maps/` | Bakes Natural Earth data into `world.txt` for the map games |
| `nonogram/` | Nonogram puzzle library |
| `icons/` | App icons |
| `reels/` | Promo videos: Reels, TikTok and Shorts clips and covers made from real gameplay |
| `supabase/` | Server-side helper scripts |

## Docs

The docs are written in Turkish.

- [Decisions](docs/decisions.md)
- [Adding a new game](docs/yeni-oyun-ekleme-rehberi.md): every place a new game has to touch
- [Design and tokens](docs/design.md)
- [Word lists](docs/word-lists.md)
- [Pro plan](docs/pro-plan.md) · [Rankings plan](docs/siralama-plani.md) · [Moderation](docs/moderasyon.md)
- [Store listing texts](docs/store-listing.md) · [1.2 release notes](docs/store-whats-new-1.2.md)
- [Reels production guide](docs/reels-uretim-rehberi.md)
- [Third-party notices](THIRD_PARTY_NOTICES.md)

## Version

Current version is 1.2 (Android `versionCode` 4). New games and languages ship to the stores with 1.3.

## License

Proprietary. All rights reserved, see [LICENSE](LICENSE). Third-party components keep their own licenses, see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
