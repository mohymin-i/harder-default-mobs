package com.hardermobs.loot;

import com.google.common.collect.ImmutableList;
import com.hardermobs.HarderMobs;
import com.hardermobs.mixin.LootItemAccessor;
import com.hardermobs.mixin.LootPoolBuilderAccessor;
import java.util.List;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;

/** Chest loot changes (spec "Chest loot"): extra village loot, and no beetroot seeds in any chest. */
public final class ChestLoot {
	/** The extra village loot, a data table rolled once by every village chest. */
	public static final ResourceKey<LootTable> VILLAGE_EXTRAS =
			ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(HarderMobs.MOD_ID, "chests/village_extras"));

	private ChestLoot() {
	}

	public static void register() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (isChest(key)) {
				// Every source, so copies from experiments, other mods and data packs lose the seeds too.
				tableBuilder.modifyPools(ChestLoot::removeBeetrootSeeds);
			}
			// Built-in tables only, so a data pack that replaces a village chest keeps exactly what it wrote.
			if (source.isBuiltin() && isVillageChest(key)) {
				tableBuilder.withPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(registries.getOrThrow(VILLAGE_EXTRAS))));
			}
		});
	}

	public static boolean isChest(ResourceKey<LootTable> key) {
		return key.identifier().getPath().startsWith("chests/");
	}

	public static boolean isVillageChest(ResourceKey<LootTable> key) {
		Identifier id = key.identifier();
		return id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) && id.getPath().startsWith("chests/village/");
	}

	/**
	 * Drops the pool's beetroot seed entries. The pool keeps its rolls, so its other entries share the seeds' weight
	 * and a chest holds as many stacks as before.
	 */
	private static void removeBeetrootSeeds(LootPool.Builder pool) {
		LootPoolBuilderAccessor accessor = (LootPoolBuilderAccessor) pool;
		List<LootPoolEntryContainer> entries = accessor.hardermobs$entries().build();
		List<LootPoolEntryContainer> kept = entries.stream()
				.filter(entry -> !(entry instanceof LootItem item && ((LootItemAccessor) item).hardermobs$item().value() == Items.BEETROOT_SEEDS))
				.toList();
		if (kept.size() < entries.size()) {
			accessor.hardermobs$setEntries(ImmutableList.<LootPoolEntryContainer>builder().addAll(kept));
		}
	}
}
