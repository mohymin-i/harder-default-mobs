package com.hardermobs.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class WeightedTableTest {
	private static final double EPS = 1e-12;

	@Test
	void pickFollowsCumulativeWeights() {
		WeightedTable<String> table = WeightedTable.<String>builder().add("a", 1).add("b", 3).build();
		assertEquals("a", table.pick(0.0, 0));
		assertEquals("a", table.pick(0.249, 0));
		assertEquals("b", table.pick(0.25, 0));
		assertEquals("b", table.pick(0.999, 0));
	}

	@Test
	void weightsMoveWithProgress() {
		WeightedTable<String> table = WeightedTable.<String>builder().add("early", 10, 0).add("late", 0, 30).build();
		assertEquals(1.0, table.probability("early", 0), EPS);
		assertEquals(0.25, table.probability("early", 0.5), EPS);
		assertEquals(0.0, table.probability("early", 1), EPS);
		assertEquals(20, table.totalWeight(0.5), EPS);
	}

	@Test
	void zeroWeightEntriesAreNeverPicked() {
		WeightedTable<String> table = WeightedTable.<String>builder().add("never", 0).add("always", 5).add("later", 0, 5).build();
		assertEquals("always", table.pick(0.0, 0));
		assertEquals("always", table.pick(1.0, 0));
		assertEquals("later", table.pick(1.0, 1));
	}

	@Test
	void repeatedValuesAddUp() {
		WeightedTable<String> table = WeightedTable.<String>builder().add("a", 1).add("b", 2).add("a", 1).build();
		assertEquals(2, table.weight("a", 0), EPS);
		assertEquals(0.5, table.probability("a", 0), EPS);
		assertEquals(0, table.probability("missing", 0), EPS);
	}

	@Test
	void rejectsUnusableTables() {
		WeightedTable.Builder<String> builder = WeightedTable.builder();
		assertThrows(IllegalStateException.class, builder::build);
		assertThrows(IllegalArgumentException.class, () -> builder.add("a", -1));
		assertThrows(IllegalArgumentException.class, () -> builder.add("a", 1, -1));
		assertThrows(IllegalArgumentException.class, () -> builder.add("a", Double.NaN));
		assertThrows(IllegalArgumentException.class, () -> builder.add("a", 1, Double.POSITIVE_INFINITY));

		WeightedTable<String> allZero = WeightedTable.<String>builder().add("a", 0).build();
		assertThrows(IllegalStateException.class, () -> allZero.pick(0.5, 0));
		assertEquals(0, allZero.probability("a", 0), EPS);
	}
}
