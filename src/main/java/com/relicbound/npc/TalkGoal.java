package com.relicbound.npc;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/** Stands still and looks at whoever is talking to them. */
final class TalkGoal extends Goal {
    private final VillageNpc npc;

    TalkGoal(VillageNpc npc) {
        this.npc = npc;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return this.npc.isTalking() && this.npc.hurtTime == 0 && this.npc.getTarget() == null;
    }

    @Override
    public void start() {
        this.npc.getNavigation().stop();
    }

    @Override
    public void tick() {
        Player partner = this.npc.partner();
        if (partner != null) {
            this.npc.getLookControl().setLookAt(partner, 30.0F, 30.0F);
        }
    }
}
