package com.relicbound.client.render;

import com.relicbound.config.ClientConfig;
import com.relicbound.rarity.Gear;
import com.relicbound.rarity.Rarity;
import com.relicbound.rarity.RolledGear;
import com.relicbound.sound.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;

/** Makes good gear on the ground easy to spot, with a beam in its color and a chime for the best. */
public final class DropEffects {
    private static final double MAX_DISTANCE = 48.0;
    private static final int CHIME_MAX_AGE = 10;

    private DropEffects() {
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null || minecraft.isPaused()) {
            return;
        }
        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof ItemEntity item && item.distanceToSqr(minecraft.player) < MAX_DISTANCE * MAX_DISTANCE) {
                RolledGear gear = Gear.get(item.getItem());
                if (gear != null) {
                    show(level, item, gear.rarity());
                }
            }
        }
    }

    private static void show(ClientLevel level, ItemEntity item, Rarity rarity) {
        boolean precious = rarity.rank() >= Rarity.LEGENDARY.rank() || rarity.ordinal() > Rarity.MYTHIC.ordinal();
        if (ClientConfig.DROP_BEAMS.get() && rarity.rank() >= Rarity.RARE.rank()) {
            RandomSource random = level.getRandom();
            double height = precious ? 2.6 : 1.4;
            DustParticleOptions dust = new DustParticleOptions(rarity.color(), precious ? 0.9F : 0.7F);
            for (int count = precious ? 3 : 1; count > 0; count--) {
                level.addParticle(dust, item.getX(), item.getY() + 0.3 + random.nextDouble() * height, item.getZ(), 0.0, 0.02, 0.0);
            }
            if (precious && random.nextInt(24) == 0) {
                level.addParticle(ParticleTypes.END_ROD, item.getX() + random.nextGaussian() * 0.25, item.getY() + 0.3,
                    item.getZ() + random.nextGaussian() * 0.25, 0.0, 0.04, 0.0);
            }
        }
        if (precious && item.tickCount == 1 && item.getAge() < CHIME_MAX_AGE && ClientConfig.DROP_SOUND.get()) {
            level.playLocalSound(item, ModSounds.PRECIOUS_DROP.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
        }
    }
}
