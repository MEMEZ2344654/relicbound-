package com.relicbound.mastery;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import static com.relicbound.race.ability.Moves.allies;
import static com.relicbound.race.ability.Moves.aura;
import static com.relicbound.race.ability.Moves.beam;
import static com.relicbound.race.ability.Moves.blast;
import static com.relicbound.race.ability.Moves.burn;
import static com.relicbound.race.ability.Moves.cleanse;
import static com.relicbound.race.ability.Moves.cone;
import static com.relicbound.race.ability.Moves.confuse;
import static com.relicbound.race.ability.Moves.curse;
import static com.relicbound.race.ability.Moves.cut;
import static com.relicbound.race.ability.Moves.dash;
import static com.relicbound.race.ability.Moves.drain;
import static com.relicbound.race.ability.Moves.dust;
import static com.relicbound.race.ability.Moves.field;
import static com.relicbound.race.ability.Moves.finish;
import static com.relicbound.race.ability.Moves.freeze;
import static com.relicbound.race.ability.Moves.hunters;
import static com.relicbound.race.ability.Moves.hurt;
import static com.relicbound.race.ability.Moves.knock;
import static com.relicbound.race.ability.Moves.mend;
import static com.relicbound.race.ability.Moves.meteor;
import static com.relicbound.race.ability.Moves.noise;
import static com.relicbound.race.ability.Moves.nova;
import static com.relicbound.race.ability.Moves.pull;
import static com.relicbound.race.ability.Moves.rain;
import static com.relicbound.race.ability.Moves.self;
import static com.relicbound.race.ability.Moves.slam;
import static com.relicbound.race.ability.Moves.struck;
import static com.relicbound.race.ability.Moves.undying;
import static com.relicbound.race.ability.Moves.vanish;
import static com.relicbound.race.ability.Moves.wave;

/** What each kind of weapon teaches. The numbers are damage and additional damage per level of power. */
public final class WeaponArts {
    /**
     * @param passive1 names and strength of affixes
     * @param combo    every fourth full strike
     * @param sneak    a full strike while sneaking
     */
    record Arts(Map<String, Float> passive1, Map<String, Float> passive2, WeaponArt combo, WeaponArt technique, WeaponArt sneak, WeaponArt finisher, WeaponArt legend) {
    }

    private static final Map<WeaponType, Arts> ARTS = new EnumMap<>(WeaponType.class);

