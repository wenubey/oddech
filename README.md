# Oddech — Air quality in Poland

[![CI](https://github.com/wenubey/oddech/actions/workflows/ci.yml/badge.svg)](https://github.com/wenubey/oddech/actions/workflows/ci.yml)

*Oddech* means "breath" in Polish. The app shows the current air quality index from all 280+
monitoring stations of Poland's Chief Inspectorate of Environmental Protection (GIOŚ), on
**Android, iOS, macOS, Windows and Linux** from one Kotlin Multiplatform codebase with a shared Compose UI.
No account, no ads, no tracking.

<p>
  <img src="androidApp/src/main/play/listings/en-US/graphics/phone-screenshots/1.png" width="200" alt="Your stations">
  <img src="androidApp/src/main/play/listings/en-US/graphics/phone-screenshots/2.png" width="200" alt="Station detail with a 24-hour chart">
  <img src="androidApp/src/main/play/listings/en-US/graphics/phone-screenshots/3.png" width="200" alt="Home-screen widget">
  <img src="androidApp/src/main/play/listings/en-US/graphics/phone-screenshots/4.png" width="200" alt="Dark theme">
</p>

## Features

- Favourite stations with the index from *Very good* to *Very bad* in the official GIOŚ colours, always with a text label
- Per-pollutant ratings (PM2.5, PM10, NO₂, O₃, SO₂) and a 24-hour chart for every sensor
- Map of Poland: voivodeships coloured by the median index of their stations, every station as a dot; tap for a pop-up, zoom and pan, colour legend
- Search by city or street, with or without Polish characters
- "Near you": approximate location, used once and only on the device (Android, iOS)
- Android home-screen widget, refreshed hourly by WorkManager
- Offline-first: the last data is cached and shown without a connection
- Settings: Polish or English (switchable in the app), light, dark or device theme

## Tech

| Area | Choice |
|---|---|
| Platforms | Kotlin Multiplatform: Android, iOS, desktop JVM (macOS, Windows, Linux) |
| UI | Compose Multiplatform, Material 3, type-safe navigation; Glance for the Android widget |
| Architecture | MVVM with unidirectional data flow; one immutable `UiState` per screen via `StateFlow` |
| Data | Ktor + kotlinx.serialization (GIOŚ REST API), SQLDelight cache, offline-first repositories with cache windows |
| DI | Koin |
| Build | Multi-module with convention plugins in `build-logic`, version catalog, R8 for Android release |
| CI/CD | GitHub Actions; tag-driven releases to Google Play and desktop installers on GitHub Releases |

```
core/
├── model          plain Kotlin models (Station, AirQualityLevel, Pollutant, …)
├── network        GIOŚ API client and DTO mapping
├── database       SQLDelight schema and platform drivers
├── data           offline-first repositories, cache policy, Koin module
├── location       LocationProvider (Android LocationManager, iOS CoreLocation, none on desktop)
└── designsystem   theme, level colours, components, line chart
feature/
├── stations       list, search, favourites, near you
├── station        detail: index, pollutants, readings chart
├── map            Poland map (Canvas), region levels, pop-ups
└── settings       theme and language
shared/            App(), navigation, Koin setup (the iOS framework)
androidApp/        Android entry point, widget, refresh worker
desktopApp/        desktop entry point and installers
iosApp/            Xcode project
```

## Build and run

```bash
./gradlew :androidApp:installDebug        # Android
./gradlew :desktopApp:run                 # desktop
open iosApp/iosApp.xcodeproj              # iOS: run the iosApp scheme
```

## Tests

```bash
./gradlew jvmTest                         # shared logic, view models and Compose UI tests (desktop renderer)
./gradlew iosSimulatorArm64Test           # the same common tests on the iOS simulator
./gradlew :androidApp:testDebugUnitTest   # Android-only code (widget)
```

## Desktop installers

Each release attaches a `.dmg` (macOS), `.msi` (Windows) and `.deb` (Linux) to the
[GitHub release](https://github.com/wenubey/oddech/releases). They are not code-signed:

- **macOS:** after copying Oddech to Applications, right-click it → *Open* → *Open* the first time.
- **Windows:** SmartScreen may warn about an unknown publisher → *More info* → *Run anyway*.

## Releasing

```bash
git tag -a v1.2.3 -m "What changed" && git push origin v1.2.3
```

[`release.yml`](.github/workflows/release.yml) runs the tests, uploads the signed bundle to Play's
internal track, builds the desktop installers on macOS, Windows and Linux runners, publishes a GitHub
release, then waits for approval to promote the same bundle to production. The Play listing,
graphics and "What's new" text (Polish and English) live in
[`androidApp/src/main/play`](androidApp/src/main/play).

The pipeline is set up with the skills and agents from
[claude-android-skills](https://github.com/wenubey/claude-android-skills).

## Data and privacy

Data: Główny Inspektorat Ochrony Środowiska (GIOŚ), public API. Oddech is an independent app and is
not affiliated with GIOŚ. [Privacy policy](https://wenubey.github.io/oddech/privacy-policy.html).
