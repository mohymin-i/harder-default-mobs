package com.hardermobs.logic;

import java.util.ArrayDeque;

/**
 * Running sum of damage dealt over a sliding time window. Damage older than the window drops off.
 * Times are in game ticks; not thread-safe (only used on the server thread).
 */
public final class RollingDamageWindow {
	private record Hit(long tick, double amount) {
	}

	private final long windowTicks;
	private final ArrayDeque<Hit> hits = new ArrayDeque<>();
	private double sum;

	public RollingDamageWindow(long windowTicks) {
		if (windowTicks <= 0) {
			throw new IllegalArgumentException("windowTicks must be positive");
		}
		this.windowTicks = windowTicks;
	}

	public void add(long tick, double amount) {
		if (amount <= 0 || !Double.isFinite(amount)) {
			return;
		}
		prune(tick);
		hits.addLast(new Hit(tick, amount));
		sum += amount;
	}

	/** Total damage dealt in the window ending at {@code now} (hits exactly one window old have expired). */
	public double sum(long now) {
		prune(now);
		return Math.max(0, sum);
	}

	public boolean isEmpty(long now) {
		prune(now);
		return hits.isEmpty();
	}

	private void prune(long now) {
		long cutoff = now - windowTicks;
		while (!hits.isEmpty() && hits.peekFirst().tick() <= cutoff) {
			sum -= hits.removeFirst().amount();
		}
		if (hits.isEmpty()) {
			sum = 0; // reset accumulated floating-point drift
		}
	}
}
