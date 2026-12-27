package com.relicbound.client.render;

import com.relicbound.progression.ClientProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;

import java.util.HashMap;
import java.util.Map;

/** Draws a box around ores near the player, visible through walls, while Ore Sense is active. */
public final class OreSenseEffect {
    private static final int RADIUS = 12;
    private static final int TICKS_BETWEEN_SEARCHES = 10;
    private static final int MAX_BOXES = 300;

    private static final Map<BlockPos, Integer> ORES = new HashMap<>();
    private static int ticksUntilSearch;

    private OreSenseEffect() {
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || !ClientProgress.hasOreSense()) {
            ORES.clear();
            ticksUntilSearch = 0;
            return;
        }
        if (ticksUntilSearch-- <= 0) {
            ticksUntilSearch = TICKS_BETWEEN_SEARCHES;
            search(minecraft, minecraft.player.blockPosition());
        }
        ORES.forEach((pos, color) -> Gizmos.cuboid(pos, -0.05F, GizmoStyle.stroke(color, 2.0F)).setAlwaysOnTop());
    }

    private static void search(Minecraft minecraft, BlockPos center) {
        ORES.clear();
        for (BlockPos pos : BlockPos.withinManhattan(center, RADIUS, RADIUS, RADIUS)) {
            BlockState state = minecraft.level.getBlockState(pos);
            if (state.is(Tags.Blocks.ORES)) {
                ORES.put(pos.immutable(), color(state));
                if (ORES.size() >= MAX_BOXES) {
                    return;
                }
            }
        }
    }

    private static int color(BlockState state) {
        if (state.is(Tags.Blocks.ORES_DIAMOND)) {
            return 0xFF5CE8E0;
        } else if (state.is(Tags.Blocks.ORES_GOLD)) {
            return 0xFFFFD83D;
        } else if (state.is(Tags.Blocks.ORES_IRON)) {
            return 0xFFE0B090;
        } else if (state.is(Tags.Blocks.ORES_EMERALD)) {
            return 0xFF3FE070;
        } else if (state.is(Tags.Blocks.ORES_REDSTONE)) {
            return 0xFFFF4040;
        } else if (state.is(Tags.Blocks.ORES_LAPIS)) {
            return 0xFF4C78FF;
        } else if (state.is(Tags.Blocks.ORES_COPPER)) {
            return 0xFFE08050;
        } else if (state.is(Tags.Blocks.ORES_COAL)) {
            return 0xFF707070;
        }
        return 0xFFFFFFFF;
    }
}
