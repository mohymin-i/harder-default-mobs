# Harder Mobs — Project Spec

## Overview ##
- **Platform:** Fabric, Minecraft 26.4, Java 25. Mod id `hardermobs`.
- **Where it runs:** everything happens on the server. It works in singleplayer and on dedicated servers; players joining a server do not need the mod installed.
- **Ground rules**
  1. *Vanilla feel.* Only vanilla items, potion effects, mobs and mounts are used. Nothing new is added to the game.
  2. *Gear never drops.* Weapons and armor a mob spawns with never drop. Items a mob picks up from the ground still drop as in vanilla. One exception: drowned keep vanilla's trident and nautilus shell drop chances, because drowned are the only source of tridents.
  3. *It gets harder over time.* The day counter (below) slowly makes mobs stronger.
- **Which spawns are affected:** every newly spawned or newly loaded mob of an affected type is processed **once** and then marked as done. This covers natural spawns, spawners, spawn eggs, `/summon`, structure mobs, and mobs already saved in a world from before the mod was installed. Mobs that came from a conversion (for example a zombie turning into a drowned) keep the gear they already had.

## Day Counter & Scaling ##
- **Day** = the highest overworld day the world has reached (`dayTime / 24000`). It is saved with the world and never goes down, so `/time set` cannot lower it.
- **Progress** = `min(day, maxScalingDay) / maxScalingDay`. `maxScalingDay` defaults to 100.
- A value written **A → B** in this spec is A on day 0 and B on day `maxScalingDay` or later, rising linearly in between. A single value is fixed.
- **Commands** (permission level 2):
  - `/hardermobs day` shows the day, the scaling progress and the current mob-cap multiplier.
  - `/hardermobs day set <n>` pins the counter to day `n`, for testing or admin use.
  - `/hardermobs day reset` removes the pin, so the counter follows the world clock again.
  - `/hardermobs crits` shows your running sword/axe damage total and your current random-crit chance.
- **Config** (`config/hardermobs.json`): `maxScalingDay`, `monsterCapMultiplierAtMax`, `enableMounts`, `enableRandomCrits`.

## Zombies and Skeletons ##
- **Zombie family:** Zombie, Husk, Drowned, Zombie Villager, Frostbite. (Zombified Piglins are not included.)
- **Skeleton family:** Skeleton, Stray, Bogged, Parched. (Wither Skeletons are not included.)

### Calculation Order ###
The probabilities are calculated in this order: spawning, weapons, armor, potion effects.

### Spawning ###
- **Mounts.** Only for natural and chunk-generation spawns of adult mobs. Structure mobs (igloos, monuments) don't get them because they spawn in tight rooms.
  - Zombies, Husks and Zombie Villagers: 2% → 10% chance to spawn riding a zombie horse.
  - Skeleton family: 2% → 10% chance to spawn riding a skeleton horse.
  - These mounts despawn like monsters once no player is nearby, so they don't pile up.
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

- **Zombies, Husks, Zombie Villagers:** 35% → 85% chance to hold a weapon. The weapon type is sword 60%, axe 20% or spear 20%. This replaces vanilla's occasional iron sword or shovel.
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
- **Spider jockeys:** 2% → 10% of naturally spawned spiders carry a skeleton rider (vanilla is 1%). The rider gets the full skeleton treatment.
- **Drops** (player kills): +0–2 string; 10% chance of 1 cobweb, +5% per Looting level.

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

## Future Work (not yet implemented) ##
- Endermen, witches, phantoms, slimes, illagers and nether mobs: buffs and better loot.
- Horde or ambush spawn patterns.
