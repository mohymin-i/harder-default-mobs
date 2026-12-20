package com.hardermobs.mixin;

import com.hardermobs.day.ScalingState;
import com.hardermobs.mob.OtherMobBuffs;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.item.alchemy.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Witches throw strong Harming, Poison and Slowness potions more often as the days go by. */
@Mixin(Witch.class)
public abstract class WitchMixin {
	@ModifyArg(method = "performRangedAttack", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/item/alchemy/PotionContents;createItemStack(Lnet/minecraft/world/item/Item;Lnet/minecraft/core/Holder;)Lnet/minecraft/world/item/ItemStack;"),
			index = 1)
	private Holder<Potion> hardermobs$strongerPotions(Holder<Potion> potion) {
		Witch self = (Witch) (Object) this;
		if (self.level() instanceof ServerLevel level) {
			return OtherMobBuffs.witchPotion(potion, self.getRandom(), ScalingState.progress(level.getServer()));
		}
		return potion;
	}
}
