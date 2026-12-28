package com.relicbound.soul;

import com.mojang.serialization.Codec;
import com.relicbound.particle.ModParticles;
import com.relicbound.primordial.PrimordialElement;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.BeastForms;
import com.relicbound.race.Races;
import com.relicbound.race.ability.FrozenFoes;
import com.relicbound.race.ability.RacialAbility;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** How each race cheats death. Every player can do it once in a while, see {@link Downed}. */
public enum DeathGift implements StringRepresentable {
    /** Humans hold on for twice as long, and get up with the last of their strength. */
    DETERMINATION(-1, 0.2F, player -> true, player -> RacialAbility.effect(player, player, MobEffects.RESISTANCE, 60, 2)),
    NATURES_CALL(8, 0.35F, player -> isNear(player, 3, state -> state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || state.is(BlockTags.DIRT) || state.is(BlockTags.FLOWERS)),
        player -> glow(player, ParticleTypes.HAPPY_VILLAGER)),
    SHADOW_REBIRTH(8, 0.35F, player -> player.level().getMaxLocalRawBrightness(player.blockPosition()) <= 7, player -> {
        glow(player, ParticleTypes.SQUID_INK);
        RacialAbility.effect(player, player, MobEffects.INVISIBILITY, 100, 0);
    }),
    STONE_HEART(8, 0.35F, player -> isNear(player, 2, state -> state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.BASE_STONE_NETHER) || state.is(BlockTags.STONE_BRICKS)), player -> {
        glow(player, ParticleTypes.CRIT);
        RacialAbility.effect(player, player, MobEffects.ABSORPTION, 400, 2);
    }),
    /** Orcs do not fall down right away. If they kill something in time, they never will. */
    TOO_ANGRY(0, 0.4F, player -> true, player -> glow(player, ParticleTypes.ANGRY_VILLAGER)),
    PLAY_DEAD(4, 0.25F, player -> true, player -> {
        RacialAbility.effect(player, player, MobEffects.INVISIBILITY, 120, 0);
        RacialAbility.effect(player, player, MobEffects.SPEED, 120, 2);
    }),
    LICK_WOUNDS(8, 0.4F, player -> player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(6.0), mob -> mob instanceof Enemy && mob.isAlive()).isEmpty(),
        player -> glow(player, ParticleTypes.HEART)),
    REASSEMBLE(6, 0.3F, player -> true, player -> glow(player, ParticleTypes.SCULK_SOUL)),
    /** What is left of a slime can still hop around. */
    SURVIVING_CORE(10, 0.5F, player -> true, player -> glow(player, ParticleTypes.ITEM_SLIME)),
    /** Vampires get up when something dies near them, or by themselves at night. */
    BLOOD_CALL(10, 0.4F, player -> player.level().isDarkOutside(), player -> glow(player, ParticleTypes.DAMAGE_INDICATOR)),
    BARGAIN(3, 0.3F, player -> player.experienceLevel >= 3 || player.hasInfiniteMaterials(), player -> {
        if (!player.hasInfiniteMaterials()) {
            player.giveExperienceLevels(-3);
        }
        glow(player, ParticleTypes.WITCH);
    }),
    INFERNAL_RITUAL(6, 0.4F, player -> player.level().dimension() == Level.NETHER
        || isNear(player, 4, state -> state.is(BlockTags.FIRE) || state.is(Blocks.MAGMA_BLOCK) || state.getFluidState().is(FluidTags.LAVA) || CampfireBlock.isLitCampfire(state)),
        player -> blast(player, ParticleTypes.FLAME, target -> target.igniteForSeconds(6.0F))),
    CELESTIAL_RETURN(6, 0.4F, player -> player.level().canSeeSky(player.blockPosition()), player -> {
        glow(player, ParticleTypes.END_ROD);
        RacialAbility.friends(player, 12.0).forEach(friend -> friend.heal(8.0F));
    }),
    /** Spirits do not fall at all. They leave their body for a while. */
    GHOST_WALK(0, 0.35F, player -> true, player -> glow(player, ParticleTypes.GLOW)),
    ELEMENTAL_ENERGY(8, 0.4F, player -> BeastForms.canSpend(player, 60), player -> {
        BeastForms.spend(player, 60);
        ActiveRace race = Races.of(player);
        switch (race == null || race.element() == null ? "" : race.element().name()) {
            case "ice" -> blast(player, ParticleTypes.SNOWFLAKE, target -> FrozenFoes.chill(player, target, 5));
            case "lightning" -> blast(player, ModParticles.of(PrimordialElement.LIGHTNING), target -> RacialAbility.effect(player, target, MobEffects.SLOWNESS, 60, 5));
            default -> blast(player, ParticleTypes.FLAME, target -> target.igniteForSeconds(6.0F));
        }
    });

    public static final Codec<DeathGift> CODEC = StringRepresentable.fromEnum(DeathGift::values);

    private final int seconds;
    private final float health;
    private final Predicate<ServerPlayer> works;
    private final Consumer<ServerPlayer> effect;

    /**
     * @param seconds how long a player has to be down before they get up, 0 for right away, -1 for at the last moment
     * @param health  share of health they get up with
     * @param works   what has to be the case around them
     */
    DeathGift(int seconds, float health, Predicate<ServerPlayer> works, Consumer<ServerPlayer> effect) {
        this.seconds = seconds;
        this.health = health;
        this.works = works;
        this.effect = effect;
    }

    int seconds() {
        return this.seconds;
    }

    float health() {
        return this.health;
    }

    boolean works(ServerPlayer player) {
        return this.works.test(player);
    }

    void celebrate(ServerPlayer player) {
        this.effect.accept(player);
    }

    /** How much longer someone of this race lasts while they are down. */
    float patience() {
        return this == DETERMINATION ? 2.0F : 1.0F;
    }

    /** How fast people of this race help others up. */
    float helpSpeed() {
        return switch (this) {
            case CELESTIAL_RETURN -> 2.0F;
            case DETERMINATION, GHOST_WALK -> 1.5F;
            case NATURES_CALL -> 1.25F;
            default -> 1.0F;
        };
    }

    /** Additional share of health for those they help up. */
    float helpHealth() {
        return this == CELESTIAL_RETURN ? 0.3F : this == NATURES_CALL ? 0.15F : 0.0F;
    }

    public Component displayName() {
        return Component.translatable("gift.relicbound." + this.getSerializedName());
    }

    public Component description() {
        return Component.translatable("gift.relicbound." + this.getSerializedName() + ".description");
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }


    private static boolean isNear(ServerPlayer player, int range, Predicate<BlockState> test) {
        return BlockPos.betweenClosedStream(player.blockPosition().offset(-range, -2, -range), player.blockPosition().offset(range, 2, range)).anyMatch(pos -> test.test(player.level().getBlockState(pos)));
    }

    private static void glow(ServerPlayer player, ParticleOptions particle) {
        ServerLevel level = player.level();
        level.sendParticles(particle, player.getX(), player.getY(0.5), player.getZ(), 50, 0.5, 0.8, 0.5, 0.1);
    }

    private static void blast(ServerPlayer player, ParticleOptions particle, Consumer<LivingEntity> hit) {
        RacialAbility.burst(player, particle, 6.0, 120);
        RacialAbility.ring(player, particle, player.position(), 5.0);
        for (LivingEntity target : RacialAbility.enemies(player, 6.0)) {
            RacialAbility.magic(player, target, 12.0F);
            RacialAbility.push(target, player.position(), 1.0, 0.4);
            hit.accept(target);
        }
    }
}
