package com.hardermobs.mob;

import com.hardermobs.logic.ArmorTier;
import com.hardermobs.logic.GearTables;
import com.hardermobs.logic.ScaledChance;
import com.hardermobs.logic.WeaponTier;
import com.hardermobs.logic.WeaponType;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Frostbite;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** Weapons, armor, health and effects for the zombie and skeleton families (spec: "Zombies and Skeletons"). */
public final class UndeadGear {
	public static final double MAX_HEALTH = 30.0;

	private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static final List<Holder<Potion>> ARROW_POTIONS = List.of(Potions.POISON, Potions.WEAKNESS, Potions.SLOWNESS, Potions.HARMING);

	private static final ScaledChance ZOMBIE_SPEED = new ScaledChance(0.05, 0.30);
	private static final ScaledChance ZOMBIE_STRENGTH = new ScaledChance(0.05, 0.25);
	private static final ScaledChance ZOMBIE_RESISTANCE = new ScaledChance(0.05, 0.25);
	private static final ScaledChance SKELETON_SPEED = new ScaledChance(0.05, 0.25);
	private static final ScaledChance SKELETON_STRENGTH = new ScaledChance(0.05, 0.20);
	private static final ScaledChance SKELETON_RESISTANCE = new ScaledChance(0.05, 0.25);
	private static final ScaledChance REGENERATION = new ScaledChance(0.0, 0.15);

	private UndeadGear() {
	}

	/** Weapons, then armor, then potion effects (the spec's calculation order; mounts are rolled earlier). */
	public static void equip(Mob mob, ServerLevel level, double progress) {
		RandomSource random = mob.getRandom();
		boolean zombie = MobFamilies.isZombie(mob);
		// Drowned (trident/fishing rod) and Frostbite (ice balls) keep their vanilla main hand and its drop chance.
		boolean keepsVanillaMainHand = mob instanceof Drowned || mob instanceof Frostbite;

		// --- Weapons ---
		if (zombie) {
			if (!keepsVanillaMainHand) {
				ItemStack weapon = ItemStack.EMPTY;
				if (GearTables.ZOMBIE_ARMED.test(random.nextDouble(), progress)) {
					weapon = weapon(GearTables.ZOMBIE_WEAPON_TYPE.pick(random.nextDouble(), progress), random, progress);
				}
				mob.setItemSlot(EquipmentSlot.MAINHAND, weapon);
			}
		} else {
			if (mob.getMainHandItem().isEmpty()) {
				mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
			}
			if (GearTables.SKELETON_MELEE_BACKUP.test(random.nextDouble(), progress)) {
				mob.setItemSlot(EquipmentSlot.OFFHAND, weapon(GearTables.SKELETON_BACKUP_TYPE.pick(random.nextDouble(), progress), random, progress));
				mob.addTag(MeleeBackup.TAG);
			} else if (GearTables.TIPPED_ARROWS.test(random.nextDouble(), progress)) {
				Holder<Potion> potion = ARROW_POTIONS.get(random.nextInt(ARROW_POTIONS.size()));
				mob.setItemSlot(EquipmentSlot.OFFHAND, PotionContents.createItemStack(Items.TIPPED_ARROW, potion));
			}
		}

		// --- Armor ---
		ArmorTier helmet = GearTables.HELMET.pick(random.nextDouble(), progress);
		mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(GearItems.armor(helmet, EquipmentSlot.HEAD)));
		for (EquipmentSlot slot : ARMOR_SLOTS) {
			if (slot == EquipmentSlot.HEAD) {
				continue;
			}
			ArmorTier tier = GearTables.extraPiece(helmet, random.nextDouble(), random.nextDouble(), progress);
			mob.setItemSlot(slot, tier == null ? ItemStack.EMPTY : new ItemStack(GearItems.armor(tier, slot)));
		}

		// --- Enchantments ---
		double enchantChance = GearTables.ENCHANT.at(progress) + (helmet.isElite() ? GearTables.ELITE_ENCHANT_BONUS : 0.0);
		int enchantLevel = GearTables.enchantLevel(progress);
		for (EquipmentSlot slot : EquipmentSlot.VALUES) {
			if (slot == EquipmentSlot.MAINHAND && keepsVanillaMainHand) {
				continue;
			}
			if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR || slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND) {
				ItemStack stack = mob.getItemBySlot(slot);
				if (!stack.isEmpty() && !stack.is(Items.TIPPED_ARROW) && !stack.isEnchanted() && random.nextDouble() < enchantChance) {
					mob.setItemSlot(slot, enchant(stack, enchantLevel, level, random));
				}
			}
		}

		// Generated arms and armor never drop.
		for (EquipmentSlot slot : EquipmentSlot.VALUES) {
			if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR || slot == EquipmentSlot.OFFHAND
					|| (slot == EquipmentSlot.MAINHAND && !keepsVanillaMainHand)) {
				mob.setDropChance(slot, 0.0F);
			}
		}

		// --- Behavior & health ---
		if (mob instanceof Zombie z) {
			z.setCanBreakDoors(true); // no-op for drowned, which cannot walk-path to doors
		}
		applyHealth(mob, true);

		// --- Potion effects ---
		if (zombie) {
			Effects.roll(mob, random, progress, ZOMBIE_SPEED, MobEffects.SPEED);
			Effects.roll(mob, random, progress, ZOMBIE_STRENGTH, MobEffects.STRENGTH);
			Effects.roll(mob, random, progress, ZOMBIE_RESISTANCE, MobEffects.RESISTANCE);
		} else {
			Effects.roll(mob, random, progress, SKELETON_SPEED, MobEffects.SPEED);
			Effects.roll(mob, random, progress, SKELETON_STRENGTH, MobEffects.STRENGTH);
			Effects.roll(mob, random, progress, SKELETON_RESISTANCE, MobEffects.RESISTANCE);
		}
		Effects.roll(mob, random, progress, REGENERATION, MobEffects.REGENERATION);
	}

	/** Sets base max health to 30; {@code heal} tops the mob up (for fresh spawns). */
	public static void applyHealth(Mob mob, boolean heal) {
		AttributeInstance maxHealth = mob.getAttribute(Attributes.MAX_HEALTH);
		if (maxHealth != null && maxHealth.getBaseValue() != MAX_HEALTH) {
			maxHealth.setBaseValue(MAX_HEALTH);
		}
		if (heal) {
			mob.setHealth(mob.getMaxHealth());
		}
	}

	private static ItemStack weapon(WeaponType type, RandomSource random, double progress) {
		WeaponTier tier = GearTables.WEAPON_TIER.pick(random.nextDouble(), progress);
		return new ItemStack(GearItems.weapon(type, tier));
	}

	private static ItemStack enchant(ItemStack stack, int enchantLevel, ServerLevel level, RandomSource random) {
		Optional<HolderSet.Named<Enchantment>> allowed = level.registryAccess()
				.lookupOrThrow(Registries.ENCHANTMENT)
				.get(EnchantmentTags.ON_MOB_SPAWN_EQUIPMENT);
		return EnchantmentHelper.enchantItem(random, stack, enchantLevel, level.registryAccess(), allowed);
	}
}
