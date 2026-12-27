package com.relicbound.race;

import com.relicbound.Relicbound;
import com.relicbound.affix.AffixRoll;
import com.relicbound.config.ServerConfig;
import com.relicbound.progression.Progression;
import com.relicbound.sound.ModSounds;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

/** Makes traits work: attributes, effects, resistances and everything else that depends on the situation. */
final class RaceEffects {
    private static final int UPDATE_TICKS = 10;
    private static final String PREFIX = "race_trait/";
    private static final int EFFECT_TICKS = 40;
    /** Night vision flickers when less than ten seconds are left. */
    private static final int NIGHT_VISION_TICKS = 260;
    private static final int CELEBRATION_TICKS = 60;
    private static final float BURNING_POWER = 0.5F;
    /** Still fits through a door that is two blocks high. */
    private static final float FULL_BEAST_SIZE = 1.1F;
    private static final float BURNING_LIMIT = 0.4F;

    private record Working(RaceTrait trait, float power) {
    }

    private record State(ServerPlayer owner, List<Working> traits, List<AffixRoll> rolls, float size) {
    }

    private record Celebration(int color, int end) {
    }

    private static final Map<UUID, State> STATES = new HashMap<>();
    private static final Map<UUID, Celebration> CELEBRATIONS = new HashMap<>();

    private RaceEffects() {
    }

    static List<AffixRoll> rolls(ServerPlayer player) {
        State state = STATES.get(player.getUUID());
        return state == null || state.owner != player ? List.of() : state.rolls;
    }

    /** Stamina that comes from traits. */
    static float stamina(ServerPlayer player) {
        State state = STATES.get(player.getUUID());
        return state == null || state.owner != player ? 0.0F : (float) state.traits.stream().mapToDouble(working -> working.trait.stamina() * working.power).sum();
    }

    static void unload(ServerPlayer player) {
        STATES.remove(player.getUUID());
        CELEBRATIONS.remove(player.getUUID());
    }

    static void tick(ServerPlayer player) {
        if (player.tickCount % UPDATE_TICKS == 0) {
            update(player);
        }
        State state = STATES.get(player.getUUID());
        if (state != null && player.tickCount % 20 == 0 && player.isAlive() && !player.isSpectator()) {
            state.traits.forEach(working -> everySecond(player, working));
        }
        Celebration celebration = CELEBRATIONS.get(player.getUUID());
        if (celebration != null) {
            shine(player, celebration);
        }
    }

    /** Works out which traits are active right now. */
    static void update(ServerPlayer player) {
        ActiveRace active = Races.of(player);
        List<Working> traits = new ArrayList<>();
        if (active != null) {
            int level = Progression.get(player).level();
            List<RaceTrait> all = Stream.concat(active.race().traits().stream(), Races.powers(player).known(active.race()).flatMap(node -> node.trait().stream())).toList();
            for (RaceTrait trait : all) {
                float power = trait.power(active.stage()) * (trait.weakness() ? ServerConfig.RACE_WEAKNESSES : ServerConfig.RACE_BONUSES).get().floatValue();
                if (power > 0.0F && trait.isUnlocked(active.stage(), level) && trait.when().test(player)) {
                    traits.add(new Working(trait, power));
                }
            }
        }
        float size = active == null || !ServerConfig.RACE_SIZES.get() ? 1.0F : active.form().size() * (BeastForms.form(player) == BeastForms.Form.FULL ? FULL_BEAST_SIZE : 1.0F);
        State before = STATES.get(player.getUUID());
        if (before == null || before.owner != player || !before.traits.equals(traits) || before.size != size) {
            List<AffixRoll> rolls = new ArrayList<>();
            traits.forEach(working -> working.trait.affixes().forEach((affix, value) -> rolls.add(new AffixRoll(affix, value * working.power))));
            STATES.put(player.getUUID(), new State(player, List.copyOf(traits), List.copyOf(rolls), size));
            applyAttributes(player, traits, size);
        }
    }

