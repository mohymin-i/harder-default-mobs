package com.hardermobs.mixin;

import com.hardermobs.day.ScalingState;
import net.minecraft.world.entity.MobCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Monster mob cap grows with the day counter (x1.0 -> x1.5 by default). */
@Mixin(MobCategory.class)
public abstract class MobCategoryMixin {
	@Inject(method = "getMaxInstancesPerChunk", at = @At("RETURN"), cancellable = true)
	private void hardermobs$scaleMonsterCap(CallbackInfoReturnable<Integer> cir) {
		if ((Object) this == MobCategory.MONSTER) {
			cir.setReturnValue((int) Math.round(cir.getReturnValueI() * ScalingState.monsterCapMultiplier()));
		}
	}
}
