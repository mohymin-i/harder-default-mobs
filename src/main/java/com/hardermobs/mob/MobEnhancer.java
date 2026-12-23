package com.hardermobs.mob;

import com.hardermobs.HarderMobs;
import com.hardermobs.day.ScalingState;
import net.fabricmc.fabric.api.event.lifecycle.v1.EntityLoadData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import org.jspecify.annotations.Nullable;

/**
 * Entry point for spawn-time changes. Every affected mob is processed once, the first time it is
 * added to a server level (fresh spawn or first load after the mod was installed), then tagged.
 */
public final class MobEnhancer {
	/** Entity tag marking a mob this mod has already processed. Copied across conversions. */
	public static final String PROCESSED_TAG = "hardermobs.processed";

	private MobEnhancer() {
	}

	public static void onEntityLoad(Entity entity, ServerLevel level) {
		if (!(entity instanceof Mob mob)) {
			return;
		}
		EntityLoadData loadData = (EntityLoadData) entity;
		if (mob.entityTags().contains(PROCESSED_TAG)) {
			if (!isAffected(mob)) {
				// A conversion out of the affected mobs (a cured zombie villager). Untag it so it gets
				// geared up again if it is ever converted back, and take away the mod's effects, which
				// the conversion copied.
				mob.removeTag(PROCESSED_TAG);
				mob.removeTag(MeleeBackup.TAG);
				Effects.removeModEffects(mob);
			} else if (MobFamilies.isZombieOrSkeleton(mob)) {
				// Conversions (zombie -> drowned, skeleton -> stray) copy tags and gear but not max health.
				// Converted mobs start at full health, as in vanilla.
				boolean converted = !loadData.isLoadedFromDisk() && loadData.spawnReason() == EntitySpawnReason.CONVERSION;
				UndeadGear.applyHealth(mob, converted);
				if (converted) {
					UndeadGear.afterConversion(mob);
				}
			}
			return;
		}
		if (!isAffected(mob)) {
			return;
		}
		mob.addTag(PROCESSED_TAG);

		double progress = ScalingState.progress(level.getServer());
		boolean naturalSpawn = !loadData.isLoadedFromDisk() && isNaturalSpawn(loadData.spawnReason());

		try {
			if (MobFamilies.isZombieOrSkeleton(mob)) {
				// Spec order: spawning, weapons, armor, potion effects.
				if (naturalSpawn && !mob.entityTags().contains(Hordes.MEMBER_TAG)) {
					if (HarderMobs.config().enableMounts) {
						Mounts.roll(mob, level, progress);
					}
					if (HarderMobs.config().enableHordes) {
						Hordes.roll(mob, level, progress);
					}
				}
				UndeadGear.equip(mob, level, progress);
			} else if (mob instanceof Creeper creeper) {
				OtherMobBuffs.creeper(creeper, progress, naturalSpawn);
			} else if (mob instanceof Spider spider) {
				if (naturalSpawn && HarderMobs.config().enableMounts) {
					Mounts.roll(spider, level, progress);
				}
				OtherMobBuffs.spider(spider, progress);
			} else if (mob instanceof Enderman enderman) {
				OtherMobBuffs.enderman(enderman, progress);
			} else if (mob instanceof Witch witch) {
				OtherMobBuffs.witch(witch, progress);
			} else if (mob instanceof Phantom phantom) {
				OtherMobBuffs.phantom(phantom, progress);
			} else if (mob instanceof MagmaCube cube) {
				NetherMobs.magmaCube(cube, progress);
			} else if (mob instanceof Slime slime) {
				OtherMobBuffs.slime(slime, progress);
			} else if (mob instanceof IronGolem golem) {
				OtherMobBuffs.ironGolem(golem);
			} else if (mob instanceof SnowGolem golem) {
				OtherMobBuffs.snowGolem(golem);
			} else if (mob instanceof Pillager pillager) {
				Illagers.pillager(pillager, level, progress);
			} else if (mob instanceof Vindicator vindicator) {
				Illagers.vindicator(vindicator, level, progress);
			} else if (mob instanceof Evoker evoker) {
				Illagers.evoker(evoker, progress);
			} else if (mob instanceof Ravager ravager) {
				Illagers.ravager(ravager, progress);
			} else if (mob instanceof Piglin piglin) {
				NetherMobs.piglin(piglin, level, progress);
			} else if (mob instanceof PiglinBrute brute) {
				NetherMobs.piglinBrute(brute, level, progress);
			} else if (mob instanceof ZombifiedPiglin zombifiedPiglin) {
				NetherMobs.zombifiedPiglin(zombifiedPiglin, level, progress);
			} else if (mob instanceof Hoglin || mob instanceof Zoglin) {
				NetherMobs.hoglin(mob, progress);
			} else if (mob instanceof WitherSkeleton skeleton) {
				NetherMobs.witherSkeleton(skeleton, level, progress);
			} else if (mob instanceof Blaze blaze) {
				NetherMobs.blaze(blaze, progress);
			} else if (mob instanceof Ghast ghast) {
				NetherMobs.ghast(ghast, progress);
			} else {
				OtherMobBuffs.boss(mob);
			}
		} catch (RuntimeException e) {
			// Never let a gear roll crash chunk loading; the mob just stays vanilla.
			HarderMobs.LOGGER.error("Failed to enhance {}", mob, e);
		}
	}

	private static boolean isAffected(Mob mob) {
		return MobFamilies.isZombieOrSkeleton(mob)
				|| mob instanceof Creeper
				|| mob instanceof Spider
				|| mob instanceof Enderman
				|| mob instanceof Witch
				|| mob instanceof Phantom
				|| mob instanceof Slime
				|| mob instanceof IronGolem
				|| mob instanceof SnowGolem
				|| mob instanceof WitherBoss
				|| mob instanceof EnderDragon
				|| mob instanceof Warden
				|| mob instanceof ElderGuardian
				|| isIllagerOrNetherMob(mob);
	}

	/** Spec sections "Illagers" and "Nether Mobs". (Magma cubes are not slimes: both extend AbstractCubeMob.) */
	private static boolean isIllagerOrNetherMob(Mob mob) {
		return mob instanceof Pillager
				|| mob instanceof Vindicator
				|| mob instanceof Evoker
				|| mob instanceof Ravager
				|| mob instanceof Piglin
				|| mob instanceof PiglinBrute
				|| mob instanceof ZombifiedPiglin
				|| mob instanceof Hoglin
				|| mob instanceof Zoglin
				|| mob instanceof WitherSkeleton
				|| mob instanceof Blaze
				|| mob instanceof Ghast
				|| mob instanceof MagmaCube;
	}

	private static boolean isNaturalSpawn(@Nullable EntitySpawnReason reason) {
		// Not STRUCTURE: structure mobs sit in tight rooms (igloos, monuments, ruins).
		return reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION;
	}
}
