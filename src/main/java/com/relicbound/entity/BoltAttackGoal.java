package com.relicbound.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Keeps some distance, raises the arms as a warning, and throws bolts. */
final class BoltAttackGoal extends Goal {
    private static final int WIND_UP_TICKS = 18;
    private static final int TICKS_PER_BOLT = 6;
    private static final double RANGE = 14.0;
    private static final double TOO_CLOSE = 5.0;

    private final Monster mob;
    private final MagicBolt.Kind kind;
    private final int bolts;
    private final int pauseTicks;
    private int clock;

    BoltAttackGoal(Monster mob, MagicBolt.Kind kind, int bolts, int pauseTicks) {
        this.mob = mob;
        this.kind = kind;
        this.bolts = bolts;
        this.pauseTicks = pauseTicks;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.mob.getTarget() != null && this.mob.getTarget().isAlive();
    }

    @Override
    public void start() {
        this.clock = -this.mob.getRandom().nextInt(this.pauseTicks);
    }

    @Override
    public void stop() {
        this.mob.setAggressive(false);
        this.mob.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        double distance = this.mob.distanceTo(target);
        boolean sees = this.mob.getSensing().hasLineOfSight(target);
        if (this.clock <= 0) {
            this.move(target, distance, sees);
            if (this.clock < 0 || sees && distance < RANGE) {
                this.clock++;
            }
            return;
        }
        this.mob.getNavigation().stop();
        this.mob.setAggressive(true);
        int shooting = this.clock++ - WIND_UP_TICKS;
        if (shooting >= 0 && shooting % TICKS_PER_BOLT == 0 && this.mob.level() instanceof ServerLevel level) {
            MagicBolt.shoot(level, this.mob, this.kind, MagicBolt.aim(this.mob, target), 0.65F, (float) this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE));
            this.mob.playSound(SoundEvents.ILLUSIONER_CAST_SPELL, 0.8F, 1.3F);
            if (shooting / TICKS_PER_BOLT + 1 >= this.bolts) {
                this.mob.setAggressive(false);
                this.clock = -this.pauseTicks;
            }
        }
    }

    private void move(LivingEntity target, double distance, boolean sees) {
        if (this.mob.tickCount % 10 != 0) {
            return;
        }
        if (!sees || distance > RANGE - 3.0) {
            this.mob.getNavigation().moveTo(target, 1.0);
        } else if (distance < TOO_CLOSE) {
            Vec3 away = this.mob.position().subtract(target.position()).multiply(1.0, 0.0, 1.0).normalize().scale(5.0).add(this.mob.position());
            this.mob.getNavigation().moveTo(away.x, away.y, away.z, 1.2);
        } else {
            this.mob.getNavigation().stop();
        }
    }
}
