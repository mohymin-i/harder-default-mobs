package com.hardermobs.mixin;

import com.hardermobs.mob.MobFamilies;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.entity.ai.goal.DoorInteractGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Zombies (vanilla: Hard only) and skeletons break doors on Normal and Hard. */
@Mixin(BreakDoorGoal.class)
public abstract class BreakDoorGoalMixin extends DoorInteractGoal {
	private BreakDoorGoalMixin(Mob mob) {
		super(mob);
	}

	@Inject(method = "isValidDifficulty", at = @At("HEAD"), cancellable = true)
	private void hardermobs$normalAndHard(Difficulty difficulty, CallbackInfoReturnable<Boolean> cir) {
		if ((difficulty == Difficulty.NORMAL || difficulty == Difficulty.HARD) && MobFamilies.isZombieOrSkeleton(this.mob)) {
			cir.setReturnValue(true);
		}
	}
}
