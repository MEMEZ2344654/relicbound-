package com.relicbound.realm;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.block.ModBlocks;
import com.relicbound.block.RiftPortalBlock;
import com.relicbound.dungeon.DungeonManager;
import com.relicbound.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Knows which rift portals belong together, and finds or builds the other end when someone steps into one. */
public final class RiftTravel extends SavedData {
    private record Link(GlobalPos from, GlobalPos to) {
        static final Codec<Link> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            GlobalPos.CODEC.fieldOf("from").forGetter(Link::from),
            GlobalPos.CODEC.fieldOf("to").forGetter(Link::to)
        ).apply(instance, Link::new));
    }

    private static final Codec<RiftTravel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Link.CODEC.listOf().fieldOf("links").forGetter(
            travel -> travel.links.entrySet().stream().map(entry -> new Link(entry.getKey(), entry.getValue())).toList())
    ).apply(instance, RiftTravel::new));
    private static final SavedDataType<RiftTravel> TYPE =
        new SavedDataType<>("relicbound_rifts", () -> new RiftTravel(List.of()), CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    /** How far from the wanted spot the ground is searched, in blocks. */
    private static final int SEARCH = 48;
    private static final int SEARCH_STEP = 6;
    private static final int MIN_GROUND = 24;

    /** The lowest corner of each portal's opening, with that of the portal on the other side. */
    private final Map<GlobalPos, GlobalPos> links = new HashMap<>();

    private RiftTravel(List<Link> saved) {
        saved.forEach(link -> this.links.put(link.from, link.to));
    }

    private static RiftTravel get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    /** Whether portals can be opened here. In a realm, its own sigil opens a way home. */
    public static boolean allowsPortals(Level level) {
        return !DungeonManager.isDungeon(level);
    }

    /** Where a portal leads, or null if the traveler has to stay. */
    public static @Nullable TeleportTransition destination(ServerLevel from, Entity traveler, BlockPos portal, Realm realm, Direction.Axis axis) {
        RiftFrame frame = RiftFrame.around(from, portal, axis);
        if (frame == null) {
            return null;
        }
        boolean goingHome = from.dimension() == realm.dimension();
        if (!goingHome && traveler instanceof ServerPlayer player) {
            Component obstacle = realm.obstacle(player);
            if (obstacle != null) {
                player.displayClientMessage(obstacle.copy().withStyle(ChatFormatting.RED), true);
                return null;
            }
        }
        RiftTravel travel = get(from.getServer());
        GlobalPos start = GlobalPos.of(from.dimension(), frame.corner());
        GlobalPos end = travel.links.get(start);
        ServerLevel to = from.getServer().getLevel(end != null ? end.dimension() : goingHome ? Level.OVERWORLD : realm.dimension());
        if (to == null) {
            return null;
        }
        Vec3 exit;
        if (end != null && to.getBlockState(end.pos()).getBlock() instanceof RiftPortalBlock) {
            RiftFrame other = RiftFrame.around(to, end.pos(), to.getBlockState(end.pos()).getValue(RiftPortalBlock.AXIS));
            exit = other == null ? Vec3.atBottomCenterOf(end.pos()) : other.exit();
        } else if (end != null && goingHome) {
            // Someone took the portal down. Whatever stands there now is left alone.
            exit = safeSpot(to, end.pos());
        } else {
            RiftFrame other = RiftFrame.build(to, site(to, frame.corner(), goingHome ? 100 : realm.usualHeight()), frame.axis(), realm, floor(realm));
            GlobalPos built = GlobalPos.of(to.dimension(), other.corner());
            travel.links.put(start, built);
            travel.links.put(built, start);
            travel.setDirty();
            exit = other.exit();
        }
        return new TeleportTransition(to, exit, Vec3.ZERO, traveler.getYRot(), traveler.getXRot(), Set.of(),
            TeleportTransition.PLACE_PORTAL_TICKET.then(arrived -> arrived.level().playSound(null, arrived.blockPosition(), ModSounds.RIFT_TRAVEL.get(), SoundSource.BLOCKS, 1.0F, 1.0F)));
    }

    /** Portals in mid-air stand on bricks of their realm. */
    private static BlockState floor(Realm realm) {
        return switch (realm) {
            case GLOAMWILD -> ModBlocks.GLOAMSTONE_BRICKS.get().defaultBlockState();
            case SKYREACH -> ModBlocks.SKYSTONE_BRICKS.get().defaultBlockState();
            case UMBRAL_EXPANSE -> ModBlocks.UMBRAL_BRICKS.get().defaultBlockState();
        };
    }

    /** The nearest dry ground, or a spot in the air if there is none. */
    private static BlockPos site(ServerLevel level, BlockPos wanted, int usualHeight) {
        BlockPos best = null;
        for (int ring = 0; ring <= SEARCH && best == null; ring += SEARCH_STEP) {
            for (int x = -ring; x <= ring && best == null; x += SEARCH_STEP) {
                for (int z = -ring; z <= ring && best == null; z += SEARCH_STEP) {
                    if (Math.max(Math.abs(x), Math.abs(z)) == ring) {
                        best = ground(level, wanted.getX() + x, wanted.getZ() + z);
                    }
                }
            }
        }
        return best != null ? best : new BlockPos(wanted.getX(), usualHeight, wanted.getZ());
    }

    /** The first free height above the ground. Trees and giant mushrooms do not count as ground. */
    private static int groundHeight(ServerLevel level, int x, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z);
        while (pos.getY() > level.getMinY() && isGrown(level, pos)) {
            pos.move(Direction.DOWN);
        }
        return pos.getY() + 1;
    }

    private static boolean isGrown(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES) || state.is(ModBlocks.GLOAMCAP_BLOCK.get()) || state.is(ModBlocks.CLOUD.get())
            || state.getFluidState().isEmpty() && state.getCollisionShape(level, pos).isEmpty();
    }

    private static @Nullable BlockPos ground(ServerLevel level, int x, int z) {
        level.getChunk(x >> 4, z >> 4);
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int corner = 0; corner < 5; corner++) {
            int atX = x + (corner == 4 ? 0 : corner % 2 * 4 - 2);
            int atZ = z + (corner == 4 ? 0 : corner / 2 * 4 - 2);
            int height = groundHeight(level, atX, atZ);
            lowest = Math.min(lowest, height);
            highest = Math.max(highest, height);
        }
        BlockPos pos = new BlockPos(x, groundHeight(level, x, z), z);
        boolean fits = highest - lowest <= 3 && lowest > level.getMinY() + MIN_GROUND && highest < level.getMaxY() - 10
            && level.getWorldBorder().isWithinBounds(pos) && level.getFluidState(pos.below()).isEmpty();
        return fits ? pos : null;
    }

    /** Free space near a spot where a portal once stood. */
    private static Vec3 safeSpot(ServerLevel level, BlockPos pos) {
        for (BlockPos near : BlockPos.withinManhattan(pos, 4, 4, 4)) {
            if (level.getBlockState(near.below()).isFaceSturdy(level, near.below(), Direction.UP)
                && level.getBlockState(near).getCollisionShape(level, near).isEmpty() && level.getBlockState(near.above()).getCollisionShape(level, near.above()).isEmpty()
                && level.getFluidState(near).isEmpty()) {
                return Vec3.atBottomCenterOf(near);
            }
        }
        int height = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
        return new Vec3(pos.getX() + 0.5, Mth.clamp(height, level.getMinY() + 1, level.getMaxY()), pos.getZ() + 0.5);
    }

    /** Takes a player to a realm without a portal. For commands. */
    public static void visit(ServerPlayer player, Realm realm) {
        ServerLevel to = player.level().getServer().getLevel(realm.dimension());
        if (to != null) {
            BlockPos wanted = player.blockPosition();
            BlockPos site = site(to, wanted, realm.usualHeight());
            RiftFrame frame = RiftFrame.near(to, site.below());
            if (frame == null) {
                frame = RiftFrame.build(to, site, Direction.Axis.X, realm, floor(realm));
            }
            player.teleport(new TeleportTransition(to, frame.exit(), Vec3.ZERO, player.getYRot(), player.getXRot(), TeleportTransition.PLACE_PORTAL_TICKET));
        }
    }
}
