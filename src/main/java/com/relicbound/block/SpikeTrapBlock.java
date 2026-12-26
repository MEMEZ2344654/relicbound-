package com.relicbound.block;

import com.relicbound.Relicbound;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;

/** Spikes shoot out of the floor at regular times. Neighbors take turns, so there is always a safe way through. */
public final class SpikeTrapBlock extends Block {
    public static final BooleanProperty EXTENDED = BlockStateProperties.EXTENDED;
    public static final ResourceKey<DamageType> TRAP_DAMAGE =
        ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "trap"));

    private static final int CYCLE_TICKS = 60;
    private static final int OUT_TICKS = 20;
    private static final int CHECK_TICKS = 5;
    private static final float DAMAGE = 5.0F;

    public SpikeTrapBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(EXTENDED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EXTENDED);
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
        int offset = Math.floorMod(pos.getX() + pos.getZ(), 4) * CYCLE_TICKS / 4;
        boolean out = (level.getGameTime() + offset) % CYCLE_TICKS < OUT_TICKS;
        if (out != state.getValue(EXTENDED)) {
            level.setBlock(pos, state.setValue(EXTENDED, out), Block.UPDATE_CLIENTS);
            // One sound for the whole row is enough.
            if (out && Math.floorMod(pos.getX() * 3 + pos.getZ(), 7) == 0) {
                level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.25F, 1.8F);
            }
        }
        if (out) {
            for (Player player : level.getEntitiesOfClass(Player.class, new AABB(pos.above()).setMaxY(pos.getY() + 1.6))) {
                player.hurtServer(level, trapDamage(level), DAMAGE);
            }
        }
    }

    static DamageSource trapDamage(ServerLevel level) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(TRAP_DAMAGE));
    }
}
