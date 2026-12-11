# Jelly Sort

A glossy 3D candy color-sorting puzzle game for Android built with **Kotlin** and **Jetpack Compose (Material 3)**.

## Features
- **200 Deterministic Solvable Levels**: Reverse-scrambled from solved states so every board is guaranteed solvable.
- **Colorblind-Friendly Jellies**: Distinct candy colors paired with unique geometric shapes (circle, star, triangle, diamond, heart, square).
- **Gameplay Mechanics**: Multi-jelly pours, 3-slot holding tray, frozen ice columns (Lv 15+), combo multipliers (up to x5), and smart idle hints.
- **Boosters & Economy**: Shuffle, Undo, Smash, and Magic Wand power-ups, 5-heart life regeneration, 7-day daily streak rewards, Piggy Bank, Shop bundles, and Jelly Cup leaderboard.
- **Offline-First & Families-Ready**: Built-in GDPR privacy consent, age gate, local DataStore persistence, and synthetic Web Audio / ToneGenerator SFX & BGM.

## Building Locally
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest --tests "com.example.LevelGeneratorTest"
```

### Signed Release Build
Set your keystore environment variables and build:
```bash
export KEYSTORE_PATH=/path/to/my-upload-key.jks
export STORE_PASSWORD=your_store_password
export KEY_PASSWORD=your_key_password
./gradlew assembleRelease
```
