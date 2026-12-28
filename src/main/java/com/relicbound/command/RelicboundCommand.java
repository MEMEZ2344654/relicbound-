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
import com.relicbound.quest.Quests;
import com.relicbound.rarity.Rarity;
import com.relicbound.realm.Realm;
import com.relicbound.realm.RiftTravel;
import com.relicbound.util.ModVersion;
import com.relicbound.village.Reputation;
import com.relicbound.village.Settlement;
import com.relicbound.village.SettlementManager;
import com.relicbound.village.VillageEventType;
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

    private static final SimpleCommandExceptionType NO_VILLAGE =
        new SimpleCommandExceptionType(Component.translatable("commands.relicbound.village.none"));
    private static final SimpleCommandExceptionType NO_EVENT =
        new SimpleCommandExceptionType(Component.translatable("commands.relicbound.village.no_event"));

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
            .then(Commands.literal("paragon").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.argument("level", IntegerArgumentType.integer(0, PlayerProgress.MAX_PARAGON))
                    .executes(context -> setParagon(context.getSource(), IntegerArgumentType.getInteger(context, "level")))))
            .then(realmCommands())
            .then(RaceCommand.create())
                .then(SoulCommand.create())
                .then(MasteryCommand.create())
            .then(PrimordialCommand.create())
            .then(Commands.literal("reset").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(context -> resetProgress(context.getSource())))
            .then(Commands.literal("artifact").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.argument("level", IntegerArgumentType.integer(1, ArtifactState.MAX_LEVEL))
                    .executes(context -> setArtifactLevel(context.getSource(), IntegerArgumentType.getInteger(context, "level")))))
            .then(Commands.literal("village").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("level")
                    .then(Commands.argument("level", IntegerArgumentType.integer(1, Settlement.MAX_LEVEL))
                        .executes(context -> setVillageLevel(context.getSource(), IntegerArgumentType.getInteger(context, "level")))))
                .then(Commands.literal("build").executes(context -> buildVillage(context.getSource())))
                .then(Commands.literal("reputation")
                    .then(Commands.argument("points", IntegerArgumentType.integer(Reputation.MIN, Reputation.MAX))
                        .executes(context -> setReputation(context.getSource(), IntegerArgumentType.getInteger(context, "points")))))
                .then(eventCommands()))
            .then(Commands.literal("merchant").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .executes(context -> callMerchant(context.getSource())))
            .then(Commands.literal("quests").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("reset").executes(context -> resetQuests(context.getSource()))))
            .then(Commands.literal("dungeons").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("close").executes(context -> closeDungeons(context.getSource())))));
    }

    private static int setLevel(CommandSourceStack source, int level) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Progression.set(player, Progression.get(player).withLevel(level));
        return reportLevel(source, player);
    }

    private static int setParagon(CommandSourceStack source, int level) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerProgress progress = Progression.get(player);
        Progression.set(player, (progress.isMaxLevel() ? progress : progress.withLevel(PlayerProgress.MAX_LEVEL)).withParagon(level));
        source.sendSuccess(() -> Component.translatable("commands.relicbound.paragon", player.getDisplayName(), level), true);
        return Command.SINGLE_SUCCESS;
    }

    /** Takes the player to a realm, whether they may enter it or not. */
    private static LiteralArgumentBuilder<CommandSourceStack> realmCommands() {
        LiteralArgumentBuilder<CommandSourceStack> realms = Commands.literal("realm").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));
        for (Realm realm : Realm.values()) {
            realms.then(Commands.literal(realm.getSerializedName()).executes(context -> {
                RiftTravel.visit(context.getSource().getPlayerOrException(), realm);
                return Command.SINGLE_SUCCESS;
            }));
        }
        return realms;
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

    // --- Villages --------------------------------------------------------------------------------------------------

    private static Settlement villageOf(CommandSourceStack source) throws CommandSyntaxException {
        Settlement village = SettlementManager.at(source.getLevel(), source.getPlayerOrException().blockPosition());
        if (village == null) {
            throw NO_VILLAGE.create();
        }
        return village;
    }

    private static int setVillageLevel(CommandSourceStack source, int level) throws CommandSyntaxException {
        Settlement village = villageOf(source);
        village.setLevel(source.getLevel(), level);
        source.sendSuccess(() -> Component.translatable("commands.relicbound.village.level", village.name(), village.level()), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int buildVillage(CommandSourceStack source) throws CommandSyntaxException {
        Settlement village = villageOf(source);
        village.buildEverything(source.getLevel());
        source.sendSuccess(() -> Component.translatable("commands.relicbound.village.build", village.name(), village.sites().size()), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int setReputation(CommandSourceStack source, int points) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Settlement village = villageOf(source);
        village.addReputation(player, points - village.reputation(player.getUUID()));
        source.sendSuccess(() -> Component.translatable("commands.relicbound.village.reputation", player.getDisplayName(), points, village.name()), true);
        return Command.SINGLE_SUCCESS;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> eventCommands() {
        LiteralArgumentBuilder<CommandSourceStack> events = Commands.literal("event");
        for (VillageEventType type : VillageEventType.values()) {
            events.then(Commands.literal(type.getSerializedName()).executes(context -> {
                Settlement village = villageOf(context.getSource());
                if (!village.startEvent(context.getSource().getLevel(), type)) {
                    throw NO_EVENT.create();
                }
                context.getSource().sendSuccess(() -> Component.translatable("commands.relicbound.village.event", type.displayName(), village.name()), true);
                return Command.SINGLE_SUCCESS;
            }));
        }
        return events;
    }

    private static int callMerchant(CommandSourceStack source) throws CommandSyntaxException {
        if (SettlementManager.spawnTraveler(source.getLevel(), source.getPlayerOrException()) == null) {
            throw NO_EVENT.create();
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int resetQuests(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Quests.reset(player);
        source.sendSuccess(() -> Component.translatable("commands.relicbound.quests.reset", player.getDisplayName()), true);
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
