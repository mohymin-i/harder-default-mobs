package com.hardermobs.test;

import com.hardermobs.combat.RandomCrits;
import com.hardermobs.day.DayCounter;
import com.hardermobs.day.ScalingState;
import com.hardermobs.logic.ArmorTier;
import com.hardermobs.loot.ChestLoot;
import com.hardermobs.mob.Effects;
import com.hardermobs.mob.GearItems;
import com.hardermobs.mob.Hordes;
import com.hardermobs.mob.Illagers;
import com.hardermobs.mob.MeleeBackup;
import com.hardermobs.mob.MobEnhancer;
import com.hardermobs.mob.MobFamilies;
import com.hardermobs.mob.Mounts;
import java.lang.reflect.Method;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.animal.equine.ZombieHorse;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.Stray;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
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
				assertShare(helper, type, counts, ArmorTier.COPPER, n, 0.40, 0.064);
				assertShare(helper, type, counts, ArmorTier.IRON, n, 0.30, 0.060);
				assertShare(helper, type, counts, ArmorTier.LEATHER, n, 0.20, 0.052);
				assertShare(helper, type, counts, ArmorTier.GOLD, n, 0.095, 0.038);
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
				if (MobFamilies.isSkeleton(mob)) {
					helper.assertTrue(mob.getDropChances().byEquipment(EquipmentSlot.OFFHAND) == 0.0F, name + " could drop its off hand");
				} else {
					// Zombies get no off-hand gear; a drowned's nautilus shell keeps vanilla's guaranteed drop.
					helper.assertTrue(mob.getOffhandItem().isEmpty() || mob.getDropChances().isPreserved(EquipmentSlot.OFFHAND),
							name + " off hand " + mob.getOffhandItem() + " lost its drop chance");
				}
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
				if (mob instanceof Spider spider && spider.getFirstPassenger() instanceof Skeleton) {
					spiderJockeys++;
				}
			}
			// 10% of 300 each: ~30 expected.
			helper.assertTrue(horses >= 7 && horses <= 55, "skeleton horse mounts: " + horses);
			helper.assertTrue(spiderJockeys >= 7 && spiderJockeys <= 58, "spider jockeys: " + spiderJockeys);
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
		helper.assertTrue(tnt >= 3 && tnt <= 60, "tnt drops: " + tnt);
		helper.killAllEntities();
		helper.succeed();
	}

	/** At the max scaling day half of a witch's Harming/Poison/Slowness throws are the strong version. */
	@GameTest(maxTicks = 40)
	public void witchesThrowStrongerPotionsLater(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Witch witch = (Witch) spawnNatural(helper, EntityTypes.WITCH);
		witch.setNoAi(true);
		Pig target = helper.spawn(EntityTypes.PIG, new BlockPos(4, 2, 1)); // 3 blocks away, 10 HP, not poisoned: vanilla picks Poison
		target.setNoAi(true);
		int early = strongPoisonThrows(helper, witch, target, 0);
		int late = strongPoisonThrows(helper, witch, target, 1000);
		helper.assertTrue(early == 0, early + " of 200 day-0 throws were strong");
		helper.assertTrue(late > 70 && late < 130, late + " of 200 max-day throws were strong, expected ~100");
		witch.discard();
		target.discard();
		helper.succeed();
	}

	@GameTest(maxTicks = 40)
	public void phantomsGrowLargerLater(GameTestHelper helper) {
		int n = 400;
		int[] large = {0};
		withDay(helper, 1000, () -> {
			for (int i = 0; i < n; i++) {
				Phantom phantom = (Phantom) spawnNatural(helper, EntityTypes.PHANTOM);
				int size = phantom.getPhantomSize();
				helper.assertTrue(size >= 0 && size <= 3, "phantom size " + size);
				if (size > 0) {
					// Vanilla sets 6 + size when the size changes (size 0 keeps the generic monster damage).
					helper.assertTrue(phantom.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) == 6 + size, "phantom damage does not match its size");
					large[0]++;
				}
				phantom.discard();
			}
		});
		double share = large[0] / (double) n;
		helper.assertTrue(share > 0.14 && share < 0.36, String.format(Locale.ROOT, "large phantom share %.3f, expected ~0.25", share));
		helper.succeed();
	}

	/** Extra loot for endermen, witches, phantoms, tiny slimes and spiders, on player kills. Bounds are about 4.5 standard deviations. */
	@GameTest(maxTicks = 100)
	public void moreMobsDropBetterLoot(GameTestHelper helper) {
		int n = 300;
		// Vanilla: 0-1 pearl (mean 0.5); the mod adds a pearl 20% of the time (mean 0.7).
		int pearls = killAndCount(helper, EntityTypes.ENDERMAN, n, Items.ENDER_PEARL, mob -> {
		});
		helper.assertTrue(pearls >= 160 && pearls <= 260, "ender pearls from " + n + " endermen: " + pearls);
		// Vanilla witches don't drop potions unless killed mid-drink; the mod drops one 10% of the time.
		int potions = killAndCount(helper, EntityTypes.WITCH, n, Items.POTION, mob -> {
		});
		helper.assertTrue(potions >= 7 && potions <= 55, "potions from " + n + " witches: " + potions);
		// Vanilla: 0-1 membrane (mean 0.5); the mod adds one 25% of the time (mean 0.75).
		int membranes = killAndCount(helper, EntityTypes.PHANTOM, n, Items.PHANTOM_MEMBRANE, mob -> {
		});
		helper.assertTrue(membranes >= 173 && membranes <= 277, "membranes from " + n + " phantoms: " + membranes);
		// Vanilla tiny slimes: 0-2 slimeballs (mean 1); the mod adds 0-1 (mean 1.5).
		int slimeballs = killAndCount(helper, EntityTypes.SLIME, n, Items.SLIME_BALL, mob -> mob.setSize(1, true));
		helper.assertTrue(slimeballs >= 375 && slimeballs <= 525, "slimeballs from " + n + " tiny slimes: " + slimeballs);
		// Vanilla spiders: 0-2 string (mean 1); the mod adds 0-2 (mean 1).
		int string = killAndCount(helper, EntityTypes.SPIDER, n, Items.STRING, Mob::ejectPassengers);
		helper.assertTrue(string >= 510 && string <= 690, "string from " + n + " spiders: " + string);
		// 10% chance of a cobweb.
		int cobwebs = killAndCount(helper, EntityTypes.SPIDER, n, Items.COBWEB, Mob::ejectPassengers);
		helper.assertTrue(cobwebs >= 7 && cobwebs <= 55, "cobwebs from " + n + " spiders: " + cobwebs);
		helper.succeed();
	}

	/** The mod's data pack replaces vanilla's village town-center pools: 4 in 5 villages start abandoned. */
	@GameTest
	public void fourInFiveVillagesAreAbandoned(GameTestHelper helper) {
		var pools = helper.getLevel().registryAccess().lookupOrThrow(Registries.TEMPLATE_POOL);
		for (String biome : List.of("plains", "desert", "savanna", "snowy", "taiga")) {
			StructureTemplatePool pool = pools.getValue(Identifier.withDefaultNamespace("village/" + biome + "/town_centers"));
			helper.assertTrue(pool != null, biome + " town center pool is missing");
			// The shuffled list holds each element once per point of weight, so this is the exact share.
			List<StructurePoolElement> weighted = pool.getShuffledTemplates(helper.getLevel().getRandom());
			long abandoned = weighted.stream().filter(e -> e.toString().contains("/zombie/town_centers/")).count();
			helper.assertTrue(abandoned * 5 == weighted.size() * 4L,
					biome + " villages: " + abandoned + " of " + weighted.size() + " town-center weight is abandoned, expected 4/5");
		}
		helper.succeed();
	}

	/** Sharpness and smite combine (neither with bane), as do all four protections, and mending with infinity (spec "Enchantments"). */
	@GameTest
	public void moreEnchantmentsCombine(GameTestHelper helper) {
		var enchantments = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
		Holder<Enchantment> sharpness = enchantments.getOrThrow(Enchantments.SHARPNESS);
		Holder<Enchantment> smite = enchantments.getOrThrow(Enchantments.SMITE);
		helper.assertTrue(Enchantment.areCompatible(sharpness, smite), "sharpness and smite should combine");
		for (ResourceKey<Enchantment> other : List.of(Enchantments.BANE_OF_ARTHROPODS, Enchantments.IMPALING, Enchantments.DENSITY, Enchantments.BREACH)) {
			helper.assertFalse(Enchantment.areCompatible(sharpness, enchantments.getOrThrow(other)), "sharpness should still exclude " + other.identifier());
			helper.assertFalse(Enchantment.areCompatible(smite, enchantments.getOrThrow(other)), "smite should still exclude " + other.identifier());
		}
		for (Item item : List.of(Items.IRON_SWORD, Items.IRON_AXE, Items.DIAMOND_SWORD, Items.NETHERITE_AXE)) {
			ItemStack stack = new ItemStack(item);
			helper.assertTrue(sharpness.value().canEnchant(stack) && smite.value().canEnchant(stack), "sharpness and smite should both apply to " + item);
		}
		List<ResourceKey<Enchantment>> protections =
				List.of(Enchantments.PROTECTION, Enchantments.FIRE_PROTECTION, Enchantments.BLAST_PROTECTION, Enchantments.PROJECTILE_PROTECTION);
		for (ResourceKey<Enchantment> a : protections) {
			for (ResourceKey<Enchantment> b : protections) {
				if (a != b) {
					helper.assertTrue(Enchantment.areCompatible(enchantments.getOrThrow(a), enchantments.getOrThrow(b)),
							a.identifier() + " and " + b.identifier() + " should combine");
				}
			}
		}
		helper.assertTrue(Enchantment.areCompatible(enchantments.getOrThrow(Enchantments.MENDING), enchantments.getOrThrow(Enchantments.INFINITY)),
				"mending and infinity should combine");
		// Untouched vanilla exclusions.
		helper.assertFalse(Enchantment.areCompatible(enchantments.getOrThrow(Enchantments.SILK_TOUCH), enchantments.getOrThrow(Enchantments.FORTUNE)),
				"silk touch and fortune should still exclude each other");
		helper.assertFalse(Enchantment.areCompatible(enchantments.getOrThrow(Enchantments.LOYALTY), enchantments.getOrThrow(Enchantments.RIPTIDE)),
				"loyalty and riptide should still exclude each other");

		// The enchanting table's own roll now produces the new pairs.
		RandomSource random = RandomSource.create(42);
		boolean sharpAndSmite = false;
		boolean twoProtections = false;
		for (int i = 0; i < 4000 && !(sharpAndSmite && twoProtections); i++) {
			List<Holder<Enchantment>> onSword = rollEnchantingTable(enchantments, random, Items.IRON_SWORD);
			sharpAndSmite |= onSword.contains(sharpness) && onSword.contains(smite);
			long kinds = rollEnchantingTable(enchantments, random, Items.IRON_CHESTPLATE).stream().filter(e -> protections.stream().anyMatch(e::is)).count();
			twoProtections |= kinds >= 2;
		}
		helper.assertTrue(sharpAndSmite, "no level-30 iron sword got both sharpness and smite");
		helper.assertTrue(twoProtections, "no level-30 iron chestplate got two kinds of protection");
		helper.succeed();
	}

	private static List<Holder<Enchantment>> rollEnchantingTable(HolderLookup.RegistryLookup<Enchantment> enchantments, RandomSource random, Item item) {
		return EnchantmentHelper.selectEnchantment(random, new ItemStack(item), 30, enchantments.getOrThrow(EnchantmentTags.IN_ENCHANTING_TABLE).stream())
				.stream().map(EnchantmentInstance::enchantment).toList();
	}

	/** Every village chest: 40% hold one enchanted chainmail or iron armor piece or iron weapon, plus extra emeralds and diamonds (spec "Village chests"). */
	@GameTest(maxTicks = 100)
	public void villageChestsHoldEnchantedGear(GameTestHelper helper) {
		List<Item> gear = List.of(Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS,
				Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, Items.IRON_SWORD, Items.IRON_AXE, Items.IRON_SPEAR);
		List<ResourceKey<LootTable>> chests = chestLootTables(helper).stream().filter(ChestLoot::isVillageChest).toList();
		helper.assertTrue(chests.size() >= 16, "found only " + chests.size() + " village chest loot tables");
		int n = 1500;
		RandomSource random = RandomSource.create(42);
		for (ResourceKey<LootTable> key : chests) {
			int withGear = 0;
			int withDiamonds = 0;
			int withEmeralds = 0;
			for (int i = 0; i < n; i++) {
				boolean hasGear = false;
				for (ItemStack stack : rollChest(helper, key, random)) {
					if (stack.isEnchanted()) {
						// Vanilla village chests hold no enchanted items, so every enchanted item is ours.
						helper.assertTrue(gear.contains(stack.getItem()), key.identifier() + " held an enchanted " + stack);
						hasGear = true;
					}
					withDiamonds += stack.is(Items.DIAMOND) ? 1 : 0;
					withEmeralds += stack.is(Items.EMERALD) ? 1 : 0;
				}
				withGear += hasGear ? 1 : 0;
			}
			// 40% expected; the bounds are 4 standard deviations either side.
			helper.assertTrue(withGear >= 0.35 * n && withGear <= 0.45 * n, key.identifier() + ": " + withGear + " of " + n + " chests held enchanted gear");
			if (key.identifier().getPath().endsWith("village_plains_house")) {
				// Plains houses have no diamonds of their own, so all diamond stacks are ours (15% expected).
				helper.assertTrue(withDiamonds >= 0.11 * n && withDiamonds <= 0.19 * n, "plains house diamond stacks: " + withDiamonds + " of " + n);
				helper.assertTrue(withEmeralds >= 0.5 * n, "plains house emerald stacks: " + withEmeralds + " of " + n);
			}
		}
		helper.succeed();
	}

	/** No chest table, including the experiments' copies, rolls beetroot seeds (spec "Chest loot"). */
	@GameTest(maxTicks = 100)
	public void noChestLootHasBeetrootSeeds(GameTestHelper helper) {
		List<ResourceKey<LootTable>> chests = chestLootTables(helper);
		helper.assertTrue(chests.size() >= 50, "found only " + chests.size() + " chest loot tables");
		RandomSource random = RandomSource.create(42);
		int soup = 0;
		for (ResourceKey<LootTable> key : chests) {
			for (int i = 0; i < 300; i++) {
				for (ItemStack stack : rollChest(helper, key, random)) {
					helper.assertFalse(stack.is(Items.BEETROOT_SEEDS), key.identifier() + " held beetroot seeds");
					soup += stack.is(Items.BEETROOT_SOUP) ? 1 : 0;
				}
			}
		}
		// Only the seeds go: snowy houses keep their beetroot soup.
		helper.assertTrue(soup > 0, "no chest held beetroot soup");
		helper.succeed();
	}

	private static List<ResourceKey<LootTable>> chestLootTables(GameTestHelper helper) {
		return helper.getLevel().getServer().reloadableRegistries().lookup().lookupOrThrow(Registries.LOOT_TABLE).listElementIds()
				.filter(ChestLoot::isChest)
				.toList();
	}

	private static List<ItemStack> rollChest(GameTestHelper helper, ResourceKey<LootTable> key, RandomSource random) {
		ServerLevel level = helper.getLevel();
		LootParams params = new LootParams.Builder(level)
				.withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(SPAWN)))
				.create(LootContextParamSets.CHEST);
		return level.getServer().reloadableRegistries().getLootTable(key).getRandomItems(params, random);
	}

	/** Items a mob must drop (picked up from players, a drowned's nautilus shell) are never replaced or made undroppable. */
	@GameTest
	public void guaranteedDropsAreKept(GameTestHelper helper) {
		Drowned drowned = spawnNatural(helper, EntityTypes.DROWNED, SPAWN, mob -> {
			mob.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.NAUTILUS_SHELL)); // as Drowned.finalizeSpawn does, 3% of the time
			mob.setGuaranteedDrop(EquipmentSlot.OFFHAND);
		});
		helper.assertTrue(drowned.getOffhandItem().is(Items.NAUTILUS_SHELL), "drowned lost its nautilus shell");
		helper.assertTrue(drowned.getDropChances().isPreserved(EquipmentSlot.OFFHAND), "drowned can no longer drop its nautilus shell");

		Zombie zombie = spawnNatural(helper, EntityTypes.ZOMBIE, SPAWN, mob -> {
			mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.TURTLE_HELMET)); // e.g. picked up before the mod was installed
			mob.setGuaranteedDrop(EquipmentSlot.HEAD);
		});
		helper.assertTrue(zombie.getItemBySlot(EquipmentSlot.HEAD).is(Items.TURTLE_HELMET), "picked-up helmet was replaced");
		helper.assertTrue(!zombie.getItemBySlot(EquipmentSlot.HEAD).isEnchanted(), "picked-up helmet was enchanted");
		helper.assertTrue(zombie.getDropChances().isPreserved(EquipmentSlot.HEAD), "picked-up helmet can no longer drop");
		helper.assertTrue(zombie.entityTags().contains(MobEnhancer.PROCESSED_TAG), "zombie was not processed");
		drowned.discard();
		zombie.discard();
		helper.succeed();
	}

	/** Conversions keep gear and come out at full (30) health, as vanilla conversions start at full health. */
	@GameTest
	public void convertedMobsKeepGearAndStartAtFullHealth(GameTestHelper helper) {
		Zombie zombie = (Zombie) spawnNatural(helper, EntityTypes.ZOMBIE);
		zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
		zombie.setDropChance(EquipmentSlot.HEAD, 0.0F);
		zombie.setHealth(12.0F);
		Drowned drowned = zombie.convertTo(EntityTypes.DROWNED, ConversionParams.single(zombie, true, true), mob -> {
		});
		helper.assertTrue(drowned != null, "conversion failed");
		helper.assertTrue(drowned.getItemBySlot(EquipmentSlot.HEAD).is(Items.DIAMOND_HELMET), "drowned lost the zombie's helmet");
		helper.assertTrue(drowned.getMaxHealth() == 30.0F && drowned.getHealth() == 30.0F,
				"converted drowned health " + drowned.getHealth() + "/" + drowned.getMaxHealth());

		// A husk that drowns into a zombie can still break doors (vanilla only lets ~10% of new zombies).
		Husk husk = spawnNatural(helper, EntityTypes.HUSK, SPAWN, Mob::ejectPassengers);
		Zombie fromHusk = husk.convertTo(EntityTypes.ZOMBIE, ConversionParams.single(husk, true, true), mob -> {
		});
		helper.assertTrue(fromHusk != null && fromHusk.canBreakDoors(), "zombie converted from a husk cannot break doors");

		// A skeleton converted mid-melee keeps fighting in melee (vanilla would pick the bow goal: bow in the off hand).
		Skeleton skeleton = (Skeleton) spawnNatural(helper, EntityTypes.SKELETON);
		giveMeleeBackup(skeleton, true);
		Stray stray = skeleton.convertTo(EntityTypes.STRAY, ConversionParams.single(skeleton, true, true), mob -> {
		});
		helper.assertTrue(stray != null && stray.getMainHandItem().is(Items.IRON_SWORD), "stray lost its sword");
		helper.assertTrue(hasGoal(stray, MeleeAttackGoal.class) && !hasGoal(stray, RangedBowAttackGoal.class), "converted stray holds a sword but uses the bow goal");

		// A cured zombie villager loses the processed tag, so it is geared up again if zombified later, and the mod's effects.
		ZombieVillager zombieVillager = (ZombieVillager) spawnNatural(helper, EntityTypes.ZOMBIE_VILLAGER);
		Effects.add(zombieVillager, MobEffects.SPEED, 1);
		Villager villager = zombieVillager.convertTo(EntityTypes.VILLAGER, ConversionParams.single(zombieVillager, false, false), mob -> {
		});
		helper.assertTrue(villager != null, "cure failed");
		helper.assertTrue(!villager.entityTags().contains(MobEnhancer.PROCESSED_TAG), "cured villager still tagged as processed");
		helper.assertTrue(villager.getActiveEffects().stream().noneMatch(MobEffectInstance::isInfiniteDuration),
				"cured villager kept the zombie's effects: " + villager.getActiveEffects());
		drowned.discard();
		fromHusk.discard();
		stray.discard();
		villager.discard();
		helper.succeed();
	}

	/** Vanilla's Hard-difficulty spider effect roll is replaced by the mod's, so it never fires on its own. */
	@GameTest
	public void vanillaSpiderEffectRollIsReplaced(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Difficulty before = level.getDifficulty();
		level.getServer().setDifficulty(Difficulty.HARD, true);
		try {
			// Maximum regional difficulty: vanilla would give ~10% of spiders an effect.
			DifficultyInstance hard = new DifficultyInstance(Difficulty.HARD, 100_000_000L, 100_000_000L, 1.0F);
			helper.assertTrue(hard.getSpecialMultiplier() == 1.0F, "test difficulty is not at its maximum");
			int withEffect = 0;
			for (int i = 0; i < 400; i++) {
				Spider spider = EntityTypes.SPIDER.create(level, EntitySpawnReason.NATURAL);
				spider.snapTo(helper.absolutePos(SPAWN), 0.0F, 0.0F);
				spider.finalizeSpawn(level, hard, EntitySpawnReason.NATURAL, null); // not added to the level, so the mod doesn't roll
				if (!spider.getActiveEffects().isEmpty()) {
					withEffect++;
				}
			}
			helper.assertTrue(withEffect == 0, withEffect + " of 400 spiders got vanilla's effect roll");
		} finally {
			level.getServer().setDifficulty(before, true);
		}
		helper.succeed();
	}

	/** Mounts need room for mount plus rider, or the rider would suffocate in the ceiling. */
	@GameTest(maxTicks = 60)
	public void noMountsUnderLowCeilings(GameTestHelper helper) {
		floor(helper);
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				helper.setBlock(new BlockPos(x, 3, z), Blocks.STONE); // two blocks of headroom
			}
		}
		List<Mob> mobs = new java.util.ArrayList<>();
		withDay(helper, 1000, () -> {
			for (int i = 0; i < 200; i++) {
				BlockPos pos = new BlockPos(1 + i % 6, 1, 1 + (i / 6) % 6);
				mobs.add(spawnNatural(helper, EntityTypes.SKELETON, pos));
				// Vanilla's own 1% spider jockey doesn't check headroom; drop it so only the mod's riders are tested.
				mobs.add(spawnNatural(helper, EntityTypes.SPIDER, pos, Mob::ejectPassengers));
			}
		});
		helper.runAfterDelay(5, () -> {
			for (Mob mob : mobs) {
				helper.assertTrue(!mob.isPassenger() && !mob.isVehicle(), mob.getType().toShortString() + " got a mount or rider under a 2-block ceiling");
			}
			helper.killAllEntities();
			helper.succeed();
		});
	}

	/** Horde members spawn around their leader where vanilla could spawn them, and get the full treatment. */
	@GameTest(maxTicks = 80)
	public void hordeMembersSpawnInTheDarkAroundTheirLeader(GameTestHelper helper) {
		darkRoom(helper);
		helper.runAfterDelay(30, () -> { // let the light engine darken the room
			Zombie leader = (Zombie) spawnNatural(helper, EntityTypes.ZOMBIE, new BlockPos(3, 1, 3));
			Hordes.spawnMembers(leader, helper.getLevel(), 40);
			helper.runAfterDelay(2, () -> {
				List<Mob> inside = helper.getLevel().getEntitiesOfClass(Mob.class, roomInterior(helper), mob -> !isLeaderOrItsMount(mob, leader));
				helper.assertTrue(!inside.isEmpty(), "no horde members spawned in the dark room");
				for (Mob member : inside) {
					String name = member.getType().toShortString();
					helper.assertTrue(member.getType() == EntityTypes.ZOMBIE, "horde member of the wrong type: " + name);
					helper.assertTrue(member.entityTags().contains(Hordes.MEMBER_TAG), "member is not tagged");
					helper.assertTrue(member.entityTags().contains(MobEnhancer.PROCESSED_TAG), "member was not geared up");
					helper.assertTrue(member.getMaxHealth() == 30.0F, "member health " + member.getMaxHealth());
					helper.assertTrue(!member.isPassenger(), "horde member got a mount");
				}
				discardHordeArea(helper);
				helper.succeed();
			});
		});
	}

	/** Like natural spawns, horde members never appear on lit ground. */
	@GameTest(maxTicks = 40)
	public void hordeMembersNeedDarkness(GameTestHelper helper) {
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				helper.setBlock(new BlockPos(x, 0, z), Blocks.GLOWSTONE);
			}
		}
		helper.runAfterDelay(10, () -> {
			Zombie leader = (Zombie) spawnNatural(helper, EntityTypes.ZOMBIE, new BlockPos(3, 1, 3));
			Hordes.spawnMembers(leader, helper.getLevel(), 40);
			List<Mob> inside = helper.getLevel().getEntitiesOfClass(Mob.class, helper.getBounds(), mob -> !isLeaderOrItsMount(mob, leader));
			helper.assertTrue(inside.isEmpty(), inside.size() + " horde members spawned on glowstone");
			discardHordeArea(helper);
			helper.succeed();
		});
	}

	/** At the max scaling day about 5% of natural zombie spawns lead a horde. */
	@GameTest(maxTicks = 80)
	public void hordesFormAtMaxDay(GameTestHelper helper) {
		darkRoom(helper);
		helper.runAfterDelay(30, () -> {
			withDay(helper, 1000, () -> {
				// All leaders stand in one corner: members can't spawn inside another mob, so the rest of the room stays free.
				for (int i = 0; i < 300; i++) {
					spawnNatural(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 1));
				}
			});
			helper.runAfterDelay(3, () -> {
				// Expected: 300 x 5% = 15 hordes of 5-8 members, far more than the ~35 free spots in the room.
				List<Mob> members = helper.getLevel().getEntitiesOfClass(Mob.class, roomInterior(helper),
						mob -> mob.entityTags().contains(Hordes.MEMBER_TAG));
				helper.assertTrue(members.size() >= 10, "horde members after 300 natural spawns: " + members.size());
				discardHordeArea(helper);
				helper.succeed();
			});
		});
	}

	/** Vanilla's zombie horsemen spawn holding an iron spear; the mod's weapon roll must not take it away. */
	@GameTest
	public void mountedLancersKeepTheirSpear(GameTestHelper helper) {
		for (int i = 0; i < 20; i++) {
			ZombieHorse horse = spawnNatural(helper, EntityTypes.ZOMBIE_HORSE, SPAWN);
			helper.assertTrue(horse.getFirstPassenger() instanceof Zombie, "natural zombie horse has no rider");
			Zombie rider = (Zombie) horse.getFirstPassenger();
			helper.assertTrue(rider.entityTags().contains(MobEnhancer.PROCESSED_TAG), "rider was not processed");
			helper.assertTrue(rider.getMainHandItem().is(Items.IRON_SPEAR), "rider lost its spear: " + rider.getMainHandItem());
			helper.assertTrue(rider.getDropChances().byEquipment(EquipmentSlot.MAINHAND) == 0.0F, "rider's spear can drop");
			rider.discard();
			horse.discard();
		}
		helper.succeed();
	}

	/** Drop chances belong to slots, so swapping weapons must move them too. */
	@GameTest
	public void meleeSwapKeepsDropChancesWithTheirItems(GameTestHelper helper) {
		Skeleton skeleton = (Skeleton) spawnNatural(helper, EntityTypes.SKELETON);
		giveMeleeBackup(skeleton, false);
		skeleton.setGuaranteedDrop(EquipmentSlot.MAINHAND); // a bow picked up from a player
		skeleton.setDropChance(EquipmentSlot.OFFHAND, 0.0F); // the generated sword
		MeleeBackup.swapHands(skeleton);
		helper.assertTrue(skeleton.getMainHandItem().is(Items.IRON_SWORD) && skeleton.getDropChances().byEquipment(EquipmentSlot.MAINHAND) == 0.0F,
				"generated sword became droppable");
		helper.assertTrue(skeleton.getOffhandItem().is(Items.BOW) && skeleton.getDropChances().isPreserved(EquipmentSlot.OFFHAND),
				"picked-up bow lost its guaranteed drop");
		skeleton.discard();
		helper.succeed();
	}

	/**
	 * Checks the spec's spawn odds in game at the max scaling day: effects for every buffed mob, charged
	 * creepers, skeleton off hands and enchanted armor. Each share must be within 5 standard deviations.
	 */
	@GameTest(maxTicks = 100)
	public void spawnOddsMatchSpecAtMaxDay(GameTestHelper helper) {
		int n = 500;
		withDay(helper, 1000, () -> {
			checkShares(helper, EntityTypes.ZOMBIE, n, Map.of(
					"speed", 0.30, "strength", 0.25, "resistance", 0.25, "regeneration", 0.15, "enchanted non-elite helmet", 0.50));
			checkShares(helper, EntityTypes.SKELETON, n, Map.of(
					"speed", 0.25, "strength", 0.20, "resistance", 0.25, "regeneration", 0.15,
					"melee backup", 0.75, "tipped arrows", 0.25 * 0.30, "enchanted non-elite helmet", 0.50));
			checkShares(helper, EntityTypes.CREEPER, n, Map.of("speed", 0.40, "resistance", 0.20, "charged", 0.08));
			checkShares(helper, EntityTypes.SPIDER, n, Map.of("any effect", 0.75));
			checkShares(helper, EntityTypes.ENDERMAN, n, Map.of("speed", 0.15, "strength", 0.25, "resistance", 0.20));
			checkShares(helper, EntityTypes.WITCH, n, Map.of("speed", 0.20, "resistance", 0.20));
			checkShares(helper, EntityTypes.PHANTOM, n, Map.of("strength", 0.15, "resistance", 0.20));
			checkShares(helper, EntityTypes.SLIME, n, Map.of("speed", 0.20, "resistance", 0.20));
		});
		withDay(helper, 0, () -> {
			checkShares(helper, EntityTypes.SPIDER, n, Map.of("any effect", 0.25));
			checkShares(helper, EntityTypes.CREEPER, n, Map.of("speed", 0.10, "resistance", 0.0));
			checkShares(helper, EntityTypes.SKELETON, n, Map.of("melee backup", 0.25, "regeneration", 0.0));
		});
		helper.succeed();
	}

	/** Skeletons carrying tipped arrows shoot them. */
	@GameTest
	public void skeletonsShootTheirTippedArrows(GameTestHelper helper) {
		Skeleton skeleton = (Skeleton) spawnNatural(helper, EntityTypes.SKELETON);
		skeleton.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
		skeleton.setItemSlot(EquipmentSlot.OFFHAND, PotionContents.createItemStack(Items.TIPPED_ARROW, Potions.POISON));
		Pig target = helper.spawn(EntityTypes.PIG, new BlockPos(5, 2, 1));
		target.setNoAi(true);
		skeleton.performRangedAttack(target, 1.0F);
		List<Arrow> arrows = helper.getLevel().getEntitiesOfClass(Arrow.class, helper.getBounds().inflate(4));
		helper.assertTrue(arrows.size() == 1, arrows.size() + " arrows shot");
		PotionContents contents = arrows.getFirst().getPickupItemStackOrigin().get(DataComponents.POTION_CONTENTS);
		helper.assertTrue(contents != null && contents.is(Potions.POISON), "skeleton shot a plain arrow");
		arrows.forEach(Arrow::discard);
		skeleton.discard();
		target.discard();
		helper.succeed();
	}

	/** Zombies break wooden doors on Normal (vanilla: only about 10% of zombies, and only on Hard). */
	@GameTest(maxTicks = 900)
	public void zombiesBreakDoorsOnNormal(GameTestHelper helper) {
		helper.assertTrue(helper.getLevel().getDifficulty() == Difficulty.NORMAL, "test world is not on Normal");
		// Stone floor, a wall at x=4 with an oak door, a villager behind it.
		floor(helper);
		for (int y = 1; y <= 3; y++) {
			for (int z = 0; z < 8; z++) {
				helper.setBlock(new BlockPos(4, y, z), Blocks.STONE);
			}
		}
		BlockPos door = new BlockPos(4, 1, 3);
		helper.setBlock(door, Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.EAST));
		helper.setBlock(door.above(), Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.EAST).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
		Villager villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(6, 1, 3));
		villager.setNoAi(true);
		villager.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, -1, 4));
		Mob attacker = spawnNatural(helper, EntityTypes.ZOMBIE, new BlockPos(1, 1, 3), mob -> {
			mob.setBaby(false);
			mob.ejectPassengers();
			mob.stopRiding();
		});
		attacker.setTarget(villager); // a closed door blocks line of sight, so it wouldn't pick the villager on its own
		helper.succeedWhen(() -> {
			helper.assertTrue(helper.getBlockState(door).isAir(), "zombie has not broken the door yet: " + doorDebug(helper, attacker));
			attacker.discard();
			villager.discard();
		});
	}

	@GameTest(maxTicks = 900)
	public void skeletonsBreakDoorsOnNormal(GameTestHelper helper) {
		floor(helper);
		for (int y = 1; y <= 3; y++) {
			for (int z = 0; z < 8; z++) {
				helper.setBlock(new BlockPos(4, y, z), Blocks.STONE);
			}
		}
		BlockPos door = new BlockPos(4, 1, 3);
		helper.setBlock(door, Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.EAST));
		helper.setBlock(door.above(), Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.EAST).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
		Villager villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(6, 1, 3));
		villager.setNoAi(true);
		villager.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, -1, 4));
		Mob attacker = spawnNatural(helper, EntityTypes.SKELETON, new BlockPos(1, 1, 3));
		attacker.setTarget(villager);
		helper.succeedWhen(() -> {
			helper.assertTrue(helper.getBlockState(door).isAir(), "skeleton has not broken the door yet: " + doorDebug(helper, attacker));
			attacker.discard();
			villager.discard();
		});
	}

	/** Undead are immune to Regeneration in vanilla; the mod's Regeneration must still heal zombies and skeletons. */
	@GameTest(maxTicks = 120)
	public void undeadRegenerationHeals(GameTestHelper helper) {
		floor(helper);
		Mob zombie = spawnNatural(helper, EntityTypes.ZOMBIE);
		Mob skeleton = spawnNatural(helper, EntityTypes.SKELETON, new BlockPos(5, 2, 5));
		for (Mob mob : List.of(zombie, skeleton)) {
			mob.removeAllEffects();
			Effects.add(mob, MobEffects.REGENERATION, 0);
			helper.assertTrue(mob.hasEffect(MobEffects.REGENERATION), mob.getType().toShortString() + " rejected the mod's Regeneration");
			mob.setHealth(10.0F);
		}
		// Regeneration I heals 1 health every 50 ticks.
		helper.runAfterDelay(110, () -> {
			for (Mob mob : List.of(zombie, skeleton)) {
				helper.assertTrue(mob.getHealth() >= 12.0F, mob.getType().toShortString() + " did not regenerate: " + mob.getHealth());
				mob.discard();
			}
			helper.succeed();
		});
	}

	/** Villagers sense skeletons as hostile (and so panic and flee from them), like zombies. */
	@GameTest(maxTicks = 100)
	public void villagersSenseSkeletonsAsHostile(GameTestHelper helper) {
		floor(helper);
		Villager villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(1, 1, 1));
		Skeleton skeleton = (Skeleton) spawnNatural(helper, EntityTypes.SKELETON, new BlockPos(6, 1, 6));
		skeleton.setNoAi(true); // just stands there; the villager must notice it on its own
		helper.succeedWhen(() -> {
			helper.assertTrue(villager.getBrain().getMemory(MemoryModuleType.NEAREST_HOSTILE).orElse(null) == skeleton,
					"villager has not noticed the skeleton");
			villager.discard();
			skeleton.discard();
		});
	}

	@GameTest
	public void monsterCapScalesWithTheDayCounter(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		int vanilla = 70;
		withDay(helper, 0, () -> {
			ScalingState.day(server);
			helper.assertTrue(MobCategory.MONSTER.getMaxInstancesPerChunk() == vanilla, "day-0 cap " + MobCategory.MONSTER.getMaxInstancesPerChunk());
		});
		withDay(helper, 1000, () -> {
			ScalingState.day(server);
			helper.assertTrue(MobCategory.MONSTER.getMaxInstancesPerChunk() == 105, "max-day cap " + MobCategory.MONSTER.getMaxInstancesPerChunk());
			helper.assertTrue(MobCategory.CREATURE.getMaxInstancesPerChunk() == 10, "creature cap changed");
		});
		ScalingState.day(server);
		helper.succeed();
	}

	/** The mod's mounts despawn like monsters unless a player saddles them; other horses keep vanilla rules. */
	@GameTest
	public void modMountsDespawnUnlessSaddled(GameTestHelper helper) {
		SkeletonHorse mount = helper.spawn(EntityTypes.SKELETON_HORSE, SPAWN);
		SkeletonHorse wild = helper.spawn(EntityTypes.SKELETON_HORSE, SPAWN);
		mount.addTag(Mounts.MOUNT_TAG);
		double far = 200.0 * 200.0;
		helper.assertTrue(mount.removeWhenFarAway(far), "mod mount would not despawn");
		helper.assertTrue(!wild.removeWhenFarAway(far), "untagged skeleton horse would despawn");
		mount.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
		helper.assertTrue(!mount.removeWhenFarAway(far), "saddled mod mount would despawn");
		mount.discard();
		wild.discard();
		helper.succeed();
	}

	/** The admin commands pin and un-pin the day counter. */
	@GameTest
	public void dayCommandsPinTheCounter(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		CommandSourceStack source = server.createCommandSourceStack().withSuppressedOutput();
		DayCounter counter = DayCounter.get(server);
		try {
			server.getCommands().performPrefixedCommand(source, "hardermobs day set 42");
			helper.assertTrue(counter.effectiveDay() == 42 && ScalingState.day(server) == 42, "day set did not pin the counter");
			helper.assertTrue(Math.abs(ScalingState.progress(server) - 0.42) < 1e-9, "progress at day 42 is " + ScalingState.progress(server));
			server.getCommands().performPrefixedCommand(source, "hardermobs day");
			server.getCommands().performPrefixedCommand(source, "hardermobs day reset");
			helper.assertTrue(counter.override().isEmpty(), "day reset did not un-pin the counter");
		} finally {
			counter.clearOverride();
			ScalingState.reset();
		}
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

	/** Illagers and nether mobs: effects, gear and the pillagers' tipped arrows follow the day counter. */
	@GameTest(maxTicks = 100)
	public void illagerAndNetherOddsMatchSpec(GameTestHelper helper) {
		int n = 400;
		withDay(helper, 1000, () -> {
			checkShares(helper, EntityTypes.PILLAGER, n, Map.of("speed", 0.25, "resistance", 0.25, "tipped arrows", 0.30));
			checkShares(helper, EntityTypes.VINDICATOR, n, Map.of("speed", 0.25, "strength", 0.25, "resistance", 0.25));
			checkShares(helper, EntityTypes.EVOKER, n, Map.of("speed", 0.25, "resistance", 0.25, "regeneration", 0.15));
			checkShares(helper, EntityTypes.RAVAGER, n, Map.of("speed", 0.15, "strength", 0.20, "resistance", 0.25));
			// Golden helmets: vanilla's 10%, then 25% of the empty slots.
			checkShares(helper, EntityTypes.PIGLIN, n, Map.of("speed", 0.20, "strength", 0.25, "resistance", 0.25, "adult golden helmet", 0.325));
			checkShares(helper, EntityTypes.PIGLIN_BRUTE, n, Map.of("speed", 0.15, "strength", 0.20, "resistance", 0.25, "enchanted weapon", 0.50));
			checkShares(helper, EntityTypes.ZOMBIFIED_PIGLIN, n, Map.of("speed", 0.20, "strength", 0.25, "resistance", 0.25));
			checkShares(helper, EntityTypes.HOGLIN, n, Map.of("speed", 0.15, "strength", 0.25, "resistance", 0.25));
			checkShares(helper, EntityTypes.ZOGLIN, n, Map.of("speed", 0.15, "strength", 0.25, "resistance", 0.25));
			checkShares(helper, EntityTypes.WITHER_SKELETON, n, Map.of(
					"speed", 0.25, "strength", 0.25, "resistance", 0.25, "stone sword", 0.10, "enchanted weapon", 0.50));
			checkShares(helper, EntityTypes.BLAZE, n, Map.of("speed", 0.20, "resistance", 0.25));
			checkShares(helper, EntityTypes.GHAST, n, Map.of("resistance", 0.25, "regeneration", 0.20));
			checkShares(helper, EntityTypes.MAGMA_CUBE, n, Map.of("speed", 0.20, "resistance", 0.20));
		});
		withDay(helper, 0, () -> {
			checkShares(helper, EntityTypes.PILLAGER, n, Map.of("tipped arrows", 0.05, "speed", 0.05));
			checkShares(helper, EntityTypes.PIGLIN, n, Map.of("adult golden helmet", 0.10, "speed", 0.0));
			checkShares(helper, EntityTypes.WITHER_SKELETON, n, Map.of("stone sword", 0.35, "enchanted weapon", 0.10));
			checkShares(helper, EntityTypes.MAGMA_CUBE, n, Map.of("speed", 0.0));
		});
		helper.succeed();
	}

	/** Illagers' and nether mobs' weapons and armor never drop; piglins' golden armor drops gold ingots instead. */
	@GameTest(maxTicks = 100)
	public void illagerAndNetherGearNeverDrops(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		int[] piglinIngots = {0};
		withDay(helper, 1000, () -> {
			for (EntityType<? extends Mob> type : List.of(EntityTypes.PILLAGER, EntityTypes.VINDICATOR, EntityTypes.PIGLIN,
					EntityTypes.PIGLIN_BRUTE, EntityTypes.ZOMBIFIED_PIGLIN, EntityTypes.WITHER_SKELETON)) {
				String name = type.toShortString();
				for (int i = 0; i < 150; i++) {
					Mob mob = spawnNatural(helper, type);
					helper.assertTrue(mob.entityTags().contains(MobEnhancer.PROCESSED_TAG), name + " was not processed");
					for (EquipmentSlot slot : EquipmentSlot.VALUES) {
						// A patrol captain's banner keeps its guaranteed drop.
						if (!mob.getItemBySlot(slot).isEmpty() && !mob.getDropChances().isPreserved(slot)) {
							helper.assertTrue(mob.getDropChances().byEquipment(slot) == 0.0F, name + " could drop its " + slot + ": " + mob.getItemBySlot(slot));
						}
					}
					if (mob.getOffhandItem().is(Items.TIPPED_ARROW)) {
						helper.assertTrue(mob.getOffhandItem().getCount() == Illagers.TIPPED_ARROW_STACK, name + " has " + mob.getOffhandItem().getCount() + " tipped arrows");
					}
					if (type == EntityTypes.WITHER_SKELETON) {
						helper.assertTrue(mob.getMainHandItem().is(ItemTags.SWORDS), "wither skeleton holds " + mob.getMainHandItem());
					}
					mob.hurtServer(level, level.damageSources().playerAttack(player), 10_000F);
					mob.discard();
				}
				for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(4))) {
					ItemStack stack = drop.getItem();
					helper.assertTrue(!stack.is(Items.CROSSBOW) && !stack.is(Items.TIPPED_ARROW) && !stack.is(ItemTags.SWORDS) && !stack.is(ItemTags.AXES)
							&& !stack.is(ItemTags.SPEARS) && tierOf(stack.getItem()) == null, name + " dropped spawn gear: " + stack);
					if (type == EntityTypes.PIGLIN && stack.is(Items.GOLD_INGOT)) {
						piglinIngots[0] += stack.getCount();
					}
					drop.discard();
				}
			}
		});
		// 150 piglins, 80% adults, 32.5% per slot, 25% per piece: ~39 ingots (standard deviation ~5.4).
		helper.assertTrue(piglinIngots[0] >= 15 && piglinIngots[0] <= 70, "gold ingots from piglin armor: " + piglinIngots[0]);
		helper.killAllEntities();
		helper.succeed();
	}

	/** A pillager loads the tipped arrows in its off hand into its crossbow, one per shot, and shoots them. */
	@GameTest
	public void pillagersShootTheirTippedArrows(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Pillager pillager = (Pillager) spawnNatural(helper, EntityTypes.PILLAGER);
		ItemStack crossbow = new ItemStack(Items.CROSSBOW);
		pillager.setItemSlot(EquipmentSlot.MAINHAND, crossbow);
		ItemStack arrows = PotionContents.createItemStack(Items.TIPPED_ARROW, Potions.SLOWNESS);
		arrows.setCount(Illagers.TIPPED_ARROW_STACK);
		pillager.setItemSlot(EquipmentSlot.OFFHAND, arrows);
		Pig target = helper.spawn(EntityTypes.PIG, new BlockPos(5, 2, 1));
		target.setNoAi(true);
		crossbow.getItem().onUseTick(level, pillager, crossbow, 0); // fully drawn: loads a projectile
		helper.assertTrue(CrossbowItem.isCharged(crossbow), "crossbow did not load");
		helper.assertTrue(pillager.getOffhandItem().getCount() == Illagers.TIPPED_ARROW_STACK - 1,
				"loading left " + pillager.getOffhandItem().getCount() + " tipped arrows");
		pillager.performRangedAttack(target, 1.0F);
		List<Arrow> shot = level.getEntitiesOfClass(Arrow.class, helper.getBounds().inflate(4));
		helper.assertTrue(shot.size() == 1, shot.size() + " arrows shot");
		PotionContents contents = shot.getFirst().getPickupItemStackOrigin().get(DataComponents.POTION_CONTENTS);
		helper.assertTrue(contents != null && contents.is(Potions.SLOWNESS), "pillager shot a plain arrow");
		shot.forEach(Arrow::discard);
		pillager.discard();
		target.discard();
		helper.succeed();
	}

	/** Evokers summon 3 vexes per spell on day 0, and 3-5 (4 on average) at the max day. */
	@GameTest(maxTicks = 40)
	public void evokersSummonMoreVexesLater(GameTestHelper helper) throws ReflectiveOperationException {
		Evoker evoker = (Evoker) spawnNatural(helper, EntityTypes.EVOKER);
		evoker.setNoAi(true);
		Goal summon = evoker.getGoalSelector().getAvailableGoals().stream().map(WrappedGoal::getGoal)
				.filter(goal -> goal.getClass().getSimpleName().equals("EvokerSummonSpellGoal"))
				.findFirst().orElseThrow();
		Method cast = summon.getClass().getDeclaredMethod("performSpellCasting");
		cast.setAccessible(true);
		int[] early = new int[6];
		int[] late = new int[6];
		for (int[] counts : List.of(early, late)) {
			withDay(helper, counts == early ? 0 : 1000, () -> {
				for (int i = 0; i < 200; i++) {
					try {
						cast.invoke(summon);
					} catch (ReflectiveOperationException e) {
						throw new IllegalStateException(e);
					}
					List<Vex> vexes = helper.getLevel().getEntitiesOfClass(Vex.class, helper.getBounds().inflate(6));
					counts[Math.min(vexes.size(), 5)]++;
					vexes.forEach(Vex::discard);
				}
			});
		}
		helper.assertTrue(early[3] == 200, "day-0 spells: " + java.util.Arrays.toString(early) + " (index = vexes)");
		int total = 3 * late[3] + 4 * late[4] + 5 * late[5];
		helper.assertTrue(late[3] + late[4] + late[5] == 200 && late[5] > 0, "max-day spells: " + java.util.Arrays.toString(late));
		// 200 spells of 3 + two 50% rolls: 800 vexes, standard deviation 10.
		helper.assertTrue(total >= 755 && total <= 845, "max-day vexes: " + total);
		evoker.discard();
		helper.succeed();
	}

	/** A piglin that zombifies in the overworld keeps its gear, which still never drops, and its effects. It is not rolled again. */
	@GameTest(maxTicks = 100)
	public void zombifiedPiglinsKeepTheirPiglinGear(GameTestHelper helper) {
		Piglin[] found = {null};
		withDay(helper, 1000, () -> {
			for (int i = 0; i < 40 && found[0] == null; i++) {
				Piglin piglin = spawnNatural(helper, EntityTypes.PIGLIN, SPAWN, mob -> mob.setBaby(false));
				if (!piglin.getMainHandItem().isEmpty() && !piglin.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && !piglin.getActiveEffects().isEmpty()) {
					found[0] = piglin;
				} else {
					piglin.discard();
				}
			}
		});
		Piglin piglin = found[0];
		helper.assertTrue(piglin != null, "no armed piglin with a helmet and an effect in 40 spawns");
		Map<EquipmentSlot, ItemStack> gear = new EnumMap<>(EquipmentSlot.class);
		for (EquipmentSlot slot : EquipmentSlot.VALUES) {
			gear.put(slot, piglin.getItemBySlot(slot).copy());
		}
		Set<Holder<MobEffect>> effects = new HashSet<>(piglin.getActiveEffectsMap().keySet());
		piglin.setTimeInOverworld(1000); // converts on its next AI step
		helper.succeedWhen(() -> {
			List<ZombifiedPiglin> converted = helper.getLevel().getEntitiesOfClass(ZombifiedPiglin.class, helper.getBounds().inflate(4));
			helper.assertTrue(converted.size() == 1, "piglin has not converted");
			ZombifiedPiglin zombified = converted.getFirst();
			helper.assertTrue(zombified.entityTags().contains(MobEnhancer.PROCESSED_TAG), "converted piglin lost its processed tag");
			for (EquipmentSlot slot : EquipmentSlot.VALUES) {
				helper.assertTrue(ItemStack.matches(zombified.getItemBySlot(slot), gear.get(slot)), slot + " changed: " + zombified.getItemBySlot(slot));
				if (!gear.get(slot).isEmpty()) {
					helper.assertTrue(zombified.getDropChances().byEquipment(slot) == 0.0F, "converted piglin could drop its " + slot);
				}
			}
			helper.assertTrue(zombified.getActiveEffectsMap().keySet().containsAll(effects), "converted piglin lost effects: " + zombified.getActiveEffects());
			zombified.discard();
		});
	}

	/** Extra loot for illagers and nether mobs on player kills. Bounds are about 4.5 standard deviations. */
	@GameTest(maxTicks = 100)
	public void illagersAndNetherMobsDropBetterLoot(GameTestHelper helper) {
		int n = 300;
		// Vanilla pillagers drop no emeralds; the mod drops one 15% of the time.
		int emeralds = killAndCount(helper, EntityTypes.PILLAGER, n, Items.EMERALD, mob -> {
		});
		helper.assertTrue(emeralds >= 17 && emeralds <= 73, "emeralds from " + n + " pillagers: " + emeralds);
		// Vanilla: 0-1 emerald (mean 0.5); the mod adds one 25% of the time (mean 0.75).
		emeralds = killAndCount(helper, EntityTypes.VINDICATOR, n, Items.EMERALD, mob -> {
		});
		helper.assertTrue(emeralds >= 173 && emeralds <= 277, "emeralds from " + n + " vindicators: " + emeralds);
		// Vanilla: 0-1 emerald; the mod adds 1-2 (mean 2 in all).
		emeralds = killAndCount(helper, EntityTypes.EVOKER, n, Items.EMERALD, mob -> {
		});
		helper.assertTrue(emeralds >= 545 && emeralds <= 655, "emeralds from " + n + " evokers: " + emeralds);
		// Vanilla ravagers drop only a saddle; the mod adds 1-3 leather.
		int leather = killAndCount(helper, EntityTypes.RAVAGER, n, Items.LEATHER, mob -> {
		});
		helper.assertTrue(leather >= 537 && leather <= 663, "leather from " + n + " ravagers: " + leather);
		// Vanilla brutes drop nothing; the mod adds 1-2 gold ingots.
		int ingots = killAndCount(helper, EntityTypes.PIGLIN_BRUTE, n, Items.GOLD_INGOT, mob -> {
		});
		helper.assertTrue(ingots >= 411 && ingots <= 489, "gold ingots from " + n + " piglin brutes: " + ingots);
		// Vanilla: 0-1 gold nugget (mean 0.5); the mod adds one 20% of the time (mean 0.7).
		int nuggets = killAndCount(helper, EntityTypes.ZOMBIFIED_PIGLIN, n, Items.GOLD_NUGGET, mob -> {
		});
		helper.assertTrue(nuggets >= 160 && nuggets <= 260, "gold nuggets from " + n + " zombified piglins: " + nuggets);
		// Vanilla adult hoglins: 0-1 leather; the mod adds 0-1 (mean 1).
		leather = killAndCount(helper, EntityTypes.HOGLIN, n, Items.LEATHER, mob -> mob.setBaby(false));
		helper.assertTrue(leather >= 245 && leather <= 355, "leather from " + n + " hoglins: " + leather);
		// Vanilla: 0-1 blaze rod and 0-1 ghast tear (mean 0.5); the mod adds one 20% of the time (mean 0.7).
		int rods = killAndCount(helper, EntityTypes.BLAZE, n, Items.BLAZE_ROD, mob -> {
		});
		helper.assertTrue(rods >= 160 && rods <= 260, "blaze rods from " + n + " blazes: " + rods);
		int tears = killAndCount(helper, EntityTypes.GHAST, n, Items.GHAST_TEAR, mob -> {
		});
		helper.assertTrue(tears >= 160 && tears <= 260, "ghast tears from " + n + " ghasts: " + tears);
		// Vanilla medium magma cubes: one magma cream 25% of the time; the mod adds 0-1 (mean 0.75).
		int cream = killAndCount(helper, EntityTypes.MAGMA_CUBE, n, Items.MAGMA_CREAM, mob -> mob.setSize(2, true));
		helper.assertTrue(cream >= 173 && cream <= 277, "magma cream from " + n + " medium magma cubes: " + cream);
		// Tiny magma cubes drop no slimeballs (they are not slimes).
		int slimeballs = killAndCount(helper, EntityTypes.MAGMA_CUBE, n, Items.SLIME_BALL, mob -> mob.setSize(1, true));
		helper.assertTrue(slimeballs == 0, "tiny magma cubes dropped " + slimeballs + " slimeballs");
		helper.killAllEntities(); // the magma cubes' splits
		helper.succeed();
	}

	/** Wither skeletons drop a skull 5% of the time (vanilla 2.5%), on player kills without Looting. */
	@GameTest(maxTicks = 100)
	public void witherSkeletonsDropMoreSkulls(GameTestHelper helper) {
		int n = 1500;
		int skulls = killAndCount(helper, EntityTypes.WITHER_SKELETON, n, Items.WITHER_SKELETON_SKULL, mob -> {
		});
		// Expected 75, standard deviation 8.4. Vanilla alone would average 37.5.
		helper.assertTrue(skulls >= 45 && skulls <= 110, "skulls from " + n + " wither skeletons: " + skulls);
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
		return spawnNatural(helper, type, relativePos, mob -> {
		});
	}

	/** {@code beforeAdd} runs after vanilla's finalizeSpawn and before the mod processes the mob. */
	private static <T extends Mob> T spawnNatural(GameTestHelper helper, EntityType<T> type, BlockPos relativePos, Consumer<T> beforeAdd) {
		ServerLevel level = helper.getLevel();
		T mob = type.create(level, EntitySpawnReason.NATURAL);
		BlockPos pos = helper.absolutePos(relativePos);
		mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
		mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.NATURAL, null);
		beforeAdd.accept(mob);
		level.addFreshEntityWithPassengers(mob);
		return mob;
	}

	/** A closed stone box: floor at y=0, walls on the structure's edge, roof at y=5. Interior is x/z 1-6, y 1-4. */
	private static void darkRoom(GameTestHelper helper) {
		for (int x = 0; x < 8; x++) {
			for (int y = 0; y <= 5; y++) {
				for (int z = 0; z < 8; z++) {
					boolean shell = y == 0 || y == 5 || x == 0 || x == 7 || z == 0 || z == 7;
					helper.setBlock(new BlockPos(x, y, z), shell ? Blocks.STONE : Blocks.AIR);
				}
			}
		}
	}

	/** A natural-spawn leader can roll a mount (2% on day 0), which is not a horde member. */
	private static boolean isLeaderOrItsMount(Mob mob, Mob leader) {
		return mob == leader || mob == leader.getVehicle();
	}

	private static net.minecraft.world.phys.AABB roomInterior(GameTestHelper helper) {
		return new net.minecraft.world.phys.AABB(helper.absoluteVec(new net.minecraft.world.phys.Vec3(1, 1, 1)),
				helper.absoluteVec(new net.minecraft.world.phys.Vec3(7, 5, 7)));
	}

	/**
	 * Removes this test's mobs, and horde members nearby: they can land outside the test structure (wherever
	 * vanilla could spawn them). Other mobs nearby belong to tests running alongside this one.
	 */
	private static void discardHordeArea(GameTestHelper helper) {
		for (Mob mob : helper.getLevel().getEntitiesOfClass(Mob.class, helper.getBounds())) {
			mob.discard();
		}
		for (Mob mob : helper.getLevel().getEntitiesOfClass(Mob.class, helper.getBounds().inflate(12),
				mob -> mob.entityTags().contains(Hordes.MEMBER_TAG))) {
			mob.discard();
		}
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

	/** Makes the witch throw 200 potions at the target on the given day; returns how many were Poison II. */
	private static int strongPoisonThrows(GameTestHelper helper, Witch witch, LivingEntity target, long day) {
		int[] strong = {0};
		withDay(helper, day, () -> {
			for (int i = 0; i < 200; i++) {
				witch.performRangedAttack(target, 1.0F);
			}
			for (ThrownSplashPotion thrown : helper.getLevel().getEntitiesOfClass(ThrownSplashPotion.class, helper.getBounds().inflate(4))) {
				PotionContents contents = thrown.getItem().get(DataComponents.POTION_CONTENTS);
				helper.assertTrue(contents != null && contents.potion().isPresent(), "thrown potion has no contents");
				Holder<Potion> potion = contents.potion().get();
				helper.assertTrue(potion.is(Potions.POISON) || potion.is(Potions.STRONG_POISON), "witch threw " + potion.getRegisteredName());
				if (potion.is(Potions.STRONG_POISON)) {
					strong[0]++;
				}
				thrown.discard();
			}
		});
		return strong[0];
	}

	/** Spawns and player-kills {@code n} mobs; returns how many of {@code item} they dropped. */
	private static <T extends Mob> int killAndCount(GameTestHelper helper, EntityType<T> type, int n, Item item, Consumer<T> beforeAdd) {
		ServerLevel level = helper.getLevel();
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		for (int i = 0; i < n; i++) {
			T mob = spawnNatural(helper, type, SPAWN, beforeAdd);
			mob.hurtServer(level, level.damageSources().playerAttack(player), 10_000F);
			helper.assertTrue(mob.isDeadOrDying(), type.toShortString() + " survived");
			mob.discard(); // the loot has dropped; a corpse (a ghast is 4 blocks wide) could reach into a neighbouring test
		}
		int count = 0;
		for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(4))) {
			if (drop.getItem().is(item)) {
				count += drop.getItem().getCount();
			}
			drop.discard();
		}
		return count;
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

	/** Spawns {@code n} natural mobs of a type and checks the share of each named property against its expected value. */
	private static void checkShares(GameTestHelper helper, EntityType<? extends Mob> type, int n, Map<String, Double> expected) {
		Map<String, Integer> hits = new java.util.HashMap<>();
		Map<String, Integer> totals = new java.util.HashMap<>();
		for (int i = 0; i < n; i++) {
			Mob mob = spawnNatural(helper, type, SPAWN, m -> {
				m.ejectPassengers(); // vanilla jockeys would skew the rider counts
			});
			for (String property : expected.keySet()) {
				Boolean has = property(mob, property);
				if (has != null) {
					totals.merge(property, 1, Integer::sum);
					hits.merge(property, has ? 1 : 0, Integer::sum);
				}
			}
			mob.discard();
		}
		for (Map.Entry<String, Double> e : expected.entrySet()) {
			int total = totals.getOrDefault(e.getKey(), 0);
			helper.assertTrue(total > n / 3, type.toShortString() + " " + e.getKey() + ": only " + total + " samples");
			double share = hits.getOrDefault(e.getKey(), 0) / (double) total;
			double p = e.getValue();
			double tolerance = Math.max(5 * Math.sqrt(p * (1 - p) / total), 0.005);
			helper.assertTrue(Math.abs(share - p) <= tolerance, String.format(Locale.ROOT, "%s %s share %.3f, expected %.3f (+/- %.3f)",
					type.toShortString(), e.getKey(), share, p, tolerance));
		}
	}

	/** Whether the mob has the named property, or null if it doesn't apply to this mob (e.g. elite helmets). */
	private static Boolean property(Mob mob, String property) {
		return switch (property) {
			case "speed" -> mob.hasEffect(MobEffects.SPEED);
			case "strength" -> mob.hasEffect(MobEffects.STRENGTH);
			case "resistance" -> mob.hasEffect(MobEffects.RESISTANCE);
			case "regeneration" -> mob.hasEffect(MobEffects.REGENERATION);
			case "any effect" -> !mob.getActiveEffects().isEmpty();
			case "charged" -> ((Creeper) mob).isPowered();
			case "melee backup" -> MeleeBackup.isMeleeWeapon(mob.getOffhandItem()) && MeleeBackup.hasBackup(mob);
			case "tipped arrows" -> mob.getOffhandItem().is(Items.TIPPED_ARROW);
			case "enchanted weapon" -> mob.getMainHandItem().isEmpty() ? null : mob.getMainHandItem().isEnchanted();
			case "stone sword" -> mob.getMainHandItem().is(Items.STONE_SWORD);
			case "adult golden helmet" -> mob.isBaby() ? null : mob.getItemBySlot(EquipmentSlot.HEAD).is(Items.GOLDEN_HELMET);
			case "enchanted non-elite helmet" -> {
				ArmorTier tier = tierOf(mob.getItemBySlot(EquipmentSlot.HEAD).getItem());
				yield tier == null || tier.isElite() ? null : mob.getItemBySlot(EquipmentSlot.HEAD).isEnchanted();
			}
			default -> throw new IllegalArgumentException(property);
		};
	}

	private static String doorDebug(GameTestHelper helper, Mob mob) {
		var path = mob.getNavigation().getPath();
		return "removed=" + mob.getRemovalReason() + " alive=" + mob.isAlive() + " noAi=" + mob.isNoAi() + " hp=" + mob.getHealth() + " tick=" + mob.tickCount
				+ " villagers=" + helper.getLevel().getEntitiesOfClass(Villager.class, helper.getBounds()).size()
				+ " pos=" + helper.relativePos(mob.blockPosition()) + " target=" + mob.getTarget() + " path=" + (path == null ? null : path.getNodeCount() + " nodes, done=" + path.isDone() + " end=" + path.getEndNode())
				+ " hcoll=" + mob.horizontalCollision + " canOpenDoors=" + mob.getNavigation().getNodeEvaluator().canOpenDoors()
				+ " running=" + mob.getGoalSelector().getAvailableGoals().stream().filter(g -> g.isRunning()).map(g -> g.getGoal().getClass().getSimpleName()).toList()
				+ " door=" + helper.getBlockState(new BlockPos(4, 1, 3));
	}

	private static boolean hasGoal(Mob mob, Class<?> goalClass) {
		return mob.getGoalSelector().getAvailableGoals().stream().anyMatch(g -> goalClass.isInstance(g.getGoal()));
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
