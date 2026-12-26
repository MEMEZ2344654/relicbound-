package com.relicbound.realm.feature;

import com.relicbound.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.phys.Vec3;

/** A cluster of leaning crystals that burst out of the rock. */
public final class CrystalFeature extends Feature<NoneFeatureConfiguration> {
    public CrystalFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos root = context.origin();
        RandomSource random = context.random();
        if (!level.isEmptyBlock(root) || !level.getBlockState(root.below()).is(ModBlocks.UMBRAL_CRUST.get())) {
            return false;
        }
        int shards = 2 + random.nextInt(4);
        for (int shard = 0; shard < shards; shard++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double lean = shard == 0 ? 0.1 : 0.3 + random.nextDouble() * 0.5;
            Vec3 direction = new Vec3(Math.cos(angle) * lean, 1.0, Math.sin(angle) * lean).normalize();
            int length = shard == 0 ? 6 + random.nextInt(7) : 3 + random.nextInt(5);
            double thickness = shard == 0 ? 1.5 : 1.0;
            this.shard(level, Vec3.atCenterOf(root.below(2)), direction, length + 2, thickness);
        }
        return true;
    }

    private void shard(WorldGenLevel level, Vec3 from, Vec3 direction, int length, double thickness) {
        for (double along = 0.0; along < length; along += 0.5) {
            Vec3 center = from.add(direction.scale(along));
            double radius = thickness * Mth.clamp((length - along) / length * 1.4, 0.35, 1.0);
            int reach = (int) Math.ceil(radius);
            BlockPos middle = BlockPos.containing(center);
            for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-reach, 0, -reach), middle.offset(reach, 0, reach))) {
                if (Vec3.atCenterOf(pos).subtract(center).horizontalDistance() <= radius && level.isStateAtPosition(pos, state -> state.isAir() || state.canBeReplaced() || state.is(ModBlocks.UMBRAL_CRUST.get()))) {
                    this.setBlock(level, pos, ModBlocks.UMBRAL_CRYSTAL.get().defaultBlockState());
                }
            }
        }
    }
}
