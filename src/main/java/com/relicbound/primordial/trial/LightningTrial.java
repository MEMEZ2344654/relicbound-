package com.relicbound.primordial.trial;

import com.relicbound.particle.ModParticles;
import com.relicbound.primordial.PrimordialElement;
import com.relicbound.primordial.PrimordialPowers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** The sky wants to know who dares: seven times lightning shows where it will strike, and seven times the player has to stand there. */
final class LightningTrial extends Trial {
    private static final int STRIKES = 7;
    private static final int WARNING_TICKS = 120;
    private static final int PAUSE_TICKS = 50;
    private static final double MARK_RADIUS = 1.8;
    private static final float DAMAGE_SHARE = 0.17F;

    private int strikes;
    private int clock = -WARNING_TICKS;
    private Vec3 mark;

    LightningTrial(ServerPlayer player, BlockPos center) {
        super(player, PrimordialElement.LIGHTNING, center);
        this.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 4.0F, 0.5F);
    }

    /** Time to reach the mark. It gets shorter. */
    private int timeToReach() {
        return 72 - this.strikes * 5;
    }

    Vec3 mark() {
        return this.mark;
    }

    private Vec3 nextMark() {
        Vec3 best = this.player.position();
        for (int attempt = 0; attempt < 20; attempt++) {
            double angle = this.level.getRandom().nextDouble() * Math.PI * 2.0;
            double distance = 6.0 + this.level.getRandom().nextDouble() * 5.0;
            BlockPos ground = this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                BlockPos.containing(this.player.getX() + Math.cos(angle) * distance, this.player.getY(), this.player.getZ() + Math.sin(angle) * distance));
            best = Vec3.atBottomCenterOf(ground);
            if (Math.abs(ground.getY() - this.player.getY()) < 3.0 && this.level.getFluidState(ground.below()).isEmpty()) {
                break;
            }
        }
        return best;
    }

    @Override
    Result run() {
        this.clock++;
        if (this.mark == null) {
            this.show(this.clock < 0 && this.strikes == 0 ? this.step("warning") : this.step("endure", this.strikes, STRIKES), (double) this.strikes / STRIKES);
            if (this.clock >= PAUSE_TICKS || this.clock >= 0 && this.strikes == 0) {
                this.mark = this.nextMark();
                this.clock = 0;
                this.sound(SoundEvents.BEACON_ACTIVATE, 1.5F, 1.6F);
            }
            return Result.RUNNING;
        }
        this.show(this.step("stand", this.strikes, STRIKES), 1.0 - (double) this.clock / this.timeToReach());
        if (this.clock % 3 == 0) {
            this.circle(this.mark.add(0.0, 0.15, 0.0), MARK_RADIUS, 18);
            for (double up = 0.0; up < 12.0; up += 0.8) {
                this.level.sendParticles(up % 1.6 < 0.8 ? ModParticles.of(this.element) : ParticleTypes.ELECTRIC_SPARK, true, true, this.mark.x, this.mark.y + up, this.mark.z, 1, 0.08, 0.1, 0.08, 0.0);
            }
        }
        if (this.clock < this.timeToReach()) {
            return Result.RUNNING;
        }
        PrimordialPowers.flash(this.level, this.mark);
        this.motes(this.mark.add(0.0, 1.0, 0.0), 40, 0.7);
        if (this.player.position().subtract(this.mark).horizontalDistance() > MARK_RADIUS + 0.4 || Math.abs(this.player.getY() - this.mark.y) > 2.5) {
            return Result.FAILED;
        }
        this.hurtPlayer(DAMAGE_SHARE);
        if (!this.player.isAlive()) {
            return Result.FAILED;
        }
        this.strikes++;
        this.mark = null;
        this.clock = 0;
        return this.strikes == STRIKES ? Result.WON : Result.RUNNING;
    }
}
