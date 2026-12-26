package com.relicbound.village;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

/**
 * What a player's journal shows about a village.
 *
 * @param nextLevelAt prosperity needed for the next level, or 0 at the highest one
 */
public record VillageInfo(String name, BlockPos pos, int level, int prosperity, int nextLevelAt, int reputation, int residents,
                          @Nullable BuildingType building, @Nullable VillageEventType event) {
    public static final StreamCodec<RegistryFriendlyByteBuf, VillageInfo> STREAM_CODEC = StreamCodec.ofMember(VillageInfo::write, VillageInfo::read);

    static VillageInfo of(Settlement village, ServerPlayer player) {
        BuildingSite site = village.construction();
        return new VillageInfo(village.name(), village.center(), village.level(), village.prosperity(), village.nextLevelAt(), village.reputation(player.getUUID()),
            village.residents().size(), site == null ? null : site.type(), village.event() == null ? null : village.event().type());
    }

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeUtf(this.name);
        buffer.writeBlockPos(this.pos);
        buffer.writeVarInt(this.level);
        buffer.writeVarInt(this.prosperity);
        buffer.writeVarInt(this.nextLevelAt);
        buffer.writeVarInt(this.reputation);
        buffer.writeVarInt(this.residents);
        FriendlyByteBuf.writeNullable(buffer, this.building, FriendlyByteBuf::writeEnum);
        FriendlyByteBuf.writeNullable(buffer, this.event, FriendlyByteBuf::writeEnum);
    }

    private static VillageInfo read(RegistryFriendlyByteBuf buffer) {
        return new VillageInfo(buffer.readUtf(), buffer.readBlockPos(), buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
            FriendlyByteBuf.readNullable(buffer, source -> source.readEnum(BuildingType.class)), FriendlyByteBuf.readNullable(buffer, source -> source.readEnum(VillageEventType.class)));
    }
}
