package com.hardermobs.mixin;

import com.hardermobs.mob.MeleeBackup;
import com.hardermobs.mob.MobFamilies;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSkeleton.class)
public abstract class AbstractSkeletonMixin extends Monster {
	protected AbstractSkeletonMixin(EntityType<? extends Monster> type, Level level) {
		super(type, level);
	}

	/** Skeletons hunt villagers and break doors. (Melee-backup swapping is driven from MobMixin.) */
	@Inject(method = "registerGoals", at = @At("TAIL"))
	private void hardermobs$addGoals(CallbackInfo ci) {
		AbstractSkeleton self = (AbstractSkeleton) (Object) this;
		if (!MobFamilies.isSkeleton(self)) {
			return; // wither skeletons stay vanilla
		}
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(self, AbstractVillager.class, false));
		if (this.navigation.canNavigateGround()) {
			this.navigation.setCanOpenDoors(true); // lets paths go through doors so the goal below can break them
			this.goalSelector.addGoal(1, new BreakDoorGoal(self, d -> d == Difficulty.NORMAL || d == Difficulty.HARD));
		}
	}

	/**
	 * Vanilla picks the bow goal if a bow is in either hand. A skeleton holding its melee backup in
	 * the main hand (bow tucked in the off hand) must use the melee goal instead.
	 */
	@ModifyExpressionValue(
			method = "reassessWeaponGoal",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/skeleton/AbstractSkeleton;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"))
	private ItemStack hardermobs$mainHandDecides(ItemStack original) {
		return MeleeBackup.hasBackup(this) ? this.getMainHandItem() : original;
	}
}
