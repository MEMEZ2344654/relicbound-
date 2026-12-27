package com.relicbound.artifact.ability;

import com.relicbound.ability.Ability;
import com.relicbound.artifact.ArtifactEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/** Grave Lantern: lets all gathered souls go at once. They hurt enemies and heal the player. */
public final class ReleaseSoulsAbility extends Ability {
    private static final int MIN_SOULS = 3;
    private static final int MAX_TARGETS = 8;
    private static final double RADIUS = 10.0;

    public ReleaseSoulsAbility() {
        super("release_souls", 10);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        int souls = ArtifactEvents.souls(player);
        List<LivingEntity> targets = targetsAround(player, player.getBoundingBox().inflate(RADIUS)).stream()
            .sorted(Comparator.comparingDouble(player::distanceToSqr)).limit(MAX_TARGETS).toList();
        if (souls < MIN_SOULS || targets.isEmpty()) {
            player.displayClientMessage(Component.translatable("gui.relicbound.artifact.souls_needed", souls, MIN_SOULS), true);
            return false;
        }
        float damage = souls * (2.0F + 0.4F * level) / (float) Math.sqrt(targets.size());
        for (LivingEntity target : targets) {
            target.hurtServer(player.level(), player.damageSources().indirectMagic(player, player), damage);
            Vec3 way = target.getBoundingBox().getCenter().subtract(player.getEyePosition());
            for (int step = 1; step <= 8; step++) {
                Vec3 point = player.getEyePosition().add(way.scale(step / 8.0));
                player.level().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, point.x, point.y - 0.3, point.z, 2, 0.08, 0.08, 0.08, 0.01);
            }
        }
        player.heal(souls * 0.4F);
        ArtifactEvents.setSouls(player, 0);
        player.level().playSound(null, player.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.2F, 0.5F);
        player.level().playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.2F, 1.7F);
        return true;
    }
}
