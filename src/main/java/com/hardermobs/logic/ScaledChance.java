package com.hardermobs.logic;

/** A probability that grows from {@code start} (day 0) to {@code end} (max scaling day). */
public record ScaledChance(double start, double end) {
	public static ScaledChance fixed(double chance) {
		return new ScaledChance(chance, chance);
	}

	public double at(double progress) {
		return Scaling.lerp(start, end, progress);
	}

	/** @param roll a uniform random number in [0, 1) */
	public boolean test(double roll, double progress) {
		return roll < at(progress);
	}
}
