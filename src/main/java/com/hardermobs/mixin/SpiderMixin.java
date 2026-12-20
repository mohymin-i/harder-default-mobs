package com.hardermobs.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.spider.Spider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The mod's spider effect roll (OtherMobBuffs.spider) replaces vanilla's Hard-difficulty roll. */
@Mixin(Spider.class)
public abstract class SpiderMixin {
	@WrapWithCondition(method = "finalizeSpawn", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/monster/spider/Spider$SpiderEffectsGroupData;setRandomEffect(Lnet/minecraft/util/RandomSource;)V"))
	private boolean hardermobs$skipVanillaEffectRoll(Spider.SpiderEffectsGroupData data, RandomSource random) {
		return false;
	}
}
