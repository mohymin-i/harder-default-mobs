package com.hardermobs.mixin;

import com.hardermobs.mob.MobFamilies;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.VillagerHostilesSensor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Villagers panic and flee from skeletons, now that skeletons hunt them. */
@Mixin(VillagerHostilesSensor.class)
public abstract class VillagerHostilesSensorMixin {
	@Unique
	private static final float SKELETON_FLEE_DISTANCE = 12.0F;

	@Inject(method = "isHostile", at = @At("HEAD"), cancellable = true)
	private void hardermobs$skeletonsAreHostile(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
		if (MobFamilies.isSkeleton(entity)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "isClose", at = @At("HEAD"), cancellable = true)
	private void hardermobs$skeletonFleeDistance(LivingEntity body, LivingEntity mob, CallbackInfoReturnable<Boolean> cir) {
		if (MobFamilies.isSkeleton(mob)) {
			cir.setReturnValue(mob.distanceToSqr(body) <= SKELETON_FLEE_DISTANCE * SKELETON_FLEE_DISTANCE);
		}
	}
}
