package com.relicbound.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.ForgeEventFactory;
import org.jspecify.annotations.Nullable;

/** Creates mobs for dungeons: marked as such, stronger on higher difficulties, and sometimes elite. */
public final class DungeonMobs {
    private static final String DUNGEON_TAG = "relicbound.dungeon";
    private static final String ELITE_TAG = "relicbound.elite";

    private static final float ELITE_HEALTH = 3.0F;
    private static final float ELITE_DAMAGE = 1.3F;
    private static final double ELITE_SCALE = 1.3;

    private DungeonMobs() {
    }

    /**
     * @param health multiplies the mob's health, like {@code damage} its damage
     * @param elite  elites are bigger, much tougher, and drop a vault key
     */
    public static <T extends Mob> @Nullable T spawn(ServerLevel level, EntityType<T> type, BlockPos pos, float health, float damage, boolean elite) {
        T mob = type.create(level, EntitySpawnReason.TRIGGERED);
        if (mob == null) {
            return null;
        }
        mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
        ForgeEventFactory.onFinalizeSpawn(mob, level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.TRIGGERED, null);
        multiply(mob, Attributes.MAX_HEALTH, elite ? health * ELITE_HEALTH : health);
        multiply(mob, Attributes.ATTACK_DAMAGE, elite ? damage * ELITE_DAMAGE : damage);
        mob.setHealth(mob.getMaxHealth());
        mob.setPersistenceRequired();
        mob.addTag(DUNGEON_TAG);
        if (elite) {
            multiply(mob, Attributes.SCALE, ELITE_SCALE);
            mob.addTag(ELITE_TAG);
            mob.setCustomName(Component.translatable("entity.relicbound.elite", type.getDescription()).withColor(0xFFC24A));
            mob.setCustomNameVisible(true);
            mob.setGlowingTag(true);
        }
        level.addFreshEntity(mob);
        puff(level, mob);
        return mob;
    }

    private static void multiply(Mob mob, Holder<Attribute> attribute, double factor) {
        AttributeInstance instance = mob.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(instance.getBaseValue() * factor);
        }
    }

    public static void puff(ServerLevel level, Mob mob) {
        level.sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY(0.5), mob.getZ(), 15, mob.getBbWidth() / 2, mob.getBbHeight() / 3, mob.getBbWidth() / 2, 0.03);
    }

    /** Dungeon mobs are not kept: when a fight is interrupted, they are removed. */
    public static boolean belongsToDungeon(Entity entity) {
        return entity.getTags().contains(DUNGEON_TAG);
    }

    public static boolean isElite(Entity entity) {
        return entity.getTags().contains(ELITE_TAG);
    }
}
