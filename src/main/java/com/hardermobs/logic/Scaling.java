package com.hardermobs.logic;

/**
 * Day-counter scaling. Every "A -> B" value in the spec is A on day 0 and B once the
 * world reaches {@code maxScalingDay}, interpolated linearly in between.
 */
public final class Scaling {
	private Scaling() {
	}

	/** Scaling progress in [0, 1] for the given day. */
	public static double progress(long day, int maxScalingDay) {
		if (maxScalingDay <= 0) {
			return 1.0;
		}
		if (day <= 0) {
			return 0.0;
		}
		return Math.min(1.0, (double) day / maxScalingDay);
	}

	public static double lerp(double start, double end, double progress) {
		double p = Math.clamp(progress, 0.0, 1.0);
		return start + (end - start) * p;
	}
}
