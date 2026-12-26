package com.relicbound.realm.feature;

import com.relicbound.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** A giant glowing mushroom with a slightly bent stem. Large ones grow small ones at their side. */
public final class GloamcapFeature extends Feature<NoneFeatureConfiguration> {
    public GloamcapFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos root = context.origin();
        RandomSource random = context.random();
        if (!level.getBlockState(root.below()).is(ModBlocks.GLOAM_TURF.get())) {
            return false;
        }
        int height = random.nextInt(5) == 0 ? 15 + random.nextInt(7) : 6 + random.nextInt(6);
        for (int y = 0; y <= height + 1; y++) {
            if (!this.isFree(level, root.above(y))) {
                return false;
            }
        }
        this.grow(level, root, random, height);
        return true;
    }

    private void grow(WorldGenLevel level, BlockPos root, RandomSource random, int height) {
        boolean large = height > 12;
        Direction bend = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int bendAt = height * 2 / 3;
        BlockState stem = ModBlocks.GLOAMCAP_STEM.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = root.mutable();
        for (int y = 0; y < height; y++) {
            if (y == bendAt) {
                this.put(level, pos, stem.setValue(RotatedPillarBlock.AXIS, bend.getAxis()));
                pos.move(bend);
            }
            this.put(level, pos, stem);
            if (large) {
                this.put(level, pos.east(), stem);
                this.put(level, pos.south(), stem);
                this.put(level, pos.east().south(), stem);
            }
            pos.move(Direction.UP);
        }
        if (large) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockPos foot = root.relative(side, side == Direction.EAST || side == Direction.SOUTH ? 2 : 1);
                this.put(level, foot, stem);
                this.put(level, foot.below(), stem);
            }
        }
        this.cap(level, pos.immutable(), random, large ? 6 + random.nextInt(2) : 2 + height / 5 + random.nextInt(2), large);
    }

    /** A dome that hangs down at its edge. */
    private void cap(WorldGenLevel level, BlockPos top, RandomSource random, int radius, boolean large) {
        double center = large ? 0.5 : 0.0;
        int depth = Math.max(2, radius * 2 / 3);
        BlockState cap = ModBlocks.GLOAMCAP_BLOCK.get().defaultBlockState();
        for (int x = -radius; x <= radius + 1; x++) {
            for (int z = -radius; z <= radius + 1; z++) {
                double distance = Math.sqrt(Mth.square(x - center) + Mth.square(z - center));
                if (distance > radius + 0.3) {
                    continue;
                }
                int drop = (int) Math.round(depth * (1.0 - Math.sqrt(Math.max(0.0, 1.0 - Mth.square(distance / (radius + 0.6))))));
                int hang = distance > radius - 1.2 ? 1 + random.nextInt(2) : distance > radius - 2.2 ? 1 : 0;
                for (int down = drop; down <= drop + hang; down++) {
                    this.put(level, top.offset(x, 1 - down, z), cap);
                }
            }
        }
    }

    private boolean isFree(WorldGenLevel level, BlockPos pos) {
        return level.isStateAtPosition(pos, state -> state.isAir() || state.canBeReplaced() && state.getFluidState().isEmpty());
    }

    private void put(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (level.isStateAtPosition(pos, old -> old.isAir() || old.canBeReplaced() || old.is(ModBlocks.GLOAMCAP_BLOCK.get()) || old.is(ModBlocks.GLOAM_TURF.get()))) {
            this.setBlock(level, pos, state);
        }
    }
}