    static {
        add(WeaponType.GREATSWORD, Map.of("damage", 0.08F), Map.of("giant_slayer", 0.15F, "damage_reduction", 0.05F),
            new WeaponArt("greatsword_combo", 0,
                cone(8, 0.35, ParticleTypes.CLOUD, cut(7, 1.2), knock(0.6, 0.3)),
                noise(SoundEvents.MACE_SMASH_GROUND, 0.8)),
            new WeaponArt("greatsword_technique", 12,
                wave(11, ParticleTypes.CLOUD, cut(16, 2.4), knock(0.5, 0.9)),
                noise(SoundEvents.MACE_SMASH_GROUND_HEAVY, 0.7)),
            new WeaponArt("greatsword_sneak", 5,
                struck(ParticleTypes.CRIT, cut(3, 0.5), curse(MobEffects.SLOWNESS, 2, 6), curse(MobEffects.WEAKNESS, 4, 2)),
                noise(SoundEvents.ANVIL_LAND, 1.3)),
            new WeaponArt("greatsword_finisher", 4,
                blast(4.5, ParticleTypes.CLOUD, cut(10, 1.8), knock(0.7, 0.4)),
                noise(SoundEvents.MACE_SMASH_AIR, 0.6)),
            new WeaponArt("greatsword_legend", 75,
                self(MobEffects.RESISTANCE, 8, 1),
                wave(16, ParticleTypes.SWEEP_ATTACK, cut(45, 8), knock(0.8, 0.8)),
                beam(26, ParticleTypes.END_ROD, cut(40, 7)),
                meteor(12, 9, ParticleTypes.CLOUD, cut(45, 8), knock(1.2, 0.8)),
                noise(SoundEvents.TRIDENT_THUNDER, 0.7)));
        add(WeaponType.GREAT_AXE, Map.of("damage", 0.08F), Map.of("last_stand", 0.12F, "life_steal", 0.02F),
            new WeaponArt("great_axe_combo", 0,
                nova(4.5, ParticleTypes.SWEEP_ATTACK, cut(7, 1.2)),
                noise(SoundEvents.PLAYER_ATTACK_SWEEP, 0.6)),
            new WeaponArt("great_axe_technique", 11,
                slam(0.9, 0.9, 5, ParticleTypes.CRIT, cut(18, 2.6), knock(0.6, 0.6)),
                noise(SoundEvents.RAVAGER_ATTACK, 0.7)),
            new WeaponArt("great_axe_sneak", 5,
                struck(ParticleTypes.CLOUD, cut(3, 0.5), knock(2, 0.5)),
                noise(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.7)),
            new WeaponArt("great_axe_finisher", 4,
                blast(6, ParticleTypes.DAMAGE_INDICATOR, curse(MobEffects.WEAKNESS, 6, 2), curse(MobEffects.SLOWNESS, 4, 2)),
                noise(SoundEvents.RAVAGER_ROAR, 1.3)),
            new WeaponArt("great_axe_legend", 70,
                undying(6),
                aura(6.5, 9, ParticleTypes.SWEEP_ATTACK, cut(12, 2), drain(0.8, 0.06)),
                nova(9, ParticleTypes.DAMAGE_INDICATOR, cut(18, 3), knock(0.6, 0.6)),
                noise(SoundEvents.RAVAGER_ROAR, 0.5)));
        add(WeaponType.HAMMER, Map.of("frost", 0.1F, "damage", 0.04F), Map.of("giant_slayer", 0.18F),
            new WeaponArt("hammer_combo", 0,
                blast(4, ParticleTypes.CRIT, cut(6, 1), curse(MobEffects.SLOWNESS, 3, 2)),
                noise(SoundEvents.MACE_SMASH_GROUND, 1.0)),
            new WeaponArt("hammer_technique", 12,
                slam(1.2, 0.5, 6.5, ParticleTypes.LAVA, cut(18, 2.6), burn(4), knock(0.7, 0.8)),
                noise(SoundEvents.MACE_SMASH_AIR, 0.7)),
            new WeaponArt("hammer_sneak", 5,
                struck(ParticleTypes.CRIT, cut(4, 0.6), curse(MobEffects.WEAKNESS, 8, 3)),
                noise(SoundEvents.SKELETON_HURT, 0.6)),
            new WeaponArt("hammer_finisher", 4,
                blast(5, ParticleTypes.EXPLOSION, cut(8, 1.4), knock(1.2, 0.5)),
                noise(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.0)),
            new WeaponArt("hammer_legend", 75,
                meteor(20, 10, ParticleTypes.LAVA, cut(40, 5.5), burn(8), knock(1.5, 1)),
                field(20, 7, 7, ParticleTypes.FLAME, hurt(6, 1.1)),
                self(MobEffects.RESISTANCE, 8, 1),
                noise(SoundEvents.TRIDENT_THUNDER, 0.6)));
        add(WeaponType.SPEAR, Map.of("damage", 0.06F, "crit_chance", 0.04F), Map.of("projectile_reduction", 0.15F, "damage_reduction", 0.04F),
            new WeaponArt("spear_combo", 0,
                beam(7, ParticleTypes.CRIT, cut(6, 1)),
                noise(SoundEvents.TRIDENT_THROW, 1.3)),
            new WeaponArt("spear_technique", 10,
                slam(0.95, 1.3, 4, ParticleTypes.CRIT, cut(15, 2.2), curse(MobEffects.SLOWNESS, 2, 2)),
                noise(SoundEvents.TRIDENT_RIPTIDE_2, 1.1)),
            new WeaponArt("spear_sneak", 4,
                cone(5, 0.6, ParticleTypes.CLOUD, cut(3, 0.5), knock(1.4, 0.2)),
                noise(SoundEvents.TRIDENT_RETURN, 0.8)),
            new WeaponArt("spear_finisher", 4,
                beam(10, ParticleTypes.CRIT, cut(10, 1.8)),
                noise(SoundEvents.TRIDENT_HIT, 0.7)),
            new WeaponArt("spear_legend", 65,
                rain(28, 7, 8, ParticleTypes.END_ROD, cut(12, 2), curse(MobEffects.SLOWNESS, 1, 1)),
                beam(30, ParticleTypes.END_ROD, cut(20, 3)),
                noise(SoundEvents.TRIDENT_THUNDER, 1.4)));
        add(WeaponType.SCYTHE, Map.of("life_steal", 0.04F), Map.of("executioner", 1.0F, "withering", 0.08F),
            new WeaponArt("scythe_combo", 0,
                cone(5, 0.75, ParticleTypes.SCULK_SOUL, cut(5, 0.9), drain(1.2, 0.12)),
                noise(SoundEvents.PLAYER_ATTACK_SWEEP, 0.5)),
            new WeaponArt("scythe_technique", 11,
                nova(8, ParticleTypes.SOUL_FIRE_FLAME, hurt(11, 1.8), pull(1.3), drain(1.6, 0.18)),
                noise(SoundEvents.SOUL_ESCAPE, 0.5)),
            new WeaponArt("scythe_sneak", 4,
                struck(ParticleTypes.SQUID_INK, cut(3, 0.5), curse(MobEffects.SLOWNESS, 4, 4), curse(MobEffects.WITHER, 5, 1)),
                noise(SoundEvents.TRIDENT_RETURN, 0.5)),
            new WeaponArt("scythe_finisher", 4,
                struck(ParticleTypes.SCULK_SOUL, drain(6, 0.8)),
                self(MobEffects.ABSORPTION, 8, 0),
                noise(SoundEvents.WITHER_AMBIENT, 1.7)),
            new WeaponArt("scythe_legend", 70,
                undying(10),
                aura(9, 10, ParticleTypes.SOUL_FIRE_FLAME, finish(6, 1.1), drain(0.8, 0.06), curse(MobEffects.WITHER, 3, 1)),
                nova(10, ParticleTypes.SCULK_SOUL, hurt(16, 2.6), curse(MobEffects.SLOWNESS, 4, 3)),
                noise(SoundEvents.WITHER_SPAWN, 0.8)));
        add(WeaponType.STAFF, Map.of("damage", 0.06F, "crit_chance", 0.05F), Map.of("frost", 0.1F, "ignite", 0.1F),
            new WeaponArt("staff_combo", 0,
                blast(4, ParticleTypes.WITCH, hurt(6, 1)),
                noise(SoundEvents.AMETHYST_BLOCK_CHIME, 0.8)),
            new WeaponArt("staff_technique", 8,
                hunters(17, 6, dust(0x5CC8FF), hurt(8, 1.4)),
                noise(SoundEvents.ILLUSIONER_CAST_SPELL, 1.4)),
            new WeaponArt("staff_sneak", 5,
                struck(ParticleTypes.WITCH, hurt(3, 0.5), curse(MobEffects.WEAKNESS, 6, 1), drain(2, 0.25)),
                self(MobEffects.REGENERATION, 4, 0),
                noise(SoundEvents.ENCHANTMENT_TABLE_USE, 1.4)),
            new WeaponArt("staff_finisher", 4,
                blast(6, ParticleTypes.REVERSE_PORTAL, hurt(11, 1.9)),
                noise(SoundEvents.ILLUSIONER_MIRROR_MOVE, 0.7)),
            new WeaponArt("staff_legend", 60,
                rain(30, 8, 9, ParticleTypes.FLAME, hurt(9, 1.6), burn(4)),
                rain(30, 8, 9, ParticleTypes.SNOWFLAKE, hurt(3, 0.5), freeze()),
                hunters(22, 9, ParticleTypes.ELECTRIC_SPARK, hurt(9, 1.5)),
                noise(SoundEvents.EVOKER_PREPARE_SUMMON, 0.8)));
        add(WeaponType.DAGGER, Map.of("crit_chance", 0.1F), Map.of("venom", 0.12F, "crit_damage", 0.15F),
            new WeaponArt("dagger_combo", 0,
                struck(ParticleTypes.CRIT, cut(4, 0.7), curse(MobEffects.POISON, 5, 2)),
                noise(SoundEvents.PLAYER_ATTACK_WEAK, 1.6)),
            new WeaponArt("dagger_technique", 7,
                dash(12, ParticleTypes.SQUID_INK, cut(12, 1.9)),
                vanish(3),
                self(MobEffects.SPEED, 4, 2),
                noise(SoundEvents.ENDERMAN_TELEPORT, 1.4)),
            new WeaponArt("dagger_sneak", 4,
                struck(ParticleTypes.DAMAGE_INDICATOR, cut(9, 1.6)),
                noise(SoundEvents.PLAYER_ATTACK_CRIT, 1.3)),
            new WeaponArt("dagger_finisher", 4,
                struck(ParticleTypes.LARGE_SMOKE),
                vanish(4),
                self(MobEffects.SPEED, 5, 2),
                noise(SoundEvents.FIRE_EXTINGUISH, 1.4)),
            new WeaponArt("dagger_legend", 55,
                vanish(8),
                self(MobEffects.SPEED, 8, 3),
                hunters(14, 8, ParticleTypes.SQUID_INK, cut(11, 1.9), curse(MobEffects.POISON, 4, 2)),
                noise(SoundEvents.ILLUSIONER_PREPARE_MIRROR, 0.6)));
        add(WeaponType.BOW, Map.of("crit_chance", 0.07F), Map.of("crit_damage", 0.25F),
            new WeaponArt("bow_combo", 0,
                blast(4, ParticleTypes.CRIT, cut(5, 0.8)),
                noise(SoundEvents.FIREWORK_ROCKET_BLAST, 1.5)),
            new WeaponArt("bow_technique", 9,
                beam(40, ParticleTypes.CLOUD, cut(14, 2.2), knock(0.7, 0.2)),
                noise(SoundEvents.ARROW_SHOOT, 0.5)),
            new WeaponArt("bow_sneak", 5,
                struck(ParticleTypes.CRIT, curse(MobEffects.SLOWNESS, 4, 6), curse(MobEffects.GLOWING, 6, 0)),
                noise(SoundEvents.ARROW_HIT, 0.6)),
            new WeaponArt("bow_finisher", 4,
                struck(ParticleTypes.CRIT),
                blast(8, ParticleTypes.CRIT, cut(9, 1.5)),
                noise(SoundEvents.ARROW_HIT_PLAYER, 0.8)),
            new WeaponArt("bow_legend", 60,
                rain(40, 9, 9, ParticleTypes.CRIT, cut(10, 1.7)),
                rain(40, 5, 9, ParticleTypes.END_ROD, cut(5, 0.8)),
                noise(SoundEvents.ARROW_SHOOT, 0.4)));
        add(WeaponType.CROSSBOW, Map.of("damage", 0.08F), Map.of("giant_slayer", 0.15F, "crit_chance", 0.04F),
            new WeaponArt("crossbow_combo", 0,
                blast(4.5, ParticleTypes.EXPLOSION, cut(7, 1.2), knock(0.6, 0.4)),
                noise(SoundEvents.GENERIC_EXPLODE, 1.5)),
            new WeaponArt("crossbow_technique", 8,
                cone(13, 0.35, ParticleTypes.CRIT, cut(15, 2.3), knock(0.8, 0.2)),
                noise(SoundEvents.CROSSBOW_SHOOT, 0.6)),
            new WeaponArt("crossbow_sneak", 6,
                struck(ParticleTypes.LARGE_SMOKE, curse(MobEffects.BLINDNESS, 5, 0), confuse()),
                vanish(3),
                noise(SoundEvents.FIRE_EXTINGUISH, 0.9)),
            new WeaponArt("crossbow_finisher", 4,
                blast(6, ParticleTypes.LAVA, cut(12, 2), burn(5)),
                noise(SoundEvents.GENERIC_EXPLODE, 1.0)),
            new WeaponArt("crossbow_legend", 65,
                hunters(26, 9, ParticleTypes.CRIT, cut(11, 1.9), knock(0.3, 0.1)),
                self(MobEffects.RESISTANCE, 9, 1),
                noise(SoundEvents.CROSSBOW_LOADING_END, 0.5)));
        add(WeaponType.SHIELD, Map.of("damage_reduction", 0.06F), Map.of("thornhide", 1.0F, "projectile_reduction", 0.15F),
            new WeaponArt("shield_combo", 0,
                nova(4.5, ParticleTypes.ENCHANTED_HIT, cut(6, 1), knock(0.8, 0.3)),
                noise(SoundEvents.ANVIL_LAND, 1.0)),
            new WeaponArt("shield_technique", 9,
                dash(10, ParticleTypes.CRIT, cut(12, 1.8), knock(1.4, 0.4), curse(MobEffects.SLOWNESS, 3, 3)),
                self(MobEffects.RESISTANCE, 3, 1),
                noise(SoundEvents.ANVIL_LAND, 0.7)),
            new WeaponArt("shield_sneak", 6,
                self(MobEffects.RESISTANCE, 3, 1),
                self(MobEffects.ABSORPTION, 6, 0),
                noise(SoundEvents.ARMOR_EQUIP_NETHERITE, 0.8)),
            new WeaponArt("shield_finisher", 4,
                blast(4, ParticleTypes.CRIT, cut(8, 1.3), knock(1, 0.4)),
                noise(SoundEvents.MACE_SMASH_GROUND, 1.3)),
            new WeaponArt("shield_legend", 70,
                allies(16, MobEffects.RESISTANCE, 12, 2),
                allies(16, MobEffects.ABSORPTION, 15, 3),
                mend(16, ParticleTypes.END_ROD, 8, 1),
                field(0, 9, 10, ParticleTypes.END_ROD, hurt(6, 1.1), knock(0.5, 0.2)),
                noise(SoundEvents.BEACON_ACTIVATE, 0.9)));
        add(WeaponType.SWORD, Map.of("crit_chance", 0.08F), Map.of("damage", 0.08F, "damage_reduction", 0.04F),
            new WeaponArt("sword_combo", 0,
                cone(4.5, 0.6, ParticleTypes.SWEEP_ATTACK, cut(5, 0.8)),
                noise(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2)),
            new WeaponArt("sword_technique", 10,
                dash(9, ParticleTypes.SWEEP_ATTACK, cut(10, 1.6)),
                aura(3.6, 2.5, ParticleTypes.CRIT, cut(5, 0.8)),
                noise(SoundEvents.TRIDENT_RIPTIDE_1, 1.4)),
            new WeaponArt("sword_sneak", 4,
                cone(4, 0.7, ParticleTypes.SWEEP_ATTACK, cut(4, 0.6), curse(MobEffects.SLOWNESS, 3, 3)),
                noise(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8)),
            new WeaponArt("sword_finisher", 4,
                struck(ParticleTypes.CRIT),
                self(MobEffects.SPEED, 4, 1),
                noise(SoundEvents.PLAYER_ATTACK_CRIT, 0.7)),
            new WeaponArt("sword_legend", 60,
                self(MobEffects.SPEED, 8, 2),
                hunters(11, 8, ParticleTypes.SWEEP_ATTACK, cut(9, 1.6)),
                aura(5, 8, ParticleTypes.CRIT, cut(7, 1.2)),
                noise(SoundEvents.PLAYER_ATTACK_CRIT, 0.5)));
        add(WeaponType.AXE, Map.of("life_steal", 0.03F), Map.of("executioner", 1.0F),
            new WeaponArt("axe_combo", 0,
                struck(ParticleTypes.DAMAGE_INDICATOR, cut(6, 1), curse(MobEffects.WITHER, 4, 1)),
                noise(SoundEvents.PLAYER_ATTACK_STRONG, 0.8)),
            new WeaponArt("axe_technique", 10,
                aura(4, 4, ParticleTypes.SWEEP_ATTACK, cut(8, 1.3)),
                self(MobEffects.SPEED, 4, 1),
                noise(SoundEvents.PLAYER_ATTACK_SWEEP, 0.7)),
            new WeaponArt("axe_sneak", 4,
                struck(ParticleTypes.CRIT, cut(3, 0.5), pull(2), curse(MobEffects.SLOWNESS, 2, 2)),
                noise(SoundEvents.CHAIN_PLACE, 0.8)),
            new WeaponArt("axe_finisher", 4,
                struck(ParticleTypes.DAMAGE_INDICATOR, drain(3, 0.4)),
                noise(SoundEvents.WOOD_BREAK, 0.6)),
            new WeaponArt("axe_legend", 60,
                cleanse(),
                self(MobEffects.STRENGTH, 10, 2),
                self(MobEffects.HASTE, 10, 2),
                aura(4.5, 10, ParticleTypes.DAMAGE_INDICATOR, cut(8, 1.3), drain(0.6, 0.05)),
                noise(SoundEvents.RAVAGER_ROAR, 0.8)));
        add(WeaponType.FISTS, Map.of("damage_reduction", 0.08F), Map.of("crit_chance", 0.08F, "life_steal", 0.03F),
            new WeaponArt("fists_combo", 0,
                struck(ParticleTypes.CLOUD, cut(5, 1), knock(1.6, 0.4)),
                noise(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.9)),
            new WeaponArt("fists_technique", 8,
                hunters(6, 4, ParticleTypes.CRIT, cut(8, 1.5)),
                self(MobEffects.SPEED, 4, 1),
                noise(SoundEvents.PLAYER_ATTACK_STRONG, 1.2)),
            new WeaponArt("fists_sneak", 4,
                struck(ParticleTypes.CLOUD, cut(4, 0.8), knock(0.2, 1.3)),
                noise(SoundEvents.PLAYER_ATTACK_STRONG, 0.7)),
            new WeaponArt("fists_finisher", 4,
                blast(6, ParticleTypes.CRIT, curse(MobEffects.SLOWNESS, 3, 5), curse(MobEffects.NAUSEA, 5, 0)),
                noise(SoundEvents.ANVIL_LAND, 0.8)),
            new WeaponArt("fists_legend", 60,
                beam(14, ParticleTypes.EXPLOSION, cut(110, 16), knock(3, 1)),
                nova(6, ParticleTypes.CLOUD, cut(40, 6), knock(1.2, 0.6)),
                self(MobEffects.STRENGTH, 10, 2),
                noise(SoundEvents.WARDEN_SONIC_BOOM, 0.7)));
    }

