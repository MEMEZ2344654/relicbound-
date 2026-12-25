# Relicbound

Relicbound is an RPG expansion for Minecraft 1.21.11 on Forge. It is built in stages, toward craftable armor sets, dungeons, cursed artifacts, living villages and new dimensions that all feed into one progression.

**Current state: Stage 2, the armor system.** Only the features under [Features](#features) are in the mod today. Everything else is on the [roadmap](#roadmap).

## Features

### Armor sets

| Set | Unlocked by defeating | Full set bonus | Ability |
| --- | --- | --- | --- |
| Runesteel | Always available | +2 hearts, much harder to knock back | **Rune Ward:** extra hearts and less damage for 10 seconds |
| Emberforged | A Blaze | Immune to fire, melee attackers catch fire | **Flame Nova:** burns enemies around you and throws them back |
| Stormcaller | A Breeze | +15% speed, no fall or lightning damage | **Thunderstrike:** lightning where you are looking |
| Tidewarden | An Elder Guardian | Breathe, swim fast and mine freely underwater | **Tidal Surge:** heals you and nearby players, pushes enemies away |
| Voidwalker | The Ender Dragon | Night vision, 25% chance to phase through projectiles | **Void Step:** teleport in the direction you are looking |

Wear all four pieces and press **V** to use the ability. The icon next to the hotbar shows when it is ready. The key can be changed under Options, Controls.

### Armor Bench

- **Craft** a whole set at once. The materials are taken from your inventory.
- **Upgrade** a set or a single piece up to level 5. Each level adds armor and toughness, and strengthens the ability.
- **Customize** the main color, the accent color and the emblem. Pick one of the ready-made emblems or draw your own.

### Armor boxes and displays

- A crafted set comes in an armor box. Place the box to set up a display wearing the set.
- Right-click the display to take or place single pieces.
- Sneak and right-click with an empty hand to swap your whole armor with the display.
- Break the display to pack everything back into a box.

### Materials

| Item | Recipe |
| --- | --- |
| Runesteel Blend | Iron ingot, amethyst shard, lapis lazuli, redstone dust |
| Runesteel Ingot | Smelt or blast Runesteel Blend |
| Armor Bench | 3 runesteel ingots on top, a smithing table in the middle, 4 planks down the sides |
| Rune Plate | 2 runesteel ingots and 2 amethyst shards, placed diagonally |
| Ember Core | Blaze rod, magma cream, gold ingot, runesteel ingot |
| Storm Shard | Breeze rod, copper ingot, nether quartz, runesteel ingot |
| Tide Pearl | 2 prismarine crystals, prismarine shard, runesteel ingot |
| Void Essence | Ender pearl, popped chorus fruit, obsidian, runesteel ingot |

### Settings

- `config/relicbound-common.toml`: startup log message.
- `serverconfig/relicbound-server.toml` in the world folder: whether sets must be unlocked, ability cooldowns, and whether abilities can hurt other players.

`/relicbound info` shows the mod version and how much content is loaded.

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
│   ├── armor/                Armor sets, upgrades, unlocks, set bonuses
│   │   └── ability/          Armor abilities
│   ├── block/                Blocks
│   ├── client/               Rendering, screens and keys, never loaded on servers
│   ├── command/              /relicbound command
│   ├── config/               Settings
│   ├── entity/               Armor display
│   ├── item/                 Items and creative tab
│   ├── menu/                 Server side of the screens
│   ├── network/              Packets
│   ├── sound/                Sounds
│   └── util/                 Shared helpers
├── src/main/resources/
│   ├── META-INF/mods.toml    Mod details read by Forge
│   ├── assets/relicbound/    Textures, models, sounds, names
│   └── data/                 Recipes, loot tables, tags
├── build.bat
└── upload.bat
```

Each later system gets its own package when it is added:

| Stage | Packages |
| --- | --- |
| 3 | `rarity`, `loot`, `event` |
| 4 | `progression`, `skill` |
| 5 | `dungeon`, `boss`, `entity` |
| 6 | `artifact` |
| 7 | `npc`, `quest` |
| 8 | `dimension`, `worldgen` |

## Roadmap

- [x] **Stage 1:** project setup, build and upload scripts, first items and block
- [x] **Stage 2:** armor crafting bench, armor sets, placeable armor boxes and display stands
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
