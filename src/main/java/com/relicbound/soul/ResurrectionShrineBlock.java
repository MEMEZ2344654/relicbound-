package com.relicbound.soul;

import com.relicbound.item.ModItems;
import com.relicbound.progression.Progression;
import com.relicbound.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * Players bound to a shrine come back there after dying, which uses up a charge. Soul Fragments charge it. With charges it can
 * also call lost souls back, and with an Eternal Soulstone it can do so for everyone.
 */
public final class ResurrectionShrineBlock extends Block {
    public static final int MAX_CHARGES = 4;
    public static final IntegerProperty CHARGES = IntegerProperty.create("charges", 0, MAX_CHARGES);
    private static final VoxelShape SHAPE = Shapes.or(Block.box(1.0, 0.0, 1.0, 15.0, 4.0, 15.0), Block.box(4.0, 4.0, 4.0, 12.0, 12.0, 12.0), Block.box(2.0, 12.0, 2.0, 14.0, 15.0, 14.0));
    private static final double RITE_RANGE = 16.0;
    private static final List<BlockPos> CORNERS = List.of(new BlockPos(2, 0, 2), new BlockPos(2, 0, -2), new BlockPos(-2, 0, 2), new BlockPos(-2, 0, -2));

    public ResurrectionShrineBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(CHARGES, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CHARGES);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(ModItems.SOUL_FRAGMENT.get())) {
            if (state.getValue(CHARGES) >= MAX_CHARGES) {
                return InteractionResult.CONSUME;
            }
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, state.setValue(CHARGES, state.getValue(CHARGES) + 1));
                stack.consume(1, player);
                level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.0F, 1.0F + 0.1F * state.getValue(CHARGES));
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(ModItems.ETERNAL_SOULSTONE.get())) {
            if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer priest) {
                this.startRite(serverLevel, pos, state, priest, stack);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer owner) {
            SoulLedger ledger = SoulLedger.get(owner.level().getServer());
            GlobalPos here = GlobalPos.of(level.dimension(), pos);
            if (!here.equals(ledger.shrine(owner.getUUID()))) {
                ledger.bind(owner.getUUID(), here);
                tell(owner, "bound", ChatFormatting.AQUA);
                level.playSound(null, pos, ModSounds.SOUL_FOUND.get(), SoundSource.BLOCKS, 1.0F, 0.8F);
            } else if (ledger.latest(owner.getUUID()) == null) {
                tell(owner, "already_bound", ChatFormatting.GRAY);
            } else if (state.getValue(CHARGES) <= 0) {
                tell(owner, "needs_charge", ChatFormatting.RED);
            } else if (Souls.recall(owner)) {
                level.setBlockAndUpdate(pos, state.setValue(CHARGES, state.getValue(CHARGES) - 1));
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static void tell(ServerPlayer player, String key, ChatFormatting color) {
        player.displayClientMessage(Component.translatable("gui.relicbound.shrine." + key).withStyle(color), true);
    }

    /** Everyone who is online gets all of their souls back, and those who stand here cannot be brought down once. */
    private void startRite(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer priest, ItemStack stone) {
        boolean lit = CORNERS.stream().allMatch(corner -> level.getBlockState(pos.offset(corner)).is(Blocks.SOUL_LANTERN) || level.getBlockState(pos.offset(corner)).is(Blocks.SOUL_CAMPFIRE));
        String problem = !lit ? "rite_lanterns" : state.getValue(CHARGES) < MAX_CHARGES ? "rite_charges" : level.dimensionType().hasSkyLight() && !level.isDarkOutside() ? "rite_night"
            : priest.getCooldowns().isOnCooldown(stone) ? "rite_stone" : null;
        if (problem != null) {
            tell(priest, problem, ChatFormatting.RED);
            return;
        }
        level.setBlockAndUpdate(pos, state.setValue(CHARGES, 0));
        priest.getCooldowns().addCooldown(stone, 20 * 60 * 15);
        for (BlockPos corner : CORNERS) {
            BlockPos light = pos.offset(corner);
            for (int step = 0; step < 12; step++) {
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, light.getX() + 0.5 - corner.getX() * step / 12.0, light.getY() + 0.8 + step * 0.12, light.getZ() + 0.5 - corner.getZ() * step / 12.0, 3, 0.05, 0.05, 0.05, 0.01);
            }
        }
        level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 2.0, pos.getZ() + 0.5, 150, 0.3, 4.0, 0.3, 0.05);
        level.playSound(null, pos, ModSounds.SOUL_RAISED.get(), SoundSource.BLOCKS, 2.5F, 0.7F);
        for (ServerPlayer player : List.copyOf(level.getServer().getPlayerList().getPlayers())) {
            SoulLedger.Soul soul = SoulLedger.get(level.getServer()).latest(player.getUUID());
            if (!player.isAlive() && soul != null) {
                Souls.raise(priest, soul, 1.0F);
            }
            ServerPlayer now = level.getServer().getPlayerList().getPlayer(player.getUUID());
            if (now != null && now.isAlive()) {
                Souls.recallAll(now);
                if (now.level() == level && now.distanceToSqr(pos.getCenter()) < RITE_RANGE * RITE_RANGE) {
                    Downed.ward(now, true);
                    now.sendSystemMessage(Component.translatable("gui.relicbound.shrine.warded").withStyle(ChatFormatting.AQUA));
                    Progression.award(now, "soul/rite");
                }
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(MAX_CHARGES + 1) < state.getValue(CHARGES)) {
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + 0.35 + random.nextDouble() * 0.3, pos.getY() + 1.05, pos.getZ() + 0.35 + random.nextDouble() * 0.3, 0.0, 0.02, 0.0);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
