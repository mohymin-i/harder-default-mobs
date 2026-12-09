package com.hardermobs.test;

import com.hardermobs.combat.RandomCrits;
import com.hardermobs.day.DayCounter;
import com.hardermobs.day.ScalingState;
import com.hardermobs.logic.ArmorTier;
import com.hardermobs.mob.GearItems;
import com.hardermobs.mob.MeleeBackup;
import com.hardermobs.mob.MobEnhancer;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.MixinEnvironment;

/** In-game checks, run with {@code ./gradlew runGameTest} on a headless server. */
public class HarderMobsGameTests {
	private static final BlockPos SPAWN = new BlockPos(1, 2, 1);
	private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	/** Forces every mixin to apply now, so a broken injection point fails the run. */
	@GameTest
	public void allMixinsApply(GameTestHelper helper) {
		MixinEnvironment.getCurrentEnvironment().audit();
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void helmetOddsMatchSpec(GameTestHelper helper) {
		withDay(helper, 0, () -> {
			for (EntityType<? extends Mob> type : List.of(EntityTypes.ZOMBIE, EntityTypes.SKELETON)) {
				int n = 1500;
				Map<ArmorTier, Integer> counts = new EnumMap<>(ArmorTier.class);
				for (int i = 0; i < n; i++) {
					Mob mob = spawnNatural(helper, type);
					ArmorTier helmet = tierOf(mob.getItemBySlot(EquipmentSlot.HEAD).getItem());
					helper.assertTrue(helmet != null, type + " spawned without a mod helmet: " + mob.getItemBySlot(EquipmentSlot.HEAD));
					counts.merge(helmet, 1, Integer::sum);
					mob.discard();
				}
				assertShare(helper, type, counts, ArmorTier.COPPER, n, 0.40, 0.045);
				assertShare(helper, type, counts, ArmorTier.IRON, n, 0.30, 0.045);
				assertShare(helper, type, counts, ArmorTier.LEATHER, n, 0.20, 0.04);
				assertShare(helper, type, counts, ArmorTier.GOLD, n, 0.095, 0.03);
				int rare = counts.getOrDefault(ArmorTier.DIAMOND, 0) + counts.getOrDefault(ArmorTier.NETHERITE, 0);
				helper.assertTrue(rare <= 25, type + ": too many diamond/netherite helmets: " + rare);
			}
		});
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void undeadAreArmoredHealthyAndNeverDropGear(GameTestHelper helper) {
		for (EntityType<? extends Mob> type : List.of(EntityTypes.ZOMBIE, EntityTypes.HUSK, EntityTypes.ZOMBIE_VILLAGER,
				EntityTypes.DROWNED, EntityTypes.FROSTBITE, EntityTypes.SKELETON, EntityTypes.STRAY, EntityTypes.BOGGED, EntityTypes.PARCHED)) {
			for (int i = 0; i < 40; i++) {
				Mob mob = spawnNatural(helper, type);
				String name = type.toShortString();
				helper.assertTrue(mob.entityTags().contains(MobEnhancer.PROCESSED_TAG), name + " was not processed");
				helper.assertTrue(mob.getMaxHealth() == 30.0F && mob.getHealth() == 30.0F,
						name + " health " + mob.getHealth() + "/" + mob.getMaxHealth());
				ArmorTier helmet = tierOf(mob.getItemBySlot(EquipmentSlot.HEAD).getItem());
				helper.assertTrue(helmet != null, name + " has no helmet");
				for (EquipmentSlot slot : ARMOR) {
					helper.assertTrue(mob.getDropChances().byEquipment(slot) == 0.0F, name + " could drop its " + slot);
					ItemStack piece = mob.getItemBySlot(slot);
					if (helmet.isElite()) {
						helper.assertTrue(tierOf(piece.getItem()) == helmet, name + " elite with mismatched " + slot + ": " + piece);
					}
				}
				helper.assertTrue(mob.getDropChances().byEquipment(EquipmentSlot.OFFHAND) == 0.0F, name + " could drop its off hand");
				if (mob instanceof Zombie zombie && type != EntityTypes.DROWNED) {
					helper.assertTrue(zombie.canBreakDoors(), name + " cannot break doors");
				}
				if (mob instanceof Skeleton) {
					helper.assertTrue(mob.getMainHandItem().is(Items.BOW), name + " has no bow");
				}
				mob.discard();
			}
		}
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void weaponOddsFollowTheDayCounter(GameTestHelper helper) {
		double early = armedZombieShare(helper, 0);
		double late = armedZombieShare(helper, 1000);
		helper.assertTrue(early > 0.27 && early < 0.43, String.format(Locale.ROOT, "day 0 armed share %.3f, expected ~0.35", early));
		helper.assertTrue(late > 0.78 && late < 0.92, String.format(Locale.ROOT, "max day armed share %.3f, expected ~0.85", late));
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void skeletonsHuntVillagersAndBreakDoors(GameTestHelper helper) {
		Skeleton skeleton = (Skeleton) spawnNatural(helper, EntityTypes.SKELETON);
		boolean breaksDoors = skeleton.getGoalSelector().getAvailableGoals().stream().anyMatch(g -> g.getGoal() instanceof BreakDoorGoal);
		helper.assertTrue(breaksDoors, "skeleton has no door-breaking goal");
		helper.assertTrue(skeleton.getNavigation().getNodeEvaluator().canOpenDoors(), "skeleton pathing ignores doors");
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void skeletonTargetsVillagerAndSwapsToMelee(GameTestHelper helper) {
		floor(helper);
		Villager villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(4, 1, 1));
		villager.setNoAi(true);
		villager.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, -1, 4)); // Resistance V: immune
		Skeleton skeleton = helper.spawn(EntityTypes.SKELETON, new BlockPos(1, 1, 1));
		giveMeleeBackup(skeleton, false);
		// Not calling setTarget: the skeleton must find the villager on its own.
		helper.succeedWhen(() -> {
			helper.assertTrue(skeleton.getTarget() == villager, "skeleton is not targeting the villager");
			helper.assertTrue(skeleton.getMainHandItem().is(Items.IRON_SWORD), "skeleton did not swap to its sword");
			helper.assertTrue(skeleton.getOffhandItem().is(Items.BOW), "bow not stowed in off hand");
		});
	}

	@GameTest(maxTicks = 100)
	public void skeletonSwapsBackToBowWithoutCloseTarget(GameTestHelper helper) {
		floor(helper);
		Skeleton skeleton = helper.spawn(EntityTypes.SKELETON, new BlockPos(1, 1, 1));
		giveMeleeBackup(skeleton, true);
		helper.succeedWhen(() -> helper.assertTrue(skeleton.getMainHandItem().is(Items.BOW), "skeleton kept its sword out"));
	}

	@GameTest
	public void randomCritEligibility(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		Zombie zombie = (Zombie) spawnNatural(helper, EntityTypes.ZOMBIE);
		Villager villager = helper.spawn(EntityTypes.VILLAGER, SPAWN);
		DamageSource playerHit = level.damageSources().playerAttack(player);
		DamageSource zombieHit = level.damageSources().mobAttack(zombie);

		player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
		helper.assertTrue(RandomCrits.eligibleAttacker(zombie, playerHit) == player, "player sword hit on a mob should be eligible");
		player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
		helper.assertTrue(RandomCrits.eligibleAttacker(zombie, playerHit) == player, "player axe hit on a mob should be eligible");
		player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SHOVEL));
		helper.assertTrue(RandomCrits.eligibleAttacker(zombie, playerHit) == null, "shovel hits must not count");
		player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
		helper.assertTrue(RandomCrits.eligibleAttacker(zombie, playerHit) == null, "fist hits must not count");

		zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
		helper.assertTrue(RandomCrits.eligibleAttacker(villager, zombieHit) == zombie, "zombie sword hit should be eligible");
		helper.assertTrue(RandomCrits.eligibleAttacker(player, zombieHit) == zombie, "zombie sword hit on a player should be eligible");
		zombie.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
		helper.assertTrue(RandomCrits.eligibleAttacker(villager, zombieHit) == null, "unarmed zombie hit must not be eligible");
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void randomCritsMultiplyDamage(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.WOODEN_SWORD));
		DamageSource hit = level.damageSources().playerAttack(player);
		int hits = 2000;
		int crits = 0;
		for (int i = 0; i < hits; i++) {
			Zombie zombie = (Zombie) spawnNatural(helper, EntityTypes.ZOMBIE);
			for (EquipmentSlot slot : ARMOR) {
				zombie.setItemSlot(slot, ItemStack.EMPTY); // no armor, so health lost == damage dealt
			}
			zombie.getAttribute(Attributes.ARMOR).setBaseValue(0); // zombies have 2 natural armor
			zombie.removeAllEffects();
			float before = zombie.getHealth();
			zombie.hurtServer(level, hit, 4.0F);
			float lost = before - zombie.getHealth();
			if (lost > 4.01F) {
				crits++;
				helper.assertTrue(lost >= 4.0F * 1.5F - 0.01F && lost <= 4.0F * 3.0F + 0.01F, "crit dealt " + lost + " from a 4 damage hit");
			}
			zombie.discard();
		}
		// Each hit adds ~4 to the running sum, so the chance climbs from 2% to the 10% cap within ~25 hits.
		double share = crits / (double) hits;
		helper.assertTrue(share > 0.07 && share < 0.13, String.format(Locale.ROOT, "crit share %.3f, expected ~0.10", share));
		helper.assertTrue(RandomCrits.recentDamage(player, level.getServer()) >= 100, "running damage sum was not recorded");
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void armorNeverDropsButMaterialsDo(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		for (int i = 0; i < 60; i++) {
			Zombie zombie = (Zombie) spawnNatural(helper, EntityTypes.ZOMBIE);
			for (EquipmentSlot slot : ARMOR) {
				zombie.setItemSlot(slot, new ItemStack(GearItems.armor(ArmorTier.IRON, slot)));
			}
			zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
			zombie.hurtServer(level, level.damageSources().playerAttack(player), 10_000F);
			helper.assertTrue(zombie.isDeadOrDying(), "zombie survived");
		}
		List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(4));
		int ingots = 0;
		for (ItemEntity drop : drops) {
			ItemStack stack = drop.getItem();
			helper.assertTrue(!stack.is(Items.IRON_SWORD) && tierOf(stack.getItem()) == null, "mob dropped its gear: " + stack);
			if (stack.is(Items.IRON_INGOT)) {
				ingots += stack.getCount();
			}
		}
		// 240 iron pieces at 25% each: ~60 ingots expected.
		helper.assertTrue(ingots >= 30 && ingots <= 95, "iron ingot drops: " + ingots);
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void golemsAndBossesGetTheirEffects(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		IronGolem villageGolem = helper.spawn(EntityTypes.IRON_GOLEM, SPAWN);
		for (var effect : List.of(MobEffects.REGENERATION, MobEffects.RESISTANCE, MobEffects.SPEED, MobEffects.JUMP_BOOST, MobEffects.STRENGTH)) {
			helper.assertTrue(villageGolem.hasEffect(effect), "village golem missing " + effect.getRegisteredName());
		}

		IronGolem playerGolem = EntityTypes.IRON_GOLEM.create(level, EntitySpawnReason.TRIGGERED);
		playerGolem.setPlayerCreated(true);
		playerGolem.snapTo(helper.absolutePos(SPAWN), 0.0F, 0.0F);
		level.addFreshEntity(playerGolem);
		helper.assertTrue(playerGolem.getActiveEffects().isEmpty(), "player-built golem got effects");

		SnowGolem snowGolem = helper.spawn(EntityTypes.SNOW_GOLEM, SPAWN);
		for (var effect : List.of(MobEffects.REGENERATION, MobEffects.RESISTANCE, MobEffects.SPEED, MobEffects.JUMP_BOOST)) {
			helper.assertTrue(snowGolem.hasEffect(effect), "snow golem missing " + effect.getRegisteredName());
		}

		for (EntityType<? extends Mob> boss : List.of(EntityTypes.WITHER, EntityTypes.ENDER_DRAGON, EntityTypes.WARDEN, EntityTypes.ELDER_GUARDIAN)) {
			Mob mob = helper.spawn(boss, SPAWN);
			helper.assertTrue(mob.hasEffect(MobEffects.RESISTANCE), boss.toShortString() + " has no Resistance");
			mob.discard();
		}
		villageGolem.discard();
		playerGolem.discard();
		snowGolem.discard();
		helper.succeed();
	}

