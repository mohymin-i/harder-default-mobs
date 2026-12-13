package com.hardermobs.mob;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.item.ItemStack;

/**
 * Skeletons with a melee backup keep a sword or axe in the off hand. When their target comes within
 * 5 blocks they swap it into the main hand (and fight in melee); past 8 blocks, or with no target,
 * they swap the bow back.
 *
 * <p>Driven from {@code MobMixin} just before {@code customServerAiStep}, not from a goal: swapping
 * hands makes vanilla rebuild the skeleton's goals, which crashes if done while goals are ticking.
 */
public final class MeleeBackup {
	/** Entity tag marking a skeleton that carries a melee backup weapon. */
	public static final String TAG = "hardermobs.melee_backup";

	public static final double SWITCH_TO_MELEE_DISTANCE = 5.0;
	public static final double SWITCH_TO_BOW_DISTANCE = 8.0;
	public static final int MIN_TICKS_BETWEEN_SWAPS = 20;

	private MeleeBackup() {
	}

	public static boolean hasBackup(LivingEntity entity) {
		return entity.entityTags().contains(TAG);
	}

	public static boolean isMeleeWeapon(ItemStack stack) {
		return stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES);
	}

	/** True when the skeleton should swap its main and off hand right now. */
	public static boolean shouldSwap(AbstractSkeleton skeleton) {
		boolean meleeMode = isMeleeWeapon(skeleton.getMainHandItem());
		if (!meleeMode && !isMeleeWeapon(skeleton.getOffhandItem())) {
			return false; // lost the weapon somehow; nothing to swap
		}
		LivingEntity target = skeleton.getTarget();
		boolean targetValid = target != null && target.isAlive();
		double distSqr = targetValid ? skeleton.distanceToSqr(target) : Double.MAX_VALUE;
		if (meleeMode) {
			return distSqr > SWITCH_TO_BOW_DISTANCE * SWITCH_TO_BOW_DISTANCE;
		}
		return targetValid && distSqr <= SWITCH_TO_MELEE_DISTANCE * SWITCH_TO_MELEE_DISTANCE;
	}

	/**
	 * Swaps main and off hand, with their drop chances (drop chances belong to slots, so a picked-up item
	 * would otherwise lose its guaranteed drop and the generated weapon would gain it). Setting a
	 * skeleton's hand items makes vanilla pick the matching attack goal.
	 */
	public static void swapHands(AbstractSkeleton skeleton) {
		if (skeleton.isUsingItem()) {
			skeleton.stopUsingItem(); // abandon a half-drawn bow
		}
		ItemStack main = skeleton.getMainHandItem();
		ItemStack off = skeleton.getOffhandItem();
		float mainDropChance = skeleton.getDropChances().byEquipment(EquipmentSlot.MAINHAND);
		float offDropChance = skeleton.getDropChances().byEquipment(EquipmentSlot.OFFHAND);
		skeleton.setItemSlot(EquipmentSlot.MAINHAND, off);
		skeleton.setItemSlot(EquipmentSlot.OFFHAND, main);
		skeleton.setDropChance(EquipmentSlot.MAINHAND, offDropChance);
		skeleton.setDropChance(EquipmentSlot.OFFHAND, mainDropChance);
		skeleton.reassessWeaponGoal();
	}
}
