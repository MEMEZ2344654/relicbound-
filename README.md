# Relicbound

Relicbound is an RPG expansion for Minecraft 1.21.11 on Forge. It has 15 playable races, craftable armor sets, dungeons, cursed artifacts, living villages and new dimensions that all feed into one progression.

**Current state: version 1.10.1.** All nine stages of the [roadmap](#roadmap) are done.

## Features

### Races

The first time you join a world, a menu asks what you are. You cannot move, and nothing can hurt you, until you have decided. All races are open from the start. The choice is permanent, and only an administrator can change it. Players who already have a world get the menu once and keep everything they had.

| Race | Rarity | Strengths | Weaknesses | Evolves into |
| --- | --- | --- | --- | --- |
| Human | Common | Balanced stats, more experience, lower prices in villages | No talent that stands out | High Human, Ascended Human |
| Elf | Uncommon | High Precision and Agility, critical hits, strong in forests | Little health, fragile bones | High Elf, Spirit Elf |
| Dark Elf | Rare | Quick blades, sight in the dark, deadly in shadows | Weak in sunlight, little health | Shade Elf, Eclipse Elf |
| Dwarf | Gold | High Vitality, fast mining, hard to push | Slow on foot | Runic Dwarf, Forge Ancestor |
| Orc | Uncommon | High Strength and Vitality, stronger the more they are hurt | Very low Wisdom, weak to magic | High Orc, Orc Warlord |
| Goblin | Common | Very high Luck, better loot, grows the most of all races | Starts out weak | Hobgoblin, Goblin Lord, Goblin King |
| Beastfolk | Rare | Turns into an animal for a while: faster and much stronger | Runs out of stamina, low Wisdom, afraid of fire | Beast Warrior, Primal Beast Lord |
| Undead | Rare | Hard to kill, never drowns, heals at night | Burns in sunlight without a helmet, slow | Wight, Lich Lord |
| Slime | Fortune | Lots of health, never hurt by falls, wears enemies down | Weak blows, dries out in the heat | Greater Slime, Slime Sovereign |
| Spirit | Epic | Very high Wisdom: short cooldowns and strong magic | Fragile, weak in close combat | Greater Spirit, Primordial Spirit |
| Vampire | Epic | Heals by fighting, much stronger at night | Burns in sunlight without a helmet | Noble Vampire, Vampire Lord |
| Tiefling | Cursed | Short cooldowns, sets things on fire, stronger when hurt | Bad luck, slowed by water | Infernal Tiefling, Hellborn Regent |
| Demon | Legendary | High Strength, cannot burn, at home in the Nether | Weakened by water, bad luck | Greater Demon, Demon Lord |
| Angel | Legendary | Heals and protects friends, strong against the undead, later glides | Weak deep underground | Archangel, Seraph |
| Dragonborn | Mythic | Wings, scales and dragon breath, strong against bosses | Depends on the element | Draconic Guardian, Dragon Sovereign |

- Every race has **racial stats** on top of the points you spend, passive abilities, at least one weakness, and three active abilities on **X**, **C** and **U**, with six more to learn in its [power tree](#power-trees). Abilities unlock with your character level and your form. There is no separate level for races.
- Racial abilities use **stamina**, shown above the food bar, and have short cooldowns. Players start with 100. Each level adds 1, each evolution 25, and each point in the Stamina stat 5. Stamina comes back a moment after an ability was used, faster for those who have much. Those who run out are exhausted until they have 30% again.
- Races get along with certain things: an armor set makes racial abilities ready 20% sooner, an artifact is only half as cruel, and in one realm you deal 10% more damage. Villagers charge some races more, and others less.
- Everyone can see what you are: horns, ears, tails, halos, beards, crowns and wings. Your skin itself stays as it is. Demons, angels and dragonborn have wings from the start, vampires and tieflings grow them when they evolve.  Some races are a little smaller or bigger.
- **Wings can fly.** Double-tap jump to take off. It works like flying in creative mode, but not inside dungeons. Servers can allow it there, turn it off, or let wings tire (`flightInDungeons`, `flight` and `tiringWings`).
- To also see skin colors, set `skinColors` to `true` in the client settings.

The **Race** tab of the character screen (**K**) shows all of it, and what your next evolution needs: a level, dungeons or bosses, materials, sometimes quests or reputation, and your **race trial**. The trial is different for each race. When everything is green, press **Evolve**. Evolving makes your stats and passive abilities stronger, your weaknesses milder, and unlocks a new ability.

Dragonborn also choose an **element**, once:

| Element | Strengths | Weaknesses | Abilities (levels 1, 15 and 35) |
| --- | --- | --- | --- |
| Fire | The most damage, sets everything on fire, stronger while burning | Weaker when wet, cold hurts more | Dragon Breath, Wing Buffet, Sovereign Roar |
| Ice | The toughest, slows and freezes enemies, cannot freeze | Fire hurts more, slow, weaker in deserts and the Nether | Frost Breath, Glacial Ward, Absolute Zero |
| Lightning | The fastest, hits many enemies at once, more critical hits | Less health, armor protects less when wet, explosions hurt more | Arc Breath, Thunder Dash, Storm Sovereign |

The three breaths go on for as long as X is held and there is stamina left:

- **Dragon Breath** burns everything in front of the player.
- **Frost Breath** freezes enemies through in about two seconds. Then they cannot move or attack for 12 seconds, and the cold keeps hurting them. Bosses and players are only slowed, and mobs that cannot freeze are only hurt by the breath itself.
- **Arc Breath** stuns the enemy the player looks at and jumps to up to four more.

Beastfolk choose an **animal**, once, and turn into it:

| Animal | Strengths | Weakness | Move (level 5) |
| --- | --- | --- | --- |
| Wolf | Good at everything, stronger at night | Weaker in bright sunlight | Feral Howl |
| Bear | Most health, hardest blows, hard to push | Slowest, attacks slower | Bear Slam |
| Tiger | Most critical hits | Armor protects less | Pounce |
| Fox | Fastest, better loot | Weaker blows, falls and explosions hurt more | Fox Trick |

- **Half Beast** (X) turns hands and feet into paws: faster, and more damage.
- **Were Form** (C) needs the first evolution. It turns the whole player into a were-beast, stronger still.
- Both forms and the move (U) use stamina. Press the key again to change back. Stamina only returns in the normal form.

Each race also has two quests that nobody else is offered. The second one needs an evolution.

| Item | Recipe |
| --- | --- |
| Wild Essence | 4 leather in the corners, 4 bones on the sides, an amethyst shard in the middle |
| Fey Essence | 4 glow berries in the corners, 4 honeycombs on the sides, an amethyst shard in the middle |
| Flame Essence | 4 blaze powder in the corners, 4 magma cream on the sides, an amethyst shard in the middle |
| Light Essence | 4 gold ingots in the corners, 4 glowstone dust on the sides, an amethyst shard in the middle |
| Night Essence | 4 ender pearls in the corners, 4 ink sacs on the sides, an amethyst shard in the middle |
| Ascension Core | Top row: Wild, Fey and Light Essence. Middle row: diamond, Cursed Heart, diamond. Bottom row: Flame Essence, netherite ingot, Night Essence |

Essences also lie in chests, most of all in dungeons, and rarely drop from monsters. Rulers of the realms can drop an Ascension Core.

### Armor sets

| Set | Unlocked by defeating | Full set bonus | Ability |
| --- | --- | --- | --- |
| Runesteel | Always available | +2 hearts, much harder to knock back | **Rune Ward:** extra hearts and less damage for 10 seconds |
| Emberforged | A Blaze | Immune to fire, melee attackers catch fire | **Flame Nova:** burns enemies around you and throws them back |
| Stormcaller | A Breeze | +15% speed, no fall or lightning damage | **Thunderstrike:** lightning where you are looking |
| Tidewarden | An Elder Guardian | Breathe, swim fast and mine freely underwater | **Tidal Surge:** heals you and nearby players, pushes enemies away |
| Voidwalker | The Ender Dragon | Night vision, 25% chance to phase through projectiles | **Void Step:** teleport in the direction you are looking |
| Gloamweaver | The Rootfather | +2 hearts, immune to poison, slowly heals you while nobody hurts you | **Overgrowth:** heals you and your allies, vines hold enemies nearby |
| Skybreaker | The Tempest Herald | +35% jump strength, +12% speed, no fall or lightning damage | **Skyfall:** leap up and come down like a hammer |
| Umbral Sovereign | The Unmade | +4 hearts, +12% attack damage, immune to darkness, 12% chance to avoid an attack | **Eclipse:** weakens enemies nearby and makes you stronger |

Wear all four pieces and press **V** to use the ability. The icon next to the hotbar shows when it is ready. The key can be changed under Options, Controls.

### Armor Bench

- **Craft** a whole set at once. Scroll the list on the left to see all sets. The materials are taken from your inventory.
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

### Rarities

Weapons, tools and armor get a rarity when you craft, buy or find them. This includes Minecraft's own gear. Better rarities roll more and stronger affixes, and each one has a trait of its own.

| Rarity | Found | Crafted | Trait |
| --- | --- | --- | --- |
| Common | 34% | 45% | 25% more durability |
| Uncommon | 30% | 32% | 10% more experience from mobs |
| Rare | 19% | 15% | 5% critical hit chance |
| Epic | 9% | 5% | Heals half a heart on kill |
| Legendary | 3.5% | 1.2% | Never breaks |
| Mythic | 0.8% | 0.15% | Stays with you when you die |
| Cursed | 2% | 1% | Very strong, but you take more damage and it always has a curse |
| Fortune | 1% | 0.4% | 10% chance to double what mobs drop |
| Gold | 1% | 0.4% | Kills and mined stone can give gold nuggets |

Chances are rounded. Luck and "chance to find better gear" shift them toward better rarities.

There are 50 affixes: attributes, stats, bonuses for certain situations, perks, special effects, curses and abilities. Hold Shift over an item to see how good its rolls are. If a weapon or tool has an ability, hold it and press **R**.

### Loot

- About a third of all loot chests hold an extra piece of gear.
- Monsters killed by a player have a 3% chance to drop gear.
- The Wither, Wardens and Elder Guardians always drop gear that is Epic or better.
- Rare and better gear shines in its color on the ground.
- The **Rune of Fate** gives gear a new random rarity, Uncommon or better. Pick it up in your inventory and right-click the gear. Craft it from 4 amethyst shards, 4 runesteel ingots and a diamond.

Gear you made before version 0.3.0 has no rarity. Use a Rune of Fate on it.

### Power trees

Every race has a **power tree** in the Race tab of the character screen (**K**, then **Power Tree**). Every level gives one **race point** for it, up to level 150, where the whole tree can be learned. Each tree has six new powers, passive abilities, and upgrades that make powers stronger, cheaper and faster. Dragonborn have a tree for each element.

| Race | Level 5 | Level 20 | Level 45 | Level 45 | Level 80 | Level 130 |
|---|---|---|---|---|---|---|
| Human | Valiant Charge | Banner of Hope | Hundred Blades | Iron Will | Verdict of Heroes | Legend of Mankind |
| Elf | Thorn Snare | Starfall Arrow | Leaf Storm | Gift of the Grove | Silver Hunt | Wrath of the Elder Wood |
| Dark Elf | Shadow Bolt | Web of Night | Umbral Blades | Living Shadow | Spider Queen's Kiss | Eternal Eclipse |
| Dwarf | Hammer Throw | Rune of Warding | Magma Vein | Mountain Drop | Runic Cannon | Heart of the Mountain |
| Orc | Skull Toss | Savage Leap | Orcish Whirlwind | Feast of Battle | Earth Shaker | Avatar of War |
| Goblin | Rusty Knives | Stink Bomb | Rocket Boots | Junk Armor | Bomb Party | The Big One |
| Beastfolk | Rending Claws | Call of the Pack | Primal Rush | Lick Your Wounds | Apex Predator | Spirit of the Wild |
| Undead | Bone Spear | Soul Harvest | Plague Cloud | Death March | Army of Bones | Reaper's Feast |
| Slime | Goo Wave | Sticky Trap | Bouncy Castle | Regrow | Acid Rain | Gelatinous Titan |
| Vampire | Blood Lance | Swarm of Bats | Mesmerize | Mist Walk | Blood Moon | Lord of Crimson |
| Tiefling | Cinder Whip | Hex of Misfortune | Burning Halo | Silver Tongue | Soul Pact | Gates of the Abyss |
| Demon | Brimstone Bolt | Dreadful Presence | Magma Eruption | Pact of Ruin | Hellstorm | Apocalypse |
| Angel | Holy Lance | Sanctuary | Radiant Burst | Guardian Angel | Choir of Blades | Final Dawn |
| Spirit | Wisp Swarm | Tidal Pulse | Gale Prison | Mend the Weave | Ley Line | Soul of the World |
| Fire Dragonborn | Fire Bomb | Ember Dive | Cinder Storm | Molten Scales | Sea of Flames | Dragonfall |
| Ice Dragonborn | Ice Spikes | Frost Nova | Blizzard | Glacier Rush | Frozen Comet | Endless Winter |
| Lightning Dragonborn | Forked Bolt | Static Field | Thunderclap | Storm Rider | Skyfall Spear | Wrath of the Tempest |

There are five keys for powers: **X**, **C**, **U**, **Y** and **I**. New powers go on a free key by themselves. To change that, click a power you have and then a key at the bottom, or point at the power and press the key.

### Levels and stats

Press **K** to open the character screen. You start at level 1 and can reach level 150. Each level needs more XP than the one before. XP comes from:

- killing monsters, more for tougher ones
- defeating bosses, with a large bonus the first time. Players nearby share the credit
- mining ores without Silk Touch
- advancements, fishing and breeding animals

Every level gives 2 stat points and 1 race point, and up to level 50 also 1 skill point. A stat can have up to 50 points. Defeating each kind of boss for the first time gives another skill point.

| Stat | Per point, up to 50 |
| --- | --- |
| Strength | +1% melee damage |
| Precision | +1% ranged damage, +0.3% critical hit chance |
| Vitality | +0.5 health |
| Stamina | +5 stamina, which also comes back faster |
| Agility | +0.4% movement speed |
| Wisdom | 1% shorter ability cooldowns, +1% progression XP |
| Luck | +0.1 luck |

Levels 5, 10, 20, 30, 40, 50, 75, 100, 125 and 150 come with a reward. When you die, a quarter of the XP of your current level stays with your soul. You never lose a level. Taking back all points costs 5 of Minecraft's experience levels.

### Skill trees

There are four trees with seven skills each. Every tree has two abilities. Click a learned ability to put it on the **G** key.

| Tree | About | Abilities |
| --- | --- | --- |
| Warrior | Melee damage and toughness | Ground Slam, Warlord's Fury |
| Ranger | Bows and speed | Arrow Volley, Shadow Cloak |
| Arcanist | Stronger abilities, more often | Restoration, Arcane Storm |
| Delver | Mining and treasure | Ore Sense, Excavate |

### Falling and coming back

Players who would have died fall down instead. They can only crawl, nothing can hurt them, and they have 45 seconds (12 without anyone near).

- **Friends** hold right-click on them for 5 seconds to help them up. Getting hurt interrupts that.
- **Alone,** press **R** to use a resurrection item, wait for the gift of your race, or hold **jump** to give up.
- **In dungeons** the group only loses a life if nobody helps in time.
- **After death** your soul stays where you died, with your items, your experience and a quarter of the XP of your current level. Touch it to get everything back. Nobody else can take it, and it never disappears.
- `/kill` and the void kill right away.

Every race has a gift that works once every 10 minutes:

| Race | Gift | What it does |
| --- | --- | --- |
| Human | Determination | You last twice as long while you are down. When your time runs out, you get up anyway. |
| Elf | Nature's Call | Plants, trees or bare earth close to you bring you back after 8 seconds. |
| Dark Elf | Shadow Rebirth | In the dark, the shadows bring you back after 8 seconds, unseen. |
| Dwarf | Heart of Stone | On stone you get up again after 8 seconds, tougher than before. |
| Orc | Too Angry to Die | You do not fall for 10 seconds. Kill something in that time, and you do not fall at all. |
| Goblin | Play Dead | You were only pretending. After 4 seconds you slip away, unseen and fast. |
| Beastfolk | Survival Instinct | If no enemy is close for 8 seconds, you lick your wounds and get up. |
| Undead | Reassemble | Your bones put themselves back together after 6 seconds. |
| Slime | Surviving Core | Your core can still hop around at full speed. After 10 seconds you have grown back. |
| Spirit | Ghost Walk | You do not fall. You fly around as a ghost for 10 seconds and then take your body back. |
| Vampire | Call of Blood | You get up as soon as something dies close to you. At night you also get up by yourself after 10 seconds. |
| Tiefling | Devil's Bargain | After 3 seconds someone below offers you your life back, for 3 experience levels. |
| Demon | Infernal Ritual | In the Nether, or next to fire, lava or magma, you rise in flames after 6 seconds. |
| Angel | Celestial Return | Under the open sky, the light brings you back after 6 seconds and heals your friends. |
| Dragonborn | Elemental Energy | For 60 stamina, your element bursts out of you after 8 seconds and brings you back. |

| Item | Use |
| --- | --- |
| Soul Fragment | Charges a Resurrection Shrine. The undead sometimes drop it |
| Lesser Resurrection Scroll | Use it on a player who is down: up at once, with 25% health |
| Resurrection Scroll | Use it on a player who is down, or on the soul of one who died: back with 60% health |
| Spirit Crystal | Calls your last lost soul back to you, from anywhere |
| Phoenix Feather | Press R while you are down, or use it on a friend: up in flames, with 60% health |
| Eternal Soulstone | Like a scroll, also for yourself with R, always with full health. Never used up, but needs 15 minutes |
| Divine Resurrection Totem | Brings back everyone within 32 blocks, the fallen and the dead, with full health |
| Soulkeeper's Lantern | Hold it to find your soul. Use it to go there as a ghost, or on the soul of a friend to send it home |

A **Resurrection Shrine** binds you with a right-click of your empty hand. Feed it Soul Fragments, up to four charges. If you die, it takes one charge to bring you back there, and another to call your soul. For the **Rite of Return**, put soul lanterns or soul campfires two blocks away at all four corners, fill the shrine and use an Eternal Soulstone on it at night: everyone online gets their souls back, the dead rise, and those who stand there survive their next death.

### Weapon mastery

There are 13 kinds of weapons, each with 50 levels of its own. Hits, kills, blocks, bosses and dungeons give mastery XP for what you hold. Every level adds damage, attack speed and critical hits. The Weapon Mastery tab of the character screen (**K**) shows everything, and challenges for more XP.

| Level | Reward |
| --- | --- |
| 10 | Combination: happens on every 4th full strike |
| 15, 30 | A passive bonus |
| 20 | Technique: press **Left Alt** |
| 35 | Sneak strike: a full strike while you sneak |
| 40 | Finisher: ends enemies below 20% health, bosses below 6% |
| 50 | Legendary technique: sneak and press **Left Alt** |

| Weapon | Combination | Technique | Sneak strike | Finisher | Legendary |
| --- | --- | --- | --- | --- | --- |
| Greatswords | Shockwave | Earthsplitter | Pommel Strike | Executioner | Worldcleaver |
| Great Axes | Rending Arc | Skullsplitter | Haft Shove | Butcher | Red Harvest |
| Hammers | Quake | Meteor Hammer | Bone Breaker | Flatten | Hammer of the Old Gods |
| Spears | Skewer | Dragoon Leap | Keep Away | Impale | Rain of a Hundred Spears |
| Scythes | Reap | Soul Tide | Hamstring | Harvest | Death's Embrace |
| Staves | Arcane Burst | Arcane Orb | Mana Leech | Unravel | Archmage's Storm |
| Daggers | Venom Flurry | Shadowstep | Backstab | Vanishing Act | Dance of Shadows |
| Bows | Splinter Shot | Piercing Gale | Pinning Shot | Heartseeker | Starfall Volley |
| Crossbows | Explosive Bolt | Scatter Shot | Smoke Bolt | Chain Reaction | Siege Engine |
| Shields | Payback | Shield Charge | Stone Stance | Shield Slam | Bulwark of Ages |
| Swords | Crossing Cuts | Blade Dance | Low Sweep | Swift End | Thousand Cuts |
| Axes | Cleave | Axe Storm | Hook | Timber | Berserk |
| Fists | Iron Palm | Hundred Fists | Rising Fist | Knockout | Fist of the Giant |

Weapons of bosses make techniques stronger, primordial items even more. There are also greatswords, great axes, hammers, scythes, staves and daggers of runesteel, zephyrite and umbrite.

### Level requirements

Strong gear needs a level before its powers work. Below that level its affixes and abilities are asleep, but you can still use it as a normal item.

| Level | Gear | Set bonus and ability |
| --- | --- | --- |
| 5 | Rare | |
| 10 | | Emberforged |
| 12 | Epic, Fortune, Gold | Stormcaller |
| 14 | | Tidewarden |
| 16 | Cursed | |
| 20 | Legendary | Gloamweaver |
| 25 | | Voidwalker |
| 30 | Mythic | Skybreaker |
| 40 | | Umbral Sovereign |

### Dungeons

Craft a **Dungeon Gate**, place it anywhere and right-click it. Pick a dungeon and a difficulty, and it opens for one key. Every dungeon is built fresh and never looks the same twice.

| Dungeon | Level | Boss | Its weapon |
| --- | --- | --- | --- |
| Forgotten Crypt | 1 | Gravelord | Gravebreaker |
| Ember Foundry | 10 | Cinderforge Colossus | Cindermaul |
| Hollow Sanctum | 20 | Hollow Archmage | Hollow Scepter |

| Difficulty | Extra levels | Lives | Key |
| --- | --- | --- | --- |
| Normal | 0 | 5 | Rusted Key |
| Heroic | 12, and a win on Normal | 4 | Runed Key |
| Nightmare | 25, and a win on Heroic | 3 | Nightmare Key |

- **Fights** close the doors until everything is defeated. Each one breaks a seal, and the boss room opens once all are broken.
- An **elite** enemy carries the key to the locked treasure room.
- **Traps:** spikes, flame vents and dart launchers. **Puzzles:** three kinds, each guarding a chest.
- **Secret rooms** hide behind cracked walls. Break them.
- If you fall, you start over at the entrance and the group loses a life. You keep your items. With no lives left, everyone is thrown out.
- **Playing together:** friends use the same gate to join. During a fight, they can right-click a closed door to get in. Enemies get tougher with more players, and everyone gets their own reward.
- To leave, step into the purple rift. The dungeon stays open for a while, so you can come back.
- A gate holds one dungeon at a time. Opening another one closes it, as long as nobody is inside. You can also give it up.

Keys drop from monsters and lie in chests all over the world. The bosses of Minecraft drop the better ones. You can also craft them.

| Item | Recipe |
| --- | --- |
| Dungeon Gate | Top row: polished deepslate, runesteel ingot, polished deepslate. Middle row: runesteel ingot, ender pearl, runesteel ingot. Bottom row: 3 polished deepslate |
| Rusted Key | Runesteel ingot, 2 iron ingots, bone |
| Runed Key | Rusted Key, rune plate, 2 diamonds |
| Nightmare Key | Runed Key, void essence, 2 netherite scrap |

Dungeons do not open on Peaceful.

### Cursed artifacts

Artifacts are strong, and each one has a price. Press **B** to open the artifact inventory: three slots for artifacts you wear, and a pouch for 12 more. The slots open at levels 5, 15 and 30. You keep all artifacts when you die.

| Artifact | Power | Ability | Curse |
| --- | --- | --- | --- |
| Crimson Chalice | 6% of damage dealt heals you | **Blood Offering:** a quarter of your health becomes an explosion | Half as much healing from everything else |
| Crown of Ash | +14% damage | **Ashen Shroud:** fire burns enemies close to you | Water and rain hurt you |
| Miser's Hand | More luck, better gear | **Golden Touch:** turns a weakened enemy into gold | -3 hearts |
| Titan's Fist | Armor, attack damage, harder to knock back | **Cataclysm:** throws enemies into the air | -15% speed |
| Eye of the Abyss | +10% critical hit chance, night vision | **Abyssal Gaze:** enemies in front of you freeze | -25% damage in daylight |
| Stormheart Idol | 20% chance to strike more enemies, +8% speed | **Storm Surge:** lightning jumps between enemies | -4 armor, +50% fall damage |
| Hourglass of Regret | 12% shorter cooldowns, +5% attack speed | **Rewind:** back to where you were 5 seconds ago, with that health | You get hungry all the time |
| Grave Lantern | Kills give souls, each +1% damage | **Release Souls:** hurts enemies and heals you | -20% damage without souls |

Use the abilities of the three slots with **Z**, **H** and **J**.

- Worn artifacts **level up** along with you, up to level 10. Every level makes them stronger.
- At levels 3, 6 and 9 a **Cursed Altar** can upgrade them. Each time you choose: **Empower** makes the power stronger, **Temper** makes the curse weaker.
- The altar can also break an artifact down into Cursed Shards.

| Item | Recipe |
| --- | --- |
| Cursed Altar | Top row: amethyst shard, Cursed Shard, amethyst shard. Middle row: 3 obsidian. Bottom row: obsidian in the middle |
| Whispering Compass | A compass in the middle, a Cursed Shard above it and another to its left, an ender pearl to its right |

### Primordial items

Seven items that hold the elements the world was made of. They stand above every other rarity, and each can be found in only one way. The Legends page of the journal has a riddle for each.

| Element | Item | Shape | Use | Sneak + use | R |
| --- | --- | --- | --- | --- | --- |
| Earth | Gorrath, Fist of the First Mountain | Hammer | Fangs of the Mountain | Mountain's Embrace | Worldbreaker |
| Fire | Ignaroth, the First Flame | Great sword | Eruption | Phoenix Rush | The First Star Falls |
| Water | Thalune, the Weeping Tide | Orb | Tidal Wave | Wellspring | Maelstrom |
| Wind | Sirrael, Breath of the Endless Sky | Wheel of blades | Sky Blades | Skyward | Heart of the Storm |
| Lightning | Voltrigan, the Shattered Bolt | Broken spear | Chain Lightning | Bolt Step | Heaven's Verdict |
| Dark | Noxumbra, the Eye That Never Closed | Scythe | Grasping Dark | Walk Unseen | Devouring Night |
| Light | Aurelith, the Last Dawn | Staff | Lance of Dawn | Aegis of Morning | The Last Dawn |

- The first power needs level 40, the second level 45 and the third level 50. Every 10 levels after that make them stronger.
- Every fourth full strike sets free a special attack. Three passive abilities work while the item is in either hand.
- Water beats Fire, Fire beats Wind, Wind beats Earth, Earth beats Lightning, and Lightning beats Water. Dark and Light beat each other. This also counts for mobs and for dragonborn.
- Each element is stronger in some places and weaker in others, such as Water in the rain and in the Nether.
- Dragonborn who hold their own element (ice belongs to Water) need 5 levels less, have more power, shorter cooldowns and a stronger breath, and get an effect nobody else has.
- An item belongs to whoever found it. It stays with them after death, comes back from the void and from thieves, and copies of it fall to dust. Every player can find each element once.

<details>
<summary>Spoilers: how to find them</summary>

- **Earth**: a vault without doors near the bottom of the Overworld, below a ring of seven mossy stones. Touch the altar, then repeat a song of 4 to 8 notes on the four singing stones, with a fight after each verse. One wrong note ends it.
- **Fire**: a 2% chance for everyone who beats the Ember Foundry on Nightmare.
- **Water**: a shrine on the ground of a deep ocean. At night under a full moon, touch the altar and defeat five waves without leaving the water.
- **Wind**: a shrine high above the islands of Skyreach. Touch the altar, steer by looking, and fly through 20 rings that get smaller and faster.
- **Lightning**: a rare event in thunderstorms under open sky. Stand in the marked circle seven times while lightning strikes it.
- **Dark**: a rare event in the Umbral Expanse, for players who are alone and without light. Defeat your own shadow. It cannot be hurt in torchlight.
- **Light**: defeat every boss, including those of Minecraft. Then use a Nether Star on a beacon at height 180 or more at midnight, and protect the beacon until dawn.

Who fails has to wait 20 minutes. `/locate structure relicbound:mountain_vault`, `relicbound:drowned_shrine` and `relicbound:sky_shrine` find the hidden places.

</details>

### Cursed shrines

Shrines stand in forests, plains, deserts and other land biomes, but only in parts of the world that were generated after you installed version 0.6.0. Use a **Whispering Compass** to find the nearest one. A ladder leads to a hidden chamber with two chests and an altar.

Right-click the monolith with 3 Cursed Shards to wake its boss. The boss gets tougher with your level and with more players. It goes back to sleep if everyone leaves.

| Boss | Guards |
| --- | --- |
| Bloodthorn Tyrant | Crimson Chalice, Crown of Ash, Miser's Hand, Titan's Fist |
| Abyssal Watcher | Eye of the Abyss, Stormheart Idol, Hourglass of Regret, Grave Lantern |

Every player who was there gets an artifact, a Cursed Heart, shards and gear. The monolith can be used again after 40 minutes, counted while the area is loaded. Monoliths do not work on Peaceful.

Cursed Shards also drop from monsters and lie in chests. A few chests in rare places, such as ancient cities, end cities and dungeon treasure rooms, can hold an artifact.

### Living villages

Every village of Minecraft becomes a living village when you come close to it, also in worlds you already have. It gets a name, a steward and a merchant. Right-click people to talk to them.

You can also start your own: place a bell and use a **Settlement Charter** on it. Another village must be at least 160 blocks away.

Villages gain prosperity from quests, trades, donations and won fights. With each level they put up buildings, block by block, and new people move in. They only build on natural ground and never touch what players have built. If there is no open space, they cut down wild trees.

| Level | Prosperity | New buildings | New people |
| --- | --- | --- | --- |
| 1 | 0 | | Steward, Merchant |
| 2 | 80 | Market Stall, Smithy | Blacksmith |
| 3 | 240 | Cottage, Watchtower | Farmer, Hunter, Guard |
| 4 | 500 | Archive, Barracks | Sage, 2 Guards |
| 5 | 900 | Monument | |

People work during the day, meet at the bell around noon and go home at night. Guards and hunters fight monsters. If someone dies, someone new moves in later.

### Quests

Press **N** to open the journal. It shows your quests, and every village you visited.

- There are 87 quests, 30 of them for one race each: defeat monsters, bring items, conquer dungeons or deliver parcels. The offers change every day.
- Five people have a story of three quests with a gold frame. Each ends with a unique reward. The sage has a second story that leads through the realms.
- You can have five quests at once. All of them are listed at the right edge of the screen, with the tracked one on top. In dungeons only a dungeon quest is shown.
- Friends nearby share the progress when monsters are defeated.

| Unique reward | From | What it does |
| --- | --- | --- |
| Homeward Bell | Steward | Takes you to the last village you visited |
| Lucky Coin | Merchant | NPC shops are 10% cheaper while you carry it |
| Honing Stone | Blacksmith | Improves the affixes of a piece of gear, never makes them worse |
| Hunter's Horn | Hunter | Reveals monsters nearby, gives everyone around strength and speed |
| Scroll of Insight | Sage | Half a level of progression XP, at most 2000 |

### Reputation and shops

Each village remembers what you did. Quests, trades, donations, defending it and a daily chat raise your reputation. How people like to be answered depends on their personality. Hurting people lowers it.

| Standing | From | Shop prices |
| --- | --- | --- |
| Hostile | | Nobody talks to you, and guards attack |
| Wary | -60 | 15% higher |
| Neutral | -10 | Normal |
| Friendly | 40 | 5% lower |
| Honored | 140 | 12% lower |
| Exalted | 320 | 20% lower |

Shops use emeralds and get new stock every day. Bigger villages sell better things.

### World events

- **Attack:** monsters come in three waves. Defend the village for emeralds, a dungeon key and reputation. Only from village level 2, and not on Peaceful.
- **Festival:** fireworks, and everything is 20% cheaper.
- **Fallen star:** a column of light shows where it landed. Monsters guard the loot.
- **Traveling merchants** visit you every few days, wherever you are, and stay for one day.

| Item | Recipe |
| --- | --- |
| Settlement Charter | 2 paper, ink sac, block of emerald, runesteel ingot |

### Realms

Three other worlds, each harder than the one before. Build an upright frame of **Rift Stone** with an opening of at least 2 by 3 blocks. The corners can be left out. Then use a sigil on the frame. Sigils are not used up.

| Realm | Needs | What is there | Metal |
| --- | --- | --- | --- |
| Gloamwild | Level 15, the Gravelord | Giant glowing mushrooms under an endless evening | Verdite |
| Skyreach | Level 25, the Rootfather | Islands above the clouds. Fall off, and you fall out of the sky of the Overworld | Zephyrite |
| Umbral Expanse | Level 35, the Tempest Herald | Dark plateaus, crystals and chasms | Umbrite |

- Each portal has its own portal on the other side. If you lose the way back, use the sigil in the realm to open another.
- You need a diamond pickaxe or better for the metals and for Rift Stone.
- There is no night in the realms. Monsters come at any time, but they keep away from light you put up. Beds only set your spawn point.
- Ruins hold a chest and a spawner. Arenas hold two chests and the monolith of the realm's ruler. A Whispering Compass finds arenas.

| Realm | Creatures |
| --- | --- |
| Gloamwild | Mosshorn (peaceful, follows and breeds with Glimmerbloom), Gloamstalker, Sporeling |
| Skyreach | Skyray (peaceful), Gale Sprite, Stormguard |
| Umbral Expanse | Umbral Husk, Void Maw, Riftwalker |

| Ruler | Wakes for | Drops | Weapon |
| --- | --- | --- | --- |
| Rootfather | Elder Seed | Wildheart | Rootreaver: **Root Snare** |
| Tempest Herald | Storm Idol | Tempest Core | Tempest Pike: **Gale Dash** |
| The Unmade | Void Effigy | Unmade Fragment | Worldsunder: **Void Rend** |

Rulers get tougher with your level and with more players, and everyone who was there gets loot of their own. A monolith can be used again after 10 minutes.

| Item | Recipe |
| --- | --- |
| Rift Stone (4) | 4 obsidian in the corners, 4 amethyst shards on the sides, a runesteel ingot in the middle |
| Gloam Sigil | 4 amethyst shards in the corners, 4 glow berries on the sides, a rune plate in the middle |
| Sky Sigil | 4 feathers in the corners, 4 verdite ingots on the sides, a Wildheart in the middle |
| Umbral Sigil | 4 ender pearls in the corners, 4 zephyrite ingots on the sides, a Tempest Core in the middle |
| Elder Seed | 4 Gloam Spores in the corners, 4 raw verdite on the sides, a Glimmerbloom in the middle |
| Storm Idol | 4 Gale Feathers in the corners, 4 raw zephyrite on the sides, a lightning rod in the middle |
| Void Effigy | 4 Umbral Dust in the corners, 4 raw umbrite on the sides, an eye of ender in the middle |

### After the last boss

- **Paragon levels:** after level 150, XP gives Paragon levels, up to 100. Each adds 0.1 hearts and 0.3% attack damage, and every fifth a skill point.
- **Echoes:** once you have beaten The Unmade, sneak and right-click a ruler's monolith with empty hands. It costs the usual offering and wakes an echo: a stronger version with extra loot. There are ten tiers per ruler, and each win opens the next.

### Settings

- `config/relicbound-common.toml`: startup log message.
- `serverconfig/relicbound-server.toml` in the world folder: whether sets must be unlocked, ability cooldowns, whether abilities can hurt other players, peaceful mobs, villagers and pets, the chance of every rarity, how often extra gear drops, how fast players level up, whether gear needs levels, the price of a point reset, whether dungeons need levels, how many can be open, how long they stay open while empty, how often keys drop, how often artifacts and shards are found, how fast artifacts level up, the price and recovery time of monoliths, whether villages are detected, build and have events, how fast they grow and build, how often events and merchants come, shop prices, how many quests a player can have, whether realms have requirements, how many monsters live there, how soon rulers recover, whether there are Paragon levels, whether players must choose a race, how strong racial bonuses and weaknesses are, whether races differ in size, how much stamina abilities cost, how fast forms and breath use it up, how fast it returns, whether wings can fly, also in dungeons, and whether they tire, and which races are turned off, open to everyone or only unlocked by administrators.
- In the same file, `primordials` sets whether primordial items can be found, the level they need, whether they are bound to their finder, whether each exists only once in the world, how strong they are, how much they hurt players, how long to wait after a failed trial, and the chances of Fire, Lightning and Dark
- `resurrection` sets whether players fall down first, how long they last, how long helping takes and what interrupts it, the gifts of races, and what souls keep. `mastery` turns weapon mastery off or changes how fast it grows.
- `config/relicbound-client.toml`: drop beams, drop sound, slot markers, the level bar, the dungeon info, the quest tracker, whether it lists all quests, particles of primordial items, whether horns, wings and the like are visible, and whether races change the color of the skin.

`/relicbound info` shows the mod version and how much content is loaded. Operators also have:

- `/relicbound rarity <name>` rerolls the item they are holding
- `/relicbound level <1-150>` and `/relicbound xp <amount>` change their own level
- `/relicbound paragon <0-100>` changes their Paragon level
- `/relicbound realm <gloamwild|skyreach|umbral_expanse>` takes them to a realm
- `/relicbound reset` starts their progress over
- `/relicbound race get|requirements|evolve|reset_evolution|reset|menu [player]` shows a player's race or what they still need, takes them to the next form, takes them back to the first, lets them choose again, or opens the menu for someone who has no race
- `/relicbound race element <player> <element>` changes the element of a dragonborn or the animal of a beastfolk and keeps their evolution. `/relicbound race set <player> dragonborn <element>` works too
- `/relicbound primordial give <player> <element>` gives a primordial item and replaces a lost one, `/relicbound primordial trial <element>` starts a trial at once, and `/relicbound primordial reset <player>` forgets what a player has found
- `/relicbound race set <player> <race>` changes a player's race, and `/relicbound race unlock <player> <race>` lets them choose one that is locked in the settings
- `/relicbound artifact <1-10>` changes the level of the artifact they are holding
- `/relicbound village level <1-5>`, `/relicbound village build` and `/relicbound village reputation <points>` change the village they are in
- `/relicbound village event <raid|festival|fallen_star>` starts an event there, and `/relicbound merchant` calls a traveling merchant
- `/relicbound soul down|revive|recall|list|ward [player]` brings a player down, helps them up, calls their souls, lists them, or protects them from their next death
- `/relicbound mastery <player> <weapon|all> <level>` changes how well a player handles weapons
- `/relicbound quests reset` starts their quests over
- `/relicbound dungeons close` closes all open dungeons and sends everyone home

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
│   ├── ability/              Abilities of held items, cooldowns
│   ├── affix/                Random stats, perks and effects
│   ├── armor/                Armor sets, upgrades, unlocks, set bonuses
│   │   └── ability/          Armor abilities
│   ├── artifact/             Cursed artifacts, their levels and the pouch
│   │   └── ability/          Artifact abilities
│   ├── block/                Blocks
│   ├── boss/                 Bosses and their attacks
│   ├── client/               Rendering, screens and keys, never loaded on servers
│   ├── command/              /relicbound command
│   ├── config/               Settings
│   ├── dungeon/              Maps, rooms, puzzles, fights and keys
│   ├── entity/               Armor display, mobs, magic bolts
│   ├── item/                 Items and creative tab
│   ├── loot/                 Rarity rolls and gear drops
│   ├── mastery/              Weapon mastery, techniques and challenges
│   ├── menu/                 Server side of the screens
│   ├── network/              Packets
│   ├── npc/                  People, conversations and shops
│   ├── particle/             Particles
│   ├── primordial/           The seven primordial items, their powers and who owns them
│   │   └── trial/            The trials to earn them
│   ├── progression/          Levels, XP, stats, bosses and saving
│   ├── quest/                Quests and the quest log
│   ├── race/                 Races, evolution, traits and requirements
│   │   └── ability/          Racial abilities
│   ├── rarity/               Rarity tiers and their traits
│   ├── realm/                Realms, portals, echoes
│   │   └── feature/          Giant mushrooms, clouds, crystals
│   ├── skill/                Skill trees
│   │   └── ability/          Skill abilities
│   ├── soul/                 Falling, reviving, souls and shrines
│   ├── sound/                Sounds
│   ├── util/                 Shared helpers
│   ├── village/              Growing villages, buildings, reputation and events
│   └── worldgen/             Structures in the world
├── src/main/resources/
│   ├── META-INF/mods.toml    Mod details read by Forge
│   ├── assets/relicbound/    Textures, models, sounds, names
│   └── data/                 Recipes, loot tables, tags, quests, races, dimensions, biomes, structures
├── build.bat
└── upload.bat
```

## Roadmap

- [x] **Stage 1:** project setup, build and upload scripts, first items and block
- [x] **Stage 2:** armor crafting bench, armor sets, placeable armor boxes and display stands
- [x] **Stage 3:** nine rarity tiers, random item stats, tooltips, loot generation
- [x] **Stage 4:** player levels, stats, skill trees and abilities
- [x] **Stage 5:** dungeons, keys, traps, bosses and rewards
- [x] **Stage 6:** cursed artifacts with abilities, drawbacks and upgrades
- [x] **Stage 7:** NPCs, quests, shops, reputation and growing villages
- [x] **Stage 8:** dimensions, biomes, mobs, structures and endgame bosses
- [x] **Stage 9:** races with abilities, evolution and quests of their own

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

[MIT](LICENSE). The Gradle wrapper files are licensed under Apache 2.0.

Relicbound is not an official Minecraft product and is not approved by or associated with Mojang or Microsoft.
