# AGENTS.md

## Project

DiggyClient is a Fabric `26.1.2` Minecraft mod focused on singleplayer client utilities. It depends on Modern UI for Minecraft and should remain client-friendly unless a feature explicitly needs integrated-server behavior.

## Commands

- Build: `./gradlew build`
- Run client: `./gradlew runClient`
- Generate IDE files: `./gradlew genSources`

Use `.\gradlew.bat` for Windows PowerShell.

## Coding Guidelines

- Keep gameplay features behind explicit toggles in `FeatureManager`.
- Prefer client-side rendering overlays for information features.
- Keep features scoped to singleplayer/local worlds; avoid multiplayer bypass logic.
- Use Fabric API events before adding mixins.
- Keep Modern UI as the UI/runtime dependency and avoid vendoring upstream ModernUI-MC sources.
- Use Java 25-compatible code.

## Release Notes

- Build artifacts are produced under `build/libs/`.
- Do not commit Gradle caches, run directories, logs, or local secrets.
