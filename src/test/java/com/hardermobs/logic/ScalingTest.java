package com.hardermobs.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ScalingTest {
	@Test
	void progressIsClampedAndLinear() {
		assertEquals(0.0, Scaling.progress(0, 100));
		assertEquals(0.0, Scaling.progress(-5, 100));
		assertEquals(0.25, Scaling.progress(25, 100));
		assertEquals(1.0, Scaling.progress(100, 100));
		assertEquals(1.0, Scaling.progress(5000, 100));
		assertEquals(1.0, Scaling.progress(3, 0));
	}

	@Test
	void scaledChanceInterpolates() {
		ScaledChance c = new ScaledChance(0.02, 0.10);
		assertEquals(0.02, c.at(0), 1e-12);
		assertEquals(0.06, c.at(0.5), 1e-12);
		assertEquals(0.10, c.at(1), 1e-12);
		assertEquals(0.10, c.at(7), 1e-12);
		assertTrue(c.test(0.019, 0));
		assertFalse(c.test(0.02, 0));
	}
}
