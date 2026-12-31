Diloti
======

**Diloti** is an Android app that keeps score for [Diloti](https://www.pagat.com/fishing/diloti.html), the Greek
fishing card game. It is built entirely with Kotlin and Jetpack Compose. Matches are stored on the phone, and the
app needs no account or internet connection.

# Features

* Matches between two players or two teams of two, as a single game or a best of 3, 5 or 7.
* Round by round scoring. The app adds up the points, finds the winner and lets you correct the latest game.
* A history of past matches.
* Export and import of matches as a `.db` file, to share them with friends or move them to another phone. Importing
  adds new matches and keeps the newest copy of the ones that are already there.
* English and Greek.

## Screenshots

| | Matches | Match | Round | Win |
|---|---|---|---|---|
| Light | <img src="docs/images/home-light.png" width="190" alt="Home screen with matches in progress and finished matches, in light theme"> | <img src="docs/images/match-light.png" width="190" alt="Match screen with the score of the current game, in light theme"> | <img src="docs/images/round-light.png" width="190" alt="Round screen where the points of a round are entered, in light theme"> | <img src="docs/images/win-light.png" width="190" alt="Match screen with a trophy and the name of the winner, in light theme"> |
| Dark | <img src="docs/images/home-dark.png" width="190" alt="Home screen with matches in progress and finished matches, in dark theme"> | <img src="docs/images/match-dark.png" width="190" alt="Match screen with the score of the current game, in dark theme"> | <img src="docs/images/round-dark.png" width="190" alt="Round screen where the points of a round are entered, in dark theme"> | <img src="docs/images/win-dark.png" width="190" alt="Match screen with a trophy and the name of the winner, in dark theme"> |

# Scoring

| Captured in a round | Points |
|---|---|
| Most cards (nobody scores when both sides have 26) | 4 |
| 10♦ | 2 |
| 2♣ | 1 |
| Each ace | 1 |
| Each xeri | 10 |

A game is won at 61 points, counted at the end of a round. The higher score wins when both sides get there in the
same round, and a tie is settled with another round. House rules are not supported.

# Development Environment

**Diloti** uses the Gradle build system and can be imported directly into the latest stable version of
[Android Studio](https://developer.android.com/studio). To build it from the command line, use JDK 17 or newer:

```bash
./gradlew assembleDebug
```

The app runs on Android 8.1 (API 27) and later.

# Build

The app contains the usual `debug` and `release` build variants. The `release` variant is optimized with R8 and is the
one to install on a phone:

```bash
./gradlew :app:assembleRelease
```

The APK is written to `app/build/outputs/apk/release`. It is signed when `keystore.properties` exists in the root of
the project, with the values `storeFile`, `storePassword`, `keyAlias` and `keyPassword`. Android installs an update
only when it is signed with the same key and has a `versionCode` that is at least as high.

# Architecture

The app follows the [official architecture guidance](https://developer.android.com/topic/architecture), with a UI
layer and a data layer connected by unidirectional data flow.

* **UI layer:** each screen has a `ViewModel` that exposes its state as a `StateFlow`. The composables render that
  state and send events back to the `ViewModel`.
* **Data layer:** `MatchRepository` reads and writes matches, and `MatchArchive` exports and imports them. Both are
  interfaces, implemented with [Room](https://developer.android.com/training/data-storage/room). The database is the
  single source of truth, so every screen updates when it changes.
* **Scoring rules:** plain Kotlin in `:core:game:api`. Only rounds are stored. Scores and winners are calculated from
  them.
* **Navigation:** [Navigation 3](https://developer.android.com/guide/navigation/navigation-3). Every feature registers
  its own screens through `FeatureEntry`.
* **Dependency injection:** [Koin](https://insert-koin.io/).

# Modularization

Features and the game data are split into an `api` and an `impl` module. The `api` holds what other modules may use,
such as a route or an interface. The `impl` holds the screens, view models and storage. Only `:app` may depend on an
`impl` module, and the build fails when another module does.

| Module | Contents |
|---|---|
| `:app` | The activity, the navigation host and the Koin setup |
| `:core:game` | `api`: models, scoring rules, repository interfaces. `impl`: the database. `testing`: test doubles |
| `:core:navigation` | `Navigator` and `FeatureEntry` |
| `:core:ui` | Theme and shared components |
| `:feature:home` | The list of matches |
| `:feature:new_match` | The form that starts a match |
| `:feature:match` | A match and its games |
| `:feature:game_details` | A game and its rounds |
| `:feature:round_entry` | The form that adds or corrects a round |
| `:feature:transfer` | Export and import |

The build logic that the modules share is in the convention plugins of `build-logic`.

# Testing

The tests use no mocking libraries. `ViewModel` tests run against `FakeMatchRepository`. Database and UI tests run on
a device against the real Room implementation, and the UI tests keep the database in memory.

* `./gradlew test` runs the local tests.
* `./gradlew connectedDebugAndroidTest` runs the database and UI tests on a connected device or emulator.
* `./gradlew detekt` runs static analysis.

> [!NOTE]
> `connectedDebugAndroidTest` uninstalls the app when it finishes, which deletes the matches on that device.

# UI

The app uses [Material 3 Expressive](https://m3.material.io/) with dynamic color on Android 12 and later, predefined
colors on earlier versions, and a dark theme.
