package com.relicbound.boss;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

/** One of a boss's attacks. A boss does one at a time and rests in between. */
public abstract class BossAttack {
    private final BossAnimation animation;
    private final int durationTicks;
    private final int cooldownTicks;
    private final int weight;
    private int readyAt;

    /**
     * @param cooldownTicks how long the boss does other things before it does this again
     * @param weight        how often it is chosen, relative to the boss's other attacks
     */
    protected BossAttack(BossAnimation animation, int durationTicks, int cooldownTicks, int weight) {
        this.animation = animation;
        this.durationTicks = durationTicks;
        this.cooldownTicks = cooldownTicks;
        this.weight = weight;
    }

    public final BossAnimation animation() {
        return this.animation;
    }

    public final int durationTicks() {
        return this.durationTicks;
    }

    final int weight() {
        return this.weight;
    }

    final boolean isReady(int time) {
        return time >= this.readyAt;
    }

    final void startCooldown(int time) {
        this.readyAt = time + this.durationTicks + this.cooldownTicks;
    }

    /** Whether it makes sense right now. */
    protected boolean canUse(LivingEntity target, double distance) {
        return true;
    }

    /** @param tick counts up from 0 */
    protected abstract void tick(ServerLevel level, LivingEntity target, int tick);
}
