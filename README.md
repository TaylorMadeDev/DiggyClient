# Kisura Client

Kisura Client is a Fabric client base for a singleplayer Minecraft world. It uses Modern UI for Minecraft as a client dependency and starts with a small feature system, keybinds, and two starter modules:

- No Fall: cancels fall damage while enabled.
- Ore Xray: toggleable starter module with a dedicated renderer extension point for the Minecraft `26.1.2` render API.

This project is intended for local singleplayer use only. Do not use it on servers where the rules prohibit client modifications.

## Versions

- Minecraft: `26.1.2`
- Fabric Loader: `0.19.2`
- Fabric API: `0.149.0+26.1.2`
- Modern UI for Minecraft: `26.1.2-3.13.0.5`
- Java: `25`

## Controls

- `N`: toggle No Fall
- `X`: toggle Ore Xray
- `U`: open or close the Kisura Client menu

The custom title screen includes an **Open Kisura Client** action for quick UI testing.

These controls are registered with Fabric and can be changed from Minecraft's keybind settings.

## Development

```bash
./gradlew build
./gradlew runClient
```

On Windows PowerShell:

```powershell
.\gradlew.bat build
.\gradlew.bat runClient
```

## Project Layout

- `src/main/java/dev/taylormade/diggyclient/DiggyClient.java`: Fabric client entrypoint.
- `src/main/java/dev/taylormade/diggyclient/client/gui/`: Kisura title screen, client menu, settings drawer, and UI theme.
- `src/main/java/dev/taylormade/diggyclient/client/feature/`: feature toggles.
- `src/main/java/dev/taylormade/diggyclient/client/render/`: ore overlay rendering.
- `src/main/resources/fabric.mod.json`: Fabric metadata and Modern UI dependency declaration.

## Notes

Modern UI is pinned through the IzzelAliz Maven repository, matching the upstream ModernUI-MC developer setup guidance.
