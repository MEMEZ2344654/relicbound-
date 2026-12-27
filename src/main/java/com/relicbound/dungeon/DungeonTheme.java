package com.relicbound.dungeon;

import com.relicbound.block.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * The blocks a dungeon is built from.
 *
 * @param cracked  looks almost like the wall and hides secret rooms
 * @param floor    mixed at random. Listing a block twice makes it twice as common
 * @param hazard   hurts whoever steps into it. Lies on top of {@code hazardBase}
 * @param clutter  small things that lie around near the walls
 */
record DungeonTheme(BlockState wall, BlockState cracked, List<BlockState> floor, BlockState trim, BlockState pillar, BlockState lamp,
                    BlockState hangingLamp, BlockState hazard, BlockState hazardBase, BlockState cover, List<BlockState> clutter) {

    static DungeonTheme of(DungeonType type) {
        return switch (type) {
            case FORGOTTEN_CRYPT -> new DungeonTheme(
                ModBlocks.CRYPT_BRICKS.get().defaultBlockState(),
                ModBlocks.CRACKED_CRYPT_BRICKS.get().defaultBlockState(),
                List.of(Blocks.DEEPSLATE_TILES.defaultBlockState(), Blocks.DEEPSLATE_TILES.defaultBlockState(), Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState(),
                    Blocks.COBBLED_DEEPSLATE.defaultBlockState()),
                Blocks.CHISELED_DEEPSLATE.defaultBlockState(),
                Blocks.BONE_BLOCK.defaultBlockState(),
                Blocks.SEA_LANTERN.defaultBlockState(),
                Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true),
                Blocks.SOUL_FIRE.defaultBlockState(),
                Blocks.SOUL_SOIL.defaultBlockState(),
                Blocks.POLISHED_DEEPSLATE.defaultBlockState(),
                List.of(Blocks.SKELETON_SKULL.defaultBlockState(), Blocks.COBWEB.defaultBlockState(),
                    Blocks.GRAY_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true),
                    Blocks.WHITE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2).setValue(CandleBlock.LIT, true),
                    Blocks.DECORATED_POT.defaultBlockState()));
            case EMBER_FOUNDRY -> new DungeonTheme(
                ModBlocks.FOUNDRY_BRICKS.get().defaultBlockState(),
                ModBlocks.CRACKED_FOUNDRY_BRICKS.get().defaultBlockState(),
                List.of(Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
                    Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState()),
                Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState(),
                Blocks.POLISHED_BASALT.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y),
                Blocks.SHROOMLIGHT.defaultBlockState(),
                Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true),
                Blocks.LAVA.defaultBlockState(),
                Blocks.MAGMA_BLOCK.defaultBlockState(),
                Blocks.WAXED_CUT_COPPER.defaultBlockState(),
                List.of(Blocks.CAULDRON.defaultBlockState(), Blocks.ANVIL.defaultBlockState(), Blocks.BLAST_FURNACE.defaultBlockState(),
                    Blocks.RAW_IRON_BLOCK.defaultBlockState(), Blocks.RAW_COPPER_BLOCK.defaultBlockState()));
            case HOLLOW_SANCTUM -> new DungeonTheme(
                ModBlocks.SANCTUM_BRICKS.get().defaultBlockState(),
                ModBlocks.CRACKED_SANCTUM_BRICKS.get().defaultBlockState(),
                List.of(Blocks.PURPUR_BLOCK.defaultBlockState(), Blocks.PURPUR_BLOCK.defaultBlockState(), Blocks.OBSIDIAN.defaultBlockState(),
                    Blocks.CRYING_OBSIDIAN.defaultBlockState()),
                Blocks.AMETHYST_BLOCK.defaultBlockState(),
                Blocks.PURPUR_PILLAR.defaultBlockState(),
                Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState(),
                Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true),
                Blocks.SOUL_FIRE.defaultBlockState(),
                Blocks.SOUL_SOIL.defaultBlockState(),
                Blocks.CHISELED_BOOKSHELF.defaultBlockState(),
                List.of(Blocks.AMETHYST_CLUSTER.defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.UP), Blocks.BOOKSHELF.defaultBlockState(),
                    Blocks.LECTERN.defaultBlockState(), Blocks.PURPLE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 4).setValue(CandleBlock.LIT, true),
                    Blocks.ENCHANTING_TABLE.defaultBlockState()));
        };
    }

    BlockState randomFloor(RandomSource random) {
        return this.floor.get(random.nextInt(this.floor.size()));
    }

    BlockState randomClutter(RandomSource random) {
        return this.clutter.get(random.nextInt(this.clutter.size()));
    }
}
