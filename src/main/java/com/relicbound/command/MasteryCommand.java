package com.relicbound.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.relicbound.mastery.Masteries;
import com.relicbound.mastery.Mastery;
import com.relicbound.mastery.WeaponType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/** {@code /relicbound mastery <player> <weapon|all> <level>}. */
final class MasteryCommand {
    private static final DynamicCommandExceptionType UNKNOWN =
        new DynamicCommandExceptionType(weapon -> Component.translatable("commands.relicbound.mastery.unknown", String.valueOf(weapon)));

    private MasteryCommand() {
    }

    static LiteralArgumentBuilder<CommandSourceStack> create() {
        return Commands.literal("mastery").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
            .then(Commands.argument("player", EntityArgument.player())
                .then(Commands.argument("weapon", StringArgumentType.word())
                    .suggests((context, builder) -> SharedSuggestionProvider.suggest(Stream.concat(Stream.of("all"), Arrays.stream(WeaponType.values()).map(WeaponType::getSerializedName)), builder))
                    .then(Commands.argument("level", IntegerArgumentType.integer(0, Mastery.MAX_LEVEL)).executes(context -> {
                        ServerPlayer player = EntityArgument.getPlayer(context, "player");
                        String name = StringArgumentType.getString(context, "weapon");
                        int level = IntegerArgumentType.getInteger(context, "level");
                        List<WeaponType> types = Arrays.stream(WeaponType.values()).filter(type -> name.equals("all") || type.getSerializedName().equals(name)).toList();
                        if (types.isEmpty()) {
                            throw UNKNOWN.create(name);
                        }
                        for (WeaponType type : types) {
                            Masteries.setLevel(player, type, level);
                            context.getSource().sendSuccess(() -> Component.translatable("commands.relicbound.mastery.set", player.getDisplayName(), type.displayName(), level), true);
                        }
                        return Command.SINGLE_SUCCESS;
                    }))));
    }
}
