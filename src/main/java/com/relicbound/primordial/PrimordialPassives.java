package com.relicbound.primordial;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.relicbound.Relicbound;
import com.relicbound.particle.ModParticles;
import com.relicbound.race.ability.LastingEffects;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jspecify.annotations.Nullable;

/** What the primordial items do all the time while they are held, in either hand. */
public final class PrimordialPassives {
    private static final int STRIKES = 4;
    private static final float FULL_STRIKE = 0.9F;
    private static final float DEFLECT_CHANCE = 0.3F;
    private static final float UNSEEN_STRIKE = 2.5F;
    private static final float BURNING_BONUS = 1.2F;
    private static final float HOME_BONUS = 1.25F;
    private static final float LIFE_STEAL = 0.12F;
    private static final float MAX_LIFE_STEAL = 4.0F;
    private static final int SECOND_DAWN_TICKS = 12000;
    private static final String SECOND_DAWN_KEY = "relicbound:second_dawn";

    private static final Map<PrimordialElement, Multimap<Holder<Attribute>, AttributeModifier>> MODIFIERS = new EnumMap<>(PrimordialElement.class);

    static {
        for (PrimordialElement element : PrimordialElement.values()) {
            MODIFIERS.put(element, LinkedHashMultimap.create());
        }
        add(PrimordialElement.EARTH, Attributes.ARMOR, 8.0, Operation.ADD_VALUE);
        add(PrimordialElement.EARTH, Attributes.ARMOR_TOUGHNESS, 4.0, Operation.ADD_VALUE);
        add(PrimordialElement.EARTH, Attributes.KNOCKBACK_RESISTANCE, 0.8, Operation.ADD_VALUE);
        add(PrimordialElement.EARTH, Attributes.MAX_HEALTH, 10.0, Operation.ADD_VALUE);
        add(PrimordialElement.EARTH, Attributes.BLOCK_BREAK_SPEED, 0.5, Operation.ADD_MULTIPLIED_BASE);
        add(PrimordialElement.FIRE, Attributes.ATTACK_DAMAGE, 0.15, Operation.ADD_MULTIPLIED_BASE);
        add(PrimordialElement.WATER, Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0, Operation.ADD_VALUE);
        add(PrimordialElement.WATER, Attributes.SUBMERGED_MINING_SPEED, 0.8, Operation.ADD_VALUE);
        add(PrimordialElement.WIND, Attributes.MOVEMENT_SPEED, 0.25, Operation.ADD_MULTIPLIED_BASE);
        add(PrimordialElement.WIND, Attributes.JUMP_STRENGTH, 0.2, Operation.ADD_VALUE);
        add(PrimordialElement.WIND, Attributes.STEP_HEIGHT, 0.5, Operation.ADD_VALUE);
        add(PrimordialElement.LIGHTNING, Attributes.ATTACK_SPEED, 0.25, Operation.ADD_MULTIPLIED_BASE);
        add(PrimordialElement.LIGHTNING, Attributes.MOVEMENT_SPEED, 0.1, Operation.ADD_MULTIPLIED_BASE);
        add(PrimordialElement.DARK, Attributes.SNEAKING_SPEED, 0.6, Operation.ADD_VALUE);
    }

    /** What a player has right now. */
    private static final class State {
        private final ServerPlayer owner;
        private @Nullable PrimordialElement element;
        private int strikes;

        private State(ServerPlayer owner) {
            this.owner = owner;
        }
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    private PrimordialPassives() {
    }

    private static void add(PrimordialElement element, Holder<Attribute> attribute, double amount, Operation operation) {
        MODIFIERS.get(element).put(attribute, new AttributeModifier(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "primordial/" + element.getSerializedName()), amount, operation));
    }

    private static State state(ServerPlayer player) {
        State state = STATES.get(player.getUUID());
        if (state == null || state.owner != player) {
            state = new State(player);
            STATES.put(player.getUUID(), state);
        }
        return state;
    }

    static void unload(ServerPlayer player) {
        STATES.remove(player.getUUID());
    }

    static void tick(ServerPlayer player) {
        State state = state(player);
        PrimordialElement element = Primordials.held(player);
        if (element != state.element) {
            if (state.element != null) {
                player.getAttributes().removeAttributeModifiers(MODIFIERS.get(state.element));
                if (state.element == PrimordialElement.DARK) {
                    // Night Vision lasts longer than the others, so that it does not flicker.
                    dropOwn(player, MobEffects.NIGHT_VISION);
                }
            }
            if (element != null) {
                player.getAttributes().addTransientAttributeModifiers(MODIFIERS.get(element));
            }
            state.element = element;
            state.strikes = 0;
        }
        if (element == null) {
            return;
        }
        int tick = player.tickCount;
        switch (element) {
            case FIRE -> player.clearFire();
            case WATER -> {
                player.setAirSupply(player.getMaxAirSupply());
                if (tick % 40 == 0 && player.isInWaterOrRain()) {
                    player.heal(1.0F);
                }
                if (tick % 10 == 0 && player.isInWater()) {
                    own(player, MobEffects.DOLPHINS_GRACE, 30);
                }
            }
            case DARK -> {
                if (tick % 20 == 0) {
                    own(player, MobEffects.NIGHT_VISION, 260);
                    player.removeEffect(MobEffects.BLINDNESS);
                    player.removeEffect(MobEffects.DARKNESS);
                }
            }
            case LIGHT -> {
                if (tick % 20 == 0) {
                    List.of(MobEffects.BLINDNESS, MobEffects.DARKNESS, MobEffects.WITHER).forEach(player::removeEffect);
                }
                if (tick % 50 == 0 && Primordials.surroundings(player, element) >= 0) {
                    player.heal(1.0F);
                }
            }
            case WIND -> player.resetFallDistance();
            default -> {
            }
        }
    }

