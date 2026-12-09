package com.hardermobs.mixin;

import com.hardermobs.mob.Mounts;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mounts the mod spawned despawn like monsters, unless a player has saddled or named them. */
@Mixin(Animal.class)
public abstract class AnimalMixin {
	@Inject(method = "removeWhenFarAway", at = @At("HEAD"), cancellable = true)
	private void hardermobs$despawnMounts(double distSqr, CallbackInfoReturnable<Boolean> cir) {
		Animal self = (Animal) (Object) this;
		if (self.entityTags().contains(Mounts.MOUNT_TAG) && !self.isSaddled() && !self.hasCustomName()) {
			cir.setReturnValue(true);
		}
	}
}
