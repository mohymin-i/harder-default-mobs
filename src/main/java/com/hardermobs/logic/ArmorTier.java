package com.hardermobs.logic;

/** Armor materials mobs can spawn with, ordered weakest to strongest by total protection. */
public enum ArmorTier {
	LEATHER,
	COPPER,
	GOLD,
	IRON,
	DIAMOND,
	NETHERITE;

	/** Rare helmets mark an "elite" mob that always gets a full matching set. */
	public boolean isElite() {
		return this == GOLD || this == DIAMOND || this == NETHERITE;
	}

	/**
	 * The tier used when a non-elite mob's extra piece rolls "one tier lower". Gold is skipped
	 * because it only appears on elites: iron drops to copper, copper to leather, leather stays.
	 */
	public ArmorTier lower() {
		return switch (this) {
			case NETHERITE -> DIAMOND;
			case DIAMOND -> IRON;
			case GOLD, IRON -> COPPER;
			case COPPER, LEATHER -> LEATHER;
		};
	}
}
