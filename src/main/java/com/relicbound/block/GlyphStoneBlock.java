package com.relicbound.block;

import com.relicbound.dungeon.DungeonManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** A stone with one of four glyphs. Touching it shows the next one, unless it is fixed and only tells the solution. */
public final class GlyphStoneBlock extends Block {
    public static final int GLYPHS = 4;
    public static final IntegerProperty GLYPH = IntegerProperty.create("glyph", 0, GLYPHS - 1);
    public static final BooleanProperty FIXED = BooleanProperty.create("fixed");

    public GlyphStoneBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(GLYPH, 0).setValue(FIXED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(GLYPH, FIXED);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(FIXED)) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer && !DungeonManager.touchPuzzle(serverPlayer, pos)) {
            level.setBlockAndUpdate(pos, state.cycle(GLYPH));
        }
        return InteractionResult.SUCCESS;
    }
}
