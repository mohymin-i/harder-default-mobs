package com.hardermobs.day;

import com.hardermobs.HarderMobs;
import com.hardermobs.logic.Scaling;
import net.minecraft.server.MinecraftServer;

/** Cached day-counter values for the running server, refreshed at most once per tick. */
public final class ScalingState {
	private static long day;
	private static double progress;
	private static volatile double monsterCapMultiplier = 1.0;
	private static int lastRefreshTick = Integer.MIN_VALUE;
	private static MinecraftServer lastServer;

	private ScalingState() {
	}

	public static void refresh(MinecraftServer server) {
		if (server == lastServer && server.getTickCount() == lastRefreshTick) {
			return;
		}
		lastServer = server;
		lastRefreshTick = server.getTickCount();
		DayCounter counter = DayCounter.get(server);
		counter.observe(server.overworld().getOverworldClockTime() / DayCounter.TICKS_PER_DAY);
		day = counter.effectiveDay();
		progress = Scaling.progress(day, HarderMobs.config().maxScalingDay);
		monsterCapMultiplier = Scaling.lerp(1.0, HarderMobs.config().monsterCapMultiplierAtMax, progress);
	}

	public static double progress(MinecraftServer server) {
		refresh(server);
		return progress;
	}

	public static long day(MinecraftServer server) {
		refresh(server);
		return day;
	}

	/** Read by the mob-cap mixin, which has no server reference. */
	public static double monsterCapMultiplier() {
		return monsterCapMultiplier;
	}

	public static void reset() {
		lastServer = null;
		lastRefreshTick = Integer.MIN_VALUE;
		day = 0;
		progress = 0;
		monsterCapMultiplier = 1.0;
	}
}
