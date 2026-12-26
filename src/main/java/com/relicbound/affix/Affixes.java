package com.relicbound.affix;

import com.relicbound.ability.Ability;
import com.relicbound.ability.BattleCryAbility;
import com.relicbound.ability.FrostBurstAbility;
import com.relicbound.ability.GaleDashAbility;
import com.relicbound.ability.LungeAbility;
import com.relicbound.ability.ArcaneLanceAbility;
import com.relicbound.ability.MinersRushAbility;
import com.relicbound.ability.MoltenWaveAbility;
import com.relicbound.ability.RootSnareAbility;
import com.relicbound.ability.SoulReapAbility;
import com.relicbound.ability.VoidRendAbility;
import com.relicbound.ability.WhirlwindAbility;
import com.relicbound.rarity.GearCategory;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static com.relicbound.rarity.GearCategory.ARMOR;
import static com.relicbound.rarity.GearCategory.MELEE;
import static com.relicbound.rarity.GearCategory.RANGED;
import static com.relicbound.rarity.GearCategory.TOOL;

/** Every affix. Add one here and it can appear on gear right away; its text goes into the language file. */
public final class Affixes {
    private static final Map<String, Affix> ALL = new LinkedHashMap<>();

    private static final Set<GearCategory> WEAPONS = EnumSet.of(MELEE, RANGED);
    private static final Set<GearCategory> EVERYTHING = EnumSet.allOf(GearCategory.class);

    // --- Attributes ------------------------------------------------------------------------------------------------

    public static final Affix ATTACK_DAMAGE = attribute("attack_damage", EnumSet.of(MELEE), Attributes.ATTACK_DAMAGE, Operation.ADD_VALUE, 0.5F, 2.0F);
    public static final Affix ATTACK_SPEED = attribute("attack_speed", EnumSet.of(MELEE), Attributes.ATTACK_SPEED, Operation.ADD_MULTIPLIED_BASE, 0.03F, 0.1F);
    public static final Affix ATTACK_REACH = attribute("attack_reach", EnumSet.of(MELEE), Attributes.ENTITY_INTERACTION_RANGE, Operation.ADD_VALUE, 0.2F, 0.5F);
    public static final Affix MAX_HEALTH = attribute("max_health", EnumSet.of(ARMOR), Attributes.MAX_HEALTH, Operation.ADD_VALUE, 1.0F, 2.0F);
    public static final Affix ARMOR_POINTS = attribute("armor", EnumSet.of(ARMOR), Attributes.ARMOR, Operation.ADD_VALUE, 0.5F, 1.2F);
    public static final Affix TOUGHNESS = attribute("toughness", EnumSet.of(ARMOR), Attributes.ARMOR_TOUGHNESS, Operation.ADD_VALUE, 0.5F, 1.5F);
    public static final Affix KNOCKBACK_RESISTANCE = attribute("knockback_resistance", EnumSet.of(ARMOR), Attributes.KNOCKBACK_RESISTANCE, Operation.ADD_VALUE, 0.03F, 0.08F);
    public static final Affix MOVEMENT_SPEED = attribute("movement_speed", EnumSet.of(ARMOR, RANGED), Attributes.MOVEMENT_SPEED, Operation.ADD_MULTIPLIED_BASE, 0.01F, 0.03F);
    public static final Affix MINING_SPEED = attribute("mining_speed", EnumSet.of(TOOL), Attributes.BLOCK_BREAK_SPEED, Operation.ADD_MULTIPLIED_BASE, 0.05F, 0.15F);
    public static final Affix BLOCK_REACH = attribute("block_reach", EnumSet.of(TOOL), Attributes.BLOCK_INTERACTION_RANGE, Operation.ADD_VALUE, 0.4F, 1.0F);
    public static final Affix LUCK = attribute("luck", EVERYTHING, Attributes.LUCK, Operation.ADD_VALUE, 0.3F, 0.6F);

    // --- Stats -----------------------------------------------------------------------------------------------------

