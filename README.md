# Harder Mobs

Fabric mod for Minecraft Java 26.4.1 that keeps the overworld and the Nether dangerous after you have geared up. Vanilla mobs spawn armed, armored, buffed and sometimes mounted or in hordes, and they get stronger as the world ages. Only vanilla items, effects, mobs and mounts are used, so the game still feels like vanilla.

Mobs **never drop the weapons or armor they spawned with**, so killing them does not flood your inventory with gear. Instead they drop some of the materials their armor was made of, and most hostile mobs drop a little more of their usual loot.

## Installing

- Requires Minecraft 26.4.1 (any 26.4.x release loads it), Fabric Loader 0.20.1 or newer, Fabric API and Java 25.
- Put the jar in the `mods` folder of the server, or of your game for singleplayer.
- Everything runs on the server. Players joining a server do not need the mod.

## The day counter

Mobs get stronger with the **day**: the highest overworld day the world has reached. It is saved with the world and never goes down, so `/time set` does not lower it. Most chances below rise linearly from their day-0 value to their full value on day 100 (configurable), written **A → B**.

## What changes

### Zombies and skeletons

Zombies, husks, drowned, zombie villagers and frostbite; skeletons, strays, bogged and parched. Zombified piglins and wither skeletons are under [Nether mobs](#nether-mobs).

- **30 health** instead of 20.
- **Armor:** every one wears a helmet: leather, copper, iron, gold, diamond or netherite (the rarest). A gold, diamond or netherite helmet marks an *elite* in a full matching set. The others get each further piece 50% → 90% of the time, in the helmet's material or one tier lower.
- **Weapons:** zombies, husks and zombie villagers hold a sword, axe or spear 35% → 85% of the time, in materials from stone up to netherite that get better with the day. Drowned and frostbite keep their vanilla weapons. Skeletons keep their bow. 25% → 75% also carry a sword or axe and switch to it when you get within 5 blocks. Others may shoot tipped arrows (poison, weakness, slowness or harming).
- **Enchantments:** each weapon and armor piece is enchanted 10% → 50% of the time (elites more often), at enchanting power 5 → 30.
- **Potion effects** (permanent): Speed, Strength, Resistance and Regeneration, each rolled separately, with a growing chance of level II. Their Regeneration really heals them, even though undead are normally immune to it.
- **Mounts:** 2% → 10% of zombies, husks, zombie villagers and skeletons spawn riding a zombie horse or skeleton horse.
- **Hordes:** a natural spawn has a 0% → 5% chance to lead a horde of 2–4 → 5–8 more mobs of its own type. Horde members only appear where that mob could spawn naturally, at least 24 blocks from players.
- **Behavior:** all of them can break wooden doors on Normal and Hard, except drowned. Skeletons hunt villagers the way zombies do.
- **Drops:** each armor piece they spawned with can drop its material (leather, copper, iron or gold ingot, diamond, netherite scrap), with a Looting bonus.

### Illagers

Pillagers, vindicators, evokers and ravagers, in patrols, outposts, mansions and raids.

- **Weapons:** crossbows and vindicator axes are enchanted 10% → 50% of the time and never drop. Illagers wear no armor, because their model can't show it.
- **Tipped arrows:** 5% → 30% of pillagers carry 64 tipped arrows (poison, weakness, slowness or harming) and shoot them until they run out.
- **Evokers** summon 3 vexes per spell on day 0 and 3–5 (4 on average) at full strength.
- **Potion effects** (permanent): Speed and Resistance for all four, Strength for vindicators and ravagers, Regeneration for evokers.
- **Drops:** pillagers sometimes drop an emerald, vindicators more often, evokers 1–2 extra emeralds and ravagers 1–3 leather.

### Nether mobs

They are affected in any dimension, so zombified piglins from portals and zoglins in the overworld count too. Weapons and armor are enchanted 10% → 50% of the time and never drop. Each potion effect is rolled separately and is permanent.

| Mob | Changes |
|---|---|
| Piglin | More golden armor: each piece 10% → 32.5% of the time instead of vanilla's 10%. The armor drops gold ingots instead. Speed, Strength and Resistance. |
| Piglin brute | Speed, Strength and Resistance. Drops 1–2 gold ingots. |
| Zombified piglin | Speed, Strength and Resistance. Sometimes an extra gold nugget. A piglin that zombifies keeps what it had. |
| Hoglin, zoglin | Speed, Strength and Resistance. Hoglins drop extra leather. |
| Wither skeleton | Swords from stone up to netherite instead of always stone, from the same table as zombies' weapons. Speed, Strength and Resistance. Skulls drop about twice as often. |
| Blaze | Speed and Resistance. Sometimes an extra blaze rod. |
| Ghast | Resistance and Regeneration. Sometimes an extra ghast tear. |
| Magma cube | Speed and Resistance, kept when they split. Extra magma cream. |

### Other mobs

| Mob | Changes |
|---|---|
| Creeper | Can spawn charged (0.5% → 8%), Speed and Resistance. Drops extra gunpowder and sometimes TNT; charged creepers always drop TNT. |
| Spider, cave spider | 25% → 75% get one of Speed, Strength, Regeneration or Invisibility. Spider jockeys are 2% → 10% of spiders. Extra string and sometimes a cobweb. |
| Enderman | Speed, Strength and Resistance. Sometimes an extra ender pearl. |
| Witch | Harming, Poison and Slowness potions can be the strong version (0% → 50%). Speed and Resistance. Sometimes drops one of the potions witches drink. |
| Phantom | Can spawn larger (0% → 25%), and larger phantoms hit much harder. Strength and Resistance. Sometimes an extra membrane. |
| Slime | Speed and Resistance, kept when they split. The smallest slimes drop an extra slimeball. |
| Iron golem | Village golems get Regeneration, Resistance, Speed, Jump Boost and Strength. Player-built golems are unchanged. |
| Snow golem | Regeneration, Resistance, Speed and Jump Boost. |
| Bosses | The Wither, the Ender Dragon, the Warden and the Elder Guardian get Resistance I. |

### Everyone

- **Monster mob cap** rises from ×1.0 to ×1.5 with the day.
- **Random crits:** sword and axe hits, by players and by armed zombies and skeletons, have a 2% to 10% chance to deal 1.5× to 3× damage. The chance grows with the damage the attacker dealt in the last 60 seconds.
- **Villages:** 4 out of 5 new villages generate abandoned: no doors or torches, cobwebs, and zombie villagers instead of villagers. Villages that already exist are unchanged.

### Loot and enchantments

- **Village chests:** 40% of village chests hold an extra enchanted chainmail or iron armor piece, or an iron sword, axe or spear (enchanted at level 5 to 30, never cursed). Half hold 1–4 extra emeralds and 15% hold 1–2 diamonds. This includes abandoned villages and Ocean Depths' cities.
- **No beetroot seeds** in any chest. The other items in those chests become a little more common instead.
- **More enchantments combine:** Sharpness and Smite on swords, axes and spears (Bane of Arthropods still excludes both); all four Protection enchantments on one armor piece; Mending and Infinity on one bow. This works in anvils and enchanting tables, and in enchanted loot, trades and mob gear.
- Chest loot is rolled when a chest is first opened, so unopened chests in existing structures get these changes too.

## Which mobs are affected

Every newly spawned or newly loaded mob is processed once. That includes natural spawns, spawners, spawn eggs, `/summon`, structure mobs and mobs saved before the mod was installed. A converted mob (a zombie that becomes a drowned) keeps the gear it had. Items a mob picks up from the ground still drop as in vanilla, and so do raid and patrol captains' banners. Drowned keep their vanilla trident and nautilus shell drops, because they are the only source of tridents.

## Commands

Operators only (permission level 2).

- `/hardermobs day`: shows the day, the scaling progress and the current mob-cap multiplier.
- `/hardermobs day set <n>`: pins the day counter to day `n`, for testing.
- `/hardermobs day reset`: unpins it, so it follows the world clock again.
- `/hardermobs crits`: shows your recent sword and axe damage and your current crit chance.

## Configuration

`config/hardermobs.json`, created on first start:

| Setting | Default | Meaning |
|---|---|---|
| `maxScalingDay` | `100` | Day on which mobs reach full strength. |
| `monsterCapMultiplierAtMax` | `1.5` | Monster mob cap multiplier at full strength. |
| `enableMounts` | `true` | Zombie and skeleton horse mounts. |
| `enableHordes` | `true` | Hordes. |
| `enableRandomCrits` | `true` | Random crits. |

The abandoned-village rate lives in the mod's built-in data pack (`data/minecraft/worldgen/template_pool/village/*/town_centers.json`). A server data pack that overrides those files takes priority, so you can change or undo it without touching the mod.

## Using it with Ocean Depths

Harder Mobs and [Ocean Depths](https://github.com/mohymin-i/ocean-gen-mod) are meant to run on the same server, and both work in any world type, including Ocean Depths' Continents. Villages in Continents worlds are abandoned at the same rate as anywhere else. Ocean Depths' cities are built from their own town centres, so Harder Mobs' 4-in-5 rate doesn't reach them; Ocean Depths makes 3 in 5 of them abandoned itself. City chests use the village chest tables, so they get Harder Mobs' extra village loot.

## Building

```sh
./gradlew build
```

This also runs the unit tests and the in-game tests on a headless server. Gradle downloads JDK 25 itself if your system Java is older. The jar is written to `build/libs/`.

- `./gradlew runClient` or `./gradlew runServer` starts the game with the mod.
- `./gradlew test` runs only the unit tests; `./gradlew runGameTest` only the in-game tests.

The full design, with every chance and table, is in [project-spec.md](project-spec.md).

## License

MIT. See [LICENSE](LICENSE).
