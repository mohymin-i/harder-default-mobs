package com.hardermobs.mob;

import com.hardermobs.logic.ScaledChance;
import com.hardermobs.mixin.CreeperAccessor;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;

/** Creepers, spiders, endermen, witches, phantoms, slimes, golems and bosses (spec sections of the same names). */
public final class OtherMobBuffs {
	private static final ScaledChance CREEPER_CHARGED = new ScaledChance(0.005, 0.08);
	private static final ScaledChance CREEPER_SPEED = new ScaledChance(0.10, 0.40);
	private static final ScaledChance CREEPER_RESISTANCE = new ScaledChance(0.0, 0.20);

	private static final ScaledChance SPIDER_EFFECT = new ScaledChance(0.25, 0.75);
	private static final List<Holder<MobEffect>> SPIDER_EFFECTS =
			List.of(MobEffects.SPEED, MobEffects.STRENGTH, MobEffects.REGENERATION, MobEffects.INVISIBILITY);

	private static final ScaledChance ENDERMAN_SPEED = new ScaledChance(0.0, 0.15);
	private static final ScaledChance ENDERMAN_STRENGTH = new ScaledChance(0.05, 0.25);
	private static final ScaledChance ENDERMAN_RESISTANCE = new ScaledChance(0.0, 0.20);

	private static final ScaledChance WITCH_SPEED = new ScaledChance(0.05, 0.20);
	private static final ScaledChance WITCH_RESISTANCE = new ScaledChance(0.0, 0.20);
	/** Chance a thrown Harming, Poison or Slowness potion is the strong (level II / IV) version. */
	public static final ScaledChance WITCH_STRONG_POTION = new ScaledChance(0.0, 0.50);

	/**
	 * Chance a phantom is size 1-3 instead of vanilla's size 0. Vanilla quirk: a size-0 phantom keeps the
	 * generic monster attack damage of 2, while any larger phantom deals 6 + size, so this is a big step up.
	 */
	public static final ScaledChance PHANTOM_LARGE = new ScaledChance(0.0, 0.25);
	public static final int PHANTOM_MAX_SIZE = 3;
	private static final ScaledChance PHANTOM_STRENGTH = new ScaledChance(0.0, 0.15);
	private static final ScaledChance PHANTOM_RESISTANCE = new ScaledChance(0.0, 0.20);

	private static final ScaledChance SLIME_SPEED = new ScaledChance(0.0, 0.20);
	private static final ScaledChance SLIME_RESISTANCE = new ScaledChance(0.0, 0.20);

	private OtherMobBuffs() {
	}

	public static void creeper(Creeper creeper, double progress, boolean naturalSpawn) {
		RandomSource random = creeper.getRandom();
		if (naturalSpawn && !creeper.isPowered() && CREEPER_CHARGED.test(random.nextDouble(), progress)) {
			creeper.getEntityData().set(CreeperAccessor.hardermobs$poweredData(), true);
		}
		Effects.roll(creeper, random, progress, CREEPER_SPEED, MobEffects.SPEED);
		Effects.roll(creeper, random, progress, CREEPER_RESISTANCE, MobEffects.RESISTANCE);
	}

	/**
	 * Spider and Cave Spider. Replaces vanilla's Hard-difficulty roll, which SpiderMixin disables.
	 * Spiders from worlds saved before the mod was installed may already carry vanilla's effect; they keep it.
	 */
	public static void spider(Spider spider, double progress) {
		RandomSource random = spider.getRandom();
		for (Holder<MobEffect> effect : SPIDER_EFFECTS) {
			if (spider.hasEffect(effect)) {
				return;
			}
		}
		if (SPIDER_EFFECT.test(random.nextDouble(), progress)) {
			Holder<MobEffect> effect = SPIDER_EFFECTS.get(random.nextInt(SPIDER_EFFECTS.size()));
			boolean upgrade = effect != MobEffects.INVISIBILITY && Effects.LEVEL_TWO.test(random.nextDouble(), progress);
			Effects.add(spider, effect, upgrade ? 1 : 0);
		}
	}

	public static void enderman(Enderman enderman, double progress) {
		RandomSource random = enderman.getRandom();
		Effects.roll(enderman, random, progress, ENDERMAN_SPEED, MobEffects.SPEED);
		Effects.roll(enderman, random, progress, ENDERMAN_STRENGTH, MobEffects.STRENGTH);
		Effects.roll(enderman, random, progress, ENDERMAN_RESISTANCE, MobEffects.RESISTANCE);
	}

	public static void witch(Witch witch, double progress) {
		RandomSource random = witch.getRandom();
		Effects.roll(witch, random, progress, WITCH_SPEED, MobEffects.SPEED);
		Effects.roll(witch, random, progress, WITCH_RESISTANCE, MobEffects.RESISTANCE);
	}

	/** Called by WitchMixin for each potion a witch throws. Healing/Regeneration thrown at raiders stay as they are. */
	public static Holder<Potion> witchPotion(Holder<Potion> potion, RandomSource random, double progress) {
		Holder<Potion> strong = potion.is(Potions.HARMING) ? Potions.STRONG_HARMING
				: potion.is(Potions.POISON) ? Potions.STRONG_POISON
				: potion.is(Potions.SLOWNESS) ? Potions.STRONG_SLOWNESS
				: null;
		return strong != null && WITCH_STRONG_POTION.test(random.nextDouble(), progress) ? strong : potion;
	}

	public static void phantom(Phantom phantom, double progress) {
		RandomSource random = phantom.getRandom();
		if (phantom.getPhantomSize() == 0 && PHANTOM_LARGE.test(random.nextDouble(), progress)) {
			phantom.setPhantomSize(1 + random.nextInt(PHANTOM_MAX_SIZE));
		}
		Effects.roll(phantom, random, progress, PHANTOM_STRENGTH, MobEffects.STRENGTH);
		Effects.roll(phantom, random, progress, PHANTOM_RESISTANCE, MobEffects.RESISTANCE);
	}

	/** Slimes only (not magma cubes). The smaller slimes a slime splits into inherit its effects (vanilla conversion). */
	public static void slime(Slime slime, double progress) {
		RandomSource random = slime.getRandom();
		Effects.roll(slime, random, progress, SLIME_SPEED, MobEffects.SPEED);
		Effects.roll(slime, random, progress, SLIME_RESISTANCE, MobEffects.RESISTANCE);
	}

	/** Villager-spawned iron golems only; golems built by players stay vanilla. */
	public static void ironGolem(IronGolem golem) {
		if (golem.isPlayerCreated()) {
			return;
		}
		Effects.add(golem, MobEffects.REGENERATION, 0);
		Effects.add(golem, MobEffects.RESISTANCE, 0);
		Effects.add(golem, MobEffects.SPEED, 0);
		Effects.add(golem, MobEffects.JUMP_BOOST, 0);
		Effects.add(golem, MobEffects.STRENGTH, 0);
	}

	/** All snow golems, including player-built ones. */
	public static void snowGolem(SnowGolem golem) {
		Effects.add(golem, MobEffects.REGENERATION, 0);
		Effects.add(golem, MobEffects.RESISTANCE, 0);
		Effects.add(golem, MobEffects.SPEED, 0);
		Effects.add(golem, MobEffects.JUMP_BOOST, 0);
	}

	/** Wither, Ender Dragon, Warden, Elder Guardian. Forced because the Wither and Dragon reject effects. */
	public static void boss(LivingEntity boss) {
		Effects.force(boss, MobEffects.RESISTANCE, 0);
	}
}
