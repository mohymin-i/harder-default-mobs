package com.hardermobs.mob;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;

/** Which mobs count as "zombies" and "skeletons" for this mod (overworld variants only). */
public final class MobFamilies {
	private MobFamilies() {
	}

	/** Zombie, Husk, Drowned, Zombie Villager, Frostbite. Not Zombified Piglins. */
	public static boolean isZombie(Entity entity) {
		return entity instanceof Zombie && !(entity instanceof ZombifiedPiglin);
	}

	/** Skeleton, Stray, Bogged, Parched. Not Wither Skeletons. */
	public static boolean isSkeleton(Entity entity) {
		return entity instanceof AbstractSkeleton && !(entity instanceof WitherSkeleton);
	}

	public static boolean isZombieOrSkeleton(Entity entity) {
		return isZombie(entity) || isSkeleton(entity);
	}
}
