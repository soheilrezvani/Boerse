# Real-Time Crypto Ticker & Order Placement (Android)

An Android app that streams live crypto prices from Coinbase, shows a live chart for each asset, and places orders against a fake backend that injects latency, failures and duplicate responses.

> **Demo app. No real funds, no real orders.** Market data is public Coinbase Exchange data.

## Status

🚧 In progress. Done so far: multi-module setup, convention plugins, version catalog, Detekt, Spotless/ktlint, Kover and CI.

## Tech stack

Kotlin · Jetpack Compose · Material 3 · MVI · Clean Architecture · Hilt · Coroutines/Flow · Retrofit · OkHttp WebSocket · Room + SQLCipher · Detekt · Spotless · Kover · GitHub Actions

## Modules

| Module | Responsibility |
|---|---|
| `app` | Entry point, navigation, DI wiring |
| `core:domain` | Pure Kotlin: models, money, order engine, use cases |
| `core:data` | Repositories, Coinbase WebSocket + REST, Room |
| `core:security` | Keystore, biometric signing, DB key wrapping |
| `core:designsystem` | Theme, components, chart |
| `core:testing` | Fakes, replay source, test utilities |
| `feature:*` | Watchlist, asset detail, order screens |

## What this demonstrates

_Filled in as features land: each skill linked to its file and test._

## Build & run

```bash
./gradlew assembleDebug
./gradlew spotlessCheck detekt testDebugUnitTest koverHtmlReport
```

Requires JDK 17 and Android Studio (latest stable).
