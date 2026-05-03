# Pocket Party Clash

A fast-paced local multiplayer party game where 2-4 players compete on the same device.
Built with [LibGDX](https://libgdx.com/) for cross-platform support (Android + Desktop).

## Quick Start

### Desktop (development)
```bash
./gradlew desktop:run
```

### Android APK
```bash
./gradlew android:assembleDebug
```

## Controls (Desktop)
| Player | Move | Push |
|--------|------|------|
| P1 (Red) | WASD | Space |
| P2 (Blue) | Arrow Keys | Enter |
| P3 (Green) | IJKL | U |
| P4 (Gold) | Numpad 4/6/8/5 | Numpad 0 |

## Project Structure
```
core/       - Shared game logic (screens, entities, mini-games)
desktop/    - Desktop launcher (LWJGL3)
android/    - Android launcher and resources
assets/     - Shared game assets (images, sounds, fonts)
```

## Mini-Games
- **Arena Push** - Push opponents off the platform! (implemented)
- Trap Run, Target Smash, Mini Drift Battle, Hot Bomb, Block Builder (planned)

## Tech Stack
- Java 17+
- LibGDX 1.12.1
- Gradle 8.5
- Android SDK 34
