package com.relicbound.dungeon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.Relicbound;
import com.relicbound.block.GlyphStoneBlock;
import com.relicbound.block.ModBlocks;
import com.relicbound.block.RuneBarrierBlock;
import com.relicbound.block.VaultDoorBlock;
import com.relicbound.dungeon.DungeonLayout.Gate;
import com.relicbound.dungeon.DungeonLayout.Link;
import com.relicbound.loot.GearRoller;
import com.relicbound.mastery.MasteryEvents;
import com.relicbound.network.DungeonStatusPacket;
import com.relicbound.network.ModNetwork;
import com.relicbound.primordial.trial.Trials;
import com.relicbound.progression.Progression;
import com.relicbound.quest.Quests;
import com.relicbound.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** One open dungeon: where it is, how far its players got, and everything that happens inside. */
public final class DungeonRun {
    enum State {
        BUILDING,
        OPEN,
        WON,
        CLOSED
    }

    /** Dungeons lie next to each other in their dimension, far enough apart that nobody can see the next one. */
    private static final int SLOT_DISTANCE = 1024;
    private static final int CHUNKS = Math.ceilDiv(DungeonLayout.SIZE, 16);
    private static final int CHUNKS_PER_TICK = 6;
    private static final int WON_CLOSE_TICKS = 20 * 60;

    private static final int FINISHED_CLOSE_TICKS = 40;

    private static final double ROOM_XP = 30.0;
    private static final double PUZZLE_XP = 45.0;
    private static final double SECRET_XP = 40.0;

