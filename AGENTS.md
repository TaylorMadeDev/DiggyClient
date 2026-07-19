# AGENTS.md

## Project

DiggyClient is a Fabric `26.1.2` Minecraft mod focused on singleplayer client utilities. It depends on Modern UI for Minecraft and should remain client-friendly unless a feature explicitly needs integrated-server behavior.

## Commands

- Build: `./gradlew build`
- Run client: `./gradlew runClient`
- Generate IDE files: `./gradlew genSources`

Use `.\gradlew.bat` for Windows PowerShell.

## Validation and Publishing

- After making changes, run `.\gradlew.bat build`.
- Launch `.\gradlew.bat runClient` and perform an in-client smoke test of the affected behavior.
- Only commit and push changes to GitHub after the build and client test pass. If either check fails, report the failure and do not push.

## UI Testing

- After UI changes, test the actual Minecraft client with `[@Computer](plugin://computer-use@openai-bundled)`; a mock-up or build-only check is not sufficient.
- Verify that the project builds, Minecraft launches, and the custom Kisura Client start screen appears.
- Confirm that falling petals animate smoothly behind the controls, do not intercept input, and stop when leaving the title screen.
- Exercise every start-screen action, including Singleplayer, Multiplayer, Options, Open Kisura Client, and Quit Game when safe to do so.
- Open the in-game UI, open and close the settings sidebar, and confirm the Minecraft world is not darkened behind the panels.
- Verify Font Awesome icons render correctly, existing modules and keybinds still work, and panels remain usable at different resolutions.
- Check the game log for new visual, input, resource, or runtime errors.
- Confirm custom client screens use Modern UI views, widgets, and anti-aliased drawables instead of hand-built `GuiGraphicsExtractor.fill(...)` rounded shapes.
- Do not claim computer-use testing was completed unless the client was actually launched and exercised through `[@Computer](plugin://computer-use@openai-bundled)`.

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
