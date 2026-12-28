package com.relicbound.race;

import com.relicbound.entity.DungeonMobs;
import com.relicbound.progression.ProgressionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

import java.util.Locale;

/** What a race has to prove before it evolves. Each is counted while playing, without starting anything. */
public enum RaceTrial implements StringRepresentable {
    ANY_KILL((player, victim, source) -> true),
    /** Counted by the quest system. */
    FINISHED_QUEST(null),
    /** Counted when ore is mined without Silk Touch. */
    MINED_ORE(null),
    LONG_SHOT((player, victim, source) -> source.is(DamageTypeTags.IS_PROJECTILE) && player.distanceTo(victim) >= 15.0F),
    IN_DARKNESS((player, victim, source) -> player.level().getMaxLocalRawBrightness(victim.blockPosition()) <= 5),
    WHILE_WOUNDED((player, victim, source) -> player.getHealth() < player.getMaxHealth() * 0.5F),
    BIGGER_THAN_ME((player, victim, source) -> victim.getMaxHealth() > player.getMaxHealth()),
    IN_THE_NETHER((player, victim, source) -> player.level().dimension() == Level.NETHER),
    UNDEAD((player, victim, source) -> victim.getType().is(EntityTypeTags.UNDEAD)),
    WORTHY_PREY((player, victim, source) -> DungeonMobs.belongsToDungeon(victim) || victim.getType().is(ProgressionEvents.BOSSES) || victim.getMaxHealth() >= 40.0F),
    WHILE_SPRINTING((player, victim, source) -> player.isSprinting() && source.isDirect()),
    AT_NIGHT((player, victim, source) -> player.level().dimension() == Level.OVERWORLD && player.level().isDarkOutside()),
    DEEP_BELOW((player, victim, source) -> player.getY() < 0.0 && player.level().dimension() == Level.OVERWORLD),
    WEAKENED_PREY((player, victim, source) -> victim.hasEffect(MobEffects.SLOWNESS) || victim.hasEffect(MobEffects.POISON) || victim.hasEffect(MobEffects.WEAKNESS)),
    WITH_MAGIC((player, victim, source) -> source.is(DamageTypeTags.WITCH_RESISTANT_TO)),
    BURNING_PREY((player, victim, source) -> victim.isOnFire());

    private interface Kill {
        boolean counts(ServerPlayer player, LivingEntity victim, DamageSource source);
    }

    private final Kill kill;

    RaceTrial(Kill kill) {
        this.kill = kill;
    }

    boolean countsKill(ServerPlayer player, LivingEntity victim, DamageSource source) {
        return this.kill != null && victim instanceof Enemy && this.kill.counts(player, victim, source);
    }

    public Component description() {
        return Component.translatable("race_trial.relicbound." + this.getSerializedName());
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
