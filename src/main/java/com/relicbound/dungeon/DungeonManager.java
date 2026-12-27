package com.relicbound.dungeon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.Relicbound;
import com.relicbound.block.DungeonGateBlock;
import com.relicbound.config.ServerConfig;
import com.relicbound.network.GatePacket;
import com.relicbound.network.ModNetwork;
import com.relicbound.progression.Progression;
import com.relicbound.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Keeps track of all open dungeons. They are saved, so a server can restart while players are inside. */
public final class DungeonManager extends SavedData {
    public static final ResourceKey<Level> DIMENSION =
        ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "dungeons"));

    private static final double REACH = 8.0;

    private static final Codec<DungeonManager> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        DungeonRun.CODEC.listOf().fieldOf("dungeons").forGetter(manager -> manager.runs)
    ).apply(instance, DungeonManager::new));
    private static final SavedDataType<DungeonManager> TYPE =
        new SavedDataType<>("relicbound_dungeons", () -> new DungeonManager(List.of()), CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    private final List<DungeonRun> runs;

    private DungeonManager(List<DungeonRun> runs) {
        this.runs = new ArrayList<>(runs);
    }

    public static boolean isDungeon(@Nullable Level level) {
        return level != null && level.dimension() == DIMENSION;
    }

    /** @param level the dungeon dimension */
    static DungeonManager get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    /** The open dungeon at a position, or null, also in every other dimension. */
    public static @Nullable DungeonRun at(Level level, BlockPos pos) {
        if (!isDungeon(level) || !(level instanceof ServerLevel serverLevel)) {
            return null;
        }
        return get(serverLevel).runs.stream().filter(run -> run.isOpen() && run.bounds().contains(pos.getCenter())).findFirst().orElse(null);
    }

    private @Nullable DungeonRun behind(GlobalPos gate) {
        return this.runs.stream().filter(run -> !run.isClosed() && run.gate().equals(gate)).findFirst().orElse(null);
    }

    // --- Gates -----------------------------------------------------------------------------------------------------

    static boolean isNear(Player player, GlobalPos gate) {
        return player.level().dimension() == gate.dimension() && player.blockPosition().closerThan(gate.pos(), REACH);
    }

    /** Shows the gate's screen to a player. */
    public static void showGate(ServerPlayer player, BlockPos pos) {
        ServerLevel dungeons = player.level().getServer().getLevel(DIMENSION);
        if (dungeons == null) {
            // Only possible if a data pack removed the dimension.
            player.displayClientMessage(Component.translatable("gui.relicbound.dungeon.unavailable"), true);
            return;
        }
        GlobalPos gate = GlobalPos.of(player.level().dimension(), pos);
        DungeonRun run = get(dungeons).behind(gate);
        updateGate(player.level().getServer(), gate, run != null);
        ModNetwork.sendToPlayer(player, new GatePacket(new ClientDungeon.Gate(pos, run == null ? null : run.status(), run == null ? 0 : run.players(dungeons).size())));
    }

    /** Lets the gate's light match whether a dungeon is open. A gate that is not loaded catches up when someone uses it. */
    static void updateGate(MinecraftServer server, GlobalPos gate, boolean active) {
        ServerLevel level = server.getLevel(gate.dimension());
        if (level != null && level.isLoaded(gate.pos())) {
            BlockState state = level.getBlockState(gate.pos());
            if (state.getBlock() instanceof DungeonGateBlock && state.getValue(DungeonGateBlock.ACTIVE) != active) {
                level.setBlockAndUpdate(gate.pos(), state.setValue(DungeonGateBlock.ACTIVE, active));
            }
        }
    }

    /** Enters the dungeon that is already open behind a gate. */
    public static void join(ServerPlayer player, BlockPos pos) {
        ServerLevel dungeons = player.level().getServer().getLevel(DIMENSION);
        if (dungeons != null && isGate(player, pos)) {
            DungeonRun run = get(dungeons).behind(GlobalPos.of(player.level().dimension(), pos));
            if (run != null) {
                run.enter(dungeons, player);
            }
        }
    }

    private static boolean isGate(ServerPlayer player, BlockPos pos) {
        return isNear(player, GlobalPos.of(player.level().dimension(), pos)) && player.level().getBlockState(pos).getBlock() instanceof DungeonGateBlock;
    }

    /** Uses up a key and opens a new dungeon, if the player may. */
    public static void open(ServerPlayer player, BlockPos pos, DungeonType type, DungeonDifficulty difficulty) {
        ServerLevel dungeons = player.level().getServer().getLevel(DIMENSION);
        if (dungeons == null || !isGate(player, pos) || isDungeon(player.level())) {
            return;
        }
        DungeonManager manager = get(dungeons);
        GlobalPos gate = GlobalPos.of(player.level().dimension(), pos);
        DungeonRun old = manager.behind(gate);
        if (old != null && old.type() == type && old.difficulty() == difficulty) {
            join(player, pos);
            return;
        }
        Component problem = null;
        if (old != null && !old.canBeReplaced(dungeons)) {
            problem = Component.translatable("gui.relicbound.dungeon.in_use");
        } else if (dungeons.getDifficulty() == Difficulty.PEACEFUL) {
            problem = Component.translatable("gui.relicbound.dungeon.peaceful");
        } else if (!mayOpen(player, type, difficulty)) {
            problem = Component.translatable("gui.relicbound.dungeon.locked");
        } else if (manager.runs.size() - (old == null ? 0 : 1) >= ServerConfig.MAX_DUNGEONS.get()) {
            problem = Component.translatable("gui.relicbound.dungeon.too_many");
        } else if (!player.hasInfiniteMaterials()
            && player.getInventory().clearOrCountMatchingItems(stack -> stack.is(difficulty.key()), 1, player.inventoryMenu.getCraftSlots()) == 0) {
            problem = Component.translatable("gui.relicbound.dungeon.no_key", new ItemStack(difficulty.key()).getHoverName());
        }
        if (problem != null) {
            player.displayClientMessage(problem.copy().withStyle(ChatFormatting.RED), true);
            return;
        }
        if (old != null) {
            old.close(dungeons);
        }
        int slot = 0;
        while (manager.isTaken(slot)) {
            slot++;
        }
        DungeonRun run = new DungeonRun(slot, type, difficulty, player.level().getRandom().nextLong(), gate);
        manager.runs.add(run);
        manager.setDirty();
        run.enter(dungeons, player);
        updateGate(player.level().getServer(), gate, true);
        player.level().playSound(null, pos, ModSounds.GATE_OPEN.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    /** Closes the dungeon behind a gate, so that a new one can be opened. */
    public static void giveUp(ServerPlayer player, BlockPos pos) {
        ServerLevel dungeons = player.level().getServer().getLevel(DIMENSION);
        if (dungeons == null || !isGate(player, pos)) {
            return;
        }
        DungeonRun run = get(dungeons).behind(GlobalPos.of(player.level().dimension(), pos));
        if (run != null && run.canBeReplaced(dungeons)) {
            run.close(dungeons);
        } else if (run != null) {
            player.displayClientMessage(Component.translatable("gui.relicbound.dungeon.in_use").withStyle(ChatFormatting.RED), true);
        }
    }

    private boolean isTaken(int slot) {
        return this.runs.stream().anyMatch(run -> run.slot() == slot);
    }

    /** Works on both sides, so the screen can show what the server will say. */
    public static boolean mayOpen(Player player, DungeonType type, DungeonDifficulty difficulty) {
        return player.isCreative() || !ServerConfig.DUNGEON_REQUIREMENTS.get() || type.isUnlocked(Progression.get(player), difficulty);
    }

    // --- Inside ----------------------------------------------------------------------------------------------------

    /** Leaves the dungeon. It stays open for a while, so players can come back. */
    public static void leave(ServerPlayer player) {
        ReturnPoint.sendHome(player);
    }

    public static void claimReward(ServerPlayer player, BlockPos chest) {
        DungeonRun run = at(player.level(), chest);
        if (run != null) {
            run.claimReward(player.level(), player, chest);
        }
    }

    public static void touchBarrier(ServerPlayer player, BlockPos pos) {
        DungeonRun run = at(player.level(), pos);
        if (run != null) {
            run.touchBarrier(player.level(), player, pos);
        }
    }

    public static void openVault(ServerPlayer player, BlockPos pos) {
        DungeonRun run = at(player.level(), pos);
        if (run != null) {
            run.openVault(player.level(), player, pos);
        } else {
            player.level().removeBlock(pos, false);
        }
    }

    /** Returns false outside of dungeons, where puzzle blocks are only decoration. */
    public static boolean touchPuzzle(ServerPlayer player, BlockPos pos) {
        DungeonRun run = at(player.level(), pos);
        if (run != null) {
            run.touchPuzzle(player.level(), player, pos);
        }
        return run != null;
    }

    /** Closes every open dungeon and returns how many there were. For commands. */
    public static int closeAll(MinecraftServer server) {
        ServerLevel dungeons = server.getLevel(DIMENSION);
        if (dungeons == null) {
            return 0;
        }
        List<DungeonRun> open = get(dungeons).runs.stream().filter(run -> !run.isClosed()).toList();
        open.forEach(run -> run.close(dungeons));
        return open.size();
    }

    void tick(ServerLevel level) {
        int emptyTicks = ServerConfig.EMPTY_DUNGEON_MINUTES.get() * 60 * 20;
        for (DungeonRun run : List.copyOf(this.runs)) {
            run.tick(level, emptyTicks);
        }
        if (this.runs.removeIf(DungeonRun::isClosed)) {
            this.setDirty();
        }
    }
}
