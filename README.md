# Chicken Chest (4-Row) — Fabric

A fork of the Fabric Chicken Chest mod for **Minecraft 26.3** with a 4-row
inventory screen.

## What changed in this fork

- The chest screen now has **four slot rows (36 slots)** on top, followed by the
  player's three inventory rows and hotbar, matching the supplied mockup.
- The top section mirrors the player's full inventory (27 main slots + 9 hotbar
  slots) when the screen is opened. As in the original mod, this is a snapshot /
  duplication effect, not shared storage.
- The GUI texture is the 176×186 four-row texture (`generic_54.png`).
- Both section labels read **“Inventory”**.
- The chest lid now opens and closes with the normal Minecraft chest animation.
  The block is rendered by a block-entity renderer using the vanilla chest model,
  and the lid angle is interpolated per tick (open/closed block state).
- Updated to Minecraft 26.3 (Fabric Loader 0.19.5+, Fabric API 0.169.0+26.3,
  Loom 1.19-SNAPSHOT, Gradle 9.8.2, Java 25).
- Updated the chicken-bone loot-table injection for the 26.3 loot-provider API
  (`ContextIntProviders`).

The original `chicken-chest-fabric` project is left untouched.

## Features

- **Chicken Bones** — dropped by chickens at a 5% chance.
- **Chicken Chest** — crafted from 8 Chicken Bones + 1 Ender Chest.
- Opening the Chicken Chest shows a 4-row copy of your inventory.

## Dependencies

- [Fabric Loader](https://fabricmc.net/) >= 0.19.5
- [Fabric API](https://modrinth.com/mod/fabric-api) 0.169.0+26.3
- Minecraft 26.3
- Java 25

## Building

```bash
./gradlew build
```

The output jar will be in `build/libs/`.

## Credits

- Original Fabric port: SlaveOfGod1
- Assets (textures) taken from
  [Chicken Chest Neo](https://www.curseforge.com/minecraft/mc-mods/chicken-chest-neo)
  by the original author.
- Licensed under CC-BY-4.0; see `LICENSE`.
