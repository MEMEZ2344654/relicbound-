package com.relicbound.primordial;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Says which one of its kind a primordial item is, and whom it chose. Two items with the same number are copies.
 *
 * @param id    different for every item that was ever found
 * @param day   the day of the world it was found on
 */
public record PrimordialBond(UUID id, UUID owner, String ownerName, int day) {
    public static final Codec<PrimordialBond> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        UUIDUtil.CODEC.fieldOf("id").forGetter(PrimordialBond::id),
        UUIDUtil.CODEC.fieldOf("owner").forGetter(PrimordialBond::owner),
        Codec.STRING.fieldOf("owner_name").forGetter(PrimordialBond::ownerName),
        Codec.INT.optionalFieldOf("day", 0).forGetter(PrimordialBond::day)
    ).apply(instance, PrimordialBond::new));

    public static final StreamCodec<ByteBuf, PrimordialBond> STREAM_CODEC = StreamCodec.composite(
        UUIDUtil.STREAM_CODEC, PrimordialBond::id,
        UUIDUtil.STREAM_CODEC, PrimordialBond::owner,
        ByteBufCodecs.STRING_UTF8, PrimordialBond::ownerName,
        ByteBufCodecs.VAR_INT, PrimordialBond::day,
        PrimordialBond::new);
}
