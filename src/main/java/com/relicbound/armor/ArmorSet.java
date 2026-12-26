package com.relicbound.armor;

import com.relicbound.ability.Ability;
import com.relicbound.Relicbound;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Everything that defines one armor set. Add a set by adding one of these to {@link ArmorSets}.
 *
 * @param core          material special to this set, used to craft, upgrade and repair it
 * @param cost          what the armor bench takes for a whole set
 * @param bonusEffects  attributes given while the whole set is worn
 * @param bonus         other behavior while the whole set is worn
 * @param glowing       whether trims and emblem shine in the dark
 * @param requiredLevel player level needed for the set bonus and the ability
 * @param unlockedBy    advancement the player needs before crafting the set, or null if it is always available
 */
public record ArmorSet(
    String name,
    ArmorMaterial material,
    ArmorDesign defaultDesign,
    int defaultMainColor,
    Supplier<? extends Item> core,
    List<MaterialCost> cost,
    Ability ability,
    List<BonusAttribute> bonusEffects,
    SetBonus bonus,
    boolean glowing,
    int requiredLevel,
    @Nullable Identifier unlockedBy
) {
    /** The four pieces of a set, from head to feet. */
    public static final List<ArmorType> PIECES = List.of(ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS);

    public record BonusAttribute(Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation) {
    }

    public MutableComponent displayName() {
        return Component.translatable("armor_set.relicbound." + this.name);
    }

    public Component bonusDescription() {
        return Component.translatable("armor_set.relicbound." + this.name + ".bonus");
    }

    public Component unlockDescription() {
        return Component.translatable("armor_set.relicbound." + this.name + ".unlock");
    }

    public Identifier id() {
        return Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, this.name);
    }

    static ArmorMaterial material(
        String name, int durability, int boots, int leggings, int chestplate, int helmet,
        int enchantability, Holder<SoundEvent> sound, float toughness, float knockbackResistance
    ) {
        Identifier id = Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, name);
        return new ArmorMaterial(
            durability,
            Map.of(ArmorType.BOOTS, boots, ArmorType.LEGGINGS, leggings, ArmorType.CHESTPLATE, chestplate, ArmorType.HELMET, helmet),
            enchantability, sound, toughness, knockbackResistance,
            ItemTags.create(id.withPath("repairs_" + name + "_armor")),
            ResourceKey.create(EquipmentAssets.ROOT_ID, id)
        );
    }
}
