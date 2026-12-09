package com.hardermobs.mixin;

import com.hardermobs.mob.ExtraDrops;
import com.hardermobs.mob.MeleeBackup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobMixin {
	@Unique
	private int hardermobs$ticksSinceWeaponSwap = MeleeBackup.MIN_TICKS_BETWEEN_SWAPS;

	/** Extra loot. Runs inside vanilla's death-loot step, so it respects the mob-loot game rule. */
	@Inject(method = "dropCustomDeathLoot", at = @At("TAIL"))
	private void hardermobs$extraDrops(ServerLevel level, DamageSource source, boolean killedByPlayer, CallbackInfo ci) {
		if (killedByPlayer) {
			ExtraDrops.drop((Mob) (Object) this, level, source);
		}
	}

	/**
	 * Melee-backup skeletons swap weapons here, after goals have ticked: swapping rebuilds the
	 * skeleton's goal list, which must not happen while that list is being iterated.
	 */
	@Inject(method = "serverAiStep", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Mob;customServerAiStep(Lnet/minecraft/server/level/ServerLevel;)V"))
	private void hardermobs$meleeBackupSwap(CallbackInfo ci) {
		if ((Object) this instanceof AbstractSkeleton skeleton && MeleeBackup.hasBackup(skeleton)) {
			if (++hardermobs$ticksSinceWeaponSwap >= MeleeBackup.MIN_TICKS_BETWEEN_SWAPS && MeleeBackup.shouldSwap(skeleton)) {
				MeleeBackup.swapHands(skeleton);
				hardermobs$ticksSinceWeaponSwap = 0;
			}
		}
	}
}
