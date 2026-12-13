package com.hardermobs.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class HordeRulesTest {
	@Test
	void hordeChanceScalesFromZeroToFivePercent() {
		assertEquals(0.0, HordeRules.HORDE.at(0), 1e-12);
		assertEquals(0.025, HordeRules.HORDE.at(0.5), 1e-12);
		assertEquals(0.05, HordeRules.HORDE.at(1), 1e-12);
	}

	@Test
	void memberCountSpansTheScaledRange() {
		assertEquals(2, HordeRules.memberCount(0.0, 0));
		assertEquals(4, HordeRules.memberCount(Math.nextDown(1.0), 0));
		assertEquals(4, HordeRules.memberCount(1.0, 0));
		assertEquals(5, HordeRules.memberCount(0.0, 1));
		assertEquals(8, HordeRules.memberCount(Math.nextDown(1.0), 1));
	}

	@Test
	void memberCountIsUniform() {
		Random random = new Random(42);
		TreeMap<Integer, Integer> counts = new TreeMap<>();
		int n = 400_000;
		for (int i = 0; i < n; i++) {
			counts.merge(HordeRules.memberCount(random.nextDouble(), 1), 1, Integer::sum);
		}
		assertEquals(5, counts.firstKey());
		assertEquals(8, counts.lastKey());
		for (int size = 5; size <= 8; size++) {
			assertTrue(Math.abs(counts.get(size) / (double) n - 0.25) < 0.005, "size " + size + ": " + counts.get(size));
		}
	}
}
