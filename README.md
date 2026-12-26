# PokéLevel AI — Android prototype 0.2

Native Android app built with Kotlin and Jetpack Compose.

## Included in v0.2
- Unlimited local Pokémon storage (SharedPreferences JSON).
- Team view limited to six Pokémon, plus an unlimited PC/deposit view.
- Six standard experience growth curves (Erratic, Fast, Medium Fast, Medium Slow, Slow, Fluctuating).
- Battle XP estimator using opponent base EXP, opponent level, defeated count, participants and selectable modifiers.
- XP application updates the Pokémon's total EXP and calculates the resulting level.
- GitHub Actions workflow builds a debug APK.

## Important accuracy note
The battle estimator is an approximation, not a verified exact implementation of every current PokeMMO modifier or rounding rule. It uses a base-yield × defeated-level ÷ 7 estimate and optional multipliers. Compare its results with in-game EXP and correct the recorded EXP when needed. The base EXP yield of the defeated species must currently be entered by the user.

The app does not read the PokeMMO screen, automate input, or control the game. It is a standalone companion and tracker.

## Build
GitHub Actions → Build Android APK → Run workflow. Download the `PokeLevelAI-v0.2-debug-apk` artifact and extract `app-debug.apk`.


## PokéLevel Pilota 0.2 · Android 11+

[Scarica Pilota 0.2](Pilota/Pilota-0.2.apk?raw=true) · [Guida in italiano](Pilota/Guida.txt) · [Sorgenti e test](Pilota/)

Pilota è un’app separata dal registro PokéLevel AI. Per installarla usa l’APK qui sopra. Il workflow Android del progetto principale compila solo il registro.

Il prototipo richiede la calibrazione sul telefono e un percorso registrato per le cure. I test della logica sono stati eseguiti su PC. Il funzionamento sul telefono resta da verificare. Il servizio Accessibilità può acquisire lo schermo e inviare gesti. [PokeMMO vieta gli input automatici](https://support.pokemmo.com/knowledgebase/article/macroing-faq) e può chiudere l’account in modo permanente.

SHA-256 di Pilota-0.2.apk
`C3E9F1B5DEEC07C2BBCC7BF09B803329B6DD84C2176EE5B0F0C12A3E417AE492`
