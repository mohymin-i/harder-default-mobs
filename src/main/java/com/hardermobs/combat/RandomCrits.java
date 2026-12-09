package com.hardermobs.combat;

import com.hardermobs.HarderMobs;
import com.hardermobs.logic.CritMath;
import com.hardermobs.logic.RollingDamageWindow;
import com.hardermobs.mob.MobFamilies;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Random crits (spec: "Random Crits"). Players, zombies and skeletons each keep a running sum of
 * their sword/axe melee damage over the last minute; the sum raises their crit chance from 2% to 10%.
 */
public final class RandomCrits {
	private static final Map<UUID, RollingDamageWindow> WINDOWS = new HashMap<>();
	private static final int CLEANUP_INTERVAL_TICKS = 20 * 60;

	private RandomCrits() {
	}

	/**
	 * Returns the attacker if this damage is a sword or axe melee hit that can crit and counts toward
	 * the running sum: a player hitting a mob, or a zombie/skeleton hitting anything.
	 */
	public static @Nullable LivingEntity eligibleAttacker(LivingEntity target, DamageSource source) {
		if (!HarderMobs.config().enableRandomCrits) {
			return null;
		}
		Entity attacker = source.getEntity();
		if (!(attacker instanceof LivingEntity living) || source.getDirectEntity() != attacker || attacker == target) {
			return null; // projectiles, thorns, explosions, etc.
		}
		if (!source.is(DamageTypes.PLAYER_ATTACK) && !source.is(DamageTypes.MOB_ATTACK)) {
			return null;
		}
		ItemStack weapon = source.getWeaponItem();
		if (weapon == null) {
			weapon = living.getMainHandItem();
		}
		if (!weapon.is(ItemTags.SWORDS) && !weapon.is(ItemTags.AXES)) {
			return null;
		}
		if (living instanceof Player) {
			return target instanceof Mob ? living : null;
		}
		return MobFamilies.isZombieOrSkeleton(living) ? living : null;
	}

	/** Rolls a crit for an incoming hit. Returns the damage multiplier, or 1 for no crit. */
	public static double rollMultiplier(LivingEntity attacker, MinecraftServer server) {
		double recent = window(attacker).sum(server.getTickCount());
		if (attacker.getRandom().nextDouble() < CritMath.chance(recent)) {
			return CritMath.multiplier(attacker.getRandom().nextDouble());
		}
		return 1.0;
	}

	/** Adds the health a hit actually removed to the attacker's running sum. */
	public static void recordDamage(LivingEntity attacker, MinecraftServer server, float damageTaken) {
		window(attacker).add(server.getTickCount(), damageTaken);
	}

	public static void playCritFeedback(ServerLevel level, LivingEntity target) {
		level.sendParticles(ParticleTypes.ENCHANTED_HIT, target.getX(), target.getY(0.5), target.getZ(), 18, 0.3, 0.4, 0.3, 0.25);
		level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.5), target.getZ(), 10, 0.3, 0.4, 0.3, 0.2);
		level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, target.getSoundSource(), 1.0F, 1.3F);
	}

	/** Running sum for one attacker; exposed for the {@code /hardermobs crits} command. */
	public static double recentDamage(LivingEntity attacker, MinecraftServer server) {
		RollingDamageWindow window = WINDOWS.get(attacker.getUUID());
		return window == null ? 0 : window.sum(server.getTickCount());
	}

	private static RollingDamageWindow window(LivingEntity attacker) {
		return WINDOWS.computeIfAbsent(attacker.getUUID(), id -> new RollingDamageWindow(CritMath.WINDOW_TICKS));
	}

	/** Drops windows that have emptied out so dead mobs don't accumulate. */
	public static void onServerTick(MinecraftServer server) {
		int now = server.getTickCount();
		if (now % CLEANUP_INTERVAL_TICKS == 0) {
			WINDOWS.values().removeIf(window -> window.isEmpty(now));
		}
	}

	public static void clear() {
		WINDOWS.clear();
	}
}
