package com.relicbound.race;

import com.relicbound.realm.Realm;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/** When a trait works. */
public enum RaceCondition implements StringRepresentable {
    ALWAYS(player -> true),
    /** Under the open sky while the sun shines. A helmet does not help, a roof does. */
    SUNLIGHT(player -> player.level().dimensionType().hasSkyLight() && player.level().dimension() == Level.OVERWORLD && player.level().isBrightOutside()
        && !player.level().isRaining() && !player.isInWater() && player.level().canSeeSky(player.blockPosition().above())),
    NIGHT(player -> player.level().dimension() != Level.OVERWORLD || player.level().isDarkOutside()),
    DARKNESS(player -> player.level().getMaxLocalRawBrightness(player.blockPosition()) <= 6),
    WET(LivingEntity::isInWaterOrRain),
    DRY_HEAT(player -> !player.isInWaterOrRain() && (player.level().dimension() == Level.NETHER || player.level().getBiome(player.blockPosition()).value().getBaseTemperature() >= 1.5F)),
    UNDERGROUND(player -> player.getY() < 50.0 && !player.level().canSeeSky(player.blockPosition())),
    FOREST(player -> player.level().getBiome(player.blockPosition()).is(BiomeTags.IS_FOREST) || player.level().getBiome(player.blockPosition()).is(BiomeTags.IS_JUNGLE)
        || player.level().getBiome(player.blockPosition()).is(BiomeTags.IS_TAIGA) || Realm.of(player.level()) == Realm.GLOAMWILD),
    NETHER(player -> player.level().dimension() == Level.NETHER),
    BURNING(player -> player.isOnFire() || player.isInLava()),
    WOUNDED(player -> player.getHealth() < player.getMaxHealth() * 0.4F),
    HEALTHY(player -> player.getHealth() > player.getMaxHealth() * 0.9F),
    HIGH_UP(player -> player.getY() > 100.0),
    UNARMORED(player -> List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET).stream().allMatch(slot -> player.getItemBySlot(slot).isEmpty())),
    OUTNUMBERED(player -> player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(9.0), mob -> mob.getTarget() == player).size() >= 3),
    /** In any animal form. */
    HALF_BEAST(player -> BeastForms.form(player) != BeastForms.Form.NONE),
    /** Only in the full one. */
    FULL_BEAST(player -> BeastForms.form(player) == BeastForms.Form.FULL),
    WITH_FRIENDS(player -> player.level().players().stream().anyMatch(other -> other != player && !other.isSpectator() && other.distanceTo(player) < 24.0F));

    private final Predicate<ServerPlayer> test;

    RaceCondition(Predicate<ServerPlayer> test) {
        this.test = test;
    }

    public boolean test(ServerPlayer player) {
        return this.test.test(player);
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
