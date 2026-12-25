# Relicbound

Relicbound is an RPG expansion for Minecraft 1.21.11 on Forge. It is built in stages, toward craftable armor sets, dungeons, cursed artifacts, living villages and new dimensions that all feed into one progression.

**Current state: Stage 1, the project foundation.** Only the features under [Features](#features) are in the mod today. Everything else is on the [roadmap](#roadmap).

## Features

- **Runesteel**, the base material for the armor system that comes next:
  - Runesteel Blend: 1 iron ingot + 1 amethyst shard + 1 lapis lazuli + 1 redstone dust, in any arrangement.
  - Runesteel Ingot: smelt or blast the blend.
  - Block of Runesteel: 9 ingots. It needs an iron pickaxe or better and can be turned back into ingots.
- A Relicbound tab in the creative inventory.
- `/relicbound info` shows the mod version and how much content is loaded.
- `config/relicbound-common.toml` has a setting for the startup log message.

## Installation

You need Minecraft Java Edition 1.21.11.

1. Install [Forge for 1.21.11](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.21.11.html), version 61.2.0 or newer.
2. Put the `relicbound-1.21.11-<version>.jar` file in your `mods` folder.
3. Start the game with the Forge profile.

In multiplayer, the server and every player need the same version of the mod.

## Dependencies

| | Version | Needed for |
| --- | --- | --- |
| Minecraft Java Edition | 1.21.11 | Playing |
| Forge | 61.2.0 or newer (built with 61.2.6) | Playing |
| Java JDK | 21 | Building |
| Gradle | 9.5.0, downloaded by the wrapper | Building |
| ForgeGradle | 7, downloaded by Gradle | Building |

There are no other mod dependencies.

## Building

**Windows:** double-click `build.bat`. It checks for Java 21, builds the mod and shows where the JAR is.

**Any system:**

```
./gradlew build
```

The JAR is written to `build/libs`. The first build downloads Minecraft and Forge, so it needs an internet connection and takes several minutes.

## Development setup

1. Install a Java 21 JDK, for example [Temurin 21](https://adoptium.net/temurin/releases/?version=21).
2. Clone the repository and open the folder as a Gradle project in IntelliJ IDEA or Eclipse.
3. Start the game from the project:

| Command | What it does |
| --- | --- |
| `gradlew runClient` | Starts the game with the mod |
| `gradlew runServer` | Starts a dedicated server. The first run stops until you accept the EULA in `run/eula.txt` |
| `gradlew build` | Builds the JAR |

Versions and mod details are set in `gradle.properties`.

### Uploading to GitHub from Windows

1. Create an empty repository on GitHub.
2. Double-click `upload.bat` and paste the repository address when asked.

After that, running `upload.bat` commits and pushes your changes. It never force-pushes, and Git handles the sign-in, so no password or token is stored in the project.

GitHub Actions builds every push. The JAR is attached to each successful run in the Actions tab.

## Project structure

```
relicbound/
├── .github/workflows/        GitHub build
├── gradle/wrapper/           Gradle wrapper
├── src/main/java/com/relicbound/
│   ├── Relicbound.java       Entry point, connects the systems
│   ├── block/                Blocks
│   ├── command/              /relicbound command
│   ├── config/               Settings
│   ├── item/                 Items and creative tab
│   └── util/                 Shared helpers
├── src/main/resources/
│   ├── META-INF/mods.toml    Mod details read by Forge
│   ├── assets/relicbound/    Textures, models, names
│   └── data/                 Recipes, loot tables, tags
├── build.bat
└── upload.bat
```

Each later system gets its own package when it is added:

| Stage | Packages |
| --- | --- |
| 2 | `armor`, `menu`, `screen`, `render`, `network` |
| 3 | `rarity`, `loot`, `event` |
| 4 | `progression`, `skill` |
| 5 | `dungeon`, `boss`, `entity` |
| 6 | `artifact` |
| 7 | `npc`, `quest` |
| 8 | `dimension`, `worldgen` |

## Roadmap

- [x] **Stage 1:** project setup, build and upload scripts, first items and block
- [ ] **Stage 2:** armor crafting bench, armor sets, placeable armor boxes and display stands
- [ ] **Stage 3:** nine rarity tiers, random item stats, tooltips, loot generation
- [ ] **Stage 4:** player levels, stats, skill trees and abilities
- [ ] **Stage 5:** dungeons, keys, traps, bosses and rewards
- [ ] **Stage 6:** cursed artifacts with abilities, drawbacks and upgrades
- [ ] **Stage 7:** NPCs, quests, shops, reputation and growing villages
- [ ] **Stage 8:** dimensions, biomes, mobs, structures and endgame bosses

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

[MIT](LICENSE). The Gradle wrapper files are licensed under Apache 2.0.

Relicbound is not an official Minecraft product and is not approved by or associated with Mojang or Microsoft.
