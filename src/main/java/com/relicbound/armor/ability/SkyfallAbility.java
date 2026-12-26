package com.relicbound.armor.ability;

import com.relicbound.ability.Ability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Leaps high into the air and comes down like a hammer. The longer the fall, the harder it hits. */
public final class SkyfallAbility extends Ability {
    private static final double RADIUS = 5.5;
    private static final int RISE_TICKS = 13;
    private static final int MAX_TICKS = 120;
    private static final double MAX_FALL_BONUS = 12.0;

    private record Leap(int start, int level, double top) {
    }

    private static final Map<UUID, Leap> LEAPS = new HashMap<>();

    public SkyfallAbility() {
        super("skyfall", 32);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        player.setDeltaMovement(player.getDeltaMovement().x, 1.25, player.getDeltaMovement().z);
        player.hurtMarked = true;
        player.level().sendParticles(ParticleTypes.GUST_EMITTER_SMALL, player.getX(), player.getY(), player.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        player.level().playSound(null, player.blockPosition(), SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 1.2F, 0.8F);
        LEAPS.put(player.getUUID(), new Leap(player.tickCount, level, player.getY()));
        return true;
    }

    /** Called every tick for every player. */
    public static void tick(ServerPlayer player) {
        Leap leap = LEAPS.get(player.getUUID());
        if (leap == null) {
            return;
        }
        int ticks = player.tickCount - leap.start;
        if (ticks < 0 || ticks > MAX_TICKS || !player.isAlive() || player.isInWater() || player.isFallFlying() || player.getAbilities().flying) {
            LEAPS.remove(player.getUUID());
        } else if (ticks < RISE_TICKS) {
            LEAPS.put(player.getUUID(), new Leap(leap.start, leap.level, Math.max(leap.top, player.getY())));
        } else if (player.onGround()) {
            LEAPS.remove(player.getUUID());
            land(player, leap);
        } else if (ticks == RISE_TICKS) {
            player.setDeltaMovement(player.getDeltaMovement().x, -1.9, player.getDeltaMovement().z);
            player.hurtMarked = true;
        }
    }

    private static void land(ServerPlayer player, Leap leap) {
        player.resetFallDistance();
        float damage = 7.0F + 3.0F * leap.level + (float) Math.clamp(leap.top - player.getY(), 0.0, MAX_FALL_BONUS) * 0.5F;
        for (LivingEntity target : targetsAround(player, player.getBoundingBox().inflate(RADIUS, 2.0, RADIUS))) {
            if (target.hurtServer(player.level(), player.damageSources().playerAttack(player), damage)) {
                Vec3 away = target.position().subtract(player.position()).multiply(1.0, 0.0, 1.0).normalize().scale(0.8);
                double strength = 1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
                target.push(away.x * strength, 0.5 * strength, away.z * strength);
                target.hurtMarked = true;
            }
        }
        player.level().sendParticles(ParticleTypes.GUST_EMITTER_LARGE, player.getX(), player.getY() + 0.3, player.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        player.level().sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 0.3, player.getZ(), 90, RADIUS / 2, 0.3, RADIUS / 2, 0.2);
        player.level().playSound(null, player.blockPosition(), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.PLAYERS, 1.5F, 0.9F);
    }
}
