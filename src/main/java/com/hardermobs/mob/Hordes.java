package com.hardermobs.mob;

import com.hardermobs.logic.HordeRules;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec3;

/**
 * Hordes (spec: "Hordes"). A zombie or skeleton that spawns naturally may lead a horde: extra mobs of
 * its own type spawn around it, at spots where vanilla could naturally spawn that type. Members are
 * processed like any natural spawn, but don't get mounts and don't lead hordes of their own.
 */
public final class Hordes {
	/** Entity tag on horde members (set before they are added, so processing can see it). */
	public static final String MEMBER_TAG = "hardermobs.horde_member";

	private Hordes() {
	}

	/** Called while processing a freshly spawned natural zombie or skeleton; queues a horde if the roll succeeds. */
	public static void roll(Mob leader, ServerLevel level, double progress) {
		RandomSource random = leader.getRandom();
		if (HordeRules.HORDE.test(random.nextDouble(), progress)) {
			int members = HordeRules.memberCount(random.nextDouble(), progress);
			EndOfTick.schedule(level, () -> {
				if (leader.isAlive() && leader.level() == level) {
					spawnMembers(leader, level, members);
				}
			});
		}
	}

	/**
	 * Spawns up to {@code count} members around the leader. Each attempt picks a random column near the
	 * leader and takes the free spot closest to the leader's height (vanilla spawns a group at one height,
	 * which fails on hills). Returns how many spawned.
	 */
	public static int spawnMembers(Mob leader, ServerLevel level, int count) {
		EntityType<?> type = leader.getType();
		RandomSource random = level.getRandom();
		BlockPos center = leader.blockPosition();
		int spawned = 0;
		for (int attempt = 0; attempt < count * HordeRules.ATTEMPTS_PER_MEMBER && spawned < count; attempt++) {
			int dx = random.nextIntBetweenInclusive(-HordeRules.HORIZONTAL_RADIUS, HordeRules.HORIZONTAL_RADIUS);
			int dz = random.nextIntBetweenInclusive(-HordeRules.HORIZONTAL_RADIUS, HordeRules.HORIZONTAL_RADIUS);
			for (int i = 0; i <= 2 * HordeRules.VERTICAL_RADIUS; i++) {
				int dy = (i + 1) / 2 * (i % 2 == 0 ? -1 : 1); // 0, +1, -1, +2, -2, ...
				if (spawnMember(type, level, center.offset(dx, dy, dz), random)) {
					spawned++;
					break;
				}
			}
		}
		return spawned;
	}

	/** The same position checks vanilla's NaturalSpawner makes, then a natural spawn. */
	private static boolean spawnMember(EntityType<?> type, ServerLevel level, BlockPos pos, RandomSource random) {
		double x = pos.getX() + 0.5;
		double z = pos.getZ() + 0.5;
		if (!level.canSpawnEntitiesInChunk(ChunkPos.containing(pos))
				|| level.getNearestPlayer(x, pos.getY(), z, HordeRules.MIN_PLAYER_DISTANCE, false) != null
				|| nearRespawnPoint(level, x, pos.getY(), z)
				|| !SpawnPlacements.isSpawnPositionOk(type, level, pos)
				|| !SpawnPlacements.checkSpawnRules(type, level, EntitySpawnReason.NATURAL, pos, random)
				|| !level.noCollision(type.getSpawnAABB(x, pos.getY(), z))) {
			return false;
		}
		Entity entity = type.create(level, EntitySpawnReason.NATURAL);
		if (!(entity instanceof Mob member)) {
			return false;
		}
		member.snapTo(x, pos.getY(), z, random.nextFloat() * 360.0F, 0.0F);
		if (!member.checkSpawnRules(level, EntitySpawnReason.NATURAL) || !member.checkSpawnObstruction(level)) {
			return false;
		}
		member.addTag(MEMBER_TAG);
		member.finalizeSpawn(level, level.getCurrentDifficultyAt(member.blockPosition()), EntitySpawnReason.NATURAL, null);
		level.addFreshEntityWithPassengers(member);
		return true;
	}

	private static boolean nearRespawnPoint(ServerLevel level, double x, double y, double z) {
		LevelData.RespawnData respawn = level.getRespawnData();
		return respawn.dimension() == level.dimension()
				&& respawn.pos().closerToCenterThan(new Vec3(x, y, z), HordeRules.MIN_PLAYER_DISTANCE);
	}
}
