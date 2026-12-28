# Changelog

This project follows [Semantic Versioning](https://semver.org/).

## [1.10.2] - Unreleased

### Changed

- Simpler models, textures and inventory pictures for the weapons, soul items, Resurrection Shrine and lost souls of 1.10.0, so that they match the rest of the mod.

## [1.10.1] - 2026-12-27

### Changed

- New 3D models and textures for the 18 greatswords, great axes, hammers, scythes, staves and daggers, for all soul items, the Resurrection Shrine and lost souls. Runesteel, zephyrite and umbrite each have a style of their own.
- The Resurrection Shrine shows its charges as crystals in its four corners.
- New inventory pictures for the same items, drawn from their models.
- The Eternal Soulstone and the Divine Resurrection Totem no longer shimmer like enchanted items, so their details can be seen.

## [1.10.0] - 2026-12-27

### Added

- Players who would die fall down first. Friends can help them up, and every race has its own way to cheat death.
- Souls: items and experience stay safe where a player died until they come back for them.
- Resurrection scrolls, Spirit Crystal, Phoenix Feather, Eternal Soulstone, Divine Resurrection Totem, Soulkeeper's Lantern and Soul Fragments.
- Resurrection Shrine, a place to come back to, and its rite.
- Weapon mastery: 13 kinds of weapons with 50 levels, 65 techniques, 26 passive bonuses and challenges. New tab in the character screen, new key Left Alt.
- 18 weapons: greatswords, great axes, hammers, scythes, staves and daggers of runesteel, zephyrite and umbrite.
- 5 quests and new advancements.
- `/relicbound soul` and `/relicbound mastery`, and the settings `resurrection` and `mastery`.

### Changed

- In dungeons the group loses a life only when a fallen player is not helped in time.
- Players who die leave a quarter of the XP of their current level with their soul.

## [1.9.0] - 2026-12-27

### Added

- The highest level is now 150. Levels 75, 100, 125 and 150 have rewards.
- Every race has a power tree in the Race tab, paid for with race points. Every level gives one.
- 102 new powers: six for every race, and six for every element of dragonborn. The strongest needs level 130.
- Passive abilities and upgrades for the powers of every race in the same trees.
- Two more keys for racial powers, Y and I, and a choice of which power is on which key.
- `/relicbound race powers all` and `/relicbound race powers reset`.
- Data packs can change the trees: `tree` in the files of races and elements.

### Changed

- Levels need more XP: about twice as much at the start, and a lot at the end. Players keep the level they have.
- Skill points come with levels up to 50, race points with all levels. Paragon levels come after level 150. Those who have some already keep them.
- Stats can have up to 50 points instead of 20.
- Abilities keep growing up to level 150. Bosses of monoliths and raiders grow along, but only half as fast after level 50.
- Bosses give more XP to players with higher levels. A Scroll of Insight gives at most 2000 XP.
- Taking back all points also gives back race points.

## [1.8.1] - 2026-12-26

### Changed

- The race selection no longer shows how rare a race is, so nobody picks one just for its rarity. The Race tab of the character screen still shows it.

## [1.8.0] - 2026-12-26

### Changed

- Every screen of the mod has a new, matching look: gold frames with gems over dark violet stone, new buttons, tabs, lists, slots and scroll bars. This covers the character, skill tree, boss, race, race selection, journal, villager, Dungeon Gate, artifact, Cursed Altar and Armor Bench screens. Everything is still in the same place.
- Stat bars have a color for each stat, and skills that are abilities stand out by their shape.
- The bars and plates on the screen match: abilities with their keys, stamina, level, flight, quests, dungeon status, boss health and the level-up message.
- The pictures are in `textures/gui/sprites/ui`, so resource packs can replace them.

## [1.7.0] - 2026-12-26

### Added

- Server settings that protect villagers (`protectVillagers`) and pets (`protectPets`) from abilities. Both are off. The first replaces `abilitiesHurtVillagers`.

### Changed

- Abilities hurt every mob, including villagers, people of villages and pets. Only a mount is safe from its own rider.
- Fortune and Gold gear, Chain Lightning, Miser's Hand and collecting souls work on every mob, not only on hostile ones.

## [1.6.0] - 2026-12-26

### Added

- Server settings for whether abilities hurt peaceful mobs (on) and villagers (off).

### Changed

- All abilities now also hurt mobs that are not hostile. Pets, mounts that someone rides, and people of villages are safe. Abilities that pick their own targets go for hostile ones first.

## [1.5.0] - 2026-12-26

Servers and players must update together.

### Added

- Stamina for all races. Racial abilities now cost stamina.
- A Stamina stat: +5 stamina per point, and it comes back faster.
- A server setting for how much stamina abilities cost.

### Changed

- Cooldowns of racial abilities are about a quarter of what they were.
- Dragon Breath, Frost Breath and Arc Breath go on for as long as the key is held and there is stamina left.
- Frost Breath freezes enemies through. They cannot move or attack, and the cold slowly kills them.

## [1.4.0] - 2026-12-26

Servers and players must update together. The new structures only appear in parts of the world that nobody has visited yet.

### Added

- Seven primordial items, one for each element, each with a moving 3D model, three powers, a special attack, passive abilities, sounds, particles and a story.
- Seven ways to find them: a sealed vault with a musical puzzle, a very rare reward of the Nightmare foundry, a drowned shrine, a ride on the wind, the judgment of a thunderstorm, a fight against your own shadow, and a vigil on a mountain.
- Elements that are strong or weak against each other, also for mobs and dragonborn.
- Bonuses for dragonborn who hold their own element.
- A Legends page in the journal, nine advancements, settings, and commands for administrators.

## [1.3.0] - 2026-12-26

Servers and players must update together.

### Added

- Beastkin are now Beastfolk. They choose an animal, once: wolf, bear, tiger or fox, each with its own looks, stats, passive ability, weakness and move.
- Half Beast and Were Form: two animal forms that everyone can see, also in first person. Were Form needs an evolution.
- Stamina for beastfolk, with a bar above the food bar. Server settings change how fast it is used and returns.
- A message above the hotbar says why an ability did not work: still on cooldown, no enemy or room, not unlocked yet, or not enough stamina.

### Changed

- Players who already are beastkin choose their animal the next time they join. They keep their evolution and progress.
- Primal Fury is gone. The animal forms replace it.
- Dragon Breath, Frost Breath and Arc Breath reach farther.

### Fixed

- Racial abilities missed enemies far below or above flying players, and some did nothing at all. They now aim where the player looks and reach in every direction.

## [1.2.0] - 2026-12-26

Servers and players must update together.

### Added

- Dragonborn choose an element: fire, ice or lightning. Each has its own stats, three abilities, three passive abilities, two weaknesses and color. The choice is permanent.
- Six new abilities: Frost Breath, Glacial Ward, Absolute Zero, Arc Breath, Thunder Dash and Storm Sovereign.
- `/relicbound race element` for operators.

### Changed

- Players who already are dragonborn choose their element the next time they join. They keep their evolution and progress.
- Dragonborn abilities unlock at character levels 1, 15 and 35, whatever their form.
- Wing Buffet and Sovereign Roar belong to fire and set enemies on fire.

## [1.1.5] - 2026-12-26

### Changed

- Races with wings fly like in creative mode, without a limit. The server setting `races.tiringWings` brings the limit back, and `races.flightInDungeons` allows flying in dungeons. `races.unlimitedFlight` is gone.
- Players are told when they can fly, and why they cannot in dungeons.

### Fixed

- Players who leave a world while flying are still flying when they come back.

## [1.1.4] - 2026-12-26

Servers and players must update together.

### Added

- Races with wings can fly. Wings tire in the air and rest on the ground, and evolving makes them last longer. The server settings can change the time, make flying unlimited or turn it off.

## [1.1.3] - 2026-12-26

### Fixed

- The side of the screen lists every active quest, not only the tracked one. The quest limit seemed wrong because the others were only visible in the journal.
- The message about too many quests says where to find them.

### Changed

- The race menu only shows the first form of a race. Later forms are still listed by name, and the Race tab still shows what they look like.

## [1.1.2] - 2026-12-26

### Changed

- Races show their horns, ears, tails, halos, beards and crowns again. Skin colors stay off unless the client setting `races.skinColors` is on, which replaces `races.fullLooks`.

## [1.1.1] - 2026-12-26

### Changed

- All 15 races can be chosen from the start. Servers can still lock some in the settings.
- Races no longer change a player's skin. Demons, angels and dragonborn have wings from the start, vampires and tieflings grow them when they evolve. The client setting `races.fullLooks` brings back ears, horns, tails and skin colors.

## [1.1.0] - 2026-12-26

Stage 9: races. Servers and players must update together. Existing players choose a race the next time they join and keep all of their progress.

### Added

- 15 races with racial stats, passive abilities, weaknesses and looks. New players choose one before they can do anything else.
- 45 racial abilities on three new keys: X, C and U.
- Evolutions: two for every race, three for goblins. They need levels, bosses, dungeons, materials and a trial that is different for each race.
- A Race tab in the character screen with abilities, evolutions and requirements.
- Five races that must be unlocked by defeating a boss.
- 30 quests that only one race gets each, five essences, the Ascension Core and three advancements.
- Races get along with certain armor sets, artifacts and realms. Villagers greet them differently and charge some of them more or less.
- `/relicbound race` for operators, and settings for races on the server and the client.
- Races are data. Data packs can change them or add more.

## [1.0.0] - 2026-12-26

Stage 8, the last one of the plan: realms and endgame. Servers and players must update together. Existing worlds get the realms without starting over.

### Added

- Three realms with their own land, sky, ores, plants and creatures: the Gloamwild, Skyreach and the Umbral Expanse. Two biomes each.
- Portals made of Rift Stone, opened with sigils. Every realm needs a level and a win over the boss before it.
- Nine creatures of the realms, and ruins with loot.
- Three rulers with arenas of their own: the Rootfather, the Tempest Herald and The Unmade, the last boss of the mod.
- Three armor sets, Gloamweaver, Skybreaker and Umbral Sovereign, and three weapons: Rootreaver, Tempest Pike and Worldsunder.
- Paragon levels after level 50, and echoes of the rulers in ten tiers after The Unmade.
- Eight quests, including a story that leads through all three realms, and 18 advancements.
- Two emblems, settings for the realms and Paragon levels, and the commands `/relicbound realm` and `/relicbound paragon` for operators.

### Changed

- The Whispering Compass finds the arenas of the realms when it is used there.

### Fixed

- Handing in a quest now takes the items first, checks that they are gone and only then pays out. The chat says what was handed over, and the inventory is sent to the player again, so it can not show items that are gone.

## [0.7.0] - 2026-12-26

Stage 7: living villages. Servers and players must update together.

### Added

- Minecraft's villages become living villages with a name, levels and people. Found your own with a Settlement Charter.
- Eight professions and six personalities, with conversations that affect your reputation.
- Villages that grow through five levels and put up seven kinds of buildings by themselves.
- 44 quests, including five stories with unique rewards, and a journal on the N key. Data packs can add more.
- Shops with daily stock, and prices that depend on your reputation.
- Attacks, festivals, fallen stars and traveling merchants.
- Homeward Bell, Lucky Coin, Honing Stone, Hunter's Horn and Scroll of Insight.
- Settings for villages, events, shops and quests, and new `/relicbound` commands for operators.

## [0.6.0] - 2026-12-25

Stage 6: cursed artifacts. Servers and players must update together.

### Added

- Eight cursed artifacts, each with powers, an ability and a curse.
- Artifact inventory on the B key with three slots to wear them and a pouch. Abilities on Z, H and J.
- Artifact levels, and upgrades at the Cursed Altar that make the power stronger or the curse weaker.
- Two kinds of cursed shrines in newly generated land, and the Whispering Compass to find them.
- Two new bosses, the Bloodthorn Tyrant and the Abyssal Watcher, with rewards for every player.
- Cursed Shards and Cursed Hearts.
- Settings for artifacts and monoliths, and the `/relicbound artifact` command for operators.

### Fixed

- The Dungeon Gate did not let you choose another dungeon while one was open. Opening another one now replaces it if nobody is inside, and an open dungeon can be given up.
- A won dungeon now closes soon after everyone took their reward and left.

## [0.5.0] - 2026-12-25

Stage 5: dungeons and bosses. Servers and players must update together.

### Added

- Three dungeons in three difficulties, built at random every time in a dimension of their own.
- Dungeon Gate with a screen to choose, open and join dungeons.
- Rusted, Runed and Nightmare Keys, found on monsters and in chests or crafted. Vault Keys for locked treasure rooms.
- Three bosses with their own attacks and health bar, and six dungeon mobs.
- Spikes, flame vents, dart launchers, three kinds of puzzles and secret rooms.
- Shared lives instead of losing items, and a reward for every player.
- Three boss weapons, each with an ability that nothing else has.
- Crypt, foundry and sanctum bricks to build with.
- Settings for dungeons and keys, and the `/relicbound dungeons close` command for operators.

### Changed

- The three new bosses count toward the advancement for defeating every boss.

## [0.4.0] - 2026-12-25

Stage 4: levels and skills. Servers and players must update together.

### Added

- Player levels up to 50, with XP from combat, bosses, mining, fishing, breeding and advancements.
- Six stats to put points into.
- Four skill trees with 28 skills, including eight new abilities.
- Character screen on the K key and skill ability on the G key.
- Boss tracking, shared between nearby players.
- Milestone rewards, new advancements, a level bar and a level-up banner.
- Settings for XP, level requirements and the price of a point reset.
- `/relicbound level`, `/relicbound xp` and `/relicbound reset` commands for operators.

### Changed

- Rare and better gear, and all armor sets except Runesteel, need a player level before their powers work.

## [0.3.0] - 2026-12-25

Stage 3: rarities and loot. Servers and players must update together.

### Added

- Nine rarities for weapons, tools and armor, each with its own color, tooltip frame and trait.
- 50 random affixes, including five new abilities for held items.
- Gear drops in chests, from monsters and from three bosses.
- Rune of Fate, which rerolls gear.
- Drop beams, a chime for precious drops and colored slot markers.
- Settings for the chance of every rarity and for gear drops.
- `/relicbound rarity` command for operators.

### Changed

- Using an armor ability no longer puts the chestplate itself on cooldown.

## [0.2.0] - 2026-12-25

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
