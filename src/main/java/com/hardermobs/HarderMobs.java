package com.hardermobs;

import com.hardermobs.combat.RandomCrits;
import com.hardermobs.command.HarderMobsCommand;
import com.hardermobs.config.HarderMobsConfig;
import com.hardermobs.day.ScalingState;
import com.hardermobs.loot.ChestLoot;
import com.hardermobs.mob.EndOfTick;
import com.hardermobs.mob.MobEnhancer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HarderMobs implements ModInitializer {
	public static final String MOD_ID = "hardermobs";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static HarderMobsConfig config = new HarderMobsConfig();

	public static HarderMobsConfig config() {
		return config;
	}

	@Override
	public void onInitialize() {
		config = HarderMobsConfig.load();

		// Spawn-time gear, effects, mounts and hordes.
		ServerEntityEvents.ENTITY_LOAD.register(MobEnhancer::onEntityLoad);
		ServerTickEvents.END_LEVEL_TICK.register(EndOfTick::run);

		// Day counter and random-crit bookkeeping.
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			ScalingState.refresh(server);
			RandomCrits.onServerTick(server);
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) -> {
			if (damageTaken > 0 && entity.level() instanceof ServerLevel level) {
				LivingEntity attacker = RandomCrits.eligibleAttacker(entity, source);
				if (attacker != null) {
					RandomCrits.recordDamage(attacker, level.getServer(), damageTaken);
				}
			}
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			ScalingState.reset();
			RandomCrits.clear();
			EndOfTick.clear();
		});

		// Extra gear, emeralds and diamonds in village chests; no beetroot seeds in any chest.
		ChestLoot.register();

		CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> HarderMobsCommand.register(dispatcher));

		LOGGER.info("Harder Mobs loaded (max scaling day {})", config.maxScalingDay);
	}
}
