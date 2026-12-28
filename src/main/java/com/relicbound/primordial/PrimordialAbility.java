package com.relicbound.primordial;

import com.relicbound.ability.Ability;
import net.minecraft.server.level.ServerPlayer;

/** A power of a primordial item. */
public final class PrimordialAbility extends Ability {
    @FunctionalInterface
    interface Action {
        boolean run(ServerPlayer player, int power);
    }

    private final PrimordialElement element;
    private final Action action;

    PrimordialAbility(PrimordialElement element, String name, int cooldownSeconds, Action action) {
        super(name, cooldownSeconds);
        this.element = element;
        this.action = action;
    }

    public PrimordialElement element() {
        return this.element;
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        return this.action.run(player, level);
    }
}
