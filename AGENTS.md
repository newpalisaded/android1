# AGENTS.md

## Cursor Cloud specific instructions

This repository contains **Pocket Party Clash**, a LibGDX-based local multiplayer party game (Java 17, Gradle 8.5).

### Project layout

| Module | Purpose |
|--------|---------|
| `core/` | Shared game logic: screens, entities, mini-games |
| `desktop/` | Desktop launcher (LWJGL3) |
| `android/` | Android launcher + resources |
| `assets/` | Shared assets (images, sounds, fonts) |

### Build & run commands

See `README.md` for the full list. Key commands:
- `./gradlew desktop:run` -- run desktop version
- `./gradlew android:assembleDebug` -- build Android APK
- `./gradlew core:build` -- compile core module
- `./gradlew desktop:build` -- compile desktop module

### Environment requirements

- **Java 17+** (OpenJDK 21 works)
- **Android SDK** at `/opt/android-sdk` with platform 34 and build-tools 34.0.0
- `ANDROID_HOME` and `ANDROID_SDK_ROOT` must point to `/opt/android-sdk`
- `local.properties` must contain `sdk.dir=/opt/android-sdk`
- **Gradle wrapper** is included (`./gradlew`), no global Gradle install needed

### Non-obvious notes

- The desktop launcher uses LWJGL3, which requires a display. In headless/CI environments, use `Xvfb :99 -screen 0 1280x720x24 &` and `export DISPLAY=:99` before running.
- ALSA audio warnings are harmless in VMs without sound hardware -- the game runs fine without audio.
- LibGDX uses a Y-up coordinate system (0,0 at bottom-left). When using xdotool for mouse automation, Y must be inverted: `screen_y = window_height - libgdx_y`.
- The Gradle wrapper downloads its own Gradle distribution on first run (cached in `.gradle/`).
- No tests exist yet. When adding tests, place them in `core/src/test/java/`.
- No linter is configured yet. Consider adding Checkstyle or SpotBugs when the codebase grows.
