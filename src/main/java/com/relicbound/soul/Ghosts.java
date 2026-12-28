package com.relicbound.soul;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/** Players without a body. For a while they fly, nothing can see or hurt them, and they cannot touch anything. */
public final class Ghosts {
    private record Ghost(ServerPlayer owner, int end, Consumer<ServerPlayer> after) {
    }

    /** Saved with the player, so that nobody stays a ghost if the server stops in between. */
    private static final String KEY = "relicbound:ghost";
    private static final Map<UUID, Ghost> GHOSTS = new HashMap<>();

    private Ghosts() {
    }

    public static boolean isGhost(ServerPlayer player) {
        Ghost ghost = GHOSTS.get(player.getUUID());
        return ghost != null && ghost.owner == player;
    }

    /** @param after what happens when they get their body back */
    static void start(ServerPlayer player, int seconds, Consumer<ServerPlayer> after) {
        GHOSTS.put(player.getUUID(), new Ghost(player, player.tickCount + seconds * 20, after));
        CompoundTag saved = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
        saved.putBoolean(KEY, true);
        player.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, saved);
        player.stopRiding();
        player.getAbilities().mayfly = true;
        player.getAbilities().flying = true;
        player.onUpdateAbilities();
        player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(32.0), mob -> mob.getTarget() == player).forEach(mob -> mob.setTarget(null));
        player.level().playSound(null, player.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.5F, 0.8F);
        player.level().sendParticles(ParticleTypes.SCULK_SOUL, player.getX(), player.getY(0.5), player.getZ(), 40, 0.3, 0.7, 0.3, 0.06);
    }

    static void tick(ServerPlayer player) {
        Ghost ghost = GHOSTS.get(player.getUUID());
        if (ghost == null || ghost.owner != player) {
            return;
        }
        if (player.tickCount >= ghost.end || !player.isAlive() || player.isSpectator()) {
            end(player);
            ghost.after.accept(player);
            return;
        }
        player.getAbilities().mayfly = true;
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 15, 0, true, false, false));
        player.clearFire();
        player.setAirSupply(player.getMaxAirSupply());
        if (player.tickCount % 3 == 0) {
            player.level().sendParticles(ParticleTypes.SCULK_SOUL, player.getX(), player.getY(0.5), player.getZ(), 1, 0.2, 0.5, 0.2, 0.01);
        }
        int left = (ghost.end - player.tickCount) / 20 + 1;
        if (player.tickCount % 10 == 0) {
            player.displayClientMessage(Component.translatable("gui.relicbound.ghost", left).withStyle(ChatFormatting.AQUA), true);
        }
    }

    static void end(ServerPlayer player) {
        GHOSTS.remove(player.getUUID());
        CompoundTag saved = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
        if (saved.contains(KEY)) {
            saved.remove(KEY);
            player.gameMode().updatePlayerAbilities(player.getAbilities());
            player.getAbilities().flying &= player.getAbilities().mayfly;
            player.onUpdateAbilities();
            player.removeEffect(MobEffects.INVISIBILITY);
            player.resetFallDistance();
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0));
        }
    }
}
