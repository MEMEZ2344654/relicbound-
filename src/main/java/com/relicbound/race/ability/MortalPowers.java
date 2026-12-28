package com.relicbound.race.ability;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Consumer;

import static com.relicbound.race.ability.Moves.allies;
import static com.relicbound.race.ability.Moves.aura;
import static com.relicbound.race.ability.Moves.beam;
import static com.relicbound.race.ability.Moves.bolt;
import static com.relicbound.race.ability.Moves.burn;
import static com.relicbound.race.ability.Moves.chain;
import static com.relicbound.race.ability.Moves.cleanse;
import static com.relicbound.race.ability.Moves.cone;
import static com.relicbound.race.ability.Moves.confuse;
import static com.relicbound.race.ability.Moves.curse;
import static com.relicbound.race.ability.Moves.cut;
import static com.relicbound.race.ability.Moves.dash;
import static com.relicbound.race.ability.Moves.drain;
import static com.relicbound.race.ability.Moves.dust;
import static com.relicbound.race.ability.Moves.field;
import static com.relicbound.race.ability.Moves.hunters;
import static com.relicbound.race.ability.Moves.hurt;
import static com.relicbound.race.ability.Moves.knock;
import static com.relicbound.race.ability.Moves.mend;
import static com.relicbound.race.ability.Moves.meteor;
import static com.relicbound.race.ability.Moves.noise;
import static com.relicbound.race.ability.Moves.nova;
import static com.relicbound.race.ability.Moves.pieces;
import static com.relicbound.race.ability.Moves.power;
import static com.relicbound.race.ability.Moves.rain;
import static com.relicbound.race.ability.Moves.self;
import static com.relicbound.race.ability.Moves.show;
import static com.relicbound.race.ability.Moves.slam;
import static com.relicbound.race.ability.Moves.spring;
import static com.relicbound.race.ability.Moves.undying;
import static com.relicbound.race.ability.Moves.vanish;
import static com.relicbound.race.ability.Moves.wave;

/** What humans, elves, dark elves, dwarves, orcs and goblins can learn in their trees. The numbers are damage and additional damage per level of the power. */
final class MortalPowers {
    private MortalPowers() {
    }

