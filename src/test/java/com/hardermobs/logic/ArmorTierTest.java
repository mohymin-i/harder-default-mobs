package com.hardermobs.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ArmorTierTest {
	@Test
	void onlyGoldDiamondAndNetheriteAreElite() {
		Set<ArmorTier> elite = EnumSet.noneOf(ArmorTier.class);
		for (ArmorTier tier : ArmorTier.values()) {
			if (tier.isElite()) {
				elite.add(tier);
			}
		}
		assertEquals(EnumSet.of(ArmorTier.GOLD, ArmorTier.DIAMOND, ArmorTier.NETHERITE), elite);
	}

	@Test
	void lowerStepsDownAndSkipsGold() {
		assertEquals(ArmorTier.DIAMOND, ArmorTier.NETHERITE.lower());
		assertEquals(ArmorTier.IRON, ArmorTier.DIAMOND.lower());
		assertEquals(ArmorTier.COPPER, ArmorTier.IRON.lower());
		assertEquals(ArmorTier.COPPER, ArmorTier.GOLD.lower());
		assertEquals(ArmorTier.LEATHER, ArmorTier.COPPER.lower());
		assertEquals(ArmorTier.LEATHER, ArmorTier.LEATHER.lower());
	}

	@Test
	void lowerNeverTurnsANonEliteTierElite() {
		for (ArmorTier tier : ArmorTier.values()) {
			assertTrue(tier.lower().compareTo(tier) <= 0, tier + " should not get stronger");
			if (!tier.isElite()) {
				assertFalse(tier.lower().isElite(), tier + " should not become elite");
			}
		}
	}
}
