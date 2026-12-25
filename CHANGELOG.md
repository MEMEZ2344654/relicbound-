# Changelog

This project follows [Semantic Versioning](https://semver.org/).

## [0.2.0] - Unreleased

Stage 2: the armor system. Servers and players must update together.

### Added

- Armor Bench with a live 3D preview, for crafting, upgrading and customizing armor.
- Five armor sets with their own 3D models: Runesteel, Emberforged, Stormcaller, Tidewarden and Voidwalker.
- A full set bonus and an active ability for every set, with a cooldown display next to the hotbar.
- Armor upgrades up to level 5.
- Main color, accent color, ready-made emblems and an emblem editor.
- Armor boxes that turn into armor displays when placed.
- Rune Plate, Ember Core, Storm Shard, Tide Pearl and Void Essence.
- Advancements that unlock armor sets.
- Server settings for unlocks, cooldowns and damage between players.

### Fixed

- `upload.bat` no longer stops in Git's viewer when many files changed.

## [0.1.0] - 2026-12-25

Stage 1: project foundation.

### Added

- Forge 61.2.6 project for Minecraft 1.21.11 and Java 21.
- Runesteel Blend, Runesteel Ingot and Block of Runesteel, with textures, recipes, loot and tags.
- Relicbound creative tab.
- `/relicbound info` command.
- Common config file with a startup log setting.
- `build.bat` and `upload.bat` for Windows, and a GitHub Actions build.
