package com.relicbound.affix;

import com.relicbound.Relicbound;
import com.relicbound.rarity.GearCategory;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.Set;

/** Changes one of Minecraft's own attributes. The modifier is stored on the item, so Minecraft applies it by itself. */
public final class AttributeAffix extends Affix {
    private final Holder<Attribute> attribute;
    private final AttributeModifier.Operation operation;

    AttributeAffix(String name, Type type, Set<GearCategory> categories, Holder<Attribute> attribute, AttributeModifier.Operation operation,
                   float min, float max) {
        super(name, type, categories, min, max, operation != AttributeModifier.Operation.ADD_VALUE);
        this.attribute = attribute;
        this.operation = operation;
    }

    public Holder<Attribute> attribute() {
        return this.attribute;
    }

    public AttributeModifier.Operation operation() {
        return this.operation;
    }

    /** The slot is part of the name, because two modifiers with the same name would replace each other. */
    public AttributeModifier modifier(float value, EquipmentSlotGroup slots) {
        Identifier id = Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "affix/" + this.name() + "/" + slots.getSerializedName());
        return new AttributeModifier(id, value, this.operation);
    }
}
