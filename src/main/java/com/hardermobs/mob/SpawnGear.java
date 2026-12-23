package com.hardermobs.mob;

import com.hardermobs.logic.GearTables;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** Spawn-gear helpers shared by every mob whose weapons or armor the mod touches. */
public final class SpawnGear {
	private SpawnGear() {
	}

	/**
	 * Puts generated gear in a slot unless the slot holds an item the mob must drop (picked up from the
	 * ground, or a raid captain's banner). Returns whether it did.
	 */
	public static boolean setGenerated(Mob mob, EquipmentSlot slot, ItemStack stack) {
		if (mob.getDropChances().isPreserved(slot)) {
			return false;
		}
		mob.setItemSlot(slot, stack);
		return true;
	}

	/**
	 * The gear roll for an item a mob spawned with (spec: "Enchantments" under Zombies and Skeletons): enchanted
	 * 10% -> 50% of the time at power 5 -> 30, unless it is already enchanted, and then never dropped. Items
	 * the mob must drop are left alone.
	 */
	public static void enchantAndKeep(Mob mob, EquipmentSlot slot, ServerLevel level, double progress) {
		if (mob.getDropChances().isPreserved(slot)) {
			return;
		}
		ItemStack stack = mob.getItemBySlot(slot);
		if (stack.isEmpty()) {
			return;
		}
		RandomSource random = mob.getRandom();
		if (!stack.isEnchanted() && GearTables.ENCHANT.test(random.nextDouble(), progress)) {
			mob.setItemSlot(slot, enchant(stack, GearTables.enchantLevel(progress), level, random));
		}
		mob.setDropChance(slot, 0.0F);
	}

	/** Enchants like an enchanting table at {@code enchantLevel}, from vanilla's mob-spawn-equipment list. */
	public static ItemStack enchant(ItemStack stack, int enchantLevel, ServerLevel level, RandomSource random) {
		Optional<HolderSet.Named<Enchantment>> allowed = level.registryAccess()
				.lookupOrThrow(Registries.ENCHANTMENT)
				.get(EnchantmentTags.ON_MOB_SPAWN_EQUIPMENT);
		return EnchantmentHelper.enchantItem(random, stack, enchantLevel, level.registryAccess(), allowed);
	}
}
