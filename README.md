# Android Kotlin

A multi-module Android starter with clean architecture: each feature is split into `domain`, `data`
and `presentation` Gradle modules. It ships with two sample features, authentication and a grocery
list, to show the pattern end to end.

## Contents

- [Tech stack](#tech-stack)
- [Getting started](#getting-started)
- [Project structure](#project-structure)
- [Architecture](#architecture)
- [Build setup](#build-setup)
- [Adding a feature](#adding-a-feature)
- [Testing](#testing)
- [Quality, CI and release](#quality-ci-and-release)
- [Security](#security)
- [Not included](#not-included)

## Tech stack

| Concern | Choice | Version |
|---|---|---|
| Language | Kotlin | 2.4.20 |
| Build | Android Gradle Plugin, Gradle, KSP | 9.4.1, 9.8.0, 2.3.12 |
| UI | Jetpack Compose (BOM), Material 3, single Activity | 2026.09.00 |
| Navigation | Navigation 3 | 1.2.0 |
| State | ViewModel and StateFlow | lifecycle 2.11.0 |
| Async | Coroutines and Flow | 1.11.0 |
| Dependency injection | Hilt | 2.60.1 |
| Local data | Room | 2.8.5 |
| Remote | Firebase Authentication and Firestore (BoM) | 35.3.0 |
| Code style | Spotless with ktlint | 8.9.0, 1.8.0 |

SDK: `minSdk` 24, `compileSdk` and `targetSdk` 37. All versions are in
[`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Getting started

Requirements: a current Android Studio, JDK 17 or newer and Android SDK 37.

For a new product, copy the project and rename it once:

```bash
./rename.sh com.company.product "App Name"
```

Then build and run the `devDebug` variant.

```bash
./gradlew spotlessApply assembleDevDebug
```

### Without Firebase (demo mode)

The project builds without `google-services.json`. In that case debug builds accept any valid email
address and password (sign up still needs six characters). Nothing is checked or stored, and the
session ends when the app process ends. Release builds refuse to sign in.

### With Firebase

1. Create a Firebase project and enable Email/Password sign in.
2. Register one Android app for each environment you build:
   `com.example.boilerplate.dev`, `com.example.boilerplate.staging`, `com.example.boilerplate`.
3. Save `google-services.json` in `app/`. It is ignored by git.
4. Publish [`firestore.rules`](firestore.rules).

## Project structure

```
.
├── app/                                  Entry point: connects every module
│   └── src/main/kotlin/…/boilerplate/
│       ├── App.kt                        Hilt application
│       ├── MainActivity.kt               The only Activity
│       ├── MainViewModel.kt              Session state and sign out
│       └── AppNavigation.kt              Navigation keys and back stack
├── build-logic/convention/               Gradle convention plugins
├── core/
│   ├── common/                           Shared contracts (UserSession), pure Kotlin
│   ├── designsystem/                     AppTheme and shared composables
│   ├── database/                         Room database, entity, DAO
│   ├── firebase/                         Firebase providers and configuration check
│   └── testing/                          MainDispatcherRule, pure Kotlin
├── feature/
│   ├── auth/
│   │   ├── domain/                       User, AuthRepository, SignIn, SignUp
│   │   ├── data/                         Firebase and demo repositories, Hilt bindings
│   │   └── presentation/                 Welcome, sign in and sign up screens, AuthViewModel
│   └── grocery/
│       ├── domain/                       GroceryItem, GroceryRepository, SaveGroceryItem
│       ├── data/                         RoomGroceryRepository, Hilt binding
│       └── presentation/                 List and edit screens, their ViewModels
├── gradle/libs.versions.toml             Version catalog
├── docs/sdlc.md                          Development life cycle
├── .github/                              CI, Dependabot, pull request template
├── firestore.rules
└── rename.sh
```

## Architecture

### Dependency rule

```mermaid
graph TD
    app --> presentation
    app --> data
    presentation --> domain
    data --> domain
    data --> core["core modules"]
    presentation --> designsystem["core:designsystem"]
```

- `domain` is a plain Kotlin module, so it cannot import Android, Room or Firebase.
- `presentation` depends on `domain` and never on `data`.
- A feature never depends on another feature. Shared contracts live in `core/common`, and
  navigation between features is decided in `app`.
- `app` depends on every `data` module so that Hilt can find the bindings.

### Layers

| Layer | Holds | Rules |
|---|---|---|
| `domain` | Models, repository interfaces, use cases | No framework types |
| `data` | Repository implementations, mapping, Hilt modules | Implementations are `internal` |
| `presentation` | Composables, ViewModels, UI state | Talks only to `domain` |

A use case is added only where there is a rule to hold (`SignIn`, `SignUp`, `SaveGroceryItem`).
Plain reads and deletes go from the ViewModel to the repository interface.

### Data flow

```
Screen ── event ──► ViewModel ──► use case / repository ──► Room or Firebase
Screen ◄─ uiState (StateFlow) ── ViewModel ◄── Flow ─────── repository
```

- Each ViewModel exposes one `uiState`, collected with `collectAsStateWithLifecycle`.
- Screens never load or write data during composition.
- Results that need handling are modelled as types (`AuthResult`, `AuthError`), and the UI maps
  them to string resources. Coroutine cancellation is never swallowed.

### Navigation and session

`AppNavigation` owns a single Navigation 3 back stack. It starts on a loading entry, and when
`MainViewModel.session` changes it is reset to the welcome screen or the grocery list. Entries that
leave the stack have their ViewModels cleared, so no state carries over between accounts.

`EditGroceryViewModel` receives the item id through Hilt assisted injection.

### Sharing the signed-in user

The grocery feature needs the user id but must not depend on auth. `core:common` declares
`UserSession`; the auth repository implements it and Hilt binds it.

### Persistence

- Room database `app.db`, table `grocery_items`. Every query is filtered by `ownerId`.
- The schema is exported to `core/database/schemas` on build. Commit it, and add a migration with
  every version change.
- Firestore stores `users/{uid}` with name and email. The write is not awaited, so it is queued
  offline and retried by the SDK.
- Device backup of the database is turned off.

### Why three modules per feature

A single module lets any class use any other, so boundaries fade over time. Separate modules make
Gradle enforce the direction of dependencies. Google's guidance treats the domain layer as optional;
this project requires it. The cost is more build files, kept short by the convention plugins. A very
small feature may be one module with three packages if the team agrees and notes it here.

The layout follows Google's
[architecture templates](https://github.com/android/architecture-templates/tree/multimodule) and
[modularization guidance](https://developer.android.com/topic/modularization).

## Build setup

| Convention plugin | Use for | Adds |
|---|---|---|
| `boilerplate.android.application` | `app` | SDK levels, Java 17 |
| `boilerplate.android.library` | Android libraries | SDK levels, Java 17 |
| `boilerplate.android.compose` | Modules with UI | Compose compiler, BOM, Material 3 |
| `boilerplate.android.feature` | `presentation` | Library, Compose, Hilt, design system, test support |
| `boilerplate.hilt` | Modules with injection | KSP and Hilt |
| `boilerplate.jvm.library` | `domain` and pure Kotlin | Coroutines, `javax.inject`, JUnit |

SDK levels are set once, in `build-logic/convention/src/main/kotlin/ProjectConfig.kt`.

### Variants

| Flavor | Application id |
|---|---|
| `dev` | `com.example.boilerplate.dev` |
| `staging` | `com.example.boilerplate.staging` |
| `prod` | `com.example.boilerplate` |

Each has `debug` and `release` types. Release builds use R8 and resource shrinking.

## Adding a feature

Example: `orders`.

1. Add `"orders"` to the feature list in `settings.gradle.kts`.
2. Copy the three `build.gradle.kts` files from `feature/grocery` and change the namespaces.
3. Write `domain` first, with tests, then `data`, then `presentation`.
4. Add the three modules to `app/build.gradle.kts`.
5. Add a key and an entry in `AppNavigation.kt`.

A new table also needs a new database version and a migration.

## Testing

| What | Where | Type |
|---|---|---|
| Sign in and sign up rules | `feature/auth/domain` | Unit |
| Auth screen state | `feature/auth/presentation` | Unit |
| Item ownership in the repository | `feature/grocery/data` | Unit |
| Edit screen state | `feature/grocery/presentation` | Unit |
| Owner isolation in the DAO | `core/database` | Instrumented |
| Edit screen UI | `feature/grocery/presentation` | Instrumented |

Unit tests:

```bash
./gradlew test
```

Instrumented tests need a device or emulator:

```bash
./gradlew :core:database:connectedAndroidTest :feature:grocery:presentation:connectedAndroidTest
```

## Quality, CI and release

Before opening a pull request:

```bash
./gradlew spotlessApply lintDevDebug test
```

[`.github/workflows/ci.yml`](.github/workflows/ci.yml) runs style, lint, unit tests and builds on
every pull request and on `main`, and the instrumented tests on an emulator. Dependabot checks
dependencies monthly. The team process is in [docs/sdlc.md](docs/sdlc.md).

For a signed release set `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`, then:

```bash
./gradlew bundleProdRelease
```

Without them the release build is unsigned. Never commit a keystore.

## Security

- `google-services.json` and keystores are ignored by git.
- Firestore access is denied by default; users reach only their own profile.
- Passwords are handled only by Firebase Authentication and are never stored by the app.
- Demo sign in exists only in debuggable builds that have no Firebase configuration.

## Not included

Crash reporting, analytics, DataStore, a REST client (Retrofit or Ktor), image loading, screenshot
tests, Baseline Profiles and detekt. Add them when a product needs them.
