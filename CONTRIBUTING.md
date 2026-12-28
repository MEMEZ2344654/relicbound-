# Contributing

## Before you start

Open an issue for anything larger than a small fix, so the approach can be agreed on first.

## Making a change

1. Fork the repository and create a branch from `main`.
2. Make the change. Keep it to one topic.
3. Run `gradlew build` and test the change in the game with `gradlew runClient`.
4. If it touches gameplay, test it on a dedicated server with `gradlew runServer`.
5. Add a line to `CHANGELOG.md` and open a pull request.

## Code rules

- Each system lives in its own package and registers its own content. `Relicbound.java` only connects them.
- The server decides gameplay results. Never trust values sent by a client.
- Classes from `net.minecraft.client` may only be used in client-only code. A dedicated server crashes if it loads them.
- Put text players can see in `en_us.json`, not in Java.
- Do not commit unfinished features, `TODO` comments in place of behavior, or absolute file paths.
- Add a dependency only if the feature cannot reasonably be built without it.

## Adding an item or block

1. Register it in `ModItems` or `ModBlocks`. It appears in the creative tab automatically.
2. Add its name to `assets/relicbound/lang/en_us.json`.
3. Add its texture, model and `assets/relicbound/items/<name>.json`. Blocks also need a blockstate file.
4. For blocks, add a loot table and a mining tool tag under `data`. Without them the block drops nothing.

## Adding an affix

Add it to `Affixes` and its text to `en_us.json` as `affix.relicbound.<name>`. It can then roll on the gear categories you gave it. Never rename an affix: items store them by name.

Which items count as gear is decided by the item tags under `data/relicbound/tags/item/gear`. Where extra gear drops is decided by the files under `data/relicbound/loot_modifiers`.

## Adding a skill

Add it to `Skills` and its text to `en_us.json`. Skills can give affixes, raise attributes or unlock an ability. Never rename a skill, stat or affix: players' progress and items store them by name.

Mobs count as bosses if they are in `data/relicbound/tags/entity_type/bosses.json`. A level becomes a milestone if there is an advancement named `progression/level_<number>`.

## Adding a dungeon

1. Add its mobs and boss to `ModEntities`, and their look to `DungeonMobModels`. A boss extends `DungeonBoss` and lists its attacks.
2. Add the dungeon to `DungeonType` and its blocks to `DungeonTheme`.
3. Add the loot table `dungeon/reward/<name>`, the advancement `progression/<name>` and the text in `en_us.json`.
4. Add the boss to `tags/entity_type/bosses.json`.

Every attack must warn players before it hurts. If your change makes the same seed give a different map, raise `DungeonLayout.VERSION`.

## Adding a realm

1. Add it to `Realm`, with its level and the boss that comes before it, and add a sigil to `ModItems`.
2. Describe the land under `data/relicbound`: `dimension`, `dimension_type`, `worldgen/noise_settings`, `worldgen/biome` and the features. `worldgen/structure` places arenas and ruins, and `RealmSitePiece` builds them.
3. Add its creatures to `ModEntities` and `DungeonMobModels`, and where they may appear to `RealmEvents`.
4. Its ruler extends `CursedBoss`. Add it to `CursedBossKind` with its offering, and add the loot table `cursed/<boss>`.
5. Add a color for `rift_portal` and `cursed_monolith` to their blockstate files, and all names to `en_us.json`.

## Adding an artifact

1. Write its ability in `artifact/ability` and add the artifact to `Artifacts`. The item is registered from it. Powers and curses are affixes. Ones that only artifacts have go into `ArtifactAffixes`.
2. Add its texture, item model and `items/<name>.json`, and its name, `.lore` line and ability text to `en_us.json`.
3. Add it to the item tag `artifacts`, and to `loot/tyrant_artifacts` or `loot/watcher_artifacts`.

Every artifact needs a curse. Never rename an artifact: players' pouches store it by name.

## Primordial items

There is one item for each value of `PrimordialElement`, and there are not meant to be more. Powers are in `PrimordialPowers`, passive abilities in `PrimordialPassives`, trials in `primordial/trial`, and shapes in `client/primordial/PrimordialShapes`. Which element a mob belongs to is set by the tags in `tags/entity_type/element`. Give items out only through `Primordials.award` or `Primordials.give`, so that the ledger knows them.

## Adding a quest

Quests are data. Add a file to `data/relicbound/quest/<giver>` and its text to `en_us.json` as `quest.relicbound.<giver>.<name>.title` and `.description`. In the description, `%1$s` is the village, `%2$s` the person who gets the result, and `%3$s` their village.

