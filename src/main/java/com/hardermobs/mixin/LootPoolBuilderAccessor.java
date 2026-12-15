package com.hardermobs.mixin;

import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets {@link com.hardermobs.loot.ChestLoot} drop entries from a pool being rebuilt; vanilla's builder can only add them. */
@Mixin(LootPool.Builder.class)
public interface LootPoolBuilderAccessor {
	@Accessor("entries")
	ImmutableList.Builder<LootPoolEntryContainer> hardermobs$entries();

	@Mutable
	@Accessor("entries")
	void hardermobs$setEntries(ImmutableList.Builder<LootPoolEntryContainer> entries);
}
