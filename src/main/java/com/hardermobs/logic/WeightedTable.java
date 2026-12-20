package com.hardermobs.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A weighted choice whose weights can move with the day counter. Each entry has a weight on day 0
 * and a weight at the max scaling day; weights are interpolated and do not need to sum to 100.
 */
public final class WeightedTable<T> {
	private record Entry<T>(T value, double startWeight, double endWeight) {
	}

	private final List<Entry<T>> entries;

	private WeightedTable(List<Entry<T>> entries) {
		this.entries = Collections.unmodifiableList(entries);
	}

	public static <T> Builder<T> builder() {
		return new Builder<>();
	}

	public double weight(T value, double progress) {
		double total = 0;
		for (Entry<T> e : entries) {
			if (e.value().equals(value)) {
				total += Scaling.lerp(e.startWeight(), e.endWeight(), progress);
			}
		}
		return total;
	}

	public double totalWeight(double progress) {
		double total = 0;
		for (Entry<T> e : entries) {
			total += Scaling.lerp(e.startWeight(), e.endWeight(), progress);
		}
		return total;
	}

	/** Probability (0..1) of picking {@code value} at the given progress. */
	public double probability(T value, double progress) {
		double total = totalWeight(progress);
		return total <= 0 ? 0 : weight(value, progress) / total;
	}

	/** @param roll a uniform random number in [0, 1) */
	public T pick(double roll, double progress) {
		double total = totalWeight(progress);
		double target = Math.clamp(roll, 0.0, Math.nextDown(1.0)) * total;
		double cumulative = 0;
		T last = null;
		for (Entry<T> e : entries) {
			double w = Scaling.lerp(e.startWeight(), e.endWeight(), progress);
			if (w <= 0) {
				continue;
			}
			cumulative += w;
			last = e.value();
			if (target < cumulative) {
				return e.value();
			}
		}
		if (last == null) {
			throw new IllegalStateException("Weighted table has no positive weights");
		}
		return last;
	}

	public static final class Builder<T> {
		private final List<Entry<T>> entries = new ArrayList<>();

		public Builder<T> add(T value, double weight) {
			return add(value, weight, weight);
		}

		public Builder<T> add(T value, double startWeight, double endWeight) {
			if (!isValidWeight(startWeight) || !isValidWeight(endWeight)) {
				throw new IllegalArgumentException("Weights for " + value + " must be finite and not negative");
			}
			entries.add(new Entry<>(value, startWeight, endWeight));
			return this;
		}

		private static boolean isValidWeight(double weight) {
			return weight >= 0 && Double.isFinite(weight);
		}

		public WeightedTable<T> build() {
			if (entries.isEmpty()) {
				throw new IllegalStateException("Empty weighted table");
			}
			return new WeightedTable<>(new ArrayList<>(entries));
		}
	}
}
