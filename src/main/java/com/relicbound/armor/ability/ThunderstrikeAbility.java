package com.relicbound.armor.ability;

import com.relicbound.ability.Ability;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Stormcaller: lightning where the player looks. The bolt is only for show, so it cannot start fires or change mobs. */
public final class ThunderstrikeAbility extends Ability {
    private static final double RANGE = 32.0;
    private static final double RADIUS = 3.0;

    public ThunderstrikeAbility() {
        super("thunderstrike", 25);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        Vec3 start = player.getEyePosition();
        Vec3 reach = player.getLookAngle().scale(RANGE);
        HitResult block = player.level().clip(new ClipContext(start, start.add(reach), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        EntityHitResult entity = ProjectileUtil.getEntityHitResult(
            player, start, block.getLocation(), player.getBoundingBox().expandTowards(reach).inflate(1.0),
            candidate -> candidate instanceof LivingEntity living && isTarget(player, living), RANGE * RANGE);
        if (entity == null && block.getType() == HitResult.Type.MISS) {
            return false;
        }

        Vec3 strike = entity != null ? entity.getEntity().position() : block.getLocation();
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(player.level(), EntitySpawnReason.TRIGGERED);
        if (bolt == null) {
            return false;
        }
        bolt.snapTo(strike);
        bolt.setVisualOnly(true);
        bolt.setCause(player);
        player.level().addFreshEntity(bolt);

        for (LivingEntity target : targetsAround(player, AABB.ofSize(strike, RADIUS * 2, RADIUS * 2, RADIUS * 2))) {
            target.hurtServer(player.level(), player.damageSources().indirectMagic(bolt, player), 8.0F + 2.0F * level);
        }
        return true;
    }
}
