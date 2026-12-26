package com.relicbound.skill.ability;

import com.relicbound.ability.Ability;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.WeakHashMap;

/** Delver mastery: for a while, mining a block also mines the eight around it. */
public final class ExcavateAbility extends Ability {
    /** When the effect ends for each player, in game time. */
    private static final Map<ServerPlayer, Long> ACTIVE_UNTIL = new WeakHashMap<>();
    /** Breaking the extra blocks announces them too. Without this, each of them would break eight more. */
    private static boolean excavating;

    public ExcavateAbility() {
        super("excavate", 60);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        ACTIVE_UNTIL.put(player, player.level().getGameTime() + 200 + 20L * level);
        player.level().playSound(null, player.blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.9F, 0.7F);
        return true;
    }

    public static void onBlockBroken(ServerPlayer player, BlockPos center, BlockState broken) {
        if (excavating || player.isShiftKeyDown() || ACTIVE_UNTIL.getOrDefault(player, 0L) < player.level().getGameTime()
            || !player.hasCorrectToolForDrops(broken) || player.getMainHandItem().getDestroySpeed(broken) <= 1.0F) {
            return;
        }
        float hardness = broken.getDestroySpeed(player.level(), center);
        Direction.Axis facing = Direction.orderedByNearest(player)[0].getAxis();
        excavating = true;
        try {
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, 1, 1))) {
                if (!pos.equals(center) && pos.get(facing) == center.get(facing) && canAlsoMine(player, pos, hardness)) {
                    // Goes through the game's normal block breaking, so protection, drops and tool wear all apply.
                    player.gameMode.destroyBlock(pos.immutable());
                }
            }
        } finally {
            excavating = false;
        }
    }

    private static boolean canAlsoMine(ServerPlayer player, BlockPos pos, float hardness) {
        BlockState state = player.level().getBlockState(pos);
        float blockHardness = state.getDestroySpeed(player.level(), pos);
        return !state.isAir() && !player.getMainHandItem().isEmpty() && blockHardness >= 0.0F && blockHardness <= hardness + 1.5F
            && !state.hasBlockEntity() && player.hasCorrectToolForDrops(state) && player.getMainHandItem().getDestroySpeed(state) > 1.0F;
    }
}
