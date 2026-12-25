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

## Assets

Only submit textures, models and sounds that you made or that are licensed for use in an MIT project.
