package com.relicbound.armor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

/**
 * The part of a piece's look that the player chooses, besides the main color, which uses Minecraft's own dye component.
 *
 * @param accentColor color of trims and of the emblem, as 0xRRGGBB
 * @param emblem      an 8x8 picture, see {@link Emblem}
 */
public record ArmorDesign(int accentColor, long emblem) {
    public static final Codec<ArmorDesign> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ExtraCodecs.RGB_COLOR_CODEC.fieldOf("accent_color").forGetter(ArmorDesign::accentColor),
        Codec.LONG.optionalFieldOf("emblem", Emblem.EMPTY).forGetter(ArmorDesign::emblem)
    ).apply(instance, ArmorDesign::new));

    public static final StreamCodec<ByteBuf, ArmorDesign> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, ArmorDesign::accentColor,
        ByteBufCodecs.LONG, ArmorDesign::emblem,
        ArmorDesign::new
    );
}
