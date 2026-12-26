package com.relicbound.village;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** A building that stands, or is being built block by block. */
public final class BuildingSite {
    static final Codec<BuildingSite> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        StringRepresentable.fromEnum(BuildingType::values).fieldOf("type").forGetter(site -> site.type),
        StringRepresentable.fromEnum(Palette::values).fieldOf("palette").forGetter(site -> site.palette),
        BlockPos.CODEC.fieldOf("origin").forGetter(site -> site.origin),
        Rotation.CODEC.fieldOf("rotation").forGetter(site -> site.rotation),
        Codec.INT.fieldOf("placed").forGetter(site -> site.placed)
    ).apply(instance, BuildingSite::new));

    /** Neighbors are not told, so that half a door does not fall off before the other half is there. */
    private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final int MIN_DISTANCE = 12;
    private static final int MAX_DISTANCE = 60;
    private static final int TRIES = 260;
    private static final int GAP = 2;
    private static final int MAX_WAIT = 60;
    private static final int MAX_SLOPE = 2;
    private static final int MAX_ROUGH_SLOPE = 5;
    private static final int MAX_HEIGHT_DIFFERENCE = 14;
    private static final int MAX_TREE_HEIGHT = 24;
    private static final int NOTHING = Integer.MIN_VALUE;

    private final BuildingType type;
    private final Palette palette;
    private final BlockPos origin;
    private final Rotation rotation;
    private int placed;
    private int waited;

    private BuildingSite(BuildingType type, Palette palette, BlockPos origin, Rotation rotation, int placed) {
        this.type = type;
        this.palette = palette;
        this.origin = origin;
        this.rotation = rotation;
        this.placed = placed;
    }

    public BuildingType type() {
        return this.type;
    }

    public BlockPos origin() {
        return this.origin;
    }

    private BuildingPlan plan() {
        return BuildingPlan.of(this.type, this.palette);
    }

    private BlockPos inWorld(BlockPos offset) {
        return this.origin.offset(offset.rotate(this.rotation));
    }

    public BlockPos workplace() {
        return this.inWorld(this.plan().workplace());
    }

    public boolean isFinished() {
        return this.placed >= this.plan().parts().size();
    }

    public float progress() {
        return Math.min(1.0F, (float) this.placed / this.plan().parts().size());
    }

    // --- Finding a place -------------------------------------------------------------------------------------------

    /** Looks for untouched ground around the middle of a village. Returns null if there is none right now. */
    static @Nullable BuildingSite find(ServerLevel level, Settlement settlement, BuildingType type) {
        BuildingSite open = find(level, settlement, type, false);
        return open != null ? open : find(level, settlement, type, true);
    }

    private static @Nullable BuildingSite find(ServerLevel level, Settlement settlement, BuildingType type, boolean rough) {
        RandomSource random = level.getRandom();
        BlockPos center = settlement.center();
        for (int attempt = 0; attempt < TRIES; attempt++) {
            // Tries close places first.
            double distance = MIN_DISTANCE + (MAX_DISTANCE - MIN_DISTANCE) * (double) attempt / TRIES;
            double angle = random.nextDouble() * Math.PI * 2.0;
            int x = center.getX() + (int) (Math.cos(angle) * distance);
            int z = center.getZ() + (int) (Math.sin(angle) * distance);
            BlockPos ground = groundFor(level, x, z, center.getY(), type.halfX(), type.halfZ(), facing(center, x, z), rough);
            if (ground != null && settlement.sites().stream().noneMatch(other -> other.overlaps(ground, type))) {
                return new BuildingSite(type, Palette.at(level, ground), ground, facing(center, x, z), 0);
            }
        }
        return null;
    }

    private boolean overlaps(BlockPos ground, BuildingType other) {
        int size = Math.max(this.type.halfX(), this.type.halfZ()) + Math.max(other.halfX(), other.halfZ()) + GAP;
        return Math.abs(ground.getX() - this.origin.getX()) <= size && Math.abs(ground.getZ() - this.origin.getZ()) <= size;
    }

    /** The front of a building faces positive Z before it is turned. It should look at the middle of the village. */
    private static Rotation facing(BlockPos center, int x, int z) {
        int toX = center.getX() - x;
        int toZ = center.getZ() - z;
        if (Math.abs(toX) > Math.abs(toZ)) {
            return toX > 0 ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90;
        }
        return toZ > 0 ? Rotation.NONE : Rotation.CLOCKWISE_180;
    }

    /**
     * The height to build at if nothing but nature is there, or null.
     *
     * @param rough whether slopes and wild trees are fine
     */
    static @Nullable BlockPos groundFor(ServerLevel level, int x, int z, int near, int halfX, int halfZ, Rotation rotation, boolean rough) {
        boolean turned = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        int sizeX = (turned ? halfZ : halfX) + 1;
        int sizeZ = (turned ? halfX : halfZ) + 1;
        for (int cornerX : new int[] {x - sizeX, x + sizeX}) {
            for (int cornerZ : new int[] {z - sizeZ, z + sizeZ}) {
                if (!level.hasChunk(SectionPos.blockToSectionCoord(cornerX), SectionPos.blockToSectionCoord(cornerZ))) {
                    return null;
                }
            }
        }
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int columnX = x - sizeX; columnX <= x + sizeX; columnX++) {
            for (int columnZ = z - sizeZ; columnZ <= z + sizeZ; columnZ++) {
                int ground = naturalGround(level, columnX, columnZ, rough);
                lowest = Math.min(lowest, ground);
                highest = Math.max(highest, ground);
                if (ground == NOTHING || highest - lowest > (rough ? MAX_ROUGH_SLOPE : MAX_SLOPE)) {
                    return null;
                }
            }
        }
        int floor = highest - lowest > 1 ? highest - 1 : lowest;
        // Whoever lives there must be able to walk in.
        BlockPos front = new BlockPos(0, 0, halfZ + 1).rotate(rotation);
        if (Math.abs(floor - near) > MAX_HEIGHT_DIFFERENCE || Math.abs(naturalGround(level, x + front.getX(), z + front.getZ(), rough) - floor) > 1) {
            return null;
        }
        return new BlockPos(x, floor, z);
    }

    /** Height of the ground, or {@link #NOTHING} if someone built or planted something there. */
    private static int naturalGround(ServerLevel level, int x, int z, boolean rough) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1, z);
        for (int depth = 0; depth < MAX_TREE_HEIGHT; depth++) {
            BlockState state = level.getBlockState(pos);
            if (isNatural(state)) {
                return level.getBlockState(pos.above()).getFluidState().isEmpty() ? pos.getY() : NOTHING;
            }
            boolean harmless = state.isAir() || state.canBeReplaced() && state.getFluidState().isEmpty() || state.is(BlockTags.FLOWERS);
            if (!harmless && !(rough && isWildTree(level, pos, state))) {
                return NOTHING;
            }
            pos.move(Direction.DOWN);
        }
        return NOTHING;
    }

    /** Leaves that grew by themselves, and trunks right next to them. Leaves that players place are different. */
    private static boolean isWildTree(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.is(BlockTags.LEAVES)) {
            return state.hasProperty(LeavesBlock.PERSISTENT) && !state.getValue(LeavesBlock.PERSISTENT);
        }
        if (!state.is(BlockTags.OVERWORLD_NATURAL_LOGS)) {
            return false;
        }
        for (int up = 0; up < MAX_TREE_HEIGHT; up++) {
            BlockPos trunk = pos.above(up);
            for (Direction side : Direction.values()) {
                BlockState next = level.getBlockState(trunk.relative(side));
                if (next.is(BlockTags.LEAVES) && next.hasProperty(LeavesBlock.PERSISTENT) && !next.getValue(LeavesBlock.PERSISTENT)) {
                    return true;
                }
            }
            if (!level.getBlockState(trunk.above()).is(BlockTags.OVERWORLD_NATURAL_LOGS)) {
                return false;
            }
        }
        return false;
    }

    private static boolean isNatural(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.TERRACOTTA)
            || state.is(Blocks.GRAVEL) || state.is(Blocks.SANDSTONE);
    }

    // --- Building --------------------------------------------------------------------------------------------------

    /** Places one block. Anything that players put in the way stays where it is. */
    void placeNext(ServerLevel level) {
        if (this.placed == 0) {
            fellTrees(level, this.origin, Math.max(this.type.halfX(), this.type.halfZ()) + 1);
        }
        while (!this.isFinished()) {
            BuildingPlan.Part part = this.plan().parts().get(this.placed);
            BlockPos pos = this.inWorld(part.offset());
            if (!level.isLoaded(pos)) {
                return;
            }
            BlockState wanted = part.state().rotate(level, pos, this.rotation);
            BlockState old = level.getBlockState(pos);
            if (old == wanted || !(old.isAir() || old.canBeReplaced() || isNatural(old) || old.is(BlockTags.FLOWERS))) {
                this.placed++;
                continue;
            }
            if (!hasRoom(level, pos, wanted) && this.waited++ < MAX_WAIT) {
                return;
            }
            this.placed++;
            this.waited = 0;
            if (part.offset().getY() == 0) {
                this.fillBelow(level, pos.below());
            }
            level.setBlock(pos, wanted, QUIET);
            if (!wanted.isAir()) {
                SoundType sound = wanted.getSoundType();
                level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS, 0.7F, sound.getPitch() * 0.9F);
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, wanted), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.05);
                break;
            }
        }
        if (this.isFinished()) {
            this.connect(level);
        }
    }

    /** Nobody should get walled in, so building pauses for a moment while someone stands in the way. */
    private static boolean hasRoom(ServerLevel level, BlockPos pos, BlockState state) {
        return state.isAir() || level.isUnobstructed(state, pos, CollisionContext.empty());
    }

    /** Only wild trees that stand in the way. The rest of their leaves decays. */
    static void fellTrees(ServerLevel level, BlockPos ground, int size) {
        List<BlockPos> wood = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(ground.offset(-size, 0, -size), ground.offset(size, MAX_TREE_HEIGHT, size))) {
            if (level.isLoaded(pos) && isWildTree(level, pos, level.getBlockState(pos))) {
                wood.add(pos.immutable());
            }
        }
        wood.forEach(pos -> level.destroyBlock(pos, false));
    }

    /** Closes the gap where the ground is lower. */
    private void fillBelow(ServerLevel level, BlockPos top) {
        BlockPos pos = top;
        for (int depth = 0; depth < MAX_ROUGH_SLOPE && (level.getBlockState(pos).isAir() || level.getBlockState(pos).canBeReplaced()); depth++) {
            level.setBlock(pos, this.palette.foundation.defaultBlockState(), QUIET);
            pos = pos.below();
        }
    }

    /** Joins fences and window panes with their neighbors. */
    private void connect(ServerLevel level) {
        for (BuildingPlan.Part part : this.plan().parts()) {
            BlockPos pos = this.inWorld(part.offset());
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() == part.state().getBlock() && !state.isAir()) {
                BlockState joined = Block.updateFromNeighbourShapes(state, level, pos);
                if (joined != state && !joined.isAir()) {
                    level.setBlock(pos, joined, QUIET);
                }
            }
        }
    }

    /** Finishes at once. For commands. */
    void finish(ServerLevel level) {
        while (!this.isFinished()) {
            int before = this.placed;
            this.placeNext(level);
            if (this.placed == before && this.waited == 0) {
                // The rest is not loaded.
                return;
            }
        }
    }
}
