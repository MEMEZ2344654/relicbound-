package com.relicbound.realm.feature;

import com.relicbound.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** A small cloud to walk on, made of a few flat puffs. */
public final class CloudFeature extends Feature<NoneFeatureConfiguration> {
    public CloudFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        if (!level.isEmptyBlock(context.origin())) {
            return false;
        }
        int puffs = 3 + random.nextInt(3);
        for (int puff = 0; puff < puffs; puff++) {
            BlockPos middle = context.origin().offset(random.nextInt(9) - 4, random.nextInt(2), random.nextInt(9) - 4);
            double width = 2.2 + random.nextDouble() * 2.2;
            double height = 1.0 + random.nextDouble();
            for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-5, -2, -5), middle.offset(5, 2, 5))) {
                double x = (pos.getX() - middle.getX()) / width;
                double y = (pos.getY() - middle.getY()) / height;
                double z = (pos.getZ() - middle.getZ()) / width;
                if (x * x + y * y + z * z < 1.0 && level.isEmptyBlock(pos)) {
                    this.setBlock(level, pos, ModBlocks.CLOUD.get().defaultBlockState());
                }
            }
        }
        return true;
    }
}
