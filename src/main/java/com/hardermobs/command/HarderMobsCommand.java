package com.hardermobs.command;

import com.hardermobs.HarderMobs;
import com.hardermobs.combat.RandomCrits;
import com.hardermobs.day.DayCounter;
import com.hardermobs.day.ScalingState;
import com.hardermobs.logic.CritMath;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.LongArgument;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Locale;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * {@code /hardermobs day} shows the counter; {@code day set <n>} pins it; {@code day reset} un-pins it;
 * {@code crits} shows your own running damage total and crit chance.
 */
public final class HarderMobsCommand {
	private HarderMobsCommand() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal(HarderMobs.MOD_ID)
				.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
				.then(Commands.literal("day")
						.executes(HarderMobsCommand::showDay)
						.then(Commands.literal("set")
								.then(Commands.argument("day", LongArgument.longArg(0))
										.executes(ctx -> setDay(ctx, LongArgument.getLong(ctx, "day")))))
						.then(Commands.literal("reset").executes(HarderMobsCommand::resetDay)))
				.then(Commands.literal("crits").executes(HarderMobsCommand::showCrits)));
	}

	private static int showDay(CommandContext<CommandSourceStack> ctx) {
		MinecraftServer server = ctx.getSource().getServer();
		ScalingState.refresh(server);
		DayCounter counter = DayCounter.get(server);
		String pinned = counter.override().map(d -> " (pinned by /hardermobs day set; highest reached: " + counter.highestDay() + ")").orElse("");
		String message = String.format(Locale.ROOT, "Day %d%s - scaling %.0f%% of max (max at day %d), monster cap x%.2f",
				counter.effectiveDay(), pinned, ScalingState.progress(server) * 100, HarderMobs.config().maxScalingDay,
				ScalingState.monsterCapMultiplier());
		ctx.getSource().sendSuccess(() -> Component.literal(message), false);
		return (int) Math.min(Integer.MAX_VALUE, counter.effectiveDay());
	}

	private static int setDay(CommandContext<CommandSourceStack> ctx, long day) {
		MinecraftServer server = ctx.getSource().getServer();
		DayCounter.get(server).setOverride(day);
		ScalingState.reset();
		ctx.getSource().sendSuccess(() -> Component.literal("Harder Mobs day pinned to " + day + ". Use /hardermobs day reset to follow the world clock again."), true);
		return 1;
	}

	private static int resetDay(CommandContext<CommandSourceStack> ctx) {
		MinecraftServer server = ctx.getSource().getServer();
		DayCounter.get(server).clearOverride();
		ScalingState.reset();
		ctx.getSource().sendSuccess(() -> Component.literal("Harder Mobs day follows the world clock again (day " + ScalingState.day(server) + ")."), true);
		return 1;
	}

	private static int showCrits(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer player = ctx.getSource().getPlayerOrException();
		double recent = RandomCrits.recentDamage(player, ctx.getSource().getServer());
		String message = String.format(Locale.ROOT, "Sword/axe damage in the last minute: %.1f - random crit chance %.1f%%",
				recent, CritMath.chance(recent) * 100);
		ctx.getSource().sendSuccess(() -> Component.literal(message), false);
		return 1;
	}
}