    static void register(Consumer<RacialAbility> register) {
        // --- Human ---
        register.accept(power("valiant_charge", 5,
            dash(10, ParticleTypes.CRIT, cut(8, 1.4), knock(0.9, 0.35)),
            noise(SoundEvents.RAID_HORN, 1.7)));
        register.accept(power("banner_of_hope", 16,
            spring(7, 10, ParticleTypes.WAX_ON, 2, 0.2),
            field(0, 7, 10, dust(0xF0C860), curse(MobEffects.WEAKNESS, 3, 1), curse(MobEffects.SLOWNESS, 2, 0)),
            noise(SoundEvents.BELL_RESONATE, 1.2)));
        register.accept(power("hundred_blades", 9,
            aura(4.2, 5, ParticleTypes.SWEEP_ATTACK, cut(6, 1.1)),
            noise(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8)));
        register.accept(power("iron_will", 18,
            cleanse(),
            self(MobEffects.RESISTANCE, 8, 1),
            self(MobEffects.ABSORPTION, 15, 2),
            show(ParticleTypes.ENCHANTED_HIT, 1.5, 50),
            noise(SoundEvents.ANVIL_LAND, 1.5)));
        register.accept(power("verdict_of_heroes", 14,
            meteor(24, 5, ParticleTypes.END_ROD, cut(20, 2.8), knock(0.8, 0.5), curse(MobEffects.SLOWNESS, 3, 3)),
            noise(SoundEvents.TRIDENT_THUNDER, 1.5)));
        register.accept(power("legend_of_mankind", 45,
            undying(12),
            allies(16, MobEffects.STRENGTH, 14, 2),
            allies(16, MobEffects.SPEED, 14, 1),
            allies(16, MobEffects.REGENERATION, 14, 1),
            wave(14, ParticleTypes.WAX_ON, hurt(24, 3.5), knock(1.2, 0.5)),
            noise(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0)));

        // --- Elf ---
        register.accept(power("thorn_snare", 6,
            field(18, 3.5, 5, pieces(Blocks.MANGROVE_ROOTS), hurt(3, 0.6), curse(MobEffects.SLOWNESS, 2, 4), curse(MobEffects.POISON, 3, 0)),
            noise(SoundEvents.AZALEA_LEAVES_PLACE, 0.7)));
        register.accept(power("starfall_arrow", 7,
            beam(34, ParticleTypes.END_ROD, hurt(13, 2.2), curse(MobEffects.GLOWING, 6, 0)),
            noise(SoundEvents.ARROW_SHOOT, 0.5),
            noise(SoundEvents.AMETHYST_BLOCK_CHIME, 1.5)));
        register.accept(power("leaf_storm", 10,
            aura(5, 6, ParticleTypes.CHERRY_LEAVES, cut(5, 1)),
            self(MobEffects.SPEED, 6, 1),
            noise(SoundEvents.BREEZE_WIND_CHARGE_BURST, 1.2)));
        register.accept(power("gift_of_the_grove", 14,
            cleanse(),
            mend(12, ParticleTypes.HAPPY_VILLAGER, 8, 0.8),
            allies(12, MobEffects.REGENERATION, 8, 1),
            noise(SoundEvents.BONE_MEAL_USE, 0.7)));
        register.accept(power("silver_hunt", 14,
            hunters(18, 8, dust(0xDDEBFF), hurt(8, 1.4), curse(MobEffects.SLOWNESS, 1, 1)),
            noise(SoundEvents.ILLUSIONER_PREPARE_MIRROR, 1.3)));
        register.accept(power("wrath_of_the_elder_wood", 42,
            wave(16, pieces(Blocks.MOSS_BLOCK), hurt(24, 3.6), curse(MobEffects.SLOWNESS, 6, 5), curse(MobEffects.POISON, 8, 1)),
            field(0, 12, 8, ParticleTypes.HAPPY_VILLAGER, hurt(4, 0.8)),
            spring(12, 8, ParticleTypes.CHERRY_LEAVES, 2, 0.3),
            noise(SoundEvents.WARDEN_ROAR, 1.6)));

        // --- Dark elf ---
        register.accept(power("shadow_bolt", 3,
            bolt(22, ParticleTypes.WITCH, hurt(9, 1.7), curse(MobEffects.BLINDNESS, 3, 0), confuse()),
            noise(SoundEvents.SHULKER_SHOOT, 0.7)));
        register.accept(power("web_of_night", 9,
            rain(18, 4.5, 5, ParticleTypes.ITEM_COBWEB, hurt(3, 0.7), curse(MobEffects.SLOWNESS, 2, 4), curse(MobEffects.POISON, 4, 1)),
            noise(SoundEvents.SPIDER_AMBIENT, 0.6)));
        register.accept(power("umbral_blades", 9,
            aura(4.2, 6, dust(0x6A3AC8), cut(6, 1.1), curse(MobEffects.WITHER, 2, 1)),
            noise(SoundEvents.TRIDENT_RETURN, 0.6)));
        register.accept(power("living_shadow", 8,
            dash(16, ParticleTypes.SQUID_INK, cut(9, 1.5)),
            vanish(6),
            self(MobEffects.SPEED, 6, 1),
            noise(SoundEvents.ENDERMAN_TELEPORT, 0.6)));
        register.accept(power("spider_queens_kiss", 11,
            chain(20, 8, dust(0x8AE03A), hurt(12, 2), curse(MobEffects.POISON, 10, 2), curse(MobEffects.WEAKNESS, 8, 1)),
            noise(SoundEvents.SPIDER_HURT, 0.6)));
        register.accept(power("eternal_eclipse", 42,
            vanish(3),
            self(MobEffects.STRENGTH, 10, 2),
            aura(11, 10, ParticleTypes.LARGE_SMOKE, hurt(8, 1.5), curse(MobEffects.DARKNESS, 3, 0), curse(MobEffects.SLOWNESS, 2, 1), drain(0.4, 0.02)),
            noise(SoundEvents.WARDEN_SONIC_CHARGE, 0.6)));

        // --- Dwarf ---
        register.accept(power("hammer_throw", 5,
            beam(20, ParticleTypes.CRIT, cut(10, 1.7), knock(0.9, 0.3), curse(MobEffects.SLOWNESS, 2, 2)),
            noise(SoundEvents.TRIDENT_THROW, 0.5)));
        register.accept(power("rune_of_warding", 14,
            allies(10, MobEffects.RESISTANCE, 8, 1),
            allies(10, MobEffects.ABSORPTION, 12, 1),
            nova(6, ParticleTypes.ENCHANTED_HIT, hurt(5, 0.8), knock(1.4, 0.4)),
            noise(SoundEvents.ENCHANTMENT_TABLE_USE, 0.6)));
        register.accept(power("magma_vein", 7,
            cone(10, 0.45, ParticleTypes.LAVA, hurt(11, 1.9), burn(7), knock(0.3, 0.5)),
            noise(SoundEvents.LAVA_EXTINGUISH, 0.5),
            noise(SoundEvents.MACE_SMASH_GROUND, 0.6)));
        register.accept(power("mountain_drop", 9,
            slam(1.25, 0.5, 6.5, pieces(Blocks.DEEPSLATE), cut(16, 2.4), knock(0.9, 0.7), curse(MobEffects.SLOWNESS, 3, 3)),
            noise(SoundEvents.DEEPSLATE_BREAK, 0.6)));
        register.accept(power("runic_cannon", 12,
            meteor(32, 6, ParticleTypes.FLAME, cut(22, 3), burn(6), knock(1.1, 0.6)),
            noise(SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 0.5)));
        register.accept(power("heart_of_the_mountain", 45,
            self(MobEffects.RESISTANCE, 12, 2),
            self(MobEffects.ABSORPTION, 20, 4),
            self(MobEffects.STRENGTH, 12, 1),
            aura(9, 10, pieces(Blocks.TUFF), cut(8, 1.5), curse(MobEffects.SLOWNESS, 1, 3)),
            wave(12, ParticleTypes.LAVA, hurt(20, 3), burn(8), knock(0.6, 0.8)),
            noise(SoundEvents.WITHER_BREAK_BLOCK, 0.6)));

        // --- Orc ---
        register.accept(power("skull_toss", 4,
            bolt(18, pieces(Blocks.BONE_BLOCK), cut(10, 1.8), curse(MobEffects.WEAKNESS, 5, 1), knock(0.8, 0.3)),
            noise(SoundEvents.SKELETON_HURT, 0.6)));
        register.accept(power("savage_leap", 6,
            slam(0.75, 1.3, 4.5, ParticleTypes.CRIT, cut(12, 2), knock(0.7, 0.4)),
            noise(SoundEvents.RAVAGER_ATTACK, 0.8)));
        register.accept(power("orcish_whirlwind", 10,
            aura(4.5, 6, ParticleTypes.SWEEP_ATTACK, cut(7, 1.3), knock(0.15, 0.05)),
            self(MobEffects.SPEED, 6, 0),
            noise(SoundEvents.PLAYER_ATTACK_SWEEP, 0.6)));
        register.accept(power("feast_of_battle", 16,
            nova(7, ParticleTypes.DAMAGE_INDICATOR, cut(5, 0.8), drain(2.5, 0.3)),
            self(MobEffects.STRENGTH, 10, 1),
            self(MobEffects.REGENERATION, 6, 1),
            noise(SoundEvents.PLAYER_BURP, 0.6)));
        register.accept(power("earth_shaker", 12,
            wave(14, pieces(Blocks.STONE), cut(18, 2.6), knock(0.5, 0.9), curse(MobEffects.SLOWNESS, 4, 3)),
            noise(SoundEvents.MACE_SMASH_GROUND_HEAVY, 0.5)));
        register.accept(power("avatar_of_war", 45,
            undying(14),
            self(MobEffects.STRENGTH, 14, 3),
            self(MobEffects.SPEED, 14, 1),
            self(MobEffects.HASTE, 14, 2),
            aura(5.5, 14, ParticleTypes.DAMAGE_INDICATOR, cut(7, 1.4), drain(0.6, 0.04)),
            nova(12, ParticleTypes.ANGRY_VILLAGER, hurt(12, 2), curse(MobEffects.WEAKNESS, 10, 2), knock(1.2, 0.4)),
            noise(SoundEvents.RAVAGER_ROAR, 0.5)));

        // --- Goblin ---
        register.accept(power("rusty_knives", 3,
            cone(10, 0.35, ParticleTypes.CRIT, cut(7, 1.3), curse(MobEffects.POISON, 4, 0)),
            noise(SoundEvents.TRIDENT_THROW, 1.7)));
        register.accept(power("stink_bomb", 8,
            field(16, 4.5, 7, dust(0x8AA83A), hurt(3, 0.6), curse(MobEffects.NAUSEA, 6, 0), curse(MobEffects.POISON, 3, 1), confuse()),
            noise(SoundEvents.SPLASH_POTION_BREAK, 0.7)));
        register.accept(power("rocket_boots", 7,
            slam(1.1, 1.5, 5.5, ParticleTypes.FLAME, cut(13, 2), burn(4), knock(1, 0.5)),
            noise(SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.7)));
        register.accept(power("junk_armor", 15,
            self(MobEffects.ABSORPTION, 15, 3),
            self(MobEffects.RESISTANCE, 10, 0),
            aura(2.8, 10, ParticleTypes.SCRAPE, cut(4, 0.8), knock(0.3, 0.1)),
            noise(SoundEvents.ARMOR_EQUIP_IRON, 0.6)));
        register.accept(power("bomb_party", 13,
            rain(24, 6.5, 6, ParticleTypes.EXPLOSION, cut(9, 1.5), burn(3), knock(0.4, 0.4)),
            noise(SoundEvents.TNT_PRIMED, 0.8)));
        register.accept(power("the_big_one", 45,
            self(MobEffects.SPEED, 6, 2),
            meteor(40, 12, ParticleTypes.LAVA, cut(90, 11), burn(10), knock(2, 1)),
            noise(SoundEvents.TNT_PRIMED, 0.4),
            noise(SoundEvents.WITCH_CELEBRATE, 1.4)));
    }
}
