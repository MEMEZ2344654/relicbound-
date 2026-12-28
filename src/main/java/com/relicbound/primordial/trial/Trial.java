package com.relicbound.primordial.trial;

import com.relicbound.entity.DungeonMobs;
import com.relicbound.particle.ModParticles;
import com.relicbound.primordial.PrimordialElement;
import com.relicbound.primordial.PrimordialPowers;
import com.relicbound.progression.Progression;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** What a player has to pass before an element chooses them. It belongs to one player and is not saved: who leaves, fails. */
abstract class Trial {
    static final String MOB_TAG = "relicbound_trial";
    private static final float HEALTH_PER_LEVEL = 0.03F;
    private static final float DAMAGE_PER_LEVEL = 0.012F;

    enum Result {
        RUNNING,
        WON,
        FAILED
    }

    protected final ServerPlayer player;
    protected final ServerLevel level;
    protected final PrimordialElement element;
    /** Where the trial began. */
    protected final BlockPos center;
    protected final List<Mob> mobs = new ArrayList<>();
    protected int time;
    private final ServerBossEvent bar;

    Trial(ServerPlayer player, PrimordialElement element, BlockPos center) {
        this.player = player;
        this.level = player.level();
        this.element = element;
        this.center = center;
        this.bar = new ServerBossEvent(element.text("trial"), switch (element) {
            case EARTH -> BossEvent.BossBarColor.GREEN;
            case FIRE -> BossEvent.BossBarColor.RED;
            case WATER -> BossEvent.BossBarColor.BLUE;
            case LIGHTNING -> BossEvent.BossBarColor.YELLOW;
            case DARK -> BossEvent.BossBarColor.PURPLE;
            case WIND, LIGHT -> BossEvent.BossBarColor.WHITE;
        }, BossEvent.BossBarOverlay.PROGRESS);
        this.bar.addPlayer(player);
    }

    /** One step of the trial. */
    abstract Result run();

    final Result tick() {
        if (this.player.isRemoved() || !this.player.isAlive() || this.player.level() != this.level || this.player.isSpectator()) {
            return Result.FAILED;
        }
        this.time++;
        this.mobs.removeIf(mob -> !mob.isAlive());
        return this.run();
    }

    /** Clears up, however it ended. */
    void end() {
        this.bar.removeAllPlayers();
        for (Mob mob : this.mobs) {
            if (mob.isAlive()) {
                DungeonMobs.puff(this.level, mob);
                mob.discard();
            }
        }
        this.mobs.clear();
    }

    // --- Tools -----------------------------------------------------------------------------------------------------

    /** Says above the screen what to do, and how far it is done. */
    protected final void show(Component text, double progress) {
        this.bar.setName(text);
        this.bar.setProgress((float) Math.clamp(progress, 0.0, 1.0));
    }

    protected final Component step(String name, Object... values) {
        return Component.translatable("primordial.relicbound." + this.element.getSerializedName() + ".trial." + name, values).withColor(this.element.color());
    }

    /** A trial mob that hunts the player. It is as strong as the player has grown. */
    protected final void summon(EntityType<? extends Mob> type, BlockPos pos, float strength) {
        int playerLevel = Progression.get(this.player).level();
        Mob mob = DungeonMobs.spawn(this.level, type, pos, strength * (1.0F + HEALTH_PER_LEVEL * playerLevel), strength * (1.0F + DAMAGE_PER_LEVEL * playerLevel), false);
        if (mob != null) {
            mob.addTag(MOB_TAG);
            mob.setTarget(this.player);
            this.mobs.add(mob);
        }
    }

    protected final void hunt() {
        for (Mob mob : this.mobs) {
            if (mob.getTarget() != this.player) {
                mob.setTarget(this.player);
            }
        }
    }

    protected final void motes(Vec3 spot, int count, double spread) {
        this.level.sendParticles(ModParticles.of(this.element), spot.x, spot.y, spot.z, count, spread, spread, spread, 0.01);
    }

    protected final void circle(Vec3 middle, double radius, int points) {
        for (int point = 0; point < points; point++) {
            double angle = Math.PI * 2.0 * point / points;
            this.level.sendParticles(ModParticles.of(this.element), true, true, middle.x + Math.cos(angle) * radius, middle.y, middle.z + Math.sin(angle) * radius, 1, 0.0, 0.02, 0.0, 0.0);
        }
    }

    protected final void sound(SoundEvent sound, float volume, float pitch) {
        this.level.playSound(null, this.player.blockPosition(), sound, SoundSource.AMBIENT, volume, pitch);
    }

    /** Hurts the player for a share of their health. No armor helps against an element itself. */
    protected final void hurtPlayer(float share) {
        this.player.invulnerableTime = 0;
        this.player.hurtServer(this.level, PrimordialPowers.source(this.level, null), this.player.getMaxHealth() * share);
    }
}
