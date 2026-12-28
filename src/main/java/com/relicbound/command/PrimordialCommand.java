package com.relicbound.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.relicbound.primordial.PrimordialElement;
import com.relicbound.primordial.Primordials;
import com.relicbound.primordial.trial.Trials;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** {@code /relicbound primordial}: gives out primordial items, starts their trials, and takes them back. For administrators. */
final class PrimordialCommand {
    private static final SimpleCommandExceptionType NO_ALTAR = new SimpleCommandExceptionType(Component.translatable("commands.relicbound.primordial.no_altar"));

    private PrimordialCommand() {
    }

    static LiteralArgumentBuilder<CommandSourceStack> create() {
        var give = Commands.argument("player", EntityArgument.player());
        LiteralArgumentBuilder<CommandSourceStack> trial = Commands.literal("trial");
        for (PrimordialElement element : PrimordialElement.values()) {
            give.then(Commands.literal(element.getSerializedName()).executes(context -> give(context.getSource(), EntityArgument.getPlayer(context, "player"), element)));
            trial.then(Commands.literal(element.getSerializedName()).executes(context -> startTrial(context.getSource(), element)));
        }
        return Commands.literal("primordial").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
            .then(Commands.literal("give").then(give))
            .then(trial)
            .then(Commands.literal("reset").then(Commands.argument("player", EntityArgument.player())
                .executes(context -> reset(context.getSource(), EntityArgument.getPlayer(context, "player")))));
    }

    /** If the player has one already, the old one falls to dust. That makes this the way to replace a lost one. */
    private static int give(CommandSourceStack source, ServerPlayer player, PrimordialElement element) {
        Primordials.give(player, element);
        source.sendSuccess(() -> Component.translatable("commands.relicbound.primordial.give", player.getDisplayName(), element.displayName()), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int startTrial(CommandSourceStack source, PrimordialElement element) throws CommandSyntaxException {
        if (!Trials.force(source.getPlayerOrException(), element)) {
            throw NO_ALTAR.create();
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int reset(CommandSourceStack source, ServerPlayer player) {
        Primordials.reset(player);
        source.sendSuccess(() -> Component.translatable("commands.relicbound.primordial.reset", player.getDisplayName()), true);
        return Command.SINGLE_SUCCESS;
    }
}
