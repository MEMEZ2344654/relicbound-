package com.relicbound.primordial;

import com.mojang.serialization.Codec;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.Races;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

/** The seven elements the world was made of. Each is strong against one other. Dark and Light are strong against each other. */
public enum PrimordialElement implements StringRepresentable {
    EARTH(0x5FD35A, 0xC8FFB0, 9.0, -2.9),
    FIRE(0xFF7A2A, 0xFFE08A, 8.5, -2.6),
    WATER(0x3FA8FF, 0xC6F0FF, 6.0, -2.2),
    WIND(0xA8F0EC, 0xFFFFFF, 5.0, -1.8),
    LIGHTNING(0xFFD83A, 0xFFFFD8, 6.5, -2.2),
    DARK(0x8A4AE0, 0xD8A8FF, 8.0, -2.5),
    LIGHT(0xFFE08A, 0xFFFFFF, 7.0, -2.3);

    public static final Codec<PrimordialElement> CODEC = StringRepresentable.fromEnum(PrimordialElement::values);

    private static final float STRONG = 1.5F;
    private static final float WEAK = 0.65F;

    private final int color;
    private final int lightColor;
    private final double attackDamage;
    private final double attackSpeed;

    PrimordialElement(int color, int lightColor, double attackDamage, double attackSpeed) {
        this.color = color;
        this.lightColor = lightColor;
        this.attackDamage = attackDamage;
        this.attackSpeed = attackSpeed;
    }

    public int color() {
        return this.color;
    }

    /** The second color that moves through names. */
    public int lightColor() {
        return this.lightColor;
    }

    double attackDamage() {
        return this.attackDamage;
    }

    double attackSpeed() {
        return this.attackSpeed;
    }

    /** The element this one is strong against. */
    public PrimordialElement beats() {
        return switch (this) {
            case WATER -> FIRE;
            case FIRE -> WIND;
            case WIND -> EARTH;
            case EARTH -> LIGHTNING;
            case LIGHTNING -> WATER;
            case DARK -> LIGHT;
            case LIGHT -> DARK;
        };
    }

    /** The element this one is weak against. */
    public PrimordialElement beatenBy() {
        for (PrimordialElement other : values()) {
            if (other.beats() == this) {
                return other;
            }
        }
        throw new IllegalStateException(this.name());
    }

    /** What happens to the damage of this element when it hits something of another one. */
    public float against(@Nullable PrimordialElement target) {
        return target == null ? 1.0F : this.beats() == target ? STRONG : target == this || target.beats() == this ? WEAK : 1.0F;
    }

    /** The element in the blood of a dragonborn, or null for everyone else. Ice is water that stands still. */
    public static @Nullable PrimordialElement ofBlood(Player player) {
        ActiveRace race = Races.of(player);
        if (race == null || race.element() == null) {
            return null;
        }
        return switch (race.element().name()) {
            case "fire" -> FIRE;
            case "ice" -> WATER;
            case "lightning" -> LIGHTNING;
            default -> null;
        };
    }

    /** Name of the item, without the mod. */
    public String itemName() {
        return "primordial_" + this.getSerializedName();
    }

    public MutableComponent displayName() {
        return Component.translatable("primordial.relicbound." + this.getSerializedName()).withColor(this.color);
    }

    /** A text about this element, such as its riddle. */
    public MutableComponent text(String part) {
        return Component.translatable("primordial.relicbound." + this.getSerializedName() + "." + part);
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
