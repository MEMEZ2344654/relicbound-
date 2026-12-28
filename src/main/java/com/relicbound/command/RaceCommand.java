package com.relicbound.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.relicbound.Relicbound;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.Race;
import com.relicbound.race.RaceElement;
import com.relicbound.race.Races;
import com.relicbound.race.Requirements;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/** {@code /relicbound race}: everything administrators can do with races. */
final class RaceCommand {
    private static final DynamicCommandExceptionType UNKNOWN_RACE =
        new DynamicCommandExceptionType(race -> Component.translatable("commands.relicbound.race.unknown", String.valueOf(race)));
    private static final DynamicCommandExceptionType NO_RACE =
        new DynamicCommandExceptionType(player -> Component.translatable("commands.relicbound.race.none", player));
    private static final DynamicCommandExceptionType ALREADY_FINAL =
        new DynamicCommandExceptionType(player -> Component.translatable("commands.relicbound.race.final", player));

    private static final DynamicCommandExceptionType UNKNOWN_ELEMENT =
        new DynamicCommandExceptionType(element -> Component.translatable("commands.relicbound.race.unknown_element", String.valueOf(element)));

    @FunctionalInterface
    private interface Action {
        void run(CommandSourceStack source, ServerPlayer player) throws CommandSyntaxException;
    }

    @FunctionalInterface
    private interface RaceAction {
        void run(CommandSourceStack source, ServerPlayer player, Identifier race) throws CommandSyntaxException;
    }

    private RaceCommand() {
    }

    static LiteralArgumentBuilder<CommandSourceStack> create() {
        return Commands.literal("race").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
            .then(onPlayer("get", RaceCommand::get))
            .then(onPlayer("requirements", RaceCommand::requirements))
            .then(onPlayer("reset", (source, player) -> {
                Races.reset(player);
                report(source, "commands.relicbound.race.reset", player.getDisplayName());
            }))
            .then(onPlayer("menu", (source, player) -> {
                if (!Races.isUndecided(player)) {
                    // The menu is for choosing, so the old race has to go first. That is what reset is for.
                    throw new DynamicCommandExceptionType(name -> Component.translatable("commands.relicbound.race.has_one", name)).create(player.getDisplayName());
                }
                Races.openMenu(player);
                report(source, "commands.relicbound.race.menu", player.getDisplayName());
            }))
            .then(onPlayer("evolve", (source, player) -> {
                ActiveRace race = require(player);
                if (race.isFinal()) {
                    throw ALREADY_FINAL.create(player.getDisplayName());
                }
                Races.advance(player);
                report(source, "commands.relicbound.race.evolve", player.getDisplayName(), Races.of(player).formName());
            }))
            .then(onPlayer("reset_evolution", (source, player) -> {
                require(player);
                Races.resetEvolution(player);
                report(source, "commands.relicbound.race.reset_evolution", player.getDisplayName(), Races.of(player).formName());
            }))
            .then(Commands.literal("powers")
                .then(onPlayer("all", (source, player) -> {
                    require(player);
                    Races.learnAll(player);
                    report(source, "commands.relicbound.race.powers.all", player.getDisplayName());
                }))
                .then(onPlayer("reset", (source, player) -> {
                    require(player);
                    Races.resetPowers(player);
                    report(source, "commands.relicbound.race.powers.reset", player.getDisplayName());
                })))
            .then(onPlayerAndRace("set", (source, player, race) -> set(source, player, race, ""))
                .then(player().then(raceArgument().then(elementArgument().executes(context -> {
                    set(context.getSource(), EntityArgument.getPlayer(context, "player"), race(context), StringArgumentType.getString(context, "element"));
                    return Command.SINGLE_SUCCESS;
                })))))
            .then(Commands.literal("element").then(player().then(elementArgument().executes(context -> {
                ServerPlayer player = EntityArgument.getPlayer(context, "player");
                String element = StringArgumentType.getString(context, "element");
                checkElement(player, require(player).id(), element);
                Races.setElement(player, element);
                report(context.getSource(), "commands.relicbound.race.set", player.getDisplayName(), Races.of(player).name());
                return Command.SINGLE_SUCCESS;
            }))))
            .then(onPlayerAndRace("unlock", (source, player, race) -> {
                Races.unlock(player, race);
                report(source, "commands.relicbound.race.unlock", Race.name(race), player.getDisplayName());
            }));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> onPlayer(String name, Action action) {
        return Commands.literal(name)
            .executes(context -> run(context, context.getSource().getPlayerOrException(), action))
            .then(player().executes(context -> run(context, EntityArgument.getPlayer(context, "player"), action)));
    }

    private static int run(CommandContext<CommandSourceStack> context, ServerPlayer player, Action action) throws CommandSyntaxException {
        action.run(context.getSource(), player);
        return Command.SINGLE_SUCCESS;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> onPlayerAndRace(String name, RaceAction action) {
        return Commands.literal(name).then(player().then(raceArgument().executes(context -> {
            action.run(context.getSource(), EntityArgument.getPlayer(context, "player"), race(context));
            return Command.SINGLE_SUCCESS;
        })));
    }

    private static RequiredArgumentBuilder<CommandSourceStack, Identifier> raceArgument() {
        return Commands.argument("race", IdentifierArgument.id())
            .suggests((context, builder) -> SharedSuggestionProvider.suggestResource(context.getSource().registryAccess().lookupOrThrow(Race.REGISTRY).keySet(), builder));
    }

    private static RequiredArgumentBuilder<CommandSourceStack, String> elementArgument() {
        return Commands.argument("element", StringArgumentType.word())
            .suggests((context, builder) -> SharedSuggestionProvider.suggest(context.getSource().registryAccess().lookupOrThrow(Race.REGISTRY).stream()
                .flatMap(race -> race.elements().stream()).map(RaceElement::name).distinct(), builder));
    }

    /** People can leave out the namespace. */
    private static Identifier race(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Identifier race = IdentifierArgument.getId(context, "race");
        if (race.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)) {
            race = Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, race.getPath());
        }
        if (!context.getSource().registryAccess().lookupOrThrow(Race.REGISTRY).containsKey(race)) {
            throw UNKNOWN_RACE.create(race);
        }
        return race;
    }