    public static final Affix DAMAGE = add(new Affix("damage", Affix.Type.STAT, WEAPONS, 0.03F, 0.08F, true) {
        @Override
        public float damageBonus(Hit hit, float value) {
            return value;
        }
    });
    /** Used by {@link AffixEvents}, which rolls once for all gear together. */
    public static final Affix CRIT_CHANCE = add(new Affix("crit_chance", Affix.Type.STAT, WEAPONS, 0.03F, 0.08F, true));
    public static final Affix CRIT_DAMAGE = add(new Affix("crit_damage", Affix.Type.STAT, WEAPONS, 0.1F, 0.25F, true));
    public static final Affix LIFE_STEAL = add(new Affix("life_steal", Affix.Type.STAT, WEAPONS, 0.02F, 0.04F, true) {
        @Override
        public void onHit(Hit hit, float value, float damage) {
            hit.attacker().heal(damage * value);
        }
    });
    public static final Affix DAMAGE_REDUCTION = add(new Affix("damage_reduction", Affix.Type.STAT, EnumSet.of(ARMOR), 0.01F, 0.03F, true) {
        @Override
        public float damageReduction(Hit hit, float value) {
            return value;
        }
    });
    public static final Affix PROJECTILE_REDUCTION = add(new Affix("projectile_reduction", Affix.Type.STAT, EnumSet.of(ARMOR), 0.03F, 0.06F, true) {
        @Override
        public float damageReduction(Hit hit, float value) {
            return hit.source().is(DamageTypeTags.IS_PROJECTILE) ? value : 0.0F;
        }
    });
    /** Used by {@link AffixEvents} when a mob drops experience. */
    public static final Affix EXPERIENCE = add(new Affix("experience", Affix.Type.STAT, EVERYTHING, 0.04F, 0.1F, true));
    /** Used when a rarity is rolled for loot. */
    public static final Affix RARITY_FIND = add(new Affix("rarity_find", Affix.Type.STAT, EVERYTHING, 0.04F, 0.1F, true));

    // --- Bonuses that need a situation -----------------------------------------------------------------------------

    public static final Affix NIGHT_HUNTER = damageWhen("night_hunter", WEAPONS, 0.08F, 0.15F, hit -> hit.level().isDarkOutside());
    public static final Affix UNDEAD_SLAYER = damageWhen("undead_slayer", WEAPONS, 0.1F, 0.18F, hit -> hit.target().getType().is(EntityTypeTags.UNDEAD));
    public static final Affix HELLWALKER = damageWhen("hellwalker", WEAPONS, 0.1F, 0.18F, hit -> hit.level().dimension() == Level.NETHER);
    public static final Affix GIANT_SLAYER = damageWhen("giant_slayer", WEAPONS, 0.1F, 0.18F, hit -> hit.target().getMaxHealth() >= 80.0F);
    public static final Affix LAST_STAND = reductionWhen("last_stand", 0.04F, 0.08F, hit -> Hit.healthShare(hit.target()) < 0.35F);
    public static final Affix STEADY = reductionWhen("steady", 0.04F, 0.08F, hit -> hit.target().isShiftKeyDown());
    public static final Affix DEEP_DWELLER = add(new Affix("deep_dweller", Affix.Type.BONUS, EnumSet.of(TOOL), 0.0F, 0.0F, false) {
        @Override
        public void tick(ServerPlayer player, float value) {
            if (player.getY() < 0.0) {
                player.addEffect(new MobEffectInstance(MobEffects.HASTE, 30, 0, true, false, true));
            }
        }
    });

    // --- Perks -----------------------------------------------------------------------------------------------------

