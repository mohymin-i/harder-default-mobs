package com.hardermobs.day;

import com.hardermobs.HarderMobs;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * The world's day counter, saved with the overworld. Tracks the highest overworld day reached so
 * {@code /time set} can never lower it. An admin override ({@code /hardermobs day set}) pins it.
 */
public final class DayCounter extends SavedData {
	public static final long TICKS_PER_DAY = 24000L;

	private static final Codec<DayCounter> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.LONG.optionalFieldOf("highest_day", 0L).forGetter(c -> c.highestDay),
			Codec.LONG.optionalFieldOf("override").forGetter(c -> c.override)
	).apply(instance, DayCounter::new));

	// SAVED_DATA_COMMAND_STORAGE has no real fixes; a non-null type is required by SavedDataStorage.
	public static final SavedDataType<DayCounter> TYPE = new SavedDataType<>(
			Identifier.fromNamespaceAndPath(HarderMobs.MOD_ID, "day_counter"),
			DayCounter::new,
			CODEC,
			DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

	private long highestDay;
	private Optional<Long> override;

	private DayCounter() {
		this(0L, Optional.empty());
	}

	private DayCounter(long highestDay, Optional<Long> override) {
		this.highestDay = Math.max(0, highestDay);
		this.override = override.map(d -> Math.max(0L, d));
	}

	public static DayCounter get(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(TYPE);
	}

	/** Records the overworld clock's current day; the counter only ever moves up. */
	public void observe(long clockDay) {
		if (clockDay > highestDay) {
			highestDay = clockDay;
			setDirty();
		}
	}

	/** The day used for scaling: the override if one is set, otherwise the highest day reached. */
	public long effectiveDay() {
		return override.orElse(highestDay);
	}

	public long highestDay() {
		return highestDay;
	}

	public Optional<Long> override() {
		return override;
	}

	public void setOverride(long day) {
		override = Optional.of(Math.max(0L, day));
		setDirty();
	}

	public void clearOverride() {
		override = Optional.empty();
		setDirty();
	}
}
