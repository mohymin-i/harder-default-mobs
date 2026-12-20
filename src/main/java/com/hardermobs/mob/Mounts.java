package com.hardermobs.mob;

import com.hardermobs.logic.ScaledChance;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Frostbite;
import org.jspecify.annotations.Nullable;

/**
 * Horse mounts for zombies/skeletons and extra spider jockeys. The mount or rider is added at the end
 * of the tick (see {@link EndOfTick}).
 */
public final class Mounts {
	/** Entity tag on mounts this mod created, so they can despawn once players leave. */
	public static final String MOUNT_TAG = "hardermobs.mount";

	private static final ScaledChance HORSE_MOUNT = new ScaledChance(0.02, 0.10);
	private static final ScaledChance SPIDER_JOCKEY = new ScaledChance(0.02, 0.10);

	private enum Kind { ZOMBIE_HORSE, SKELETON_HORSE, SPIDER_RIDER }

	private Mounts() {
	}

	/** Called while processing a freshly spawned mob; queues a mount or rider if the roll succeeds. */
	public static void roll(Mob mob, ServerLevel level, double progress) {
		Kind kind = kindFor(mob);
		if (kind == null || mob.isBaby() || mob.isPassenger() || mob.isVehicle()) {
			return;
		}
		ScaledChance chance = kind == Kind.SPIDER_RIDER ? SPIDER_JOCKEY : HORSE_MOUNT;
		if (chance.test(mob.getRandom().nextDouble(), progress)) {
			EndOfTick.schedule(level, () -> addMountOrRider(mob, level, kind));
		}
	}

	private static @Nullable Kind kindFor(Mob mob) {
		if (mob instanceof Spider) {
			return mob.getType() == EntityTypes.SPIDER ? Kind.SPIDER_RIDER : null; // cave spiders are too small
		}
		if (MobFamilies.isSkeleton(mob)) {
			return Kind.SKELETON_HORSE;
		}
		if (MobFamilies.isZombie(mob) && !(mob instanceof Drowned) && !(mob instanceof Frostbite)) {
			return Kind.ZOMBIE_HORSE;
		}
		return null;
	}

	private static void addMountOrRider(Mob mob, ServerLevel level, Kind kind) {
		if (!mob.isAlive() || mob.level() != level || mob.isPassenger() || mob.isVehicle()) {
			return;
		}
		switch (kind) {
			case ZOMBIE_HORSE -> mountHorse(mob, level, EntityTypes.ZOMBIE_HORSE);
			case SKELETON_HORSE -> mountHorse(mob, level, EntityTypes.SKELETON_HORSE);
			case SPIDER_RIDER -> addSkeletonRider(mob, level);
		}
	}

	private static void mountHorse(Mob rider, ServerLevel level, EntityType<? extends AbstractHorse> type) {
		AbstractHorse horse = type.create(level, EntitySpawnReason.JOCKEY);
		if (horse == null) {
			return;
		}
		horse.snapTo(rider.getX(), rider.getY(), rider.getZ(), rider.getYRot(), 0.0F);
		if (!hasRoomForRider(level, horse, rider)) {
			return; // no room for a horse and its rider here (caves, tight spaces)
		}
		horse.finalizeSpawn(level, level.getCurrentDifficultyAt(horse.blockPosition()), EntitySpawnReason.JOCKEY, null);
		if (type == EntityTypes.SKELETON_HORSE) {
			// Tamed like a vanilla skeleton-trap horse, otherwise it bucks its rider off.
			// (Zombie horses already accept mob riders.)
			horse.setTamed(true);
		}
		horse.addTag(MOUNT_TAG);
		if (level.addFreshEntity(horse)) {
			rider.startRiding(horse, true, false);
		}
	}

	private static void addSkeletonRider(Mob spider, ServerLevel level) {
		Skeleton skeleton = EntityTypes.SKELETON.create(level, EntitySpawnReason.JOCKEY);
		if (skeleton == null) {
			return;
		}
		skeleton.snapTo(spider.getX(), spider.getY(), spider.getZ(), spider.getYRot(), 0.0F);
		if (!hasRoomForRider(level, spider, skeleton)) {
			return; // a rider here would suffocate in the ceiling
		}
		skeleton.finalizeSpawn(level, level.getCurrentDifficultyAt(skeleton.blockPosition()), EntitySpawnReason.JOCKEY, null);
		if (level.addFreshEntity(skeleton)) { // the skeleton is equipped when it loads
			skeleton.startRiding(spider, true, false);
		}
	}

	/** The mount's box stretched up by the rider's height must be free, or the rider suffocates. */
	private static boolean hasRoomForRider(ServerLevel level, Mob mount, Mob rider) {
		return level.noCollision(mount, mount.getBoundingBox().expandTowards(0.0, rider.getBbHeight(), 0.0));
	}
}
