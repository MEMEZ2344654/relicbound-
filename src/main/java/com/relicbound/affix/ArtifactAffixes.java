package com.relicbound.affix;

import com.relicbound.artifact.ArtifactEvents;
import com.relicbound.rarity.GearCategory;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.EnumSet;

/** Affixes that only artifacts have. They fit no gear category, so they never roll on anything. */
public final class ArtifactAffixes {
    // --- Powers ----------------------------------------------------------------------------------------------------

    /** Unlike life steal, this is not held back by the artifact's own curse on healing. */
    public static final Affix BLOOD_THIRST = Affixes.add(new Only("blood_thirst", Affix.Type.BONUS, true) {
        @Override
        public void onHit(Hit hit, float value, float damage) {
            LivingEntity attacker = hit.attacker();
            attacker.setHealth(Math.min(attacker.getMaxHealth(), attacker.getHealth() + Math.min(damage, hit.target().getMaxHealth()) * value));
        }
    });
    public static final Affix ABYSS_SIGHT = Affixes.add(new Only("abyss_sight", Affix.Type.PERK, false) {
        @Override
        public void tick(ServerPlayer player, float value) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, true));
        }
    });
    public static final Affix CHAIN_LIGHTNING = Affixes.add(new Only("chain_lightning", Affix.Type.BONUS, true) {
        private static final double RANGE = 5.0;

        @Override
        public void onHit(Hit hit, float value, float damage) {
            if (hit.level().getRandom().nextFloat() >= value) {
                return;
            }
            hit.level().getEntitiesOfClass(LivingEntity.class, hit.target().getBoundingBox().inflate(RANGE),
                    other -> other != hit.target() && other != hit.attacker() && other.isAlive() && other instanceof Mob && !other.hasIndirectPassenger(hit.attacker())).stream()
                .sorted(Comparator.comparingDouble(hit.target()::distanceToSqr)).limit(2).forEach(other -> {
                    ArtifactEvents.drawLightning(hit.level(), hit.target().getBoundingBox().getCenter(), other.getBoundingBox().getCenter());
                    other.hurtServer(hit.level(), hit.level().damageSources().indirectMagic(hit.attacker(), hit.attacker()), damage * 0.6F);
                });
        }
    });
    /** Used by {@link com.relicbound.ability.AbilityCooldowns}. */
    public static final Affix TIMELESS = Affixes.add(new Only("timeless", Affix.Type.STAT, true));
    /** The value counts for each soul the player holds. */
    public static final Affix SOUL_KEEPER = Affixes.add(new Only("soul_keeper", Affix.Type.BONUS, true) {
        @Override
        public float damageBonus(Hit hit, float value) {
            return hit.attacker() instanceof ServerPlayer player ? ArtifactEvents.souls(player) * value : 0.0F;
        }
    });

    // --- Curses ----------------------------------------------------------------------------------------------------

    /** Used by {@link ArtifactEvents} whenever a player is healed. */
    public static final Affix PARCHED = Affixes.add(new Only("parched", Affix.Type.CURSE, true));
    public static final Affix SUNBLIND = Affixes.add(new Only("sunblind", Affix.Type.CURSE, true) {
        @Override
        public float damageBonus(Hit hit, float value) {
            return hit.attacker() != null && hit.level().isBrightOutside() && hit.level().canSeeSky(hit.attacker().blockPosition()) ? -value : 0.0F;
        }
    });
    public static final Affix BRITTLE_BONES = Affixes.add(new Only("brittle_bones", Affix.Type.CURSE, true) {
        @Override
        public float damageReduction(Hit hit, float value) {
            return hit.source().is(DamageTypeTags.IS_FALL) ? -value : 0.0F;
        }
    });
    public static final Affix WATER_BANE = Affixes.add(new Only("water_bane", Affix.Type.CURSE, false) {
        @Override
        public void tick(ServerPlayer player, float value) {
            if (player.tickCount % 20 == 0 && player.isInWaterOrRain() && !player.isCreative()) {
                player.hurtServer(player.level(), player.damageSources().magic(), value);
                Vec3 middle = player.getBoundingBox().getCenter();
                player.level().sendParticles(ParticleTypes.CLOUD, middle.x, middle.y, middle.z, 8, 0.3, 0.5, 0.3, 0.02);
            }
        }
    });
    public static final Affix RAVENOUS = Affixes.add(new Only("ravenous", Affix.Type.CURSE, true) {
        /** What sprinting costs in the same time. */
        private static final float EXHAUSTION = 0.14F;

        @Override
        public void tick(ServerPlayer player, float value) {
            player.causeFoodExhaustion(EXHAUSTION * value);
        }
    });
    public static final Affix HOLLOW = Affixes.add(new Only("hollow", Affix.Type.CURSE, true) {
        @Override
        public float damageBonus(Hit hit, float value) {
            return hit.attacker() instanceof ServerPlayer player && ArtifactEvents.souls(player) == 0 ? -value : 0.0F;
        }
    });

    private ArtifactAffixes() {
    }

    /** An affix whose value comes from the artifact instead of a roll. */
    private static class Only extends Affix {
        Only(String name, Type type, boolean percent) {
            super(name, type, EnumSet.noneOf(GearCategory.class), 0.0F, type == Type.PERK ? 0.0F : 1.0F, percent);
        }
    }
}
