package com.hardermobs.mob;

import com.hardermobs.logic.GearTables;
import com.hardermobs.logic.ScaledChance;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;

/**
 * Pillagers, vindicators, evokers and ravagers (spec "Illagers"), wherever they spawn: patrols, outposts,
 * mansions and raids. Illagers get no armor: their model doesn't draw it.
 */
public final class Illagers {
	/** Pillagers shoot from a stack: unlike a skeleton's bow, a crossbow uses up the arrow it loads. */
	public static final int TIPPED_ARROW_STACK = 64;

	/** Evokers summon this many vexes per spell in vanilla, plus up to {@link #EXTRA_VEX_ROLLS} more. */
	public static final int VANILLA_VEXES = 3;
	public static final int EXTRA_VEX_ROLLS = 2;
	public static final ScaledChance EXTRA_VEX = new ScaledChance(0.0, 0.50);

	private static final ScaledChance PILLAGER_SPEED = new ScaledChance(0.05, 0.25);
	private static final ScaledChance PILLAGER_RESISTANCE = new ScaledChance(0.05, 0.25);

	private static final ScaledChance VINDICATOR_SPEED = new ScaledChance(0.05, 0.25);
	private static final ScaledChance VINDICATOR_STRENGTH = new ScaledChance(0.05, 0.25);
	private static final ScaledChance VINDICATOR_RESISTANCE = new ScaledChance(0.05, 0.25);

	private static final ScaledChance EVOKER_SPEED = new ScaledChance(0.05, 0.25);
	private static final ScaledChance EVOKER_RESISTANCE = new ScaledChance(0.05, 0.25);
	private static final ScaledChance EVOKER_REGENERATION = new ScaledChance(0.0, 0.15);

	private static final ScaledChance RAVAGER_SPEED = new ScaledChance(0.0, 0.15);
	private static final ScaledChance RAVAGER_STRENGTH = new ScaledChance(0.0, 0.20);
	private static final ScaledChance RAVAGER_RESISTANCE = new ScaledChance(0.05, 0.25);

	private Illagers() {
	}

	/**
	 * Crossbow enchantment roll, and 5% -> 30% carry tipped arrows in the off hand (the skeletons' odds). A
	 * raid's crossbow enchantments are applied before the mod sees the pillager, so they count as already enchanted.
	 */
	public static void pillager(Pillager pillager, ServerLevel level, double progress) {
		RandomSource random = pillager.getRandom();
		SpawnGear.enchantAndKeep(pillager, EquipmentSlot.MAINHAND, level, progress);
		if (GearTables.TIPPED_ARROWS.test(random.nextDouble(), progress)
				&& pillager.getMainHandItem().is(Items.CROSSBOW) && pillager.getOffhandItem().isEmpty()) {
			Holder<Potion> potion = UndeadGear.ARROW_POTIONS.get(random.nextInt(UndeadGear.ARROW_POTIONS.size()));
			ItemStack arrows = PotionContents.createItemStack(Items.TIPPED_ARROW, potion);
			arrows.setCount(TIPPED_ARROW_STACK);
			if (SpawnGear.setGenerated(pillager, EquipmentSlot.OFFHAND, arrows)) {
				pillager.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
			}
		}
		Effects.roll(pillager, random, progress, PILLAGER_SPEED, MobEffects.SPEED);
		Effects.roll(pillager, random, progress, PILLAGER_RESISTANCE, MobEffects.RESISTANCE);
	}

	public static void vindicator(Vindicator vindicator, ServerLevel level, double progress) {
		RandomSource random = vindicator.getRandom();
		SpawnGear.enchantAndKeep(vindicator, EquipmentSlot.MAINHAND, level, progress);
		Effects.roll(vindicator, random, progress, VINDICATOR_SPEED, MobEffects.SPEED);
		Effects.roll(vindicator, random, progress, VINDICATOR_STRENGTH, MobEffects.STRENGTH);
		Effects.roll(vindicator, random, progress, VINDICATOR_RESISTANCE, MobEffects.RESISTANCE);
	}

	public static void evoker(Evoker evoker, double progress) {
		RandomSource random = evoker.getRandom();
		Effects.roll(evoker, random, progress, EVOKER_SPEED, MobEffects.SPEED);
		Effects.roll(evoker, random, progress, EVOKER_RESISTANCE, MobEffects.RESISTANCE);
		Effects.roll(evoker, random, progress, EVOKER_REGENERATION, MobEffects.REGENERATION);
	}

	public static void ravager(Ravager ravager, double progress) {
		RandomSource random = ravager.getRandom();
		Effects.roll(ravager, random, progress, RAVAGER_SPEED, MobEffects.SPEED);
		Effects.roll(ravager, random, progress, RAVAGER_STRENGTH, MobEffects.STRENGTH);
		Effects.roll(ravager, random, progress, RAVAGER_RESISTANCE, MobEffects.RESISTANCE);
	}

	/** How many vexes one summon spell calls up (EvokerSummonSpellGoalMixin): 3, plus two rolls of 0% -> 50%. */
	public static int vexesPerSpell(RandomSource random, double progress) {
		int vexes = VANILLA_VEXES;
		for (int i = 0; i < EXTRA_VEX_ROLLS; i++) {
			if (EXTRA_VEX.test(random.nextDouble(), progress)) {
				vexes++;
			}
		}
		return vexes;
	}
}
