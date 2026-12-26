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

## Adding an artifact

1. Write its ability in `artifact/ability` and add the artifact to `Artifacts`. The item is registered from it. Powers and curses are affixes. Ones that only artifacts have go into `ArtifactAffixes`.
2. Add its texture, item model and `items/<name>.json`, and its name, `.lore` line and ability text to `en_us.json`.
3. Add it to the item tag `artifacts`, and to `loot/tyrant_artifacts` or `loot/watcher_artifacts`.

Every artifact needs a curse. Never rename an artifact: players' pouches store it by name.

## Adding an armor set

1. Add an `ArmorSet` to `ArmorSets`. Its four pieces, bench entry and creative tab entries are created from it.
2. Write its ability in `armor/ability`, with an icon at `textures/gui/ability/<ability>.png`.
3. Add its shapes to `ArmorMeshes` and its textures under `textures/entity/equipment`. Each has a base, a `_main` layer tinted by the main color and an `_accent` layer tinted by the accent color.
4. Add its `equipment/<set>.json`, item models, names, repair tag and the four armor tags.
5. Add the advancement that unlocks it.

Raise `PROTOCOL_VERSION` in `ModNetwork` if you change a packet.

## Assets

Only submit textures, models and sounds that you made or that are licensed for use in an MIT project.
