package com.hardermobs.logic;

/**
 * Every equipment probability from the spec (project-spec.md, "Zombies and Skeletons").
 * Values written as (start, end) scale with the day counter.
 */
public final class GearTables {
	private GearTables() {
	}

	/** Helmet odds for zombies and skeletons. Fixed: they do not change with the day counter. */
	public static final WeightedTable<ArmorTier> HELMET = WeightedTable.<ArmorTier>builder()
			.add(ArmorTier.NETHERITE, 0.10)
			.add(ArmorTier.DIAMOND, 0.40)
			.add(ArmorTier.GOLD, 9.5)
			.add(ArmorTier.IRON, 30)
			.add(ArmorTier.COPPER, 40)
			.add(ArmorTier.LEATHER, 20)
			.build();

	/** Chance for each non-helmet piece on a mob with an iron, copper or leather helmet. */
	public static final ScaledChance EXTRA_PIECE = new ScaledChance(0.50, 0.90);

	/** Chance an extra piece is the helmet's material; otherwise it is {@link ArmorTier#lower()}. */
	public static final double EXTRA_PIECE_SAME_TIER = 0.75;

	/** Chance a zombie (not drowned) spawns holding a weapon. */
	public static final ScaledChance ZOMBIE_ARMED = new ScaledChance(0.35, 0.85);

	public static final WeightedTable<WeaponType> ZOMBIE_WEAPON_TYPE = WeightedTable.<WeaponType>builder()
			.add(WeaponType.SWORD, 60)
			.add(WeaponType.AXE, 20)
			.add(WeaponType.SPEAR, 20)
			.build();

	/** Chance a skeleton carries a melee backup weapon in its off hand. */
	public static final ScaledChance SKELETON_MELEE_BACKUP = new ScaledChance(0.25, 0.75);

	public static final WeightedTable<WeaponType> SKELETON_BACKUP_TYPE = WeightedTable.<WeaponType>builder()
			.add(WeaponType.SWORD, 70)
			.add(WeaponType.AXE, 30)
			.build();

	public static final WeightedTable<WeaponTier> WEAPON_TIER = WeightedTable.<WeaponTier>builder()
			.add(WeaponTier.STONE, 35, 10)
			.add(WeaponTier.COPPER, 30, 20)
			.add(WeaponTier.IRON, 25, 35)
			.add(WeaponTier.GOLD, 5, 10)
			.add(WeaponTier.DIAMOND, 4.5, 20)
			.add(WeaponTier.NETHERITE, 0.5, 5)
			.build();

	/** Chance a skeleton without a melee backup carries tipped arrows in its off hand. */
	public static final ScaledChance TIPPED_ARROWS = new ScaledChance(0.05, 0.30);

	/** Chance each generated weapon or armor piece is enchanted. */
	public static final ScaledChance ENCHANT = new ScaledChance(0.10, 0.50);

	/** Bonus enchant chance for elite mobs (gold, diamond or netherite helmet). */
	public static final double ELITE_ENCHANT_BONUS = 0.25;

	/** Enchanting power used for generated gear (an enchanting table maxes out at 30). */
	public static final int ENCHANT_LEVEL_START = 5;
	public static final int ENCHANT_LEVEL_END = 30;

	public static int enchantLevel(double progress) {
		return (int) Math.round(Scaling.lerp(ENCHANT_LEVEL_START, ENCHANT_LEVEL_END, progress));
	}

	/**
	 * Picks the material of a non-helmet armor piece, or {@code null} for an empty slot.
	 *
	 * @param presenceRoll uniform [0, 1) deciding whether the piece exists
	 * @param tierRoll     uniform [0, 1) deciding same tier vs one tier lower
	 */
	public static ArmorTier extraPiece(ArmorTier helmet, double presenceRoll, double tierRoll, double progress) {
		if (helmet.isElite()) {
			return helmet;
		}
		if (!EXTRA_PIECE.test(presenceRoll, progress)) {
			return null;
		}
		return tierRoll < EXTRA_PIECE_SAME_TIER ? helmet : helmet.lower();
	}
}
