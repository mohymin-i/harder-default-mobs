package com.hardermobs.mob;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/** Better loot on player kills (spec "Drops" sections). Called after vanilla's death loot. */
public final class ExtraDrops {
	/** The potions witches drink themselves. */
	private static final List<Holder<Potion>> WITCH_DROP_POTIONS =
			List.of(Potions.HEALING, Potions.FIRE_RESISTANCE, Potions.WATER_BREATHING, Potions.SWIFTNESS);

	private ExtraDrops() {
	}

	public static void drop(Mob mob, ServerLevel level, DamageSource source) {
		RandomSource random = mob.getRandom();
		int looting = lootingLevel(level, source);
		if (MobFamilies.isZombieOrSkeleton(mob)) {
			armorMaterials(mob, level, random, looting);
		} else if (mob instanceof Creeper creeper) {
			drop(mob, level, Items.GUNPOWDER, 1 + random.nextInt(2) + (looting > 0 ? random.nextInt(looting + 1) : 0));
			if (random.nextDouble() < 0.10 + 0.05 * looting) {
				drop(mob, level, Items.TNT, 1);
			}
			if (creeper.isPowered()) {
				drop(mob, level, Items.TNT, 1 + random.nextInt(2));
			}
		} else if (mob instanceof Spider) {
			drop(mob, level, Items.STRING, random.nextInt(3));
			if (random.nextDouble() < 0.10 + 0.05 * looting) {
				drop(mob, level, Items.COBWEB, 1);
			}
		} else if (mob instanceof Enderman) {
			if (random.nextDouble() < 0.20 + 0.05 * looting) {
				drop(mob, level, Items.ENDER_PEARL, 1);
			}
		} else if (mob instanceof Witch) {
			if (random.nextDouble() < 0.10 + 0.05 * looting) {
				Holder<Potion> potion = WITCH_DROP_POTIONS.get(random.nextInt(WITCH_DROP_POTIONS.size()));
				mob.spawnAtLocation(level, PotionContents.createItemStack(Items.POTION, potion));
			}
		} else if (mob instanceof Phantom) {
			if (random.nextDouble() < 0.25 + 0.10 * looting) {
				drop(mob, level, Items.PHANTOM_MEMBRANE, 1);
			}
		} else if (mob instanceof Slime slime && slime.isTiny()) {
			drop(mob, level, Items.SLIME_BALL, random.nextInt(2));
		}
	}

	/** Each armor piece the mob spawned with (drop chance 0) may drop its material. */
	private static void armorMaterials(Mob mob, ServerLevel level, RandomSource random, int looting) {
		for (EquipmentSlot slot : EquipmentSlot.VALUES) {
			if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) {
				continue;
			}
			ItemStack piece = mob.getItemBySlot(slot);
			if (piece.isEmpty() || mob.getDropChances().byEquipment(slot) != 0.0F) {
				continue; // empty, or picked up from a player (that drops itself)
			}
			GearItems.MaterialDrop drop = GearItems.materialDrop(piece);
			if (drop != null && random.nextDouble() < drop.chance() + drop.lootingBonus() * looting) {
				drop(mob, level, drop.item(), 1);
			}
		}
	}

	private static void drop(Mob mob, ServerLevel level, net.minecraft.world.item.Item item, int count) {
		if (count > 0) {
			mob.spawnAtLocation(level, new ItemStack(item, count));
		}
	}

	private static int lootingLevel(ServerLevel level, DamageSource source) {
		if (!(source.getEntity() instanceof LivingEntity killer)) {
			return 0;
		}
		Holder<Enchantment> looting = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
		return EnchantmentHelper.getEnchantmentLevel(looting, killer);
	}
}
