package com.hardermobs.mob;

import com.hardermobs.logic.ArmorTier;
import com.hardermobs.logic.WeaponTier;
import com.hardermobs.logic.WeaponType;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/** Maps the logic-layer tiers to vanilla items, and armor items back to their material drop. */
public final class GearItems {
	private GearItems() {
	}

	/** The material each generated armor item can drop, and the drop odds from the spec. */
	public record MaterialDrop(Item item, double chance, double lootingBonus) {
	}

	private static final Map<Item, MaterialDrop> ARMOR_MATERIAL_DROPS = new IdentityHashMap<>();

	static {
		for (ArmorTier tier : ArmorTier.values()) {
			MaterialDrop drop = switch (tier) {
				case LEATHER -> new MaterialDrop(Items.LEATHER, 0.30, 0.05);
				case COPPER -> new MaterialDrop(Items.COPPER_INGOT, 0.30, 0.05);
				case IRON -> new MaterialDrop(Items.IRON_INGOT, 0.25, 0.05);
				case GOLD -> new MaterialDrop(Items.GOLD_INGOT, 0.25, 0.05);
				case DIAMOND -> new MaterialDrop(Items.DIAMOND, 0.08, 0.02);
				case NETHERITE -> new MaterialDrop(Items.NETHERITE_SCRAP, 0.04, 0.01);
			};
			for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
				ARMOR_MATERIAL_DROPS.put(armor(tier, slot), drop);
			}
		}
	}

	public static @Nullable MaterialDrop materialDrop(ItemStack armor) {
		return ARMOR_MATERIAL_DROPS.get(armor.getItem());
	}

	public static Item armor(ArmorTier tier, EquipmentSlot slot) {
		return switch (tier) {
			case LEATHER -> pick(slot, Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS);
			case COPPER -> pick(slot, Items.COPPER_HELMET, Items.COPPER_CHESTPLATE, Items.COPPER_LEGGINGS, Items.COPPER_BOOTS);
			case GOLD -> pick(slot, Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS);
			case IRON -> pick(slot, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);
			case DIAMOND -> pick(slot, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);
			case NETHERITE -> pick(slot, Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS);
		};
	}

	private static Item pick(EquipmentSlot slot, Item head, Item chest, Item legs, Item feet) {
		return switch (slot) {
			case HEAD -> head;
			case CHEST -> chest;
			case LEGS -> legs;
			case FEET -> feet;
			default -> throw new IllegalArgumentException("Not a humanoid armor slot: " + slot);
		};
	}

	public static Item weapon(WeaponType type, WeaponTier tier) {
		return switch (type) {
			case SWORD -> switch (tier) {
				case STONE -> Items.STONE_SWORD;
				case COPPER -> Items.COPPER_SWORD;
				case IRON -> Items.IRON_SWORD;
				case GOLD -> Items.GOLDEN_SWORD;
				case DIAMOND -> Items.DIAMOND_SWORD;
				case NETHERITE -> Items.NETHERITE_SWORD;
			};
			case AXE -> switch (tier) {
				case STONE -> Items.STONE_AXE;
				case COPPER -> Items.COPPER_AXE;
				case IRON -> Items.IRON_AXE;
				case GOLD -> Items.GOLDEN_AXE;
				case DIAMOND -> Items.DIAMOND_AXE;
				case NETHERITE -> Items.NETHERITE_AXE;
			};
			case SPEAR -> switch (tier) {
				case STONE -> Items.STONE_SPEAR;
				case COPPER -> Items.COPPER_SPEAR;
				case IRON -> Items.IRON_SPEAR;
				case GOLD -> Items.GOLDEN_SPEAR;
				case DIAMOND -> Items.DIAMOND_SPEAR;
				case NETHERITE -> Items.NETHERITE_SPEAR;
			};
		};
	}
}