	@GameTest(maxTicks = 60)
	public void mountsAndJockeysSpawnAtMaxDay(GameTestHelper helper) {
		floor(helper);
		DayCounter counter = DayCounter.get(helper.getLevel().getServer());
		counter.setOverride(1000);
		ScalingState.reset();
		List<Mob> riders = new java.util.ArrayList<>();
		for (int i = 0; i < 300; i++) {
			riders.add(spawnNatural(helper, EntityTypes.SKELETON, new BlockPos(1 + i % 6, 1, 1 + (i / 6) % 6)));
			riders.add(spawnNatural(helper, EntityTypes.SPIDER, new BlockPos(1 + i % 6, 1, 1 + (i / 6) % 6)));
		}
		counter.clearOverride();
		ScalingState.reset();
		// Mounts are added at the end of the level tick, so check a few ticks later.
		helper.runAfterDelay(5, () -> {
			int horses = 0;
			int spiderJockeys = 0;
			for (Mob mob : riders) {
				if (mob.getVehicle() instanceof net.minecraft.world.entity.animal.equine.SkeletonHorse horse) {
					helper.assertTrue(horse.isTamed(), "skeleton horse mount is untamed and will buck its rider");
					helper.assertTrue(horse.entityTags().contains(com.hardermobs.mob.Mounts.MOUNT_TAG), "mount is not tagged");
					horses++;
				}
				if (mob instanceof net.minecraft.world.entity.monster.spider.Spider spider && spider.getFirstPassenger() instanceof Skeleton) {
					spiderJockeys++;
				}
			}
			// 10% of 300 each: ~30 expected.
			helper.assertTrue(horses >= 12 && horses <= 55, "skeleton horse mounts: " + horses);
			helper.assertTrue(spiderJockeys >= 12 && spiderJockeys <= 55, "spider jockeys: " + spiderJockeys);
			helper.killAllEntities();
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 100)
	public void creepersDropExtraGunpowderAndTnt(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		int n = 200;
		for (int i = 0; i < n; i++) {
			Mob creeper = spawnNatural(helper, EntityTypes.CREEPER);
			creeper.removeAllEffects();
			creeper.hurtServer(level, level.damageSources().playerAttack(player), 10_000F);
		}
		int gunpowder = 0;
		int tnt = 0;
		for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(4))) {
			if (drop.getItem().is(Items.GUNPOWDER)) {
				gunpowder += drop.getItem().getCount();
			} else if (drop.getItem().is(Items.TNT)) {
				tnt += drop.getItem().getCount();
			}
		}
		// Vanilla averages 1 gunpowder per creeper; the mod adds 1-2 more. TNT: 10% (+ charged creepers).
		helper.assertTrue(gunpowder >= n * 2.2, "gunpowder per creeper too low: " + gunpowder / (double) n);
		helper.assertTrue(tnt >= 8 && tnt <= 60, "tnt drops: " + tnt);
		helper.killAllEntities();
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void processedMobsAreNotReprocessed(GameTestHelper helper) {
		Zombie zombie = (Zombie) spawnNatural(helper, EntityTypes.ZOMBIE);
		zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CARVED_PUMPKIN));
		MobEnhancer.onEntityLoad(zombie, helper.getLevel()); // simulates the zombie loading again from disk
		helper.assertTrue(zombie.getItemBySlot(EquipmentSlot.HEAD).is(Items.CARVED_PUMPKIN), "zombie was re-equipped on reload");
		zombie.discard();
		helper.succeed();
	}

	// --- helpers ---

	private static Mob spawnNatural(GameTestHelper helper, EntityType<? extends Mob> type) {
		return spawnNatural(helper, type, SPAWN);
	}

	/**
	 * Spawns the way NaturalSpawner does. (helper.spawn creates every entity with reason STRUCTURE,
	 * which is what Fabric reports as the spawn reason, so it can't stand in for natural spawning.)
	 */
	private static <T extends Mob> T spawnNatural(GameTestHelper helper, EntityType<T> type, BlockPos relativePos) {
		ServerLevel level = helper.getLevel();
		T mob = type.create(level, EntitySpawnReason.NATURAL);
		BlockPos pos = helper.absolutePos(relativePos);
		mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
		mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.NATURAL, null);
		level.addFreshEntityWithPassengers(mob);
		return mob;
	}

	private static void floor(GameTestHelper helper) {
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
			}
		}
	}

	private static void giveMeleeBackup(Skeleton skeleton, boolean meleeOut) {
		ItemStack bow = new ItemStack(Items.BOW);
		ItemStack sword = new ItemStack(Items.IRON_SWORD);
		skeleton.setItemSlot(EquipmentSlot.MAINHAND, meleeOut ? sword : bow);
		skeleton.setItemSlot(EquipmentSlot.OFFHAND, meleeOut ? bow : sword);
		skeleton.addTag(MeleeBackup.TAG);
		skeleton.reassessWeaponGoal();
	}

	private static double armedZombieShare(GameTestHelper helper, long day) {
		int n = 800;
		int armed = 0;
		DayCounter counter = DayCounter.get(helper.getLevel().getServer());
		try {
			counter.setOverride(day);
			ScalingState.reset();
			for (int i = 0; i < n; i++) {
				Mob zombie = spawnNatural(helper, EntityTypes.ZOMBIE);
				if (!zombie.getMainHandItem().isEmpty()) {
					armed++;
				}
				zombie.discard();
			}
		} finally {
			counter.clearOverride();
			ScalingState.reset();
		}
		return armed / (double) n;
	}

	private static void withDay(GameTestHelper helper, long day, Runnable body) {
		DayCounter counter = DayCounter.get(helper.getLevel().getServer());
		try {
			counter.setOverride(day);
			ScalingState.reset();
			body.run();
		} finally {
			counter.clearOverride();
			ScalingState.reset();
		}
	}

	private static void assertShare(GameTestHelper helper, EntityType<?> type, Map<ArmorTier, Integer> counts, ArmorTier tier,
			int n, double expected, double tolerance) {
		double share = counts.getOrDefault(tier, 0) / (double) n;
		helper.assertTrue(Math.abs(share - expected) <= tolerance,
				String.format(Locale.ROOT, "%s %s helmet share %.3f, expected %.3f", type.toShortString(), tier, share, expected));
	}

	private static ArmorTier tierOf(Item item) {
		for (ArmorTier tier : ArmorTier.values()) {
			for (EquipmentSlot slot : ARMOR) {
				if (GearItems.armor(tier, slot) == item) {
					return tier;
				}
			}
		}
		return null;
	}
}