| Field | Meaning |
| --- | --- |
| `givers` | Professions that offer it |
| `type`, `target` | `slay` (mob or tag), `gather` (item or tag), `dungeon` (name or `any`), `deliver` (profession) |
| `min_count`, `max_count` | How many are asked for |
| `needs` | `min_level`, `max_level`, `village_level`, `reputation` |
| `weight` | How often it comes up. The default is 10 |
| `story`, `requires` | Told once per player, after another story quest |
| `rewards` | `xp`, `emeralds`, `reputation`, `prosperity`, `gear` (lowest rarity rank), `items` |
| `emeralds_per_item` | Extra pay for each thing asked for |

New kinds of tags need a name at `quest_target.<namespace>.<tag>`.

Under `needs`, `race` offers a quest to one race only, and `race_stage` asks for that many evolutions.

## Adding a race

Races are data. Add a file to `data/relicbound/relicbound/race`, or to the same place in a data pack. Its text goes into `en_us.json` as `race.relicbound.<name>`, with `.description`, `.strengths`, `.weaknesses` and `.form.<form>`.

| Field | Meaning |
| --- | --- |
| `order`, `rarity`, `color`, `icon` | How it looks in the menu |
| `unlock` | Requirements before someone can choose it. Leave it out for an open race |
| `trial` | What counts as its trial. The kinds are in `RaceTrial` |
| `shop_prices` | Share that villagers add or take off |
| `affinity` | `armor` (set), `artifact` and `realm` it gets along with |
| `forms` | The evolutions: `name`, `stats`, `looks`, `skin`, `size`, `flight` (seconds in the air) and `requirements` |
| `traits` | Passive abilities and weaknesses |
| `abilities` | Up to three, each with `name`, `stage`, `level` and `stamina` |
| `death_gift` | How the race cheats death. The kinds are in `DeathGift` |
| `stamina` | How much stamina players start with, 100 if left out |
| `element_kind` | What variants are called in menus: `element` or `animal` |
| `elements` | Variants that players choose from, each with `name`, `color`, `icon`, `stats`, `looks`, `fur` (a texture in `textures/entity/race/beast`), `traits` and `abilities`. They add to those of the race. Text: `element.relicbound.<element>` and `race.relicbound.<name>.element.<element>`, with `.description`, `.strengths` and `.weaknesses` |

- **Requirements** can be `level`, `bosses`, `dungeons`, `stories`, `quests`, `reputation`, `trial` and `items`.
- **Traits** can have `attributes`, `affixes`, `effects`, `immune`, `extra_damage`, `health_per_second` and `burns`. `when` limits them to a situation from `RaceCondition`. Text: `trait.relicbound.<name>` and `.description`.
- **Looks** are the parts in `RaceMeshes`. A `skin` is a texture in `textures/entity/race/skin` that is laid over the player's own.
- **Power trees** are the `tree` in the file of a race or an element. Every entry has a place, a level, a price, what leads to it, and an `ability`, a `trait` or an `upgrade`.
- **Powers of the trees** are in the `...Powers` files in `race/ability`, built from the moves and hits in `Moves`. They need an icon and text like all abilities.
- **Active abilities** are code. Add them to one of the files in `race/ability`, with an icon in `textures/gui/ability` and the text `ability.relicbound.<name>`.

## Weapon mastery

The tags `relicbound:mastery/<type>` decide what kind of weapon an item is. The techniques are in `WeaponArts`, built from the same moves as racial powers. They need an icon in `textures/gui/ability` and the text `ability.relicbound.<type>_<reward>`.

## Adding a building

Add it to `BuildingType` and draw it in `BuildingPlan`. Never change the order of blocks in an existing plan: unfinished buildings are saved by how many blocks were placed.

## Adding an armor set

1. Add an `ArmorSet` to `ArmorSets`. Its four pieces, bench entry and creative tab entries are created from it.
2. Write its ability in `armor/ability`, with an icon at `textures/gui/ability/<ability>.png`.
3. Add its shapes to `ArmorMeshes` and its textures under `textures/entity/equipment`. Each has a base, a `_main` layer tinted by the main color and an `_accent` layer tinted by the accent color.
4. Add its `equipment/<set>.json`, item models, names, repair tag and the four armor tags.
5. Add the advancement that unlocks it.

Raise `PROTOCOL_VERSION` in `ModNetwork` if you change a packet.

## Assets

Only submit textures, models and sounds that you made or that are licensed for use in an MIT project.

Items with a detailed model have two: `<name>` is the picture in the inventory, and `<name>_3d` is what players hold. The file in `items` chooses between them.

## Screens

All screens and overlays are drawn with `PanelStyle` and `RelicButton` in `client/screen`. Use them for new screens, so everything keeps the same look. Their pictures are in `textures/gui/sprites/ui`; gray and white ones get their color in code.
