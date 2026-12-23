package com.hardermobs.mob;

import com.hardermobs.logic.ArmorTier;
import com.hardermobs.logic.GearTables;
import com.hardermobs.logic.ScaledChance;
import com.hardermobs.logic.WeaponTier;
import com.hardermobs.logic.WeaponType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Piglins, piglin brutes, zombified piglins, hoglins, zoglins, wither skeletons, blazes, ghasts and magma
 * cubes (spec "Nether Mobs"), in whichever dimension they spawn.
 */
public final class NetherMobs {
	private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	/** Chance each armor slot an adult piglin left empty gets a golden piece (on top of vanilla's 10%). */
	public static final ScaledChance PIGLIN_EXTRA_ARMOR = new ScaledChance(0.0, 0.25);

	private static final ScaledChance PIGLIN_SPEED = new ScaledChance(0.0, 0.20);
	private static final ScaledChance PIGLIN_STRENGTH = new ScaledChance(0.05, 0.25);
	private static final ScaledChance PIGLIN_RESISTANCE = new ScaledChance(0.05, 0.25);

	private static final ScaledChance BRUTE_SPEED = new ScaledChance(0.0, 0.15);
	private static final ScaledChance BRUTE_STRENGTH = new ScaledChance(0.0, 0.20);
	private static final ScaledChance BRUTE_RESISTANCE = new ScaledChance(0.05, 0.25);

	private static final ScaledChance ZOMBIFIED_PIGLIN_SPEED = new ScaledChance(0.0, 0.20);
	private static final ScaledChance ZOMBIFIED_PIGLIN_STRENGTH = new ScaledChance(0.05, 0.25);
	private static final ScaledChance ZOMBIFIED_PIGLIN_RESISTANCE = new ScaledChance(0.05, 0.25);

	private static final ScaledChance HOGLIN_SPEED = new ScaledChance(0.0, 0.15);
	private static final ScaledChance HOGLIN_STRENGTH = new ScaledChance(0.05, 0.25);
	private static final ScaledChance HOGLIN_RESISTANCE = new ScaledChance(0.05, 0.25);

	private static final ScaledChance WITHER_SKELETON_SPEED = new ScaledChance(0.05, 0.25);
	private static final ScaledChance WITHER_SKELETON_STRENGTH = new ScaledChance(0.05, 0.25);
	private static final ScaledChance WITHER_SKELETON_RESISTANCE = new ScaledChance(0.05, 0.25);

	private static final ScaledChance BLAZE_SPEED = new ScaledChance(0.0, 0.20);
	private static final ScaledChance BLAZE_RESISTANCE = new ScaledChance(0.05, 0.25);

	private static final ScaledChance GHAST_RESISTANCE = new ScaledChance(0.05, 0.25);
	private static final ScaledChance GHAST_REGENERATION = new ScaledChance(0.0, 0.20);

	private static final ScaledChance MAGMA_CUBE_SPEED = new ScaledChance(0.0, 0.20);
	private static final ScaledChance MAGMA_CUBE_RESISTANCE = new ScaledChance(0.0, 0.20);

	private NetherMobs() {
	}

	/**
	 * More golden armor on adults, then the gear roll on the weapon and every armor piece. The off hand is
	 * left alone: piglins hold the gold they admire there, and drop whatever it held before.
	 */
	public static void piglin(Piglin piglin, ServerLevel level, double progress) {
		RandomSource random = piglin.getRandom();
		if (piglin.isAdult()) {
			for (EquipmentSlot slot : ARMOR_SLOTS) {
				if (piglin.getItemBySlot(slot).isEmpty() && PIGLIN_EXTRA_ARMOR.test(random.nextDouble(), progress)) {
					SpawnGear.setGenerated(piglin, slot, new ItemStack(GearItems.armor(ArmorTier.GOLD, slot)));
				}
			}
		}
		SpawnGear.enchantAndKeep(piglin, EquipmentSlot.MAINHAND, level, progress);
		for (EquipmentSlot slot : ARMOR_SLOTS) {
			SpawnGear.enchantAndKeep(piglin, slot, level, progress);
		}
		Effects.roll(piglin, random, progress, PIGLIN_SPEED, MobEffects.SPEED);
		Effects.roll(piglin, random, progress, PIGLIN_STRENGTH, MobEffects.STRENGTH);
		Effects.roll(piglin, random, progress, PIGLIN_RESISTANCE, MobEffects.RESISTANCE);
	}