    private static void checkElement(ServerPlayer player, Identifier race, String element) throws CommandSyntaxException {
        if (!Races.hasElement(player, race, element)) {
            throw UNKNOWN_ELEMENT.create(element);
        }
    }

    private static void set(CommandSourceStack source, ServerPlayer player, Identifier race, String element) throws CommandSyntaxException {
        if (!element.isEmpty()) {
            checkElement(player, race, element);
        }
        Races.set(player, race, element);
        report(source, "commands.relicbound.race.set", player.getDisplayName(), Races.of(player).name());
    }

    private static RequiredArgumentBuilder<CommandSourceStack, EntitySelector> player() {
        return Commands.argument("player", EntityArgument.player());
    }

    private static ActiveRace require(ServerPlayer player) throws CommandSyntaxException {
        ActiveRace race = Races.of(player);
        if (race == null) {
            throw NO_RACE.create(player.getDisplayName());
        }
        return race;
    }

    private static void report(CommandSourceStack source, String key, Object... arguments) {
        source.sendSuccess(() -> Component.translatable(key, arguments), true);
    }

    private static void get(CommandSourceStack source, ServerPlayer player) throws CommandSyntaxException {
        ActiveRace race = require(player);
        source.sendSuccess(() -> Component.translatable("commands.relicbound.race.get", player.getDisplayName(), race.name(), race.formName(),
            race.stage() + 1, race.race().forms().size()), false);
    }

    private static void requirements(CommandSourceStack source, ServerPlayer player) throws CommandSyntaxException {
        ActiveRace race = require(player);
        if (race.isFinal()) {
            throw ALREADY_FINAL.create(player.getDisplayName());
        }
        List<Requirements.Status> requirements = Races.requirements(player);
        source.sendSuccess(() -> Component.translatable("commands.relicbound.race.requirements", player.getDisplayName(), race.race().formName(race.id(), race.stage() + 1)), false);
        for (Requirements.Status status : requirements) {
            source.sendSuccess(() -> Component.literal(status.isMet() ? "\u2714 " : "\u2718 ").append(status.text()).append(" (" + status.done() + "/" + status.needed() + ")")
                .withStyle(status.isMet() ? ChatFormatting.GREEN : ChatFormatting.GRAY), false);
        }
    }
}