    private WeaponArts() {
    }

    private static void add(WeaponType type, Map<String, Float> passive1, Map<String, Float> passive2, WeaponArt combo, WeaponArt technique, WeaponArt sneak, WeaponArt finisher, WeaponArt legend) {
        ARTS.put(type, new Arts(passive1, passive2, combo, technique, sneak, finisher, legend));
    }

    static Arts of(WeaponType type) {
        return ARTS.get(type);
    }

    /** The ability behind a reward, or null for passive ones. */
    public static @Nullable WeaponArt art(WeaponType type, Mastery.Reward reward) {
        Arts arts = of(type);
        return switch (reward) {
            case COMBO -> arts.combo;
            case TECHNIQUE -> arts.technique;
            case SNEAK -> arts.sneak;
            case FINISHER -> arts.finisher;
            case LEGEND -> arts.legend;
            case PASSIVE_1, PASSIVE_2 -> null;
        };
    }

    private static String passiveKey(WeaponType type, Mastery.Reward reward) {
        return "mastery.relicbound." + type.getSerializedName() + "." + reward.name().toLowerCase(Locale.ROOT);
    }

    public static Component rewardName(WeaponType type, Mastery.Reward reward) {
        WeaponArt art = art(type, reward);
        return art == null ? Component.translatable(passiveKey(type, reward)) : art.displayName();
    }

    public static Component rewardDescription(WeaponType type, Mastery.Reward reward) {
        WeaponArt art = art(type, reward);
        return art == null ? Component.translatable(passiveKey(type, reward) + ".description") : art.description();
    }
}
