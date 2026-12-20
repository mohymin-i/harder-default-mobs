package com.hardermobs.mob;

import com.hardermobs.logic.ScaledChance;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public final class Effects {
	/** Chance an applied mob effect is upgraded to level II (spec: 0% -> 25%). */
	public static final ScaledChance LEVEL_TWO = new ScaledChance(0.0, 0.25);

	private Effects() {
	}

	/** Infinite effect with faint (ambient) particles. */
	public static MobEffectInstance infinite(Holder<MobEffect> effect, int amplifier) {
		return new MobEffectInstance(effect, MobEffectInstance.INFINITE_DURATION, amplifier, true, true);
	}

	public static void add(LivingEntity entity, Holder<MobEffect> effect, int amplifier) {
		entity.addEffect(infinite(effect, amplifier));
	}

	/** Adds an effect even to mobs that normally reject all effects (the Wither and the Ender Dragon). */
	public static void force(LivingEntity entity, Holder<MobEffect> effect, int amplifier) {
		entity.forceAddEffect(infinite(effect, amplifier), null);
	}

	/** Removes the effects this mod gives (infinite and ambient; vanilla never gives those to mobs). */
	public static void removeModEffects(LivingEntity entity) {
		List<Holder<MobEffect>> modEffects = entity.getActiveEffects().stream()
				.filter(e -> e.isInfiniteDuration() && e.isAmbient())
				.map(MobEffectInstance::getEffect)
				.toList();
		modEffects.forEach(entity::removeEffect);
	}

	/** Rolls {@code chance}; on success applies the effect, possibly upgraded to level II. */
	public static void roll(LivingEntity entity, RandomSource random, double progress, ScaledChance chance, Holder<MobEffect> effect) {
		if (chance.test(random.nextDouble(), progress)) {
			add(entity, effect, LEVEL_TWO.test(random.nextDouble(), progress) ? 1 : 0);
		}
	}
}
