# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

This project is intended to make the vanilla minecraft mobs much more difficult to fight against, while maintaining the vanilla feel of the game. The core way in which this will be done is by arming the mobs with armors, weapons, potion effects, and mounts in order to make them significantly more challenging. 

In addition, spawn rates and spawn patterns will be altered so that these mobs spawn in much more challenging ways. It is intended that there be a day counter, which gradually makes the mobs stronger and stronger up until a certain point. 

Mob drops will be altered so that mobs drop better loot - creepers will drop more gunpowder and tnt, zombies and skeletons will drop ingots from the armors they are wearing, other mobs will drop better loot as well. Crucially, since these mobs are better armed and armored, they will NEVER drop their arms or armor, since this would lead to inventory cluttering and easy access to overpowered gear. 

The ultimate goal of this mod is to bring an element of challenge to the game. Once players have geared up and gotten maxxed out enchantments, it is relatively trivial for the player to deal with enemies the overworld. This mod seeks to change that. 
## Setup

Fabric mod for Minecraft 26.4.1 (unobfuscated, Mojang names), Java 25. Gradle downloads JDK 25 itself (`gradle/gradle-daemon-jvm.properties`). The design lives in `project-spec.md` and the player-facing summary in `README.md`; keep both in sync with the code.

- **Build** (also runs unit tests and in-game tests): `./gradlew build`
- **Run game with mod**: `./gradlew runClient` (or `./gradlew runServer`)
- **Unit tests** (pure logic in `com.hardermobs.logic`): `./gradlew test`
- **Single unit test**: `./gradlew test --tests "com.hardermobs.logic.CritTest.chanceRisesFromTwoToTenPercent"`
- **In-game tests** (headless server, `src/gametest`): `./gradlew runGameTest`. Spawn test mobs with the `spawnNatural` helper, not `helper.spawn`: Fabric reports the reason passed to `EntityType.create`, and `helper.spawn` always uses STRUCTURE.

Code layout (`src/main/java/com/hardermobs`):
- `logic/`: pure probability and scaling math, unit-tested without Minecraft.
- `mob/`: spawn-time gear, effects, mounts and drops. `MobEnhancer` is the entry point. `UndeadGear` (zombies and skeletons), `Illagers`, `NetherMobs` and `OtherMobBuffs` hold each group's rules; `SpawnGear` has the shared enchant-and-never-drop helpers; `ExtraDrops` adds the loot.
- `combat/RandomCrits`, `day/` (saved day counter), `command/`, `config/`.
- `loot/ChestLoot`: extra village chest loot (the data table `hardermobs:chests/village_extras`) and no beetroot seeds in chests, through Fabric's `LootTableEvents.MODIFY`.
- `src/main/resources/data/minecraft/`: overrides of vanilla data (village town centres, and enchantments whose exclusive sets change). They are copies of 26.4's files, which 26.4.1 left unchanged; copy them again from the new vanilla data when updating Minecraft.
- `mixin/`: vanilla hooks. Never add, remove or swap a mob's hand items from inside a Goal: on skeletons that rebuilds the goal list while it is being iterated, which crashes the server.
