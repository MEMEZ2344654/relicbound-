package com.relicbound.block;

import com.relicbound.armor.MaterialCost;
import com.relicbound.boss.CursedBoss;
import com.relicbound.boss.CursedBossKind;
import com.relicbound.entity.DungeonMobs;
import com.relicbound.entity.ModEntities;
import com.relicbound.realm.Echoes;
import com.relicbound.progression.Progression;
import com.relicbound.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;
import java.util.Locale;

/** Stands in cursed shrines and in the arenas of the realms. For an offering it wakes its boss. Once the boss is beaten, it needs time to recover. */
public final class CursedMonolithBlock extends Block {
    public enum State implements StringRepresentable {
        READY,
        /** The boss is awake. */
        AWAKE,
        SPENT;

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    public static final EnumProperty<CursedBossKind> KIND = EnumProperty.create("kind", CursedBossKind.class);
    public static final EnumProperty<State> STATE = EnumProperty.create("state", State.class);

    private static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 24.0, 13.0);
    private static final int CHECK_TICKS = 100;
    private static final double SEARCH = 64.0;
    private static final double SPAWN_DISTANCE = 5.0;
    /** The boss grows with whoever wakes it: twice as tough at level 25. */
    private static final float STRENGTH_PER_LEVEL = 0.04F;
    private static final float DAMAGE_PER_LEVEL = 0.018F;
    private static final float HEALTH_PER_EXTRA_PLAYER = 0.65F;

    public CursedMonolithBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(KIND, CursedBossKind.TYRANT).setValue(STATE, State.READY));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(KIND, STATE);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            Component problem = this.wake(state, serverLevel, pos, serverPlayer);
            if (problem != null) {
                player.displayClientMessage(problem.copy().withStyle(ChatFormatting.RED), true);
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** Returns why the boss stays asleep, or null if it woke up. */
    private Component wake(BlockState state, ServerLevel level, BlockPos pos, ServerPlayer player) {
        if (state.getValue(STATE) != State.READY) {
            return Component.translatable("gui.relicbound.monolith." + state.getValue(STATE).getSerializedName());
        }
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return Component.translatable("gui.relicbound.monolith.peaceful");
        }
        CursedBossKind kind = state.getValue(KIND);
        int echo = player.isSecondaryUseActive() && kind.rulesRealm() ? Echoes.next(player, kind) : 0;
        if (echo < 0) {
            return Component.translatable("gui.relicbound.echo.locked", ModEntities.THE_UNMADE.get().getDescription());
        }
        MaterialCost price = kind.price();
        if (!MaterialCost.pay(player, List.of(price))) {
            return Component.translatable("gui.relicbound.monolith.price" + (kind.rulesRealm() ? ".ruler" : ""), price.count(), price.item().get().getDefaultInstance().getHoverName());
        }
        int players = Math.max(1, (int) level.players().stream().filter(near -> !near.isSpectator() && near.blockPosition().closerThan(pos, 32.0)).count());
        int playerLevel = Progression.get(player).threat();
        float health = (1.0F + STRENGTH_PER_LEVEL * playerLevel) * (1.0F + (players - 1) * HEALTH_PER_EXTRA_PLAYER);
        // Behind the stone, as seen by whoever touched it.
        double angle = Math.atan2(pos.getZ() + 0.5 - player.getZ(), pos.getX() + 0.5 - player.getX());
        BlockPos spawn = BlockPos.containing(pos.getX() + 0.5 + Math.cos(angle) * SPAWN_DISTANCE, pos.getY(), pos.getZ() + 0.5 + Math.sin(angle) * SPAWN_DISTANCE);
        for (int up = 0; up < 6 && !(level.isEmptyBlock(spawn) && level.isEmptyBlock(spawn.above())); up++) {
            spawn = spawn.above();
        }
        Mob boss = DungeonMobs.spawn(level, kind.type(), spawn, health * Echoes.health(echo), (1.0F + DAMAGE_PER_LEVEL * playerLevel) * Echoes.damage(echo), false);
        if (boss instanceof CursedBoss cursed) {
            cursed.setHome(pos);
            cursed.setEcho(echo);
            cursed.setTarget(player);
        }
        level.setBlockAndUpdate(pos, state.setValue(STATE, State.AWAKE));
        level.scheduleTick(pos, this, CHECK_TICKS);
        level.playSound(null, pos, echo > 0 ? ModSounds.ECHO_AWAKEN.get() : ModSounds.MONOLITH_AWAKEN.get(), SoundSource.HOSTILE, 3.0F, 1.0F);
        level.sendParticles(ParticleTypes.SCULK_SOUL, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 60, 0.5, 1.0, 0.5, 0.08);
        return null;
    }

    /** Called when the boss is gone. */
    public static void release(ServerLevel level, BlockPos pos, boolean defeated) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof CursedMonolithBlock block && state.getValue(STATE) == State.AWAKE) {
            level.setBlockAndUpdate(pos, state.setValue(STATE, defeated ? State.SPENT : State.READY));
            if (defeated) {
                level.scheduleTick(pos, block, state.getValue(KIND).recoveryMinutes() * 60 * 20);
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(STATE) == State.SPENT) {
            level.setBlockAndUpdate(pos, state.setValue(STATE, State.READY));
        } else if (state.getValue(STATE) == State.AWAKE) {
            // Bosses report their own end. This only helps if one disappeared in another way.
            boolean found = !level.getEntitiesOfClass(CursedBoss.class, new AABB(pos).inflate(SEARCH), boss -> boss.isAlive() && pos.equals(boss.home())).isEmpty();
            if (found) {
                level.scheduleTick(pos, this, CHECK_TICKS);
            } else {
                release(level, pos, false);
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(STATE) != State.SPENT) {
            ParticleOptions particle = switch (state.getValue(KIND)) {
                case TYRANT -> ParticleTypes.CRIMSON_SPORE;
                case WATCHER -> ParticleTypes.SCULK_SOUL;
                case ROOTFATHER -> ParticleTypes.WARPED_SPORE;
                case HERALD -> ParticleTypes.ELECTRIC_SPARK;
                case UNMADE -> ParticleTypes.REVERSE_PORTAL;
            };
            level.addParticle(particle,
                pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble() * 1.6, pos.getZ() + random.nextDouble(), 0.0, 0.03, 0.0);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
