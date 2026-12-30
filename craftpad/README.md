# CraftPad — Fabric 1.21.11

CraftPad adds three placeable digital devices to Minecraft: a compact tablet, a Pro tablet and a desk terminal. Right-click a device to open its in-game interface.

## Included

- Three custom block devices with separate pixel-art textures and 3D block models.
- CraftPad OS launcher with eight apps: Bank, Calculator, Notes, Clock, Contacts, Weather, Theme Shop and Settings.
- Demo wallet and notes saved locally in `.minecraft/config/craftpad.properties`.
- World weather, biome, time and nearby-player information.
- Violet, Ocean and Mint UI themes, plus 12/24-hour clock setting.
- Crafting recipes and Creative inventory entries.
- GitHub Actions workflow that builds and uploads the remapped JAR.

## Requirements

- Minecraft Java Edition **1.21.11**
- Fabric Loader **0.20.1 or newer**
- Fabric API **0.141.7+1.21.11**
- Java **21**

## Install

1. Install Fabric Loader for Minecraft 1.21.11.
2. Install the matching Fabric API into your `mods` folder.
3. Put `CraftPad-1.0.0.jar` into the same `mods` folder.
4. Launch the Fabric profile.
5. Find the devices in the Functional Creative tab or craft them. Right-click to open CraftPad OS.

For a private LAN/modded multiplayer world, the host/server and every joining player need the mod installed. This is a Fabric mod, not a plugin for unmodded public servers.

## Recipes

- **Mini Tablet:** iron ingots, glass pane and redstone.
- **Pro Tablet:** iron ingots, diamond, glass pane and redstone.
- **Desk Terminal:** iron ingots, glass panes, copper ingot and redstone.

## Build

Use Java 21 and Gradle 9.9:

```bash
gradle --no-daemon clean build
```

The remapped release JAR is written to `build/libs/`.

## GitHub Actions

Every push to `main` and every manual workflow run compiles the mod and uploads the JAR as an artifact. Push a tag such as `v1.0.0` to also publish a GitHub Release with the JAR attached.

## Multiplayer data

The first release's wallet and notes are client-local preferences. Player lists, weather and world time read the active game world. A shared server economy and synchronized notes are not included yet.
