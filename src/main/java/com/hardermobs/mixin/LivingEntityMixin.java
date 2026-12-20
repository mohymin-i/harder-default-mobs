package com.hardermobs.mixin;

import com.hardermobs.combat.RandomCrits;
import com.hardermobs.mob.MobFamilies;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Random crits (multiplies an eligible hit's damage before armor, then shows feedback), and undead Regeneration. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Unique
	private boolean hardermobs$critPending;

	@ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
	private float hardermobs$applyRandomCrit(float damage, ServerLevel level, DamageSource source, float originalDamage) {
		hardermobs$critPending = false;
		if (!(damage > 0)) {
			return damage;
		}
		LivingEntity self = (LivingEntity) (Object) this;
		LivingEntity attacker = RandomCrits.eligibleAttacker(self, source);
		if (attacker == null) {
			return damage;
		}
		double multiplier = RandomCrits.rollMultiplier(attacker, level.getServer());
		if (multiplier <= 1.0) {
			return damage;
		}
		hardermobs$critPending = true;
		return (float) (damage * multiplier);
	}

	/**
	 * Undead are immune to Regeneration in vanilla, which would make the spec's Regeneration roll for
	 * zombies and skeletons do nothing. Let the mod's own Regeneration (infinite and ambient) through.
	 */
	@Inject(method = "canBeAffected", at = @At("HEAD"), cancellable = true)
	private void hardermobs$undeadRegeneration(MobEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
		if (effect.is(MobEffects.REGENERATION) && effect.isInfiniteDuration() && effect.isAmbient()
				&& MobFamilies.isZombieOrSkeleton((LivingEntity) (Object) this)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "hurtServer", at = @At("RETURN"))
	private void hardermobs$critFeedback(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
		if (hardermobs$critPending) {
			hardermobs$critPending = false;
			if (cir.getReturnValueZ()) {
				RandomCrits.playCritFeedback(level, (LivingEntity) (Object) this);
			}
		}
	}
}