    private static void own(ServerPlayer player, Holder<MobEffect> effect, int ticks) {
        player.addEffect(new MobEffectInstance(effect, ticks, 0, true, false, false));
    }

    /** Ends an effect that came from here. Ones from potions show an icon and stay. */
    private static void dropOwn(ServerPlayer player, Holder<MobEffect> effect) {
        MobEffectInstance active = player.getEffect(effect);
        if (active != null && active.isAmbient() && !active.showIcon()) {
            player.removeEffect(effect);
        }
    }

    // --- Fighting --------------------------------------------------------------------------------------------------

    /** Counts full strikes. The special attack comes a moment after the fourth, so that both count. */
    static void onStrike(ServerPlayer player, LivingEntity target) {
        if (!(player.getMainHandItem().getItem() instanceof PrimordialItem) || Primordials.held(player) == null || player.getAttackStrengthScale(0.5F) < FULL_STRIKE) {
            return;
        }
        State state = state(player);
        PrimordialElement element = ((PrimordialItem) player.getMainHandItem().getItem()).element();
        state.strikes++;
        if (state.strikes >= STRIKES) {
            state.strikes = 0;
            LastingEffects.start(player, "primordial_special", 1, 1, owner -> PrimordialPowers.special(owner, element, target));
        } else if (state.strikes == STRIKES - 1) {
            // The next one will be special.
            player.level().sendParticles(ModParticles.of(element), player.getX(), player.getY(0.6), player.getZ(), 14, 0.4, 0.5, 0.4, 0.02);
        }
    }

    /** Returning true cancels the damage. */
    static boolean ignores(ServerPlayer player, DamageSource source) {
        PrimordialElement element = Primordials.held(player);
        if (element == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        return switch (element) {
            case FIRE -> source.is(DamageTypeTags.IS_FIRE);
            case WATER -> source.is(DamageTypeTags.IS_DROWNING);
            case LIGHTNING -> source.is(DamageTypeTags.IS_LIGHTNING);
            case WIND -> source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_PROJECTILE) && deflects(player);
            default -> false;
        };
    }

    private static boolean deflects(ServerPlayer player) {
        if (player.getRandom().nextFloat() >= DEFLECT_CHANCE) {
            return false;
        }
        player.level().sendParticles(ModParticles.of(PrimordialElement.WIND), player.getX(), player.getY(0.6), player.getZ(), 12, 0.5, 0.5, 0.5, 0.05);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BREEZE_DEFLECT, SoundSource.PLAYERS, 0.8F, 1.3F);
        return true;
    }

    static float damageTaken(ServerPlayer player, DamageSource source) {
        PrimordialElement element = Primordials.held(player);
        if (element == null) {
            return 1.0F;
        }
        if (source.is(DamageTypeTags.IS_LIGHTNING)) {
            return PrimordialElement.LIGHTNING.against(element);
        }
        if (source.is(DamageTypeTags.IS_FIRE)) {
            return PrimordialElement.FIRE.against(element);
        }
        return element == PrimordialElement.EARTH && source.is(DamageTypeTags.IS_FALL) ? 0.5F : 1.0F;
    }

    /** Multiplies what a strike with the item itself does. */
    static float strikeDamage(ServerPlayer player, LivingEntity target, float amount) {
        if (!(player.getMainHandItem().getItem() instanceof PrimordialItem item) || Primordials.held(player) != item.element()) {
            return amount;
        }
        PrimordialElement element = item.element();
        float damage = amount * element.against(Primordials.elementOf(target));
        switch (element) {
            case FIRE -> {
                if (target.isOnFire()) {
                    damage *= BURNING_BONUS;
                }
                target.igniteForSeconds(5.0F);
            }
            case WATER -> damage *= player.isInWaterOrRain() ? HOME_BONUS : 1.0F;
            case DARK -> {
                damage *= Primordials.surroundings(player, element) > 0 ? HOME_BONUS : 1.0F;
                if (LastingEffects.isRunning(player, PrimordialPowers.UNSEEN)) {
                    damage *= UNSEEN_STRIKE;
                    LastingEffects.stop(player, PrimordialPowers.UNSEEN);
                    player.removeEffect(MobEffects.INVISIBILITY);
                    player.level().sendParticles(ModParticles.of(element), target.getX(), target.getY(0.5), target.getZ(), 40, 0.4, 0.6, 0.4, 0.1);
                }
                player.heal(Math.min(MAX_LIFE_STEAL, damage * LIFE_STEAL));
            }
            default -> {
            }
        }
        return damage;
    }

    /** The light brings its bearer back once. Then it needs ten minutes. Returning true cancels the death. */
    public static boolean onDeath(ServerPlayer player, DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || Primordials.held(player) != PrimordialElement.LIGHT) {
            return false;
        }
        CompoundTag saved = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
        long now = player.level().getServer().overworld().getGameTime();
        long last = saved.getLongOr(SECOND_DAWN_KEY, Long.MIN_VALUE / 2);
        if (now - last < SECOND_DAWN_TICKS) {
            return false;
        }
        saved.putLong(SECOND_DAWN_KEY, now);
        player.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, saved);
        player.setHealth(player.getMaxHealth() * 0.5F);
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 80, 2));
        player.level().sendParticles(ModParticles.of(PrimordialElement.LIGHT), player.getX(), player.getY(0.5), player.getZ(), 120, 0.6, 1.2, 0.6, 0.1);
        player.level().sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY(0.5), player.getZ(), 60, 0.3, 2.0, 0.3, 0.08);
        player.level().playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.3F);
        player.displayClientMessage(Component.translatable("gui.relicbound.primordial.second_dawn").withColor(PrimordialElement.LIGHT.color()), true);
        return true;
    }
}
