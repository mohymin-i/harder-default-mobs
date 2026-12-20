package com.hardermobs.mob;

import com.hardermobs.HarderMobs;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;

/**
 * Work that adds entities (mounts, riders, horde members). Entities can't be added to the level from
 * inside the entity-load callback, so that work is queued here and run at the end of the level tick.
 * Work queued while the queue runs goes to the next tick.
 */
public final class EndOfTick {
	private static final Map<ServerLevel, List<Runnable>> PENDING = new WeakHashMap<>();

	private EndOfTick() {
	}

	public static void schedule(ServerLevel level, Runnable task) {
		PENDING.computeIfAbsent(level, l -> new ArrayList<>()).add(task);
	}

	public static void run(ServerLevel level) {
		List<Runnable> tasks = PENDING.remove(level);
		if (tasks == null) {
			return;
		}
		for (Runnable task : tasks) {
			try {
				task.run();
			} catch (RuntimeException e) {
				// A failed mount or horde must not crash the server; the mob just goes without.
				HarderMobs.LOGGER.error("Failed to add a mount or horde in {}", level, e);
			}
		}
	}

	public static void clear() {
		PENDING.clear();
	}
}
