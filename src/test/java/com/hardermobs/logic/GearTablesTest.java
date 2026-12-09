package com.hardermobs.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class GearTablesTest {
	private static final double EPS = 1e-9;

	@Test
	void helmetOddsMatchSpecExactly() {
		for (double p : new double[] {0.0, 0.5, 1.0}) {
			assertEquals(0.001, GearTables.HELMET.probability(ArmorTier.NETHERITE, p), EPS);
			assertEquals(0.004, GearTables.HELMET.probability(ArmorTier.DIAMOND, p), EPS);
			assertEquals(0.095, GearTables.HELMET.probability(ArmorTier.GOLD, p), EPS);
			assertEquals(0.30, GearTables.HELMET.probability(ArmorTier.IRON, p), EPS);
			assertEquals(0.40, GearTables.HELMET.probability(ArmorTier.COPPER, p), EPS);
			assertEquals(0.20, GearTables.HELMET.probability(ArmorTier.LEATHER, p), EPS);
		}
	}

	@Test
	void helmetSamplingConvergesToOdds() {
		Random random = new Random(1234);
		Map<ArmorTier, Integer> counts = new EnumMap<>(ArmorTier.class);
		int n = 2_000_000;
		for (int i = 0; i < n; i++) {
			counts.merge(GearTables.HELMET.pick(random.nextDouble(), 0), 1, Integer::sum);
		}
		assertEquals(0.40, counts.get(ArmorTier.COPPER) / (double) n, 0.002);
		assertEquals(0.30, counts.get(ArmorTier.IRON) / (double) n, 0.002);
		assertEquals(0.20, counts.get(ArmorTier.LEATHER) / (double) n, 0.002);
		assertEquals(0.095, counts.get(ArmorTier.GOLD) / (double) n, 0.002);
		assertEquals(0.004, counts.get(ArmorTier.DIAMOND) / (double) n, 0.0005);
		assertEquals(0.001, counts.get(ArmorTier.NETHERITE) / (double) n, 0.0003);
	}

	@Test
	void pickHandlesEdgeRolls() {
		assertEquals(ArmorTier.NETHERITE, GearTables.HELMET.pick(0.0, 0));
		assertEquals(ArmorTier.LEATHER, GearTables.HELMET.pick(Math.nextDown(1.0), 0));
		assertEquals(ArmorTier.LEATHER, GearTables.HELMET.pick(1.0, 0));
	}

	@Test
	void eliteHelmetsAlwaysGetFullMatchingSet() {
		for (ArmorTier elite : new ArmorTier[] {ArmorTier.GOLD, ArmorTier.DIAMOND, ArmorTier.NETHERITE}) {
			assertEquals(elite, GearTables.extraPiece(elite, 0.999, 0.999, 0));
		}
	}

	@Test
	void nonEliteExtraPiecesFollowPresenceAndTierRolls() {
		// day 0: 50% presence
		assertNull(GearTables.extraPiece(ArmorTier.IRON, 0.5, 0.0, 0));
		assertEquals(ArmorTier.IRON, GearTables.extraPiece(ArmorTier.IRON, 0.49, 0.74, 0));
		assertEquals(ArmorTier.COPPER, GearTables.extraPiece(ArmorTier.IRON, 0.49, 0.75, 0));
		assertEquals(ArmorTier.LEATHER, GearTables.extraPiece(ArmorTier.COPPER, 0.0, 0.9, 0));
		assertEquals(ArmorTier.LEATHER, GearTables.extraPiece(ArmorTier.LEATHER, 0.0, 0.9, 0));
		// max day: 90% presence
		assertEquals(ArmorTier.IRON, GearTables.extraPiece(ArmorTier.IRON, 0.89, 0.0, 1));
		assertNull(GearTables.extraPiece(ArmorTier.IRON, 0.9, 0.0, 1));
	}

	@Test
	void weaponTierShiftsTowardStrongerGearWithDays() {
		double early = GearTables.WEAPON_TIER.probability(WeaponTier.DIAMOND, 0)
				+ GearTables.WEAPON_TIER.probability(WeaponTier.NETHERITE, 0);
		double late = GearTables.WEAPON_TIER.probability(WeaponTier.DIAMOND, 1)
				+ GearTables.WEAPON_TIER.probability(WeaponTier.NETHERITE, 1);
		assertEquals(0.05, early, EPS);
		assertEquals(0.25, late, EPS);
		assertTrue(GearTables.WEAPON_TIER.probability(WeaponTier.STONE, 1)
				< GearTables.WEAPON_TIER.probability(WeaponTier.STONE, 0));
	}

	@Test
	void enchantLevelScales() {
		assertEquals(5, GearTables.enchantLevel(0));
		assertEquals(30, GearTables.enchantLevel(1));
		assertEquals(18, GearTables.enchantLevel(0.5));
	}
}
