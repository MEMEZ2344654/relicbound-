package com.relicbound.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;

/** Smokes as a warning, then spits fire. */
public final class FlameVentBlock extends Block {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** Late vents burn while the others rest. */
    public static final BooleanProperty LATE = BooleanProperty.create("late");

    private static final int CYCLE_TICKS = 80;
    private static final int BURN_TICKS = 30;
    private static final int SMOKE_TICKS = 20;
    private static final int CHECK_TICKS = 4;
    private static final double HEIGHT = 2.6;
    private static final float DAMAGE = 3.0F;

    public FlameVentBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false).setValue(LATE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, LATE);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        if (!oldState.is(this)) {
            level.scheduleTick(pos, this, CHECK_TICKS);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, CHECK_TICKS);
        long time = (level.getGameTime() + (state.getValue(LATE) ? CYCLE_TICKS / 2 : 0)) % CYCLE_TICKS;
        boolean burning = time < BURN_TICKS;
        if (burning != state.getValue(LIT)) {
            level.setBlock(pos, state.setValue(LIT, burning), Block.UPDATE_CLIENTS);
            if (burning) {
                level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.4F, 0.8F);
            }
        }
        double x = pos.getX() + 0.5;
        double z = pos.getZ() + 0.5;
        if (burning) {
            level.sendParticles(ParticleTypes.FLAME, x, pos.getY() + 1.9, z, 14, 0.12, 0.55, 0.12, 0.02);
            for (Player player : level.getEntitiesOfClass(Player.class, new AABB(pos.above()).setMaxY(pos.getY() + 1.0 + HEIGHT))) {
                if (player.hurtServer(level, SpikeTrapBlock.trapDamage(level), DAMAGE)) {
                    player.igniteForSeconds(3.0F);
                }
            }
        } else if (time >= CYCLE_TICKS - SMOKE_TICKS) {
            level.sendParticles(ParticleTypes.SMOKE, x, pos.getY() + 1.1, z, 3, 0.15, 0.1, 0.15, 0.01);
        }
    }
}
