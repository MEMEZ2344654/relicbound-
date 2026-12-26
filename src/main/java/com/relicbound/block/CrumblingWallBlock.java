package com.relicbound.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;

/** Cracked bricks. Breaking one brings down all others that touch it, which opens secret rooms. */
public final class CrumblingWallBlock extends Block {
    private static final int REACH = 3;

    public CrumblingWallBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        BlockState result = super.playerWillDestroy(level, pos, state, player);
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer && !player.isShiftKeyDown()) {
            for (BlockPos near : BlockPos.betweenClosed(pos.offset(-REACH, -REACH, -REACH), pos.offset(REACH, REACH, REACH))) {
                if (!near.equals(pos) && serverLevel.getBlockState(near).is(this)) {
                    serverLevel.destroyBlock(near.immutable(), false, player);
                }
            }
        }
        return result;
    }
}
