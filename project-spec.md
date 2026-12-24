# Harder Mobs — Project Spec

## Overview ##
- **Platform:** Fabric, Minecraft 26.4.1, Java 25. Mod id `hardermobs`.
- **Where it runs:** everything happens on the server. It works in singleplayer and on dedicated servers; players joining a server do not need the mod installed.
- **Ground rules**
  1. *Vanilla feel.* Only vanilla items, potion effects, mobs and mounts are used. Nothing new is added to the game.
  2. *Gear never drops.* Weapons and armor a mob spawns with never drop. Items a mob picks up from the ground still drop as in vanilla, and generated gear never replaces them (this matters for mobs saved before the mod was installed, which may hold a player's gear). One exception: drowned keep vanilla's trident and nautilus shell drop chances, because drowned are the only source of tridents.
  3. *It gets harder over time.* The day counter (below) slowly makes mobs stronger.
- **Which spawns are affected:** every newly spawned or newly loaded mob of an affected type (the mobs in the sections below) is processed **once** and then marked as done. This covers natural spawns, spawners, spawn eggs, `/summon`, structure mobs, and mobs already saved in a world from before the mod was installed. Mobs that came from a conversion (for example a zombie turning into a drowned) keep the gear they already had, and start at full health as in vanilla. A mob that converts into an unaffected type (a cured zombie villager) loses its "processed" mark and the mod's potion effects, so it is geared up again if it is ever converted back.

## Day Counter & Scaling ##
- **Day** = the highest overworld day the world has reached (`dayTime / 24000`). It is saved with the world and never goes down, so `/time set` cannot lower it.
- **Progress** = `min(day, maxScalingDay) / maxScalingDay`. `maxScalingDay` defaults to 100.
- A value written **A → B** in this spec is A on day 0 and B on day `maxScalingDay` or later, rising linearly in between. A single value is fixed.
- **Commands** (permission level 2):
  - `/hardermobs day` shows the day, the scaling progress and the current mob-cap multiplier.
  - `/hardermobs day set <n>` pins the counter to day `n`, for testing or admin use.
  - `/hardermobs day reset` removes the pin, so the counter follows the world clock again.
  - `/hardermobs crits` shows your running sword/axe damage total and your current random-crit chance.
- **Config** (`config/hardermobs.json`): `maxScalingDay`, `monsterCapMultiplierAtMax`, `enableMounts`, `enableHordes`, `enableRandomCrits`.

## Zombies and Skeletons ##
- **Zombie family:** Zombie, Husk, Drowned, Zombie Villager, Frostbite. (Zombified Piglins are nether mobs; see Nether Mobs.)
- **Skeleton family:** Skeleton, Stray, Bogged, Parched. (Wither Skeletons are nether mobs; see Nether Mobs.)

### Calculation Order ###
The probabilities are calculated in this order: spawning, weapons, armor, potion effects.

### Spawning ###
- **Mounts.** Only for natural and chunk-generation spawns of adult mobs. Structure mobs (igloos, monuments) don't get them because they spawn in tight rooms.
  - Zombies, Husks and Zombie Villagers: 2% → 10% chance to spawn riding a zombie horse.
  - Skeleton family: 2% → 10% chance to spawn riding a skeleton horse.
  - A mount is only added if there is room above it for the rider; otherwise the rider would suffocate in a low cave ceiling.
  - These mounts despawn like monsters once no player is nearby, so they don't pile up.
- **Hordes.** A zombie or skeleton that spawns naturally has a 0% → 5% chance to lead a horde. 2–4 → 5–8 more mobs of its own type (a husk leads husks, a stray leads strays) spawn within 8 blocks of it horizontally and 3 blocks vertically.
  - Members only spawn where vanilla could naturally spawn that mob: dark enough, a valid floor, room to stand, and at least 24 blocks from every player and from the world spawn point. In a cramped spot the horde ends up smaller.
  - Members get the full treatment (gear, health, effects) but no mounts, and they never lead hordes of their own. The leader can still roll a mount.
  - Hordes are added on top of the mob cap.
- **Monster mob cap:** ×1.0 → ×1.5 (`monsterCapMultiplierAtMax`).

### Health ###
- Base max health is **30** for the whole zombie and skeleton families (vanilla is 20). They spawn at full health.

### Weapons ###
- **Weapon material** (used for all generated weapons):

  | Material  | Day 0 | Max day |
  |-----------|-------|---------|
  | Stone     | 35%   | 10%     |
  | Copper    | 30%   | 20%     |
  | Iron      | 25%   | 35%     |
  | Gold      | 5%    | 10%     |
  | Diamond   | 4.5%  | 20%     |
  | Netherite | 0.5%  | 5%      |

- **Zombies, Husks, Zombie Villagers:** 35% → 85% chance to hold a weapon. The weapon type is sword 60%, axe 20% or spear 20%. This replaces vanilla's occasional iron sword, spear or shovel.
  - Exception: vanilla's mounted spear riders (zombies on zombie horses, husks on camel husks) keep vanilla's iron spear, because their mounted attack needs it. The spear gets the enchantment roll and never drops.
- **Drowned and Frostbite:** keep vanilla's main hand (for drowned: trident, fishing rod or nothing) and its vanilla drop chance. Frostbite attack by throwing ice, so a melee weapon would do nothing for them.
- **Skeleton family:**
  - Always a bow (vanilla).
  - **Melee backup:** 25% → 75% chance to also carry a sword (70%) or axe (30%) in the off hand. The skeleton shoots with the bow until its target comes within **5 blocks**. It then swaps the melee weapon into its main hand and fights in melee. It swaps back to the bow once the target is more than 8 blocks away or it has lost its target.
  - **Tipped arrows:** a skeleton without a melee backup has a 5% → 30% chance to carry tipped arrows in its off hand and shoot them. The arrow type is Poison, Weakness, Slowness or Harming, with equal odds.
- **Enchantments:** each generated weapon has a 10% → 50% chance to be enchanted, at enchanting power 5 → 30. It uses vanilla's list of enchantments allowed on mob spawn equipment. Elite mobs (see Armor) get +25% to this chance. A skeleton's bow gets the same roll unless vanilla already enchanted it. Tipped arrows are never enchanted.

### Armor ###
**Helmets.** Every zombie and skeleton spawns with a helmet, with these odds. The odds are fixed and do not change with the day counter.

| Helmet    | Chance |
|-----------|--------|
| Netherite | 0.10%  |
| Diamond   | 0.40%  |
| Gold      | 9.5%   |
| Iron      | 30%    |
| Copper    | 40%    |
| Leather   | 20%    |

**Other pieces.** The rest of the armor depends on the helmet:
- **Netherite, Diamond and Gold helmets** mark an *elite* mob. Elites always spawn with a full matching set of the same material.
- **Iron, Copper and Leather helmets:** the chestplate, leggings and boots are each rolled separately.
  - Each piece has a 50% → 90% chance to be present.
  - A present piece is the helmet's material 75% of the time. Otherwise it is one tier lower: Iron → Copper, Copper → Leather, Leather → Leather.

**Enchantments.** Each armor piece has a 10% → 50% chance to be enchanted (elites +25%), at enchanting power 5 → 30.

All generated weapons and armor have a 0% drop chance.

### Potion Effects ###
- All effects last forever and use ambient (faint) particles.
- Undead mobs are immune to Regeneration in vanilla. The mod lets its own Regeneration through for zombies and skeletons, so it really heals them.
- Each effect is rolled separately. An effect that is applied has a 0% → 25% chance to be upgraded to level II.

| Effect         | Zombie family | Skeleton family |
|----------------|---------------|-----------------|
| Speed I        | 5% → 30%      | 5% → 25%        |
| Strength I     | 5% → 25%      | 5% → 20% (only matters for melee backup) |
| Resistance I   | 5% → 25%      | 5% → 25%        |
| Regeneration I | 0% → 15%      | 0% → 15%        |

### Behavior ###
- **Skeletons attack villagers.** The skeleton family targets villagers and wandering traders the way zombies do. Villagers panic and flee from skeletons.
- **Door breaking.** Every zombie and skeleton can break down wooden doors on Normal and Hard difficulty. Vanilla only lets about 10% of zombies do this, and only on Hard. Drowned cannot break doors (vanilla limitation: they don't walk on land the same way).

### Drops ###
These are added on top of vanilla loot, for player kills only. Looting adds the listed bonus per level. Each worn armor piece that the mob spawned with can drop its material:

| Piece material | Drop                 | Chance per piece | Looting bonus |
|----------------|----------------------|------------------|---------------|
| Leather        | 1 leather            | 30%              | +5%           |
| Copper         | 1 copper ingot       | 30%              | +5%           |
| Iron           | 1 iron ingot         | 25%              | +5%           |
| Gold           | 1 gold ingot         | 25%              | +5%           |
| Diamond        | 1 diamond            | 8%               | +2%           |
| Netherite      | 1 netherite scrap    | 4%               | +1%           |

## Creepers ##
- **Charged:** 0.5% → 8% chance to spawn charged (natural spawns).
- **Effects** (infinite): Speed I at 10% → 40%; Resistance I at 0% → 20%.
- **Drops** (player kills, on top of vanilla):
  - +1–2 gunpowder, plus up to 1 more per Looting level.
  - 10% chance of 1 TNT, +5% per Looting level.
  - A charged creeper always drops 1–2 extra TNT.

## Spiders ##
Spider and Cave Spider.
- **Effects:** 25% → 75% chance to get one random effect from Speed I, Strength I, Regeneration I and Invisibility. This replaces vanilla's Hard-difficulty roll. Speed, Strength and Regeneration have a 0% → 25% chance to be level II.
- **Spider jockeys:** 2% → 10% of naturally spawned spiders carry a skeleton rider (vanilla is 1%). The rider gets the full skeleton treatment. As with horse mounts, the rider is only added if it has headroom.
- **Drops** (player kills): +0–2 string; 10% chance of 1 cobweb, +5% per Looting level.

## Endermen ##
- **Effects** (infinite): Speed I at 0% → 15%; Strength I at 5% → 25%; Resistance I at 0% → 20%. Each has a 0% → 25% chance to be level II.
- **Drops** (player kills, on top of vanilla's 0–1 pearl): 20% chance of 1 more ender pearl, +5% per Looting level.

## Witches ##
- **Stronger potions:** each Harming, Poison or Slowness potion a witch throws has a 0% → 50% chance to be the strong version (Harming II, Poison II, Slowness IV). Weakness, and the Healing and Regeneration potions witches throw at raiders, are unchanged.
- **Effects** (infinite): Speed I at 5% → 20%; Resistance I at 0% → 20%. Each has a 0% → 25% chance to be level II.
- **Drops** (player kills): 10% chance of one potion witches drink themselves (Healing, Fire Resistance, Water Breathing or Swiftness, equal odds), +5% per Looting level.

## Phantoms ##
- **Size:** 0% → 25% chance to spawn at size 1–3 (equal odds) instead of vanilla's size 0. Larger phantoms have bigger bodies. Vanilla quirk: a size-0 phantom keeps the generic monster attack damage of 2, while any larger phantom deals 6 + size. So a large phantom hits far harder.
- **Effects** (infinite): Strength I at 0% → 15%; Resistance I at 0% → 20%. Each has a 0% → 25% chance to be level II.
- **Drops** (player kills, on top of vanilla's 0–1 membrane): 25% chance of 1 more phantom membrane, +10% per Looting level.

## Slimes ##
Slimes only; magma cubes are nether mobs (see Nether Mobs).
- **Effects** (infinite): Speed I at 0% → 20%; Resistance I at 0% → 20%. Each has a 0% → 25% chance to be level II. When a slime splits, the smaller slimes inherit its effects (vanilla copies effects on split).
- **Drops** (player kills): the smallest slimes drop 0–1 more slimeball.

## Illagers ##
Pillagers, vindicators, evokers and ravagers, wherever they spawn: patrols, pillager outposts, woodland mansions and raids. Illusioners and vexes are not affected.
- **No armor.** The illager model doesn't draw armor, so illagers get none.
- **Weapons:** the pillager's crossbow and the vindicator's iron axe get the weapon enchantment roll (10% → 50%, at enchanting power 5 → 30) unless vanilla already enchanted them, and never drop. Raid illagers are enchanted by vanilla before the mod processes them, so their weapons count as already enchanted. A patrol or raid captain's ominous banner keeps vanilla's guaranteed drop.
- **Tipped arrows:** 5% → 30% of pillagers carry a stack of 64 tipped arrows in the off hand: Poison, Weakness, Slowness or Harming, with equal odds (the skeletons' table). A crossbow uses up the arrow it loads, unlike a skeleton's bow, so the pillager loads one per shot and shoots plain arrows once the stack runs out. The arrows never drop.
- **Evokers summon more vexes:** each summon spell calls up vanilla's 3 vexes plus two separate 0% → 50% rolls for one more each. That is 3 on day 0 and 3–5 (4 on average) at the max day. Vanilla's cap still applies: the evoker only starts the spell when a random number from 1 to 8 is higher than the number of vexes within 16 blocks. Only evokers the mod has processed summon extra vexes.
- **Effects** (infinite, ambient). Each effect is rolled separately and has a 0% → 25% chance to be level II.

  | Effect         | Pillager | Vindicator | Evoker   | Ravager  |
  |----------------|----------|------------|----------|----------|
  | Speed I        | 5% → 25% | 5% → 25%   | 5% → 25% | 0% → 15% |
  | Strength I     | -        | 5% → 25%   | -        | 0% → 20% |
  | Resistance I   | 5% → 25% | 5% → 25%   | 5% → 25% | 5% → 25% |
  | Regeneration I | -        | -          | 0% → 15% | -        |

- **Drops** (player kills, on top of vanilla):
  - Pillager: 15% chance of 1 emerald, +5% per Looting level. (Vanilla: only a captain's ominous bottle.)
  - Vindicator: 25% chance of 1 more emerald, +10% per Looting level. (Vanilla: 0–1.)
  - Evoker: +1–2 emeralds. (Vanilla: a totem of undying and 0–1 emerald.)
  - Ravager: 1–3 leather, plus up to 1 more per Looting level. (Vanilla: a saddle.)

## Nether Mobs ##
Piglins, piglin brutes, zombified piglins, hoglins, zoglins, wither skeletons, blazes, ghasts and magma cubes, in any dimension (zombified piglins from nether portals and zoglins in the overworld included). Happy ghasts are not affected.
- **Piglins:**
  - **More golden armor.** Vanilla gives each armor piece of an adult piglin a 10% chance. Each slot an adult is left without gets another 0% → 25% chance of a golden piece, so 10% → 32.5% per slot. Babies get no armor, as in vanilla.
  - Their weapon (crossbow, golden sword or golden spear) and armor get the enchantment roll (10% → 50%, power 5 → 30) and never drop. The off hand is left alone: piglins hold the gold they are admiring there.
- **Piglin brutes and zombified piglins:** the golden axe, sword or spear gets the enchantment roll and never drops.
- **Wither skeletons:** vanilla's stone sword is replaced by a sword in a material from the weapon-material table (see Zombies and Skeletons, Weapons). It gets the enchantment roll and never drops.
- **Conversions:** a piglin that turns into a zombified piglin, or a hoglin that turns into a zoglin, keeps its gear and effects and is not rolled again.
- **Unchanged:** ghast fireballs keep their vanilla explosion power, and blazes still fire 3 fireballs per volley.
- **Effects** (infinite, ambient). Each effect is rolled separately and has a 0% → 25% chance to be level II. Zombified piglins, zoglins and wither skeletons are undead and get no Regeneration roll.

  | Mob                  | Speed I  | Strength I | Resistance I | Regeneration I |
  |----------------------|----------|------------|--------------|----------------|
  | Piglin               | 0% → 20% | 5% → 25%   | 5% → 25%     | -              |
  | Piglin brute         | 0% → 15% | 0% → 20%   | 5% → 25%     | -              |
  | Zombified piglin     | 0% → 20% | 5% → 25%   | 5% → 25%     | -              |
  | Hoglin, zoglin       | 0% → 15% | 5% → 25%   | 5% → 25%     | -              |
  | Wither skeleton      | 5% → 25% | 5% → 25%   | 5% → 25%     | -              |
  | Blaze                | 0% → 20% | -          | 5% → 25%     | -              |
  | Ghast                | -        | -          | 5% → 25%     | 0% → 20%       |
  | Magma cube           | 0% → 20% | -          | 0% → 20%     | -              |

  As with slimes, the smaller cubes a magma cube splits into inherit its effects.
- **Drops** (player kills, on top of vanilla; babies drop no loot in vanilla, so these are for adults):
  - Piglin: each golden armor piece it spawned with can drop a gold ingot (25%, +5% per Looting level), as for zombies. This carries over to a zombified piglin it turns into.
  - Piglin brute: 1–2 gold ingots. (Vanilla: nothing.)
  - Zombified piglin: 20% chance of 1 more gold nugget, +5% per Looting level.
  - Hoglin: 0–1 more leather. Zoglins get nothing extra.
  - Wither skeleton: a second skull roll at vanilla's odds (2.5%, +1% per Looting level), which about doubles the skull rate.
  - Blaze: 20% chance of 1 more blaze rod, +5% per Looting level.
  - Ghast: 20% chance of 1 more ghast tear, +5% per Looting level.
  - Magma cube: cubes of size 2 and up drop 0–1 more magma cream. (Vanilla: one cream 25% of the time, from the same sizes.)

## Golems ##
**Iron golems.** All villager-spawned iron golems spawn with these potion effects, for an infinite duration:
- Regeneration I
- Resistance I
- Speed I
- Jump Boost I
- Strength I

Iron golems built by the player do not get these effects and spawn as normal.

**Snow golems** spawn with these effects (infinite), even when built by the player:
- Regeneration I
- Resistance I
- Speed I
- Jump Boost I

They still melt in hot biomes and in rain, as in vanilla.

## Boss Mobs ##
- All four boss mobs (the Wither, the Ender Dragon, the Warden and the Elder Guardian) spawn with **Resistance I** (infinite).
- The Wither and the Ender Dragon normally reject all potion effects. The mod forces Resistance onto them anyway.

## Random Crits ##
- **Running damage total.** Each attacker has a running sum of the melee damage it dealt in the **last 60 seconds**. Damage older than 60 seconds drops off the sum.
  - Only melee hits made with a **sword or an axe** in the main hand count.
  - The amount counted is the health actually removed from the target, after armor and resistance.
- **Crit chance** = 2% + 8% × min(sum, 100) / 100. That is 2% with no recent damage, rising linearly to a 10% cap at 100 damage.
- **On a crit,** the hit's damage is multiplied by a random number between **1.5 and 3**. The multiplier is applied before armor. A crit shows enchanted-hit particles and plays the critical-hit sound.
- **Players:** crits apply to their sword or axe melee hits on any mob (not on other players).
- **Zombies and skeletons:** the same rules apply to their sword or axe melee hits on any target (players, villagers, golems). For skeletons this covers their melee backup weapon. Bow shots and unarmed hits never crit and don't count toward the sum.
- The running sums live in memory and reset when the server restarts.

## Villages ##
- **4 out of 5 villages generate abandoned** (vanilla: about 1 in 50). Abandoned villages are vanilla's zombie villages: no doors or torches, cobwebs (including in place of half the glass panes), mossy cobblestone, and zombie villagers instead of villagers.
- This is fixed and does not scale with the day counter. It applies to all five village types (plains, desert, savanna, snowy, taiga).
- **How:** a village is abandoned when its town center is picked from the zombie variants. The mod's built-in data pack replaces vanilla's five `worldgen/template_pool/village/<type>/town_centers.json` files. Only the weights change: inside each group the vanilla ratios stay the same, and the abandoned variants get exactly 80% of the total weight.
- **Only newly generated chunks are affected.** Villages that already exist stay as they are.
- The zombie villagers in abandoned villages get the full zombie treatment (gear, 30 HP, effects), because structure mobs are processed like any other spawn. They don't get mounts.
- A server data pack that overrides the same files takes priority, so server owners can change or undo this without touching the mod.

## Chest Loot ##
Chest loot is rolled when a chest is first opened, so these changes also reach unopened chests in structures that generated before the mod was installed. None of it scales with the day counter.

### Village chests ###
- Every vanilla village chest (the 16 `minecraft:chests/village/*` tables, also used by abandoned villages and Ocean Depths' cities) rolls the mod's table `hardermobs:chests/village_extras` once, on top of its vanilla loot:
  - **40%: one enchanted item.** Chainmail or iron helmet, chestplate, leggings or boots (weight 2 each), iron sword (3), iron axe (3) or iron spear (2), so a third of the picks are weapons. Enchanted as by an enchanting table at a random level from 5 to 30 (`#minecraft:in_enchanting_table`): no curses, and no treasure enchantments such as Mending.
  - **50%: 1–4 emeralds.**
  - **15%: 1–2 diamonds.**
- **How:** `ChestLoot` adds one pool holding a nested reference to the extras table, through Fabric's `LootTableEvents.MODIFY`, to built-in tables only (vanilla's or a mod's). A data pack that replaces a village chest table keeps exactly the loot it wrote, and a data pack can also override `hardermobs:chests/village_extras` itself.

### Beetroot seeds ###
- **No chest rolls beetroot seeds.** In vanilla 26.4 they are in the abandoned mineshaft, dungeon, woodland mansion, end city and snowy village house tables.
- Each pool keeps its rolls, so its other entries share the seeds' weight and chests hold as many stacks as before.
- **How:** `ChestLoot` rebuilds the pools of every table under a `chests/` path, from any source (vanilla, vanilla's experiment packs such as Villager Trade Rebalance, which has its own mineshaft table, other mods and data packs), leaving out item entries for beetroot seeds. The pools are rebuilt with Fabric's `modifyPools`, and two accessor mixins (`LootPoolBuilderAccessor`, `LootItemAccessor`) read and replace the entries. Only items listed directly in a pool are removed, not ones inside nested groups; vanilla has none.

## Enchantments ##
- **Sharpness and Smite can be on the same weapon:** swords, axes and spears, the items both apply to. Both still exclude Bane of Arthropods (and Impaling), and Smite still excludes Density and Breach on maces, where Sharpness can't go.
- **All four Protection enchantments** (Protection, Fire, Blast and Projectile Protection) can be on the same armor piece.
- **Mending and Infinity** can be on the same bow.
- This applies wherever enchantments are combined or rolled: anvils, enchanting tables, enchanted loot, villager trades and mob gear.
- **How:** the built-in data pack overrides seven vanilla enchantment files, `data/minecraft/enchantment/{sharpness,smite,protection,fire_protection,blast_protection,projectile_protection,infinity}.json`. They are copies of 26.4's files with only `exclusive_set` changed: Sharpness and Smite use `#hardermobs:exclusive_set/damage` (vanilla's damage set without the two of them), and the four protections and Infinity have none. Two enchantments conflict if either one's exclusive set holds the other, so Mending, which has no exclusive set, needs no change. When updating Minecraft, copy these files from the new vanilla data again. A data pack that overrides the same files takes priority.

## Future Work (not yet implemented) ##
- Ambush spawn patterns (hordes are done).
