package com.hardermobs.mixin;

import com.hardermobs.day.ScalingState;
import com.hardermobs.mob.Illagers;
import com.hardermobs.mob.MobEnhancer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.illager.Evoker;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Evokers summon more vexes per spell as the days go by (vanilla: always 3). */
@Mixin(targets = "net.minecraft.world.entity.monster.illager.Evoker$EvokerSummonSpellGoal")
public abstract class EvokerSummonSpellGoalMixin {
	@Shadow
	@Final
	Evoker this$0;

	@Unique
	private int hardermobs$vexes = Illagers.VANILLA_VEXES;

	/** Rolled once per spell: the loop below reads its bound on every pass. */
	@Inject(method = "performSpellCasting", at = @At("HEAD"))
	private void hardermobs$rollVexCount(CallbackInfo ci) {
		Evoker evoker = this.this$0;
		hardermobs$vexes = evoker.level() instanceof ServerLevel level && evoker.entityTags().contains(MobEnhancer.PROCESSED_TAG)
				? Illagers.vexesPerSpell(evoker.getRandom(), ScalingState.progress(level.getServer()))
				: Illagers.VANILLA_VEXES;
	}

	@ModifyConstant(method = "performSpellCasting", constant = @Constant(intValue = 3))
	private int hardermobs$moreVexes(int vanillaVexes) {
		return hardermobs$vexes;
	}
}
