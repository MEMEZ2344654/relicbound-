package com.relicbound.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.relicbound.soul.Downed;
import com.relicbound.soul.SoulLedger;
import com.relicbound.soul.Souls;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Function;

/** {@code /relicbound soul}: helps players who are down or lost their soul. */
final class SoulCommand {
    private SoulCommand() {
    }

    static LiteralArgumentBuilder<CommandSourceStack> create() {
        return Commands.literal("soul").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
            .then(onPlayer("down", player -> {
                player.hurtServer(player.level(), player.damageSources().generic(), Float.MAX_VALUE);
                return Component.translatable("commands.relicbound.soul.down", player.getDisplayName());
            }))
            .then(onPlayer("revive", player -> {
                Downed.standUp(player, 1.0F, player);
                return Component.translatable("commands.relicbound.soul.revive", player.getDisplayName());
            }))
            .then(onPlayer("recall", player -> Component.translatable("commands.relicbound.soul.recall", player.getDisplayName(), Souls.recallAll(player))))
            .then(onPlayer("list", player -> Component.translatable("commands.relicbound.soul.list", player.getDisplayName(), SoulLedger.get(player.level().getServer()).of(player.getUUID()).size())))
            .then(onPlayer("ward", player -> {
                Downed.ward(player, true);
                return Component.translatable("commands.relicbound.soul.ward", player.getDisplayName());
            }));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> onPlayer(String name, Function<ServerPlayer, Component> action) {
        return Commands.literal(name)
            .executes(context -> run(context.getSource(), context.getSource().getPlayerOrException(), action))
            .then(Commands.argument("player", EntityArgument.player()).executes(context -> run(context.getSource(), EntityArgument.getPlayer(context, "player"), action)));
    }

    private static int run(CommandSourceStack source, ServerPlayer player, Function<ServerPlayer, Component> action) {
        Component text = action.apply(player);
        source.sendSuccess(() -> text, true);
        return Command.SINGLE_SUCCESS;
    }
}