	public static void piglinBrute(PiglinBrute brute, ServerLevel level, double progress) {
		RandomSource random = brute.getRandom();
		SpawnGear.enchantAndKeep(brute, EquipmentSlot.MAINHAND, level, progress);
		Effects.roll(brute, random, progress, BRUTE_SPEED, MobEffects.SPEED);
		Effects.roll(brute, random, progress, BRUTE_STRENGTH, MobEffects.STRENGTH);
		Effects.roll(brute, random, progress, BRUTE_RESISTANCE, MobEffects.RESISTANCE);
	}

	public static void zombifiedPiglin(ZombifiedPiglin zombifiedPiglin, ServerLevel level, double progress) {
		RandomSource random = zombifiedPiglin.getRandom();
		SpawnGear.enchantAndKeep(zombifiedPiglin, EquipmentSlot.MAINHAND, level, progress);
		Effects.roll(zombifiedPiglin, random, progress, ZOMBIFIED_PIGLIN_SPEED, MobEffects.SPEED);
		Effects.roll(zombifiedPiglin, random, progress, ZOMBIFIED_PIGLIN_STRENGTH, MobEffects.STRENGTH);
		Effects.roll(zombifiedPiglin, random, progress, ZOMBIFIED_PIGLIN_RESISTANCE, MobEffects.RESISTANCE);
	}

	/** Hoglins and zoglins. */
	public static void hoglin(Mob hoglin, double progress) {
		RandomSource random = hoglin.getRandom();
		Effects.roll(hoglin, random, progress, HOGLIN_SPEED, MobEffects.SPEED);
		Effects.roll(hoglin, random, progress, HOGLIN_STRENGTH, MobEffects.STRENGTH);
		Effects.roll(hoglin, random, progress, HOGLIN_RESISTANCE, MobEffects.RESISTANCE);
	}

	/** The vanilla stone sword becomes a sword from the weapon-material table, then gets the gear roll. */
	public static void witherSkeleton(WitherSkeleton skeleton, ServerLevel level, double progress) {
		RandomSource random = skeleton.getRandom();
		ItemStack mainHand = skeleton.getMainHandItem();
		if (mainHand.isEmpty() || (mainHand.is(Items.STONE_SWORD) && !mainHand.isEnchanted())) {
			WeaponTier tier = GearTables.WEAPON_TIER.pick(random.nextDouble(), progress);
			SpawnGear.setGenerated(skeleton, EquipmentSlot.MAINHAND, new ItemStack(GearItems.weapon(WeaponType.SWORD, tier)));
		}
		SpawnGear.enchantAndKeep(skeleton, EquipmentSlot.MAINHAND, level, progress);
		Effects.roll(skeleton, random, progress, WITHER_SKELETON_SPEED, MobEffects.SPEED);
		Effects.roll(skeleton, random, progress, WITHER_SKELETON_STRENGTH, MobEffects.STRENGTH);
		Effects.roll(skeleton, random, progress, WITHER_SKELETON_RESISTANCE, MobEffects.RESISTANCE);
	}

	public static void blaze(Blaze blaze, double progress) {
		RandomSource random = blaze.getRandom();
		Effects.roll(blaze, random, progress, BLAZE_SPEED, MobEffects.SPEED);
		Effects.roll(blaze, random, progress, BLAZE_RESISTANCE, MobEffects.RESISTANCE);
	}

	public static void ghast(Ghast ghast, double progress) {
		RandomSource random = ghast.getRandom();
		Effects.roll(ghast, random, progress, GHAST_RESISTANCE, MobEffects.RESISTANCE);
		Effects.roll(ghast, random, progress, GHAST_REGENERATION, MobEffects.REGENERATION);
	}

	/** As for slimes, the smaller cubes a magma cube splits into inherit its effects (vanilla conversion). */
	public static void magmaCube(MagmaCube cube, double progress) {
		RandomSource random = cube.getRandom();
		Effects.roll(cube, random, progress, MAGMA_CUBE_SPEED, MobEffects.SPEED);
		Effects.roll(cube, random, progress, MAGMA_CUBE_RESISTANCE, MobEffects.RESISTANCE);
	}
}
