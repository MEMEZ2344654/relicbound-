package com.relicbound.client.primordial;

import com.relicbound.config.ClientConfig;
import com.relicbound.particle.ModParticles;
import com.relicbound.primordial.PrimordialElement;
import com.relicbound.primordial.PrimordialItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Bits of an element fall off its item, in someone's hand and on the ground. */
public final class PrimordialEffects {
    private static final int INTERVAL = 5;
    private static final double MAX_DISTANCE = 48.0;

    private PrimordialEffects() {
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null || minecraft.isPaused() || !ClientConfig.PRIMORDIAL_PARTICLES.get()) {
            return;
        }
        for (Player player : level.players()) {
            if ((player.tickCount + player.getId()) % INTERVAL == 0 && !player.isInvisible() && !player.isSpectator()) {
                hand(minecraft, level, player, player.getMainHandItem(), player.getMainArm());
                hand(minecraft, level, player, player.getOffhandItem(), player.getMainArm().getOpposite());
            }
        }
        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof ItemEntity item && item.getItem().getItem() instanceof PrimordialItem primordial && item.distanceToSqr(minecraft.player) < MAX_DISTANCE * MAX_DISTANCE) {
                beam(level, item, primordial.element());
            }
        }
    }

    private static void hand(Minecraft minecraft, ClientLevel level, Player player, ItemStack stack, HumanoidArm arm) {
        // One's own would only be in the way in first person.
        if (!(stack.getItem() instanceof PrimordialItem item) || player == minecraft.player && minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }
        RandomSource random = player.getRandom();
        Vec3 side = Vec3.directionFromRotation(0.0F, player.yBodyRot + (arm == HumanoidArm.RIGHT ? 90.0F : -90.0F)).scale(0.4);
        Vec3 front = Vec3.directionFromRotation(0.0F, player.yBodyRot).scale(0.35);
        Vec3 spot = player.position().add(side).add(front).add(0.0, player.getBbHeight() * 0.5 + random.nextDouble() * 0.7, 0.0);
        level.addParticle(ModParticles.of(item.element()), spot.x + random.nextGaussian() * 0.1, spot.y, spot.z + random.nextGaussian() * 0.1, 0.0, 0.01, 0.0);
    }

    private static void beam(ClientLevel level, ItemEntity item, PrimordialElement element) {
        RandomSource random = level.getRandom();
        for (int count = 0; count < 3; count++) {
            level.addParticle(ModParticles.of(element), item.getX() + random.nextGaussian() * 0.12, item.getY() + 0.3 + random.nextDouble() * 4.0, item.getZ() + random.nextGaussian() * 0.12, 0.0, 0.02, 0.0);
        }
    }
}
