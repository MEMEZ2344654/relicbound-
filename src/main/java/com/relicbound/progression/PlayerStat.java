package com.relicbound.progression;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

/** The stats players put points into. Some raise one of Minecraft's attributes, the rest are read where they matter. */
public enum PlayerStat implements StringRepresentable {
    /** +1% melee damage per point. */
    STRENGTH(null, 0.01, Operation.ADD_VALUE),
    /** +1% ranged damage and +0.3% critical hit chance per point. */
    PRECISION(null, 0.01, Operation.ADD_VALUE),
    VITALITY(Attributes.MAX_HEALTH, 0.5, Operation.ADD_VALUE),
    /** +5 stamina per point. It also comes back faster. */
    STAMINA(null, 5.0, Operation.ADD_VALUE),
    AGILITY(Attributes.MOVEMENT_SPEED, 0.004, Operation.ADD_MULTIPLIED_BASE),
    /** 1% shorter cooldowns and +1% progression XP per point. */
    WISDOM(null, 0.01, Operation.ADD_VALUE),
    LUCK(Attributes.LUCK, 0.1, Operation.ADD_VALUE);

    public static final int MAX_POINTS = 20;
    public static final float CRIT_CHANCE_PER_PRECISION = 0.003F;
    public static final Codec<PlayerStat> CODEC = StringRepresentable.fromEnum(PlayerStat::values);

    private final @Nullable Holder<Attribute> attribute;
    private final double perPoint;
    private final Operation operation;

    PlayerStat(@Nullable Holder<Attribute> attribute, double perPoint, Operation operation) {
        this.attribute = attribute;
        this.perPoint = perPoint;
        this.operation = operation;
    }

    /** The attribute this stat raises, or null. */
    public @Nullable Holder<Attribute> attribute() {
        return this.attribute;
    }

    public double perPoint() {
        return this.perPoint;
    }

    public Operation operation() {
        return this.operation;
    }

    public Component displayName() {
        return Component.translatable("stat.relicbound." + this.getSerializedName());
    }

    public Component description() {
        return Component.translatable("stat.relicbound." + this.getSerializedName() + ".description");
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