    static final Codec<DungeonRun> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.INT.fieldOf("slot").forGetter(run -> run.slot),
        DungeonType.CODEC.fieldOf("type").forGetter(run -> run.type),
        DungeonDifficulty.CODEC.fieldOf("difficulty").forGetter(run -> run.difficulty),
        Codec.LONG.fieldOf("seed").forGetter(run -> run.seed),
        GlobalPos.CODEC.fieldOf("gate").forGetter(run -> run.gate),
        Codec.INT.fieldOf("lives").forGetter(run -> run.lives),
        Codec.BOOL.fieldOf("won").forGetter(run -> run.state == State.WON),
        Codec.INT.listOf().fieldOf("done").forGetter(run -> List.copyOf(run.done)),
        UUIDUtil.CODEC.listOf().fieldOf("winners").forGetter(run -> List.copyOf(run.winners)),
        UUIDUtil.CODEC.listOf().fieldOf("rewarded").forGetter(run -> List.copyOf(run.rewarded)),
        Codec.INT.fieldOf("layout_version").forGetter(run -> run.state == State.BUILDING ? 0 : DungeonLayout.VERSION)
    ).apply(instance, DungeonRun::load));

    private final int slot;
    private final DungeonType type;
    private final DungeonDifficulty difficulty;
    private final long seed;
    private final GlobalPos gate;
    private final DungeonLayout layout;
    private int lives;
    private State state;
    /** Rooms that are finished: fights won, puzzles solved, secrets found. */
    private final Set<Integer> done = new HashSet<>();
    private final Set<UUID> winners = new HashSet<>();
    private final Set<UUID> rewarded = new HashSet<>();

    // Everything below is only needed while the server runs.
    private @Nullable DungeonCanvas canvas;
    private int chunksBuilt;
    private final Set<UUID> waiting = new HashSet<>();
    private final Map<Integer, RoomFight> fights = new HashMap<>();
    private final Map<Integer, EchoPuzzle> echoes = new HashMap<>();
    private final Map<UUID, DungeonStatus> sent = new HashMap<>();
    private int ticks;
    private int emptyTicks;

    DungeonRun(int slot, DungeonType type, DungeonDifficulty difficulty, long seed, GlobalPos gate) {
        this(slot, type, difficulty, seed, gate, difficulty.lives(), State.BUILDING);
        this.canvas = DungeonArchitect.draw(this.layout, type, difficulty, seed);
    }

    private DungeonRun(int slot, DungeonType type, DungeonDifficulty difficulty, long seed, GlobalPos gate, int lives, State state) {
        this.slot = slot;
        this.type = type;
        this.difficulty = difficulty;
        this.seed = seed;
        this.gate = gate;
        this.lives = lives;
        this.state = state;
        this.layout = DungeonLayout.create(seed, difficulty);
    }

    private static DungeonRun load(int slot, DungeonType type, DungeonDifficulty difficulty, long seed, GlobalPos gate, int lives, boolean won,
                                   List<Integer> done, List<UUID> winners, List<UUID> rewarded, int layoutVersion) {
        // A half-built dungeon or one with an old map can not be finished.
        State state = layoutVersion != DungeonLayout.VERSION ? State.CLOSED : won ? State.WON : State.OPEN;
        DungeonRun run = new DungeonRun(slot, type, difficulty, seed, gate, lives, state);
        run.done.addAll(done);
        run.winners.addAll(winners);
        run.rewarded.addAll(rewarded);
        return run;
    }

    // --- Facts -----------------------------------------------------------------------------------------------------

    int slot() {
        return this.slot;
    }

    public DungeonType type() {
        return this.type;
    }

    public DungeonDifficulty difficulty() {
        return this.difficulty;
    }

    public DungeonLayout layout() {
        return this.layout;
    }

    public GlobalPos gate() {
        return this.gate;
    }

    public int lives() {
        return this.lives;
    }

    boolean isClosed() {
        return this.state == State.CLOSED;
    }

    public boolean isOpen() {
        return this.state == State.OPEN || this.state == State.WON;
    }

    /** Whether nobody would lose anything but the progress inside. */
    boolean canBeReplaced(ServerLevel level) {
        return this.isOpen() && this.players(level).isEmpty();
    }

    /** Whether the dungeon is won and everyone took their reward. */
    private boolean isFinished() {
        return this.state == State.WON && this.rewarded.containsAll(this.winners);
    }

    /** The corner that all positions on the map count from. */
    public BlockPos origin() {
        return new BlockPos(this.slot * SLOT_DISTANCE, 0, 0);
    }

    AABB bounds() {
        int x = this.slot * SLOT_DISTANCE;
        return new AABB(x - 32, Double.NEGATIVE_INFINITY, -32, x + DungeonLayout.SIZE + 32, Double.POSITIVE_INFINITY, DungeonLayout.SIZE + 32);
    }

    public List<ServerPlayer> players(ServerLevel level) {
        AABB bounds = this.bounds();
        return level.getPlayers(player -> bounds.contains(player.position()));
    }

    private @Nullable DungeonRoom roomAt(BlockPos pos) {
        Vec3 point = Vec3.atCenterOf(pos.subtract(this.origin()));
        return this.layout.rooms().stream().filter(room -> room.interior().inflate(2.0, 1.0, 2.0).contains(point)).findFirst().orElse(null);
    }

    private int brokenSeals() {
        return (int) this.layout.rooms().stream().filter(room -> room.type().hasSeal() && this.done.contains(room.index())).count();
    }

    DungeonStatus status() {
        DungeonStatus.Goal goal;
        if (this.state == State.WON) {
            goal = DungeonStatus.Goal.TAKE_REWARD;
        } else if (this.fights.containsKey(this.layout.boss().index())) {
            goal = DungeonStatus.Goal.DEFEAT_BOSS;
        } else if (!this.fights.isEmpty()) {
            goal = DungeonStatus.Goal.FIGHT;
        } else {
            goal = this.brokenSeals() >= this.layout.seals() ? DungeonStatus.Goal.ENTER_BOSS_ROOM : DungeonStatus.Goal.BREAK_SEALS;
        }
        return new DungeonStatus(this.type, this.difficulty, this.lives, this.brokenSeals(), this.layout.seals(), goal);
    }

    // --- Coming and going ------------------------------------------------------------------------------------------

    /** Brings a player in, or as soon as the dungeon is built. */
    void enter(ServerLevel level, ServerPlayer player) {
        if (this.state == State.BUILDING) {
            this.waiting.add(player.getUUID());
            player.displayClientMessage(Component.translatable("gui.relicbound.dungeon.building"), true);
            return;
        }
        ReturnPoint.save(player);
        this.toEntrance(level, player);
        player.displayClientMessage(this.type.displayName(), true);
    }

    private void toEntrance(ServerLevel level, ServerPlayer player) {
        DungeonRoom entrance = this.layout.entrance();
        Direction back = DungeonArchitect.sideWithoutDoor(this.layout, entrance);
        Vec3 position = Vec3.atBottomCenterOf(entrance.toward(back, 2, 0, 1).offset(this.origin()));
        player.stopRiding();
        player.resetFallDistance();
        player.teleport(new TeleportTransition(level, position, Vec3.ZERO, back.getOpposite().toYRot(), 0.0F, TeleportTransition.DO_NOTHING));
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS, 0.8F, 0.8F);
    }

    /**
     * Called instead of a player's death. The player starts over at the entrance and the group loses a life. With none left,
     * the dungeon is lost and everyone is thrown out. Nobody loses items either way.
     */
    void onPlayerFell(ServerLevel level, ServerPlayer player) {
        this.lives--;
        DungeonManager.get(level).setDirty();
        player.setHealth(player.getMaxHealth());
        player.removeAllEffects();
        player.clearFire();
        player.setDeltaMovement(Vec3.ZERO);
        if (this.lives > 0) {
            this.toEntrance(level, player);
            player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 4));
            for (ServerPlayer member : this.players(level)) {
                member.sendSystemMessage(Component.translatable("gui.relicbound.dungeon.fell", player.getDisplayName(), this.lives));
            }
            return;
        }
        for (ServerPlayer member : this.players(level)) {
            member.sendSystemMessage(Component.translatable("gui.relicbound.dungeon.lost", this.type.displayName()));
        }
        this.close(level);
    }

    /** Sends everyone home and gives the place free for another dungeon. */
    void close(ServerLevel level) {
        this.state = State.CLOSED;
        this.fights.values().forEach(fight -> fight.removeMobs(level));
        this.fights.clear();
        this.players(level).forEach(ReturnPoint::sendHome);
        this.removeEntities(level);
        DungeonManager.get(level).setDirty();
        DungeonManager.updateGate(level.getServer(), this.gate, false);
    }

    private void removeEntities(ServerLevel level) {
        List<Entity> leftovers = new ArrayList<>(level.getEntities((Entity) null, this.bounds().setMinY(-64.0).setMaxY(320.0), entity -> !(entity instanceof Player)));
        leftovers.forEach(Entity::discard);
    }

    // --- Every tick ------------------------------------------------------------------------------------------------

    void tick(ServerLevel level, int emptyTicksAllowed) {
        if (this.state == State.BUILDING) {
            this.build(level);
            return;
        }
        if (this.ticks++ == 0) {
            // After a restart, no fight is going on anymore, but its doors may still be closed.
            this.layout.rooms().stream().filter(room -> room.type().isFight()).forEach(room -> this.setBars(level, room, false));
        }
        List<ServerPlayer> players = this.players(level);
        this.emptyTicks = players.isEmpty() ? this.emptyTicks + 1 : 0;
        if (this.emptyTicks > (this.isFinished() ? FINISHED_CLOSE_TICKS : this.state == State.WON ? Math.min(WON_CLOSE_TICKS, emptyTicksAllowed) : emptyTicksAllowed)) {
            this.close(level);
            return;
        }
        List.copyOf(this.fights.entrySet()).forEach(entry -> this.tickFight(level, this.layout.rooms().get(entry.getKey()), entry.getValue()));
        this.echoes.values().forEach(echo -> echo.tick(level, players));
        if (this.ticks % 5 == 0) {
            for (ServerPlayer player : players) {
                this.onPlayerPosition(level, player);
            }
            this.sendStatus(players);
        }
    }

    private void build(ServerLevel level) {
        if (this.chunksBuilt == 0) {
            this.removeEntities(level);
        }
        for (int step = 0; step < CHUNKS_PER_TICK && this.chunksBuilt < CHUNKS * CHUNKS; step++, this.chunksBuilt++) {
            this.canvas.place(level, this.origin(), this.chunksBuilt % CHUNKS, this.chunksBuilt / CHUNKS, this.seed);
        }
        if (this.chunksBuilt == CHUNKS * CHUNKS) {
            this.canvas = null;
            this.state = State.OPEN;
            DungeonManager.get(level).setDirty();
            for (UUID id : this.waiting) {
                ServerPlayer player = level.getServer().getPlayerList().getPlayer(id);
                // Whoever walked off in the meantime can still come in through the gate.
                if (player != null && player.isAlive() && DungeonManager.isNear(player, this.gate)) {
                    this.enter(level, player);
                }
            }
            this.waiting.clear();
        }
    }

    private void sendStatus(List<ServerPlayer> players) {
        DungeonStatus status = this.status();
        this.sent.keySet().removeIf(id -> players.stream().noneMatch(player -> player.getUUID().equals(id)));
        for (ServerPlayer player : players) {
            if (!status.equals(this.sent.put(player.getUUID(), status))) {
                ModNetwork.sendToPlayer(player, new DungeonStatusPacket(status));
            }
        }
    }

    /** Makes sure the player gets the status again, after joining for example. */
    void forget(Player player) {
        this.sent.remove(player.getUUID());
    }

    private void onPlayerPosition(ServerLevel level, ServerPlayer player) {
        if (player.isSpectator() || !player.isAlive()) {
            return;
        }
        Vec3 position = player.position().subtract(Vec3.atLowerCornerOf(this.origin()));
        for (DungeonRoom room : this.layout.rooms()) {
            // One block away from the walls, so that nobody ends up inside a closing door.
            if (this.done.contains(room.index()) || !room.interior().inflate(-1.2, 0.5, -1.2).contains(position)) {
                continue;
            }
            if (room.type().isFight()) {
                if (!this.fights.containsKey(room.index()) && !player.isCreative() && level.getDifficulty() != Difficulty.PEACEFUL) {
                    this.startFight(level, room);
                }
            } else if (room.type() == DungeonRoom.Type.SECRET) {
                this.finish(level, room, SECRET_XP);
                Progression.award(player, "progression/secret_room");
                player.displayClientMessage(Component.translatable("gui.relicbound.dungeon.secret"), true);
            } else if (room.type() == DungeonRoom.Type.PUZZLE) {
                Puzzle puzzle = Puzzle.of(this.seed, room);
                player.displayClientMessage(puzzle.hint(), true);
                if (puzzle == Puzzle.ECHO) {
                    this.echoes.computeIfAbsent(room.index(), index -> new EchoPuzzle(this, room, 3 + this.difficulty.ordinal(), level.getRandom()));
                }
            }
        }
    }

    private void finish(ServerLevel level, DungeonRoom room, double xp) {
        this.done.add(room.index());
        DungeonManager.get(level).setDirty();
        this.players(level).forEach(player -> Progression.addXp(player, xp * (1.0 + 0.5 * this.difficulty.ordinal())));
    }

    // --- Fights ----------------------------------------------------------------------------------------------------

    private void startFight(ServerLevel level, DungeonRoom room) {
        this.fights.put(room.index(), new RoomFight(this, room));
        this.setBars(level, room, true);
        this.sound(level, room.center(), SoundEvents.IRON_DOOR_CLOSE, 1.0F, 0.6F);
    }

    private void tickFight(ServerLevel level, DungeonRoom room, RoomFight fight) {
        RoomFight.Outcome outcome = fight.tick(level);
        if (outcome == RoomFight.Outcome.GOING_ON) {
            return;
        }
        this.fights.remove(room.index());
        this.setBars(level, room, false);
        if (outcome == RoomFight.Outcome.ABANDONED) {
            return;
        }
        if (room.type() == DungeonRoom.Type.BOSS) {
            this.win(level, room);
            return;
        }
        this.finish(level, room, ROOM_XP);
        this.sound(level, room.center(), ModSounds.SEAL_BROKEN.get(), 1.0F, 1.0F);
        if (this.brokenSeals() == this.layout.seals()) {
            this.openBossDoor(level);
        }
    }

    /** Closes or opens all doors of a room. Secrets and vaults behind them stay as they are. */
    private void setBars(ServerLevel level, DungeonRoom room, boolean closed) {
        BlockState bars = ModBlocks.RUNE_BARRIER.get().defaultBlockState();
        for (Link link : this.layout.linksOf(room)) {
            for (BlockPos relative : this.layout.doorway(link, room)) {
                BlockPos pos = relative.offset(this.origin());
                BlockState state = level.getBlockState(pos);
                if (closed && state.isAir()) {
                    level.setBlockAndUpdate(pos, bars);
                } else if (!closed && state == bars) {
                    level.removeBlock(pos, false);
                }
            }
        }
    }

    private void openBossDoor(ServerLevel level) {
        for (Link link : this.layout.links()) {
            if (link.gate() == Gate.SEALED) {
                List<BlockPos> doorway = this.layout.doorway(link, this.layout.boss());
                doorway.forEach(pos -> this.dissolve(level, pos.offset(this.origin())));
                this.sound(level, doorway.getFirst(), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), 2.0F, 0.6F);
            }
        }
        this.players(level).forEach(player -> player.sendSystemMessage(Component.translatable("gui.relicbound.dungeon.boss_door")));
    }

    private void dissolve(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.05);
        level.removeBlock(pos, false);
    }

    private void win(ServerLevel level, DungeonRoom room) {
        this.state = State.WON;
        this.finish(level, room, 0.0);
        Direction side = DungeonArchitect.sideWithoutDoor(this.layout, room);
        BlockState chest = ModBlocks.SPOILS_CHEST.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, side.getOpposite());
        level.setBlockAndUpdate(room.center().above().offset(this.origin()), chest);
        DungeonArchitect.buildExit(room, side).forEach(pos -> level.setBlockAndUpdate(pos.offset(this.origin()), ModBlocks.RIFT.get().defaultBlockState()));
        this.sound(level, room.center(), ModSounds.DUNGEON_WON.get(), 2.0F, 1.0F);
        for (ServerPlayer player : this.players(level)) {
            this.winners.add(player.getUUID());
            Progression.addXp(player, this.difficulty.completionXp());
            Progression.addDungeonClear(player, this.type.recordName(this.difficulty));
            MasteryEvents.onDungeonCleared(player);
            Quests.onDungeonCleared(player, this.type.getSerializedName());
            Progression.award(player, "progression/first_dungeon");
            Progression.award(player, "progression/" + this.type.getSerializedName());
            if (this.difficulty == DungeonDifficulty.NIGHTMARE) {
                Progression.award(player, "progression/nightmare");
                if (this.type == DungeonType.EMBER_FOUNDRY) {
                    Trials.onNightmareFoundry(player);
                }
            }
            player.sendSystemMessage(Component.translatable("gui.relicbound.dungeon.won", this.type.displayName(), this.difficulty.displayName()));
        }
    }

    // --- Touching things -------------------------------------------------------------------------------------------

    /** Everyone who was there for the win gets their own reward, once. */
    void claimReward(ServerLevel level, ServerPlayer player, BlockPos chest) {
        if (this.state != State.WON || !this.winners.contains(player.getUUID()) || !this.rewarded.add(player.getUUID())) {
            player.displayClientMessage(Component.translatable("gui.relicbound.dungeon.no_reward"), true);
            return;
        }
        DungeonManager.get(level).setDirty();
        LootParams context = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(chest))
            .withParameter(LootContextParams.THIS_ENTITY, player).withLuck(GearRoller.luck(player)).create(LootContextParamSets.CHEST);
        for (String table : List.of(this.type.getSerializedName(), this.difficulty.getSerializedName())) {
            ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE,
                Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "dungeon/reward/" + table));
            level.getServer().reloadableRegistries().getLootTable(key).getRandomItems(context, stack -> player.getInventory().placeItemBackInInventory(stack));
        }
        level.playSound(null, chest, ModSounds.SPOILS_CLAIMED.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, chest.getX() + 0.5, chest.getY() + 1.0, chest.getZ() + 0.5, 60, 0.3, 0.3, 0.3, 0.4);
    }

    /** Tells what a barrier waits for. From outside, players can go through it to join a fight. */
    void touchBarrier(ServerLevel level, ServerPlayer player, BlockPos pos) {
        if (level.getBlockState(pos).getValue(RuneBarrierBlock.SEALED)) {
            player.displayClientMessage(Component.translatable("gui.relicbound.dungeon.sealed", this.layout.seals() - this.brokenSeals()), true);
            return;
        }
        BlockPos relative = pos.subtract(this.origin());
        for (Map.Entry<Integer, RoomFight> entry : this.fights.entrySet()) {
            DungeonRoom room = this.layout.rooms().get(entry.getKey());
            for (Link link : this.layout.linksOf(room)) {
                if (this.layout.doorway(link, room).contains(relative) && !entry.getValue().fighters(level).contains(player)) {
                    Direction inward = link.to() == room.index() ? link.side() : link.side().getOpposite();
                    BlockPos inside = new BlockPos(relative.getX(), DungeonLayout.FLOOR + 1, relative.getZ()).relative(inward, 2).offset(this.origin());
                    player.teleportTo(inside.getX() + 0.5, inside.getY(), inside.getZ() + 0.5);
                    level.playSound(null, inside, SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS, 0.7F, 1.2F);
                    return;
                }
            }
        }
    }

    void openVault(ServerLevel level, ServerPlayer player, BlockPos pos) {
        DungeonRoom vault = this.roomAt(pos);
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-2, -DungeonLayout.DOOR_HEIGHT, -2), pos.offset(2, DungeonLayout.DOOR_HEIGHT, 2))) {
            if (level.getBlockState(near).getBlock() instanceof VaultDoorBlock) {
                this.dissolve(level, near.immutable());
            }
        }
        if (vault != null) {
            this.finish(level, vault, ROOM_XP);
        }
        Progression.award(player, "progression/vault");
        level.playSound(null, pos, ModSounds.VAULT_OPEN.get(), SoundSource.BLOCKS, 1.2F, 1.0F);
    }

    /** A puzzle part was touched. */
    void touchPuzzle(ServerLevel level, ServerPlayer player, BlockPos pos) {
        DungeonRoom room = this.roomAt(pos);
        if (room == null || room.type() != DungeonRoom.Type.PUZZLE || this.done.contains(room.index())) {
            return;
        }
        Puzzle puzzle = Puzzle.of(this.seed, room);
        int part = puzzle.parts(room).indexOf(pos.subtract(this.origin()));
        if (part < 0) {
            return;
        }
        boolean solved;
        if (puzzle == Puzzle.ECHO) {
            EchoPuzzle echo = this.echoes.get(room.index());
            solved = echo != null && echo.touch(level, player, part);
        } else {
            if (puzzle == Puzzle.LIGHTS) {
                List<BlockPos> parts = puzzle.parts(room);
                for (int other = 0; other < parts.size(); other++) {
                    if (Puzzle.areNeighbors(part, other)) {
                        BlockPos tile = parts.get(other).offset(this.origin());
                        level.setBlockAndUpdate(tile, Puzzle.tile(!Puzzle.isLit(level.getBlockState(tile))));
                    }
                }
            } else {
                level.setBlockAndUpdate(pos, level.getBlockState(pos).cycle(GlyphStoneBlock.GLYPH));
            }
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 0.8F + level.getRandom().nextFloat() * 0.4F);
            solved = puzzle.isSolved(level, this.origin(), room);
        }
        if (solved) {
            this.echoes.remove(room.index());
            if (puzzle == Puzzle.ECHO) {
                puzzle.parts(room).forEach(tile -> level.setBlockAndUpdate(tile.offset(this.origin()), Puzzle.tile(true)));
            }
            DungeonArchitect.puzzleBars(room, DungeonArchitect.sideWithoutDoor(this.layout, room)).forEach(bar -> this.dissolve(level, bar.offset(this.origin())));
            this.finish(level, room, PUZZLE_XP);
            this.sound(level, room.center(), ModSounds.SEAL_BROKEN.get(), 1.0F, 1.3F);
            player.displayClientMessage(Component.translatable("gui.relicbound.puzzle.solved"), true);
        }
    }

    private void sound(ServerLevel level, BlockPos relative, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, relative.offset(this.origin()), sound, SoundSource.BLOCKS, volume, pitch);
    }
}
