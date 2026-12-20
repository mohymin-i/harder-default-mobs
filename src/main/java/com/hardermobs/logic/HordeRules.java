package com.hardermobs.logic;

/** Horde odds and sizes (spec: "Hordes"). */
public final class HordeRules {
	private HordeRules() {
	}

	/** Chance a naturally spawned zombie or skeleton leads a horde. */
	public static final ScaledChance HORDE = new ScaledChance(0.0, 0.05);

	/** Extra members a horde brings, on top of its leader: 2-4 early on, 5-8 at the max scaling day. */
	public static final int MIN_MEMBERS_START = 2;
	public static final int MIN_MEMBERS_END = 5;
	public static final int MAX_MEMBERS_START = 4;
	public static final int MAX_MEMBERS_END = 8;

	/** Members spawn within this many blocks of the leader, horizontally and vertically. */
	public static final int HORIZONTAL_RADIUS = 8;
	public static final int VERTICAL_RADIUS = 3;

	/** Random spots tried per member before the horde settles for fewer members. */
	public static final int ATTEMPTS_PER_MEMBER = 4;

	/** Vanilla never spawns monsters this close to a player; neither do hordes. */
	public static final double MIN_PLAYER_DISTANCE = 24.0;

	public static int minMembers(double progress) {
		return (int) Math.round(Scaling.lerp(MIN_MEMBERS_START, MIN_MEMBERS_END, progress));
	}

	public static int maxMembers(double progress) {
		return (int) Math.round(Scaling.lerp(MAX_MEMBERS_START, MAX_MEMBERS_END, progress));
	}

	/**
	 * Number of extra members, uniform between {@link #minMembers} and {@link #maxMembers}.
	 *
	 * @param roll uniform [0, 1)
	 */
	public static int memberCount(double roll, double progress) {
		int min = minMembers(progress);
		int span = maxMembers(progress) - min + 1;
		return min + Math.min(span - 1, (int) (Math.clamp(roll, 0.0, 1.0) * span));
	}
}
