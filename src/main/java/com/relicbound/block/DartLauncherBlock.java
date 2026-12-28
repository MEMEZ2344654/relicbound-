package com.relicbound.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.AABB;

/** Shoots arrows as long as a player is in front of it. */
public final class DartLauncherBlock extends HorizontalDirectionalBlock {
    private static final MapCodec<DartLauncherBlock> CODEC = simpleCodec(DartLauncherBlock::new);
    private static final int RELOAD_TICKS = 45;
    private static final double RANGE = 16.0;

    public DartLauncherBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<DartLauncherBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        if (!oldState.is(this)) {
            // Neighbors start at different times, so the arrows do not come as a wall.
            level.scheduleTick(pos, this, 5 + Math.floorMod(pos.getX() * 13 + pos.getZ() * 29, RELOAD_TICKS));
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, RELOAD_TICKS);
        Direction facing = state.getValue(FACING);
        AABB sight = new AABB(pos.relative(facing)).expandTowards(facing.getUnitVec3().scale(RANGE)).inflate(1.5);
        if (level.players().stream().noneMatch(player -> player.isAlive() && !player.isSpectator() && !player.isCreative() && sight.intersects(player.getBoundingBox()))) {
            return;
        }
        Arrow arrow = new Arrow(level, pos.getX() + 0.5 + facing.getStepX() * 0.7, pos.getY() + 0.5, pos.getZ() + 0.5 + facing.getStepZ() * 0.7,
            new ItemStack(Items.ARROW), null);
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        arrow.shoot(facing.getStepX(), 0.05, facing.getStepZ(), 1.4F, 2.0F);
        level.addFreshEntity(arrow);
        level.playSound(null, pos, SoundEvents.DISPENSER_LAUNCH, SoundSource.BLOCKS, 0.5F, 1.3F);
    }
}
