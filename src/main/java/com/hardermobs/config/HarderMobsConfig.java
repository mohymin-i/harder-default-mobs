package com.hardermobs.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.hardermobs.HarderMobs;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Settings loaded from {@code config/hardermobs.json}. Missing fields keep their defaults. */
public final class HarderMobsConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** Day at which every "A -> B" value in the spec reaches B. */
	public int maxScalingDay = 100;
	/** Monster mob cap multiplier at the max scaling day (1.0 on day 0). */
	public double monsterCapMultiplierAtMax = 1.5;
	public boolean enableMounts = true;
	public boolean enableHordes = true;
	public boolean enableRandomCrits = true;

	public static HarderMobsConfig load() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve(HarderMobs.MOD_ID + ".json");
		HarderMobsConfig config = new HarderMobsConfig();
		if (Files.exists(path)) {
			try (Reader reader = Files.newBufferedReader(path)) {
				HarderMobsConfig read = GSON.fromJson(reader, HarderMobsConfig.class);
				if (read != null) {
					config = read;
				}
			} catch (IOException | JsonParseException e) {
				HarderMobs.LOGGER.error("Could not read {}, using defaults", path, e);
				return config.sanitized();
			}
		}
		config = config.sanitized();
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path)) {
				GSON.toJson(config, writer); // writes any newly added fields back for discoverability
			}
		} catch (IOException e) {
			HarderMobs.LOGGER.warn("Could not write {}", path, e);
		}
		return config;
	}

	private HarderMobsConfig sanitized() {
		maxScalingDay = Math.max(1, maxScalingDay);
		if (!Double.isFinite(monsterCapMultiplierAtMax)) {
			monsterCapMultiplierAtMax = 1.5;
		}
		monsterCapMultiplierAtMax = Math.clamp(monsterCapMultiplierAtMax, 0.1, 10.0);
		return this;
	}
}
