package com.relicbound.dungeon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

/** Where a player entered a dungeon from. It is saved with the player, so it works even after the dungeon is gone. */
record ReturnPoint(ResourceKey<Level> dimension, Vec3 position, float yaw) {
    private static final String SAVE_KEY = "relicbound:dungeon_return";
    private static final Codec<ReturnPoint> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(ReturnPoint::dimension),
        Vec3.CODEC.fieldOf("position").forGetter(ReturnPoint::position),
        Codec.FLOAT.fieldOf("yaw").forGetter(ReturnPoint::yaw)
    ).apply(instance, ReturnPoint::new));

    static void save(ServerPlayer player) {
        ReturnPoint point = new ReturnPoint(player.level().dimension(), player.position(), player.getYRot());
        CODEC.encodeStart(NbtOps.INSTANCE, point).ifSuccess(tag -> {
            CompoundTag persisted = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
            persisted.put(SAVE_KEY, tag);
            player.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, persisted);
        });
    }

    /** Sends a player back to where they came from, or to the world spawn if that is unknown. */
    static void sendHome(ServerPlayer player) {
        Tag tag = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG).get(SAVE_KEY);
        ReturnPoint point = tag == null ? null : CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(null);
        ServerLevel level = point == null ? null : player.level().getServer().getLevel(point.dimension);
        player.stopRiding();
        player.resetFallDistance();
        player.teleport(level == null ? TeleportTransition.createDefault(player, TeleportTransition.DO_NOTHING)
            : new TeleportTransition(level, point.position, Vec3.ZERO, point.yaw, 0.0F, TeleportTransition.DO_NOTHING));
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS, 0.8F, 0.9F);
    }
}