    public static final Affix EXECUTIONER = add(new Perk("executioner", WEAPONS) {
        @Override
        public float damageBonus(Hit hit, float value) {
            return Hit.healthShare(hit.target()) < 0.3F ? 0.3F : 0.0F;
        }
    });
    public static final Affix BERSERKER = add(new Perk("berserker", EnumSet.of(MELEE)) {
        @Override
        public float damageBonus(Hit hit, float value) {
            return hit.attacker() == null ? 0.0F : 0.35F * (1.0F - Hit.healthShare(hit.attacker()));
        }
    });
    public static final Affix SHARPSHOOTER = add(new Perk("sharpshooter", EnumSet.of(RANGED)) {
        @Override
        public float damageBonus(Hit hit, float value) {
            return hit.attacker() == null ? 0.0F : Math.min(hit.attacker().distanceTo(hit.target()) * 0.01F, 0.4F);
        }
    });
    public static final Affix FEATHERSTEP = add(new Perk("featherstep", EnumSet.of(ARMOR)) {
        @Override
        public float damageReduction(Hit hit, float value) {
            return hit.source().is(DamageTypeTags.IS_FALL) ? 0.4F : 0.0F;
        }
    });
    public static final Affix THORNHIDE = add(new Perk("thornhide", EnumSet.of(ARMOR)) {
        @Override
        public void onHurt(Hit hit, float value) {
            if (hit.source().isDirect()) {
                hit.attacker().hurtServer(hit.level(), hit.level().damageSources().thorns(hit.target()), 2.0F);
            }
        }
    });
    public static final Affix MAGNETISM = add(new Perk("magnetism", EnumSet.of(ARMOR, TOOL)) {
        private static final double RANGE = 5.0;

        @Override
        public void tick(ServerPlayer player, float value) {
            if (player.isShiftKeyDown() || player.isSpectator()) {
                return;
            }
            for (ItemEntity item : player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(RANGE), item -> !item.hasPickUpDelay())) {
                Vec3 pull = player.position().add(0.0, 0.5, 0.0).subtract(item.position());
                item.setDeltaMovement(pull.normalize().scale(0.35));
                item.hurtMarked = true;
            }
        }
    });
    /** Used by {@link AffixEvents} when a block is mined. */
    public static final Affix TREASURE_HUNTER = add(new Perk("treasure_hunter", EnumSet.of(TOOL)));

    // --- Special effects -------------------------------------------------------------------------------------------

    public static final Affix VENOM = effectOnHit("venom", MobEffects.POISON, 100, 0);
    public static final Affix WITHERING = effectOnHit("withering", MobEffects.WITHER, 80, 0);
    public static final Affix FROST = effectOnHit("frost", MobEffects.SLOWNESS, 80, 1);
    public static final Affix SUNDER = effectOnHit("sunder", MobEffects.WEAKNESS, 100, 0);
    public static final Affix IGNITE = add(new Affix("ignite", Affix.Type.EFFECT, WEAPONS, 0.08F, 0.14F, true) {
        @Override
        public void onHit(Hit hit, float value, float damage) {
            if (happens(hit, value)) {
                hit.target().igniteForSeconds(4.0F);
            }
        }
    });
    public static final Affix CHILLING_GUARD = add(new Affix("chilling_guard", Affix.Type.EFFECT, EnumSet.of(ARMOR), 0.08F, 0.14F, true) {
        @Override
        public void onHurt(Hit hit, float value) {
            if (happens(hit, value)) {
                hit.attacker().addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2), hit.target());
            }
        }
    });
    public static final Affix SECOND_SKIN = add(new Affix("second_skin", Affix.Type.EFFECT, EnumSet.of(ARMOR), 0.05F, 0.1F, true) {
        @Override
        public void onHurt(Hit hit, float value) {
            if (happens(hit, value)) {
                hit.target().addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
            }
        }
    });
    public static final Affix MINERS_LIGHT = add(new Affix("miners_light", Affix.Type.EFFECT, EnumSet.of(TOOL), 0.0F, 0.0F, false) {
        @Override
        public void tick(ServerPlayer player, float value) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, true));
        }
    });

    // --- Curses, only on Cursed gear -------------------------------------------------------------------------------

    public static final Affix FRAIL = curse("frail", EVERYTHING, Attributes.MAX_HEALTH, Operation.ADD_VALUE, -2.0F, -1.0F);
    public static final Affix HEAVY = curse("heavy", EVERYTHING, Attributes.MOVEMENT_SPEED, Operation.ADD_MULTIPLIED_BASE, -0.03F, -0.015F);
    public static final Affix BRITTLE = curse("brittle", EVERYTHING, Attributes.ARMOR, Operation.ADD_VALUE, -1.5F, -0.5F);
    public static final Affix SLUGGISH = curse("sluggish", EnumSet.of(MELEE, TOOL), Attributes.ATTACK_SPEED, Operation.ADD_MULTIPLIED_BASE, -0.06F, -0.03F);

    static {
        ability(EnumSet.of(MELEE), new WhirlwindAbility());
        ability(EnumSet.of(MELEE), new LungeAbility());
        ability(WEAPONS, new FrostBurstAbility());
        ability(WEAPONS, new BattleCryAbility());
        ability(EnumSet.of(TOOL), new MinersRushAbility());
        // Belong to boss weapons, so they never roll on anything else.
        ability(EnumSet.noneOf(GearCategory.class), new SoulReapAbility());
        ability(EnumSet.noneOf(GearCategory.class), new MoltenWaveAbility());
        ability(EnumSet.noneOf(GearCategory.class), new ArcaneLanceAbility());
        ability(EnumSet.noneOf(GearCategory.class), new RootSnareAbility());
        ability(EnumSet.noneOf(GearCategory.class), new GaleDashAbility());
        ability(EnumSet.noneOf(GearCategory.class), new VoidRendAbility());
    }

    private Affixes() {
    }

    public static @Nullable Affix get(String name) {
        return ALL.get(name);
    }

    public static Collection<Affix> all() {
        return Collections.unmodifiableCollection(ALL.values());
    }

    // --- Building blocks -------------------------------------------------------------------------------------------

    /** A perk has fixed strength, so it has no value of its own. */
    private static class Perk extends Affix {
        Perk(String name, Set<GearCategory> categories) {
            super(name, Type.PERK, categories, 0.0F, 0.0F, false);
        }
    }

    private interface Situation {
        boolean applies(Hit hit);
    }

    static Affix add(Affix affix) {
        if (ALL.put(affix.name(), affix) != null) {
            throw new IllegalStateException("Two affixes are named " + affix.name());
        }
        return affix;
    }

    private static Affix attribute(String name, Set<GearCategory> categories, Holder<Attribute> attribute, Operation operation, float min, float max) {
        return add(new AttributeAffix(name, Affix.Type.ATTRIBUTE, categories, attribute, operation, min, max));
    }

    private static Affix curse(String name, Set<GearCategory> categories, Holder<Attribute> attribute, Operation operation, float min, float max) {
        return add(new AttributeAffix(name, Affix.Type.CURSE, categories, attribute, operation, min, max));
    }

    private static void ability(Set<GearCategory> categories, Ability ability) {
        add(new AbilityAffix(categories, ability));
    }

    private static Affix damageWhen(String name, Set<GearCategory> categories, float min, float max, Situation situation) {
        return add(new Affix(name, Affix.Type.BONUS, categories, min, max, true) {
            @Override
            public float damageBonus(Hit hit, float value) {
                return situation.applies(hit) ? value : 0.0F;
            }
        });
    }

    private static Affix reductionWhen(String name, float min, float max, Situation situation) {
        return add(new Affix(name, Affix.Type.BONUS, EnumSet.of(ARMOR), min, max, true) {
            @Override
            public float damageReduction(Hit hit, float value) {
                return situation.applies(hit) ? value : 0.0F;
            }
        });
    }

    private static Affix effectOnHit(String name, Holder<MobEffect> effect, int ticks, int amplifier) {
        return add(new Affix(name, Affix.Type.EFFECT, WEAPONS, 0.08F, 0.14F, true) {
            @Override
            public void onHit(Hit hit, float value, float damage) {
                if (happens(hit, value)) {
                    hit.target().addEffect(new MobEffectInstance(effect, ticks, amplifier), hit.attacker());
                }
            }
        });
    }

    private static boolean happens(Hit hit, float chance) {
        return hit.level().getRandom().nextFloat() < chance;
    }
}
