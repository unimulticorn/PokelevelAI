# PokéLevel AI — Android prototype 0.1

Starter project for a native Android app built with Kotlin and Jetpack Compose.

## Build

The GitHub Actions workflow in `.github/workflows/android.yml` builds a debug APK when you push to `main`, or when you manually run the workflow from the Actions tab.

The first prototype is only a basic Pokémon/level registration screen. It does not yet connect to Qwen, AnythingLLM, PokeMMO, or a complete Pokémon database.

## Project structure

- `app/` — Android application source
- `.github/workflows/android.yml` — automatic APK build
- `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties` — Gradle project configuration
