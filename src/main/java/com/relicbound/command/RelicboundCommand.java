package com.relicbound.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.relicbound.Relicbound;
import com.relicbound.artifact.ArtifactItem;
import com.relicbound.artifact.ArtifactState;
import com.relicbound.block.ModBlocks;
import com.relicbound.dungeon.DungeonManager;
import com.relicbound.item.ModItems;
import com.relicbound.loot.GearRoller;
import com.relicbound.progression.PlayerProgress;
import com.relicbound.progression.Progression;
import com.relicbound.rarity.Rarity;
import com.relicbound.util.ModVersion;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** The {@code /relicbound} command. Later systems add their own subcommands here. */
public final class RelicboundCommand {
    private static final SimpleCommandExceptionType NOT_GEAR =
        new SimpleCommandExceptionType(Component.translatable("commands.relicbound.rarity.not_gear"));

    private static final SimpleCommandExceptionType NOT_ARTIFACT =
        new SimpleCommandExceptionType(Component.translatable("commands.relicbound.artifact.not_artifact"));

    private RelicboundCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> rarityCommand = Commands.literal("rarity")
            .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));
        for (Rarity rarity : Rarity.values()) {
            rarityCommand.then(Commands.literal(rarity.getSerializedName()).executes(context -> setRarity(context.getSource(), rarity)));
        }
        dispatcher.register(Commands.literal(Relicbound.MOD_ID)
            .then(Commands.literal("info").executes(context -> showInfo(context.getSource())))
            .then(rarityCommand)
            .then(Commands.literal("level").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.argument("level", IntegerArgumentType.integer(1, PlayerProgress.MAX_LEVEL))
                    .executes(context -> setLevel(context.getSource(), IntegerArgumentType.getInteger(context, "level")))))
            .then(Commands.literal("xp").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                    .executes(context -> addXp(context.getSource(), IntegerArgumentType.getInteger(context, "amount")))))
            .then(Commands.literal("reset").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(context -> resetProgress(context.getSource())))
            .then(Commands.literal("artifact").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.argument("level", IntegerArgumentType.integer(1, ArtifactState.MAX_LEVEL))
                    .executes(context -> setArtifactLevel(context.getSource(), IntegerArgumentType.getInteger(context, "level")))))
            .then(Commands.literal("dungeons").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("close").executes(context -> closeDungeons(context.getSource())))));
    }

    private static int setLevel(CommandSourceStack source, int level) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Progression.set(player, Progression.get(player).withLevel(level));
        return reportLevel(source, player);
    }

    private static int addXp(CommandSourceStack source, int amount) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Progression.addXp(player, amount);
        return reportLevel(source, player);
    }

    /** Back to level 1, without points, skills or boss kills. */
    private static int resetProgress(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Progression.set(player, PlayerProgress.EMPTY);
        return reportLevel(source, player);
    }

    private static int reportLevel(CommandSourceStack source, ServerPlayer player) {
        PlayerProgress progress = Progression.get(player);
        source.sendSuccess(() -> Component.translatable("commands.relicbound.level", player.getDisplayName(), progress.level(), progress.xp()), true);
        return Command.SINGLE_SUCCESS;
    }

    /** Changes the level of the held artifact. */
    private static int setArtifactLevel(CommandSourceStack source, int level) throws CommandSyntaxException {
        ItemStack stack = source.getPlayerOrException().getMainHandItem();
        if (!(stack.getItem() instanceof ArtifactItem)) {
            throw NOT_ARTIFACT.create();
        }
        ArtifactItem.setState(stack, ArtifactItem.state(stack).withLevel(level));
        source.sendSuccess(() -> Component.translatable("commands.relicbound.artifact.success", stack.getHoverName(), level), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int closeDungeons(CommandSourceStack source) {
        int closed = DungeonManager.closeAll(source.getServer());
        source.sendSuccess(() -> Component.translatable("commands.relicbound.dungeons.closed", closed), true);
        return closed;
    }

    private static int showInfo(CommandSourceStack source) {
        source.sendSuccess(() -> Component.translatable(
            "commands.relicbound.info", ModVersion.get(), ModBlocks.count(), ModItems.count()), false);
        return Command.SINGLE_SUCCESS;
    }

    /** Rolls the held item again with the given rarity. */
    private static int setRarity(CommandSourceStack source, Rarity rarity) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack stack = player.getMainHandItem();
        if (!GearRoller.canRoll(stack)) {
            throw NOT_GEAR.create();
        }
        GearRoller.roll(stack, rarity, player.getRandom());
        source.sendSuccess(() -> Component.translatable("commands.relicbound.rarity.success", stack.getHoverName(), rarity.displayName()), true);
        return Command.SINGLE_SUCCESS;
    }
}
