package com.relicbound.village;

import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Locale;

/** The materials a village builds with, which depend on where it is. */
public enum Palette implements StringRepresentable {
    PLAINS(Blocks.OAK_PLANKS, Blocks.OAK_LOG, Blocks.OAK_STAIRS, Blocks.OAK_SLAB, Blocks.OAK_FENCE, Blocks.OAK_DOOR,
        Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.STONE_BRICK_STAIRS, Blocks.COBBLESTONE_WALL),
    TAIGA(Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_LOG, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.SPRUCE_FENCE, Blocks.SPRUCE_DOOR,
        Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.STONE_BRICK_STAIRS, Blocks.COBBLESTONE_WALL),
    SAVANNA(Blocks.ACACIA_PLANKS, Blocks.ACACIA_LOG, Blocks.ACACIA_STAIRS, Blocks.ACACIA_SLAB, Blocks.ACACIA_FENCE, Blocks.ACACIA_DOOR,
        Blocks.TERRACOTTA, Blocks.BRICKS, Blocks.BRICK_STAIRS, Blocks.BRICK_WALL),
    DESERT(Blocks.CUT_SANDSTONE, Blocks.STRIPPED_JUNGLE_LOG, Blocks.SANDSTONE_STAIRS, Blocks.SANDSTONE_SLAB, Blocks.JUNGLE_FENCE, Blocks.JUNGLE_DOOR,
        Blocks.SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.SMOOTH_SANDSTONE_STAIRS, Blocks.SANDSTONE_WALL),
    JUNGLE(Blocks.JUNGLE_PLANKS, Blocks.JUNGLE_LOG, Blocks.JUNGLE_STAIRS, Blocks.JUNGLE_SLAB, Blocks.JUNGLE_FENCE, Blocks.JUNGLE_DOOR,
        Blocks.MOSSY_COBBLESTONE, Blocks.MOSSY_STONE_BRICKS, Blocks.MOSSY_STONE_BRICK_STAIRS, Blocks.MOSSY_COBBLESTONE_WALL);

    final Block planks;
    final Block log;
    final Block stairs;
    final Block slab;
    final Block fence;
    final Block door;
    final Block foundation;
    final Block bricks;
    final Block brickStairs;
    final Block wall;

    Palette(Block planks, Block log, Block stairs, Block slab, Block fence, Block door, Block foundation, Block bricks, Block brickStairs, Block wall) {
        this.planks = planks;
        this.log = log;
        this.stairs = stairs;
        this.slab = slab;
        this.fence = fence;
        this.door = door;
        this.foundation = foundation;
        this.bricks = bricks;
        this.brickStairs = brickStairs;
        this.wall = wall;
    }

    static Palette at(ServerLevel level, BlockPos pos) {
        Holder<Biome> biome = level.getBiome(pos);
        if (biome.is(Biomes.DESERT) || biome.is(BiomeTags.IS_BADLANDS)) {
            return DESERT;
        }
        if (biome.is(BiomeTags.IS_SAVANNA)) {
            return SAVANNA;
        }
        if (biome.is(BiomeTags.IS_JUNGLE)) {
            return JUNGLE;
        }
        return biome.is(BiomeTags.IS_TAIGA) || biome.value().coldEnoughToSnow(pos, level.getSeaLevel()) ? TAIGA : PLAINS;
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
