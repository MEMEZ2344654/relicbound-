package com.relicbound.npc;

import com.relicbound.village.BuildingSite;
import com.relicbound.village.Settlement;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;

/** Walks to where someone should be at this time of day, and strolls around there. */
final class RoutineGoal extends Goal {
    private static final double NEAR = 7.0;
    private static final double SPEED = 0.65;
    private static final int STROLL_CHANCE = 90;
    private static final int GIVE_UP_TICKS = 600;

    private final VillageNpc npc;
    private @Nullable Vec3 goal;
    private int ticks;

    RoutineGoal(VillageNpc npc) {
        this.npc = npc;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        this.work();
        BlockPos place = this.npc.wantedPlace();
        boolean far = !place.closerToCenterThan(this.npc.position(), NEAR);
        if (this.npc.getRandom().nextInt(reducedTickDelay(far ? 20 : STROLL_CHANCE)) != 0) {
            return false;
        }
        this.goal = far ? step(this.npc, place) : LandRandomPos.getPos(this.npc, 5, 3);
        return this.goal != null;
    }

    /** Builders swing their arm while a building grows. */
    private void work() {
        Settlement settlement = this.npc.settlement();
        if (settlement != null && this.npc.isBuilder(settlement)) {
            BuildingSite site = settlement.construction();
            if (site != null && site.origin().closerToCenterThan(this.npc.position(), NEAR + 3.0) && this.npc.getRandom().nextInt(6) == 0) {
                this.npc.getLookControl().setLookAt(site.origin().above(2).getCenter());
                this.npc.swing(InteractionHand.MAIN_HAND);
            }
        }
    }

    /** Close places directly, far ones in steps, because paths can only be so long. */
    private static @Nullable Vec3 step(PathfinderMob walker, BlockPos place) {
        return place.closerToCenterThan(walker.position(), 24.0) ? place.getBottomCenter() : DefaultRandomPos.getPosTowards(walker, 16, 6, place.getBottomCenter(), Math.PI / 2.0);
    }

    @Override
    public void start() {
        this.ticks = 0;
        this.npc.getNavigation().moveTo(this.goal.x, this.goal.y, this.goal.z, SPEED);
    }

    @Override
    public boolean canContinueToUse() {
        return !this.npc.getNavigation().isDone() && this.ticks++ < reducedTickDelay(GIVE_UP_TICKS);
    }

    @Override
    public void stop() {
        this.npc.getNavigation().stop();
    }

    /** Raiders walk to the middle of the village until they find someone to attack. */
    static final class March extends Goal {
        private final PathfinderMob raider;
        private final BlockPos center;

        March(PathfinderMob raider, BlockPos center) {
            this.raider = raider;
            this.center = center;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.raider.getTarget() == null && !this.center.closerToCenterThan(this.raider.position(), NEAR);
        }

        @Override
        public void tick() {
            if (this.raider.getNavigation().isDone()) {
                Vec3 next = step(this.raider, this.center);
                if (next != null) {
                    this.raider.getNavigation().moveTo(next.x, next.y, next.z, 1.0);
                }
            }
        }
    }
}
