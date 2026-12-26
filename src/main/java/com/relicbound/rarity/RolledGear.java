package com.relicbound.rarity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.affix.AffixRoll;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;

import java.util.List;

/**
 * What was rolled for one piece of gear.
 *
 * @param item the item the roll was last applied to. It differs from the stack's item after a smithing upgrade, which
 *             tells {@link Gear#refresh} to recalculate the stack.
 * @param dormant whether the last player who carried it had too low a level to use it
 */
public record RolledGear(Rarity rarity, List<AffixRoll> affixes, Holder<Item> item, boolean dormant) {
    public static final Codec<RolledGear> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Rarity.CODEC.fieldOf("rarity").forGetter(RolledGear::rarity),
        AffixRoll.CODEC.listOf().optionalFieldOf("affixes", List.of()).forGetter(RolledGear::affixes),
        BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("item").forGetter(RolledGear::item),
        Codec.BOOL.optionalFieldOf("dormant", false).forGetter(RolledGear::dormant)
    ).apply(instance, RolledGear::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, RolledGear> STREAM_CODEC = StreamCodec.composite(
        Rarity.STREAM_CODEC, RolledGear::rarity,
        AffixRoll.STREAM_CODEC.apply(ByteBufCodecs.list()), RolledGear::affixes,
        ByteBufCodecs.holderRegistry(Registries.ITEM), RolledGear::item,
        ByteBufCodecs.BOOL, RolledGear::dormant,
        RolledGear::new
    );

    public RolledGear {
        affixes = List.copyOf(affixes);
    }
}