    /**
     * The modifiers are saved with the player, because extra hearts would be lost while joining otherwise. So this first
     * takes away everything that was there, also from an older version of a race.
     */
    private static void applyAttributes(ServerPlayer player, List<Working> traits, float size) {
        BuiltInRegistries.ATTRIBUTE.listElements().forEach(attribute -> {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance != null) {
                instance.getModifiers().stream().map(AttributeModifier::id)
                    .filter(id -> id.getNamespace().equals(Relicbound.MOD_ID) && id.getPath().startsWith(PREFIX)).toList().forEach(instance::removeModifier);
            }
        });
        if (size != 1.0F) {
            player.getAttribute(Attributes.SCALE).addOrReplacePermanentModifier(new AttributeModifier(
                Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, PREFIX + "size"), size - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        for (Working working : traits) {
            List<RaceTrait.AttributeBonus> bonuses = working.trait.attributes();
            for (int index = 0; index < bonuses.size(); index++) {
                RaceTrait.AttributeBonus bonus = bonuses.get(index);
                AttributeInstance instance = player.getAttribute(bonus.attribute());
                if (instance != null) {
                    instance.addOrReplacePermanentModifier(new AttributeModifier(
                        Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, PREFIX + working.trait.name() + "/" + index), bonus.amount() * working.power, bonus.operation()));
                }
            }
        }
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void everySecond(ServerPlayer player, Working working) {
        RaceTrait trait = working.trait;
        trait.effects().forEach((effect, strength) -> player.addEffect(
            new MobEffectInstance(effect, effect == MobEffects.NIGHT_VISION ? NIGHT_VISION_TICKS : EFFECT_TICKS, strength, true, false, false)));
        float health = trait.health() * working.power;
        if (health > 0.0F && player.getHealth() < player.getMaxHealth()) {
            player.heal(health);
        } else if (health < 0.0F && !player.hasInfiniteMaterials()) {
            player.hurtServer(player.level(), player.damageSources().magic(), -health);
        }
        // Later evolutions stand it, and a helmet always helps. It hurts, but it does not kill.
        if (trait.burns() && working.power > BURNING_POWER && player.getHealth() > player.getMaxHealth() * BURNING_LIMIT && !player.hasInfiniteMaterials() && player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            player.igniteForSeconds(2.0F);
        }
    }

    static boolean ignores(ServerPlayer player, DamageSource source) {
        State state = STATES.get(player.getUUID());
        return state != null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
            && state.traits.stream().anyMatch(working -> working.trait.immune().stream().anyMatch(source::is));
    }

    static float damageFactor(ServerPlayer player, DamageSource source) {
        State state = STATES.get(player.getUUID());
        float factor = 1.0F;
        if (state != null) {
            for (Working working : state.traits) {
                for (var entry : working.trait.extra().entrySet()) {
                    if (source.is(entry.getKey())) {
                        factor *= Math.max(0.0F, 1.0F + (entry.getValue() - 1.0F) * working.power);
                    }
                }
            }
        }
        return factor;
    }

    // --- Celebrations ----------------------------------------------------------------------------------------------

    /** @param big whether it ends with a burst */
    static void celebrate(ServerPlayer player, int color, boolean big) {
        CELEBRATIONS.put(player.getUUID(), new Celebration(big ? color : -1 - color, player.level().getServer().getTickCount() + (big ? CELEBRATION_TICKS : CELEBRATION_TICKS / 2)));
    }

    private static void shine(ServerPlayer player, Celebration celebration) {
        boolean big = celebration.color >= 0;
        int left = celebration.end - player.level().getServer().getTickCount();
        DustParticleOptions dust = new DustParticleOptions(big ? celebration.color : -1 - celebration.color, 1.4F);
        if (left <= 0) {
            CELEBRATIONS.remove(player.getUUID());
            if (big) {
                player.level().sendParticles(dust, player.getX(), player.getY(0.5), player.getZ(), 160, 1.2, 1.0, 1.2, 0.0);
                player.level().sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY(0.5), player.getZ(), 90, 0.2, 0.5, 0.2, 0.35);
                player.level().sendParticles(ColorParticleOption.create(ParticleTypes.FLASH, 0xFF000000 | celebration.color), player.getX(), player.getY(0.5), player.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
                player.level().playSound(null, player.blockPosition(), ModSounds.RACE_CHOSEN.get(), SoundSource.PLAYERS, 1.5F, 0.8F);
            }
            return;
        }
        // Three strands that wind up around the player and close in.
        double share = 1.0 - (double) left / CELEBRATION_TICKS;
        double radius = big ? 1.9 - 1.3 * share : 1.0;
        for (int strand = 0; strand < 3; strand++) {
            double angle = left * 0.35 + Math.PI * 2.0 * strand / 3.0;
            double height = (left * 0.09 + strand * 0.7) % 2.2;
            player.level().sendParticles(dust, player.getX() + Math.cos(angle) * radius, player.getY() + height, player.getZ() + Math.sin(angle) * radius, 2, 0.03, 0.05, 0.03, 0.0);
        }
    }
}
