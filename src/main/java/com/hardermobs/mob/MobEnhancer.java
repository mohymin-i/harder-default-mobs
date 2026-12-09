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
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.warden.Warden;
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
		if (mob.entityTags().contains(PROCESSED_TAG)) {
			// Conversions copy tags but not base health, e.g. a zombie that becomes a drowned.
			if (MobFamilies.isZombieOrSkeleton(mob)) {
				UndeadGear.applyHealth(mob, false);
			}
			return;
		}
		if (!isAffected(mob)) {
			return;
		}
		mob.addTag(PROCESSED_TAG);

		double progress = ScalingState.progress(level.getServer());
		EntityLoadData loadData = (EntityLoadData) entity;
		boolean naturalSpawn = !loadData.isLoadedFromDisk() && isNaturalSpawn(loadData.spawnReason());

		try {
			if (MobFamilies.isZombieOrSkeleton(mob)) {
				// Spec order: spawning, weapons, armor, potion effects.
				if (naturalSpawn && HarderMobs.config().enableMounts) {
					Mounts.roll(mob, level, progress);
				}
				UndeadGear.equip(mob, level, progress);
			} else if (mob instanceof Creeper creeper) {
				OtherMobBuffs.creeper(creeper, progress, naturalSpawn);
			} else if (mob instanceof Spider spider) {
				if (naturalSpawn && HarderMobs.config().enableMounts) {
					Mounts.roll(spider, level, progress);
				}
				OtherMobBuffs.spider(spider, progress);
			} else if (mob instanceof IronGolem golem) {
				OtherMobBuffs.ironGolem(golem);
			} else if (mob instanceof SnowGolem golem) {
				OtherMobBuffs.snowGolem(golem);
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
				|| mob instanceof IronGolem
				|| mob instanceof SnowGolem
				|| mob instanceof WitherBoss
				|| mob instanceof EnderDragon
				|| mob instanceof Warden
				|| mob instanceof ElderGuardian;
	}

	private static boolean isNaturalSpawn(@Nullable EntitySpawnReason reason) {
		// Not STRUCTURE: structure mobs sit in tight rooms (igloos, monuments, ruins).
		return reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION;
	}
}
