# Doodle Jump Astro — Home Screen and Logic Review

## Home-screen flow added

- App launch opens a dedicated title screen instead of immediately presenting the old READY/difficulty screen.
- Main menu actions: Play, Space Shop, Settings, Exit Game.
- Play opens a separate difficulty-selection screen with an explicit Start Game action.
- Settings exposes persistent music and sound-effect toggles.
- Back navigation from gameplay, pause, difficulty selection, and game-over returns to the title screen.
- The existing `menu_space.png` artwork and offline soundtrack are reused.

## Gameplay logic reviewed and corrected

- Horizontal player friction now uses elapsed frame time, avoiding different stopping behavior at different frame rates.
- Bee vertical movement now oscillates around its spawn position rather than accumulating a vertical offset every frame.
- Enemy spawn-height reference is shifted with the camera so the bee movement stays aligned while the world scrolls.
- Moving enemies are clamped to the visible horizontal playfield.
- Score is recalculated after collisions as well as camera movement, so collected star bonuses update the score promptly.
- Per-difficulty best score is updated and persisted when the current score exceeds it.
- Background music now prepares asynchronously to avoid blocking the UI thread during Activity startup.

## Existing mechanics retained

- Four difficulty settings and their physics values.
- Platform generation, including moving and disappearing cloud platforms.
- Player left/right movement, automatic bouncing, and animated states.
- Coin, gem, heart, star, spring, rocket, shield, and magnet pickups.
- Enemy types, UFO projectiles, shield/heart/gem revive behavior, pause, restart, and shop purchases.
- Existing bitmap assets and bundled WAV music/effects.

## Findings and limitations

- The project currently implements one core endless-jump gameplay loop with four difficulty settings. Separate Time Attack, Survival, and other distinct game modes are not implemented in the inspected source and are not represented as completed features.
- Character selection/unlock progression and achievements are not implemented in the inspected source.
- Enemy collision and platform-generation behavior still need hands-on device playtesting at multiple screen sizes and frame rates.
- Full Android compilation could not be completed in this environment because Gradle 9.5.0 could not be downloaded (`services.gradle.org` DNS/network unavailable). No successful APK build is claimed.
- Platform placement now measures the allowed horizontal jump range between platform centers, preventing the old generator from occasionally placing a platform beyond the calculated reach.
- Selecting a different difficulty now loads that difficulty's stored best score before saving, preventing one difficulty's record from overwriting another's.

## Resource / economy logic corrections (follow-up)

- Coin pickups add one coin to the persistent wallet; gems and hearts add one to their persistent inventories; stars add score only.
- Shop purchases use the same four offer prices shown in the shop: gem 100 coins, heart 150, shield 200, jetpack 250. Invalid offer indexes are ignored safely.
- Shop cards now show the owned quantity, and the home screen shows coins, gems, hearts, shields, and jetpacks so purchases and pickups are visible.
- A heart is consumed once per death and revives the player with temporary invincibility. Collision processing stops for that frame after a fatal hit/revive, preventing multiple hearts from being consumed by overlapping enemies in one frame.
- A gem is consumed only after the player confirms Continue. Cancelling the prompt ends the run and plays the game-over sound.
- A shield inventory item is consumed when needed and activates a 10-second shield. While active, it blocks both enemy contact and projectiles for the remaining timer instead of being removed by only one collision type.
- A stored jetpack is consumed once when the player begins falling and grants its timed upward boost. The timer is clamped at zero and no longer receives an extra powered frame after expiry.
- Magnet attraction now scales with delta time, avoiding faster attraction on high-refresh-rate devices.

## Remaining verification

- These are source-level corrections. Full Android APK compilation and device playtesting are still required; this environment does not have the Android SDK / Gradle 9.5.0 distribution available for a verified build.
