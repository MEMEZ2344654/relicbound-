package com.relicbound.armor;

import com.relicbound.Relicbound;
import com.relicbound.armor.ArmorSet.BonusAttribute;
import com.relicbound.armor.ability.EclipseAbility;
import com.relicbound.armor.ability.FlameNovaAbility;
import com.relicbound.armor.ability.OvergrowthAbility;
import com.relicbound.armor.ability.RuneWardAbility;
import com.relicbound.armor.ability.SkyfallAbility;
import com.relicbound.armor.ability.ThunderstrikeAbility;
import com.relicbound.armor.ability.TidalSurgeAbility;
import com.relicbound.armor.ability.VoidStepAbility;
import com.relicbound.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.List;

/** All armor sets, in the order the armor bench lists them. */
public final class ArmorSets {
    public static final ArmorSet RUNESTEEL = new ArmorSet(
        "runesteel",
        ArmorSet.material("runesteel", 25, 2, 5, 7, 2, 14, SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.0F),
        new ArmorDesign(0xB98CFF, Emblem.RUNE), 0x4FB0B5,
        () -> ModItems.RUNE_PLATE.get(),
        List.of(new MaterialCost(() -> ModItems.RUNE_PLATE.get(), 8), new MaterialCost(() -> ModItems.RUNESTEEL_INGOT.get(), 8)),
        new RuneWardAbility(),
        List.of(
            new BonusAttribute(Attributes.MAX_HEALTH, 4.0, Operation.ADD_VALUE),
            new BonusAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.2, Operation.ADD_VALUE)
        ),
        SetBonus.NONE,
        false,
        1,
        null
    );

    public static final ArmorSet EMBERFORGED = new ArmorSet(
        "emberforged",
        ArmorSet.material("emberforged", 33, 3, 6, 8, 3, 12, SoundEvents.ARMOR_EQUIP_NETHERITE, 1.0F, 0.0F),
        new ArmorDesign(0xFFC23C, Emblem.FLAME), 0x9E2B1F,
        () -> ModItems.EMBER_CORE.get(),
        List.of(new MaterialCost(() -> ModItems.EMBER_CORE.get(), 8), new MaterialCost(() -> ModItems.RUNESTEEL_INGOT.get(), 16)),
        new FlameNovaAbility(),
        List.of(),
        new SetBonus() {
            @Override
            public void tick(ServerPlayer player) {
                SetBonus.giveEffects(player, List.of(MobEffects.FIRE_RESISTANCE));
            }

            @Override
            public void onHurt(ServerPlayer player, DamageSource source) {
                if (source.isDirect() && source.getEntity() instanceof LivingEntity attacker && attacker != player) {
                    attacker.igniteForSeconds(3.0F);
                }
            }
        },
        true,
        10,
        unlock("emberforged")
    );

    public static final ArmorSet TIDEWARDEN = new ArmorSet(
        "tidewarden",
        ArmorSet.material("tidewarden", 33, 3, 6, 8, 3, 15, SoundEvents.ARMOR_EQUIP_TURTLE, 1.5F, 0.0F),
        new ArmorDesign(0xF2DFA8, Emblem.WAVE), 0x1F6FA8,
        () -> ModItems.TIDE_PEARL.get(),
        List.of(new MaterialCost(() -> ModItems.TIDE_PEARL.get(), 8), new MaterialCost(() -> ModItems.RUNESTEEL_INGOT.get(), 16)),
        new TidalSurgeAbility(),
        List.of(
            new BonusAttribute(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.8, Operation.ADD_VALUE),
            new BonusAttribute(Attributes.SUBMERGED_MINING_SPEED, 0.8, Operation.ADD_VALUE)
        ),
        SetBonus.effects(List.of(MobEffects.WATER_BREATHING)),
        false,
        14,
        unlock("tidewarden")
    );

    public static final ArmorSet STORMCALLER = new ArmorSet(
        "stormcaller",
        ArmorSet.material("stormcaller", 30, 3, 6, 7, 3, 18, SoundEvents.ARMOR_EQUIP_CHAIN, 1.0F, 0.0F),
        new ArmorDesign(0x7DF3FF, Emblem.BOLT), 0xD8DEE8,
        () -> ModItems.STORM_SHARD.get(),
        List.of(new MaterialCost(() -> ModItems.STORM_SHARD.get(), 8), new MaterialCost(() -> ModItems.RUNESTEEL_INGOT.get(), 16)),
        new ThunderstrikeAbility(),
        List.of(new BonusAttribute(Attributes.MOVEMENT_SPEED, 0.15, Operation.ADD_MULTIPLIED_BASE)),
        new SetBonus() {
            @Override
            public boolean ignoresDamage(ServerPlayer player, DamageSource source) {
                return source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_LIGHTNING);
            }
        },
        true,
        12,
        unlock("stormcaller")
    );

    public static final ArmorSet VOIDWALKER = new ArmorSet(
        "voidwalker",
        ArmorSet.material("voidwalker", 40, 3, 6, 8, 3, 16, SoundEvents.ARMOR_EQUIP_NETHERITE, 3.0F, 0.1F),
        new ArmorDesign(0xE25CFF, Emblem.EYE), 0x2A1B47,
        () -> ModItems.VOID_ESSENCE.get(),
        List.of(new MaterialCost(() -> ModItems.VOID_ESSENCE.get(), 8), new MaterialCost(() -> ModItems.RUNESTEEL_INGOT.get(), 24)),
        new VoidStepAbility(),
        List.of(),
        new SetBonus() {
            private static final float DODGE_CHANCE = 0.25F;

            @Override
            public void tick(ServerPlayer player) {
                SetBonus.giveEffects(player, List.of(MobEffects.NIGHT_VISION));
            }

            @Override
            public boolean ignoresDamage(ServerPlayer player, DamageSource source) {
                if (!source.is(DamageTypeTags.IS_PROJECTILE) || player.getRandom().nextFloat() >= DODGE_CHANCE) {
                    return false;
                }
                player.level().sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY(0.5), player.getZ(), 30, 0.3, 0.6, 0.3, 0.05);
                player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.5F, 1.6F);
                return true;
            }
        },
        true,
        25,
        unlock("voidwalker")
    );

    public static final ArmorSet GLOAMWEAVER = new ArmorSet(
        "gloamweaver",
        ArmorSet.material("gloamweaver", 38, 3, 6, 8, 3, 18, SoundEvents.ARMOR_EQUIP_NETHERITE, 2.5F, 0.0F),
        new ArmorDesign(0x7DFFD8, Emblem.LEAF), 0x1F5A4C,
        () -> ModItems.WILDHEART.get(),
        List.of(new MaterialCost(() -> ModItems.WILDHEART.get(), 4), new MaterialCost(() -> ModItems.VERDITE_INGOT.get(), 24)),
        new OvergrowthAbility(),
        List.of(new BonusAttribute(Attributes.MAX_HEALTH, 4.0, Operation.ADD_VALUE)),
        new SetBonus() {
            private static final int CALM_TICKS = 100;

            @Override
            public void tick(ServerPlayer player) {
                player.removeEffect(MobEffects.POISON);
                if (player.tickCount - player.getLastHurtByMobTimestamp() > CALM_TICKS && player.getHealth() < player.getMaxHealth()) {
                    player.heal(1.0F);
                }
            }
        },
        true,
        20,
        unlock("gloamweaver")
    );

    public static final ArmorSet SKYBREAKER = new ArmorSet(
        "skybreaker",
        ArmorSet.material("skybreaker", 40, 3, 6, 8, 3, 20, SoundEvents.ARMOR_EQUIP_ELYTRA, 3.0F, 0.05F),
        new ArmorDesign(0xFFE07A, Emblem.WING), 0xDCEBF7,
        () -> ModItems.TEMPEST_CORE.get(),
        List.of(new MaterialCost(() -> ModItems.TEMPEST_CORE.get(), 4), new MaterialCost(() -> ModItems.ZEPHYRITE_INGOT.get(), 24)),
        new SkyfallAbility(),
        List.of(
            new BonusAttribute(Attributes.JUMP_STRENGTH, 0.35, Operation.ADD_MULTIPLIED_BASE),
            new BonusAttribute(Attributes.MOVEMENT_SPEED, 0.12, Operation.ADD_MULTIPLIED_BASE)
        ),
        new SetBonus() {
            @Override
            public boolean ignoresDamage(ServerPlayer player, DamageSource source) {
                return source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_LIGHTNING);
            }
        },
        true,
        30,
        unlock("skybreaker")
    );

    public static final ArmorSet UMBRAL_SOVEREIGN = new ArmorSet(
        "umbral_sovereign",
        ArmorSet.material("umbral_sovereign", 48, 4, 7, 9, 4, 20, SoundEvents.ARMOR_EQUIP_NETHERITE, 4.0F, 0.1F),
        new ArmorDesign(0xC77BFF, Emblem.CROWN), 0x17121F,
        () -> ModItems.UNMADE_FRAGMENT.get(),
        List.of(new MaterialCost(() -> ModItems.UNMADE_FRAGMENT.get(), 4), new MaterialCost(() -> ModItems.UMBRITE_INGOT.get(), 24)),
        new EclipseAbility(),
        List.of(
            new BonusAttribute(Attributes.MAX_HEALTH, 8.0, Operation.ADD_VALUE),
            new BonusAttribute(Attributes.ATTACK_DAMAGE, 0.12, Operation.ADD_MULTIPLIED_BASE)
        ),
        new SetBonus() {
            private static final float FADE_CHANCE = 0.12F;

            @Override
            public void tick(ServerPlayer player) {
                player.removeEffect(MobEffects.DARKNESS);
                player.removeEffect(MobEffects.BLINDNESS);
            }

            @Override
            public boolean ignoresDamage(ServerPlayer player, DamageSource source) {
                if (source.getEntity() == null || source.getEntity() == player || player.getRandom().nextFloat() >= FADE_CHANCE) {
                    return false;
                }
                player.level().sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY(0.5), player.getZ(), 24, 0.3, 0.7, 0.3, 0.02);
                player.level().playSound(null, player.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.5F, 0.6F);
                return true;
            }
        },
        true,
        40,
        unlock("umbral_sovereign")
    );

    public static final List<ArmorSet> ALL = List.of(RUNESTEEL, EMBERFORGED, TIDEWARDEN, STORMCALLER, VOIDWALKER, GLOAMWEAVER, SKYBREAKER, UMBRAL_SOVEREIGN);

    private ArmorSets() {
    }

    private static Identifier unlock(String name) {
        return Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "armor/unlock_" + name);
    }
}
