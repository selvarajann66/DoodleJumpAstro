# Doodle Jump Astro

An offline Android arcade game built with Kotlin and a custom Canvas game loop.

## Open in Android Studio

1. Extract this ZIP.
2. Open the `Doodlejumpastro` folder (the one containing `settings.gradle.kts`).
3. Let Android Studio sync the Gradle project.
4. Connect an Android device or start an emulator.
5. Run the `app` configuration.

## Menu flow

- Home: Play, Space Shop, Settings, Exit Game.
- Play: choose Easy, Normal, Hard, or Ultra Hard, then Start Game.
- Settings: toggle background music and sound effects.
- Gameplay: touch the left or right half of the screen to steer; use Pause to pause.

## Assets and audio

Game artwork and offline WAV audio are stored in `app/src/main/assets/doodle_jump/`.
The soundtrack loops while the app is active. Music and effects preferences are saved locally.

## Logic review

See `GAME_LOGIC_AUDIT.md` for the inspected gameplay systems, corrections, and known feature gaps.

## Build note

This source package has not been verified by a complete Android Gradle build in the preparation environment because the Gradle distribution host was unreachable. Android Studio must complete Gradle sync and compile before the project can be considered build-verified.
