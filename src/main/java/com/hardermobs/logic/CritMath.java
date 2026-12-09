package com.hardermobs.logic;

/** Random crit formulas (spec: "Random Crits"). */
public final class CritMath {
	private CritMath() {
	}

	public static final long WINDOW_TICKS = 60 * 20;
	public static final double BASE_CHANCE = 0.02;
	public static final double MAX_CHANCE = 0.10;
	public static final double DAMAGE_FOR_MAX_CHANCE = 100.0;
	public static final double MIN_MULTIPLIER = 1.5;
	public static final double MAX_MULTIPLIER = 3.0;

	/** Crit chance given the damage dealt in the last minute: 2% at 0, rising linearly to 10% at 100+. */
	public static double chance(double recentDamage) {
		double t = Math.clamp(recentDamage / DAMAGE_FOR_MAX_CHANCE, 0.0, 1.0);
		return BASE_CHANCE + (MAX_CHANCE - BASE_CHANCE) * t;
	}

	/** @param roll uniform [0, 1) */
	public static double multiplier(double roll) {
		return MIN_MULTIPLIER + (MAX_MULTIPLIER - MIN_MULTIPLIER) * Math.clamp(roll, 0.0, 1.0);
	}
}
