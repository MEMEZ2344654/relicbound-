package com.relicbound.dungeon;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A dungeon planned out block by block before anything is placed. Positions are relative to the dungeon's corner. */
final class DungeonCanvas {
    private static final int LOWEST = DungeonLayout.FLOOR - 16;
    private static final int HIGHEST = DungeonLayout.FLOOR + 31;
    /** Players see the change, but nothing falls, flows, drops or connects while a dungeon is half built. */
    private static final int FLAGS =
        Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS;

    private final Map<Long, Long2ObjectMap<BlockState>> blocksByChunk = new HashMap<>();
    private final Map<BlockPos, ResourceKey<LootTable>> chests = new HashMap<>();

    void set(BlockPos pos, BlockState state) {
        this.blocksByChunk.computeIfAbsent(ChunkPos.asLong(pos), key -> new Long2ObjectOpenHashMap<>()).put(pos.asLong(), state);
    }

    BlockState get(BlockPos pos) {
        Long2ObjectMap<BlockState> chunk = this.blocksByChunk.get(ChunkPos.asLong(pos));
        BlockState state = chunk == null ? null : chunk.get(pos.asLong());
        return state == null ? Blocks.AIR.defaultBlockState() : state;
    }

    void fill(BlockPos from, BlockPos to, BlockState state) {
        for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
            this.set(pos, state);
        }
    }

    void chest(BlockPos pos, Direction facing, ResourceKey<LootTable> loot) {
        this.set(pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
        this.chests.put(pos.immutable(), loot);
    }

    /**
     * Places one chunk of the dungeon and clears whatever an earlier dungeon left there.
     *
     * @param origin the dungeon's corner. It lies on a chunk corner.
     * @param chunkX counted from the dungeon's corner, like {@code chunkZ}
     */
    void place(ServerLevel level, BlockPos origin, int chunkX, int chunkZ, long seed) {
        Long2ObjectMap<BlockState> blocks = this.blocksByChunk.getOrDefault(ChunkPos.asLong(chunkX, chunkZ), new Long2ObjectOpenHashMap<>());
        LevelChunk chunk = level.getChunk(SectionPos.blockToSectionCoord(origin.getX()) + chunkX, SectionPos.blockToSectionCoord(origin.getZ()) + chunkZ);
        List<BlockPos> connecting = new ArrayList<>();
        BlockPos.MutableBlockPos relative = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = LOWEST; y <= HIGHEST; y++) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    relative.set(chunkX * 16 + x, y, chunkZ * 16 + z);
                    pos.setWithOffset(relative, origin);
                    BlockState wanted = blocks.getOrDefault(relative.asLong(), Blocks.AIR.defaultBlockState());
                    // A new chest has to replace an old one, or it would keep the old contents.
                    if (chunk.getBlockState(pos) == wanted && !wanted.hasBlockEntity()) {
                        continue;
                    }
                    if (wanted.hasBlockEntity()) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS);
                    }
                    level.setBlock(pos, wanted, FLAGS);
                    if (wanted.getBlock() instanceof IronBarsBlock || wanted.getBlock() instanceof WallBlock) {
                        connecting.add(pos.immutable());
                    }
                    ResourceKey<LootTable> loot = this.chests.get(relative);
                    if (loot != null && level.getBlockEntity(pos) instanceof RandomizableContainer container) {
                        container.setLootTable(loot, seed ^ relative.asLong());
                    }
                }
            }
        }
        for (BlockPos block : connecting) {
            BlockState state = level.getBlockState(block);
            level.setBlock(block, Block.updateFromNeighbourShapes(state, level, block), FLAGS);
        }
    }
}
