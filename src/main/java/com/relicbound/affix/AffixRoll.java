package com.relicbound.affix;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.Nullable;

/**
 * One affix on one item, with the value it rolled. It is stored by name, so an item keeps working if a later version of the
 * mod removes an affix.
 */
public record AffixRoll(String name, float value) {
    public static final Codec<AffixRoll> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.STRING.fieldOf("affix").forGetter(AffixRoll::name),
        Codec.FLOAT.optionalFieldOf("value", 0.0F).forGetter(AffixRoll::value)
    ).apply(instance, AffixRoll::new));

    public static final StreamCodec<ByteBuf, AffixRoll> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8, AffixRoll::name,
        ByteBufCodecs.FLOAT, AffixRoll::value,
        AffixRoll::new
    );

    public @Nullable Affix affix() {
        return Affixes.get(this.name);
    }
}
