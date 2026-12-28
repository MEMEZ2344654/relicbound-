package com.relicbound.race.ability;

import com.relicbound.Relicbound;
import com.relicbound.progression.ProgressionEvents;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Everything that is frozen through by the breath of ice dragonborn. Like in powder snow, the cold keeps hurting. Mobs cannot
 * move or attack until they thaw. Bosses and players are only slowed, and things that cannot freeze stay as they are.
 */
public final class FrozenFoes {
    /** With what melts in between, about two seconds in the breath are enough. */
    private static final int COLD_PER_HIT = 60;
    private static final int FROZEN_TICKS = 240;
    private static final int PLAYER_FROZEN_TICKS = 80;
    private static final float HEALTH_SHARE = 0.03F;
    private static final float MAX_FROM_HEALTH = 12.0F;
    private static final Identifier STILL = Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "frozen");

    private record Frozen(ServerPlayer owner, int power, long until) {
    }

    private static final Map<LivingEntity, Frozen> FROZEN = new HashMap<>();

    private FrozenFoes() {
    }

    public static boolean isFrozen(Entity entity) {
        return entity instanceof LivingEntity && FROZEN.containsKey(entity);
    }

    /** Whether it stands completely still. */
    private static boolean canHold(LivingEntity target) {
        return target instanceof Mob && !target.getType().is(ProgressionEvents.BOSSES);
    }

    public static void chill(ServerPlayer player, LivingEntity target, int power) {
        if (!target.isAlive() || !target.canFreeze()) {
            return;
        }
        int needed = target.getTicksRequiredToFreeze();
        target.setTicksFrozen(Math.min(needed, target.getTicksFrozen()) + COLD_PER_HIT);
        if (target.getTicksFrozen() < needed) {
            return;
        }
        ServerLevel level = player.level();
        if (!FROZEN.containsKey(target)) {
            level.playSound(null, target.blockPosition(), SoundEvents.GLASS_PLACE, SoundSource.PLAYERS, 1.2F, 0.5F);
            ice(level, target, 40);
        }
        FROZEN.put(target, new Frozen(player, power, level.getGameTime() + (target instanceof Player ? PLAYER_FROZEN_TICKS : FROZEN_TICKS)));
        AttributeInstance speed = target.getAttribute(Attributes.MOVEMENT_SPEED);
        if (canHold(target) && speed != null) {
            speed.addOrUpdateTransientModifier(new AttributeModifier(STILL, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    private static void ice(ServerLevel level, LivingEntity target, int count) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState()), target.getX(), target.getY(0.5), target.getZ(), count,
            target.getBbWidth() / 2.0, target.getBbHeight() / 3.0, target.getBbWidth() / 2.0, 0.02);
    }

    public static void tick() {
        for (Iterator<Map.Entry<LivingEntity, Frozen>> entries = FROZEN.entrySet().iterator(); entries.hasNext(); ) {
            Map.Entry<LivingEntity, Frozen> entry = entries.next();
            LivingEntity target = entry.getKey();
            Frozen frozen = entry.getValue();
            if (target.isRemoved() || !target.isAlive() || !(target.level() instanceof ServerLevel level)) {
                entries.remove();
                continue;
            }
            if (level.getGameTime() >= frozen.until) {
                entries.remove();
                thaw(target);
                continue;
            }
            hold(level, target);
        }
        // Dying can set off other things, so this must not happen while the map is being read.
        Map.copyOf(FROZEN).forEach((target, frozen) -> {
            if (target.level() instanceof ServerLevel level && (frozen.until - level.getGameTime()) % 20 == 0) {
                bite(level, target, frozen);
            }
        });
    }

    private static void hold(ServerLevel level, LivingEntity target) {
        // Minecraft lets frozen things shiver, and turns hearts blue.
        target.setTicksFrozen(target.getTicksRequiredToFreeze() + 5);
        // Otherwise the sun would set the undead on fire inside their ice.
        target.clearFire();
        if (canHold(target)) {
            Mob mob = (Mob) target;
            mob.getNavigation().stop();
            mob.setTarget(null);
            Vec3 motion = mob.getDeltaMovement();
            mob.setDeltaMovement(0.0, Math.min(0.0, motion.y), 0.0);
        } else if (target.tickCount % 10 == 0) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, target instanceof Player ? 3 : 2));
        }
        if (target.tickCount % 5 == 0) {
            level.sendParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getY(0.6), target.getZ(), 3, target.getBbWidth() / 2.0, target.getBbHeight() / 3.0, target.getBbWidth() / 2.0, 0.01);
        }
    }

    private static void bite(ServerLevel level, LivingEntity target, Frozen frozen) {
        float amount = 1.5F + 0.3F * frozen.power + Math.min(MAX_FROM_HEALTH, target.getMaxHealth() * HEALTH_SHARE);
        target.invulnerableTime = 0;
        target.hurtServer(level, new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.FREEZE), frozen.owner), amount);
        ice(level, target, 6);
    }

    private static void thaw(LivingEntity target) {
        AttributeInstance speed = target.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            speed.removeModifier(STILL);
        }
        target.setTicksFrozen(0);
        target.level().playSound(null, target.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.7F, 1.2F);
    }

    /** Frozen mobs cannot hurt anyone, not even with what is right in front of them. */
    public static boolean preventsAttack(DamageSource source) {
        return source.getDirectEntity() instanceof LivingEntity attacker && FROZEN.containsKey(attacker) && canHold(attacker);
    }

    public static void clear() {
        FROZEN.clear();
    }
}
