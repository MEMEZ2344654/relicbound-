package com.relicbound.mastery;

import com.mojang.serialization.Codec;
import com.relicbound.Relicbound;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

/** Kinds of weapons players can master. Item tags decide what belongs where, so data packs and other mods can add to them. */
public enum WeaponType implements StringRepresentable {
    // Weapons can also be in one of Minecraft's own tags, so the special kinds come first.
    GREATSWORD(0x7C8CF5),
    GREAT_AXE(0xE0584A),
    HAMMER(0xE8A23C),
    SPEAR(0x4FC4C8),
    SCYTHE(0x9A5CE0),
    STAFF(0x5CC8FF),
    DAGGER(0x8AE07A),
    BOW(0xB8D85A),
    CROSSBOW(0xD8A878),
    SHIELD(0xB8C4D8),
    SWORD(0xF0D890),
    AXE(0xE67A4A),
    /** An empty hand. */
    FISTS(0xFFB08A);

    public static final Codec<WeaponType> CODEC = StringRepresentable.fromEnum(WeaponType::values);

    private final int color;
    private final TagKey<Item> tag;

    WeaponType(int color) {
        this.color = color;
        this.tag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "mastery/" + this.getSerializedName()));
    }

    /** Returns null for things that are not weapons. */
    public static @Nullable WeaponType of(ItemStack stack) {
        if (stack.isEmpty()) {
            return FISTS;
        }
        for (WeaponType type : values()) {
            if (type != FISTS && stack.is(type.tag)) {
                return type;
            }
        }
        return null;
    }

    /** What someone fights with right now. While they hide behind a shield, that is the shield. */
    public static @Nullable WeaponType heldBy(LivingEntity entity) {
        return entity.isUsingItem() && entity.getUseItem().is(SHIELD.tag) ? SHIELD : of(entity.getMainHandItem());
    }

    public int color() {
        return this.color;
    }

    public Component displayName() {
        return Component.translatable("mastery.relicbound." + this.getSerializedName());
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
