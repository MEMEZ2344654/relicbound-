package com.relicbound.client.armor;

import com.mojang.serialization.MapCodec;
import com.relicbound.armor.ArmorPieceItem;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Colors the trims on armor icons. Item model files use it as {@code relicbound:armor_accent}. */
public record AccentTint() implements ItemTintSource {
    public static final MapCodec<AccentTint> CODEC = MapCodec.unit(new AccentTint());

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        return ARGB.opaque(ArmorPieceItem.design(stack).accentColor());
    }

    @Override
    public MapCodec<AccentTint> type() {
        return CODEC;
    }
}
