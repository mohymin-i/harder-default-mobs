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
import net.minecraft.world.entity.monster.spider.Spider;

/** Creepers, spiders, golems and bosses (spec sections of the same names). */
public final class OtherMobBuffs {
	private static final ScaledChance CREEPER_CHARGED = new ScaledChance(0.005, 0.08);
	private static final ScaledChance CREEPER_SPEED = new ScaledChance(0.10, 0.40);
	private static final ScaledChance CREEPER_RESISTANCE = new ScaledChance(0.0, 0.20);

	private static final ScaledChance SPIDER_EFFECT = new ScaledChance(0.25, 0.75);
	private static final List<Holder<MobEffect>> SPIDER_EFFECTS =
			List.of(MobEffects.SPEED, MobEffects.STRENGTH, MobEffects.REGENERATION, MobEffects.INVISIBILITY);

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

	/** Spider and Cave Spider. Skips spiders that already got vanilla's Hard-difficulty effect. */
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
