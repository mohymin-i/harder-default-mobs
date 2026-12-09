package com.hardermobs.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CritTest {
	@Test
	void chanceRisesFromTwoToTenPercent() {
		assertEquals(0.02, CritMath.chance(0), 1e-12);
		assertEquals(0.06, CritMath.chance(50), 1e-12);
		assertEquals(0.10, CritMath.chance(100), 1e-12);
		assertEquals(0.10, CritMath.chance(1000), 1e-12);
		assertEquals(0.02, CritMath.chance(-3), 1e-12);
	}

	@Test
	void multiplierSpansOneAndAHalfToThree() {
		assertEquals(1.5, CritMath.multiplier(0), 1e-12);
		assertEquals(2.25, CritMath.multiplier(0.5), 1e-12);
		assertEquals(3.0, CritMath.multiplier(1), 1e-12);
	}

	@Test
	void windowKeepsOnlyTheLastMinute() {
		RollingDamageWindow w = new RollingDamageWindow(CritMath.WINDOW_TICKS);
		w.add(0, 40);
		w.add(600, 30);
		assertEquals(70, w.sum(600), 1e-9);
		assertEquals(70, w.sum(1199), 1e-9);
		assertEquals(30, w.sum(1200), 1e-9); // the tick-0 hit is now a full minute old
		assertEquals(30, w.sum(1799), 1e-9);
		assertEquals(0, w.sum(1800), 1e-9);
		assertTrue(w.isEmpty(1800));
	}

	@Test
	void windowIgnoresNonPositiveDamage() {
		RollingDamageWindow w = new RollingDamageWindow(20);
		w.add(0, 0);
		w.add(0, -5);
		w.add(0, Double.NaN);
		assertTrue(w.isEmpty(0));
	}

	@Test
	void windowRejectsBadLength() {
		assertThrows(IllegalArgumentException.class, () -> new RollingDamageWindow(0));
	}

	@Test
	void sustainedDamageReachesMaxChance() {
		RollingDamageWindow w = new RollingDamageWindow(CritMath.WINDOW_TICKS);
		for (int t = 0; t < 1200; t += 20) {
			w.add(t, 2); // 2 damage per second for a minute
		}
		assertEquals(120, w.sum(1199), 1e-9);
		assertEquals(0.10, CritMath.chance(w.sum(1199)), 1e-12);
	}
}
