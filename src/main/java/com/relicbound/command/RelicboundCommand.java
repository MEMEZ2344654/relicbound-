package com.relicbound.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.relicbound.Relicbound;
import com.relicbound.block.ModBlocks;
import com.relicbound.item.ModItems;
import com.relicbound.util.ModVersion;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/** The {@code /relicbound} command. Later systems add their own subcommands here. */
public final class RelicboundCommand {
    private RelicboundCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(Relicbound.MOD_ID)
            .then(Commands.literal("info")
                .executes(context -> showInfo(context.getSource()))));
    }

    private static int showInfo(CommandSourceStack source) {
        source.sendSuccess(() -> Component.translatable(
            "commands.relicbound.info", ModVersion.get(), ModBlocks.count(), ModItems.count()), false);
        return Command.SINGLE_SUCCESS;
    }
}
