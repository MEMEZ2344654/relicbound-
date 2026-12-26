package com.relicbound.network;

import com.relicbound.race.ClientRaces;
import com.relicbound.race.Requirements;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.event.network.CustomPayloadEvent;

import java.util.List;

/** What the player's next evolution needs, and how far they are. */
public record RaceRequirementsPacket(List<Requirements.Status> requirements) {
    public static final StreamCodec<RegistryFriendlyByteBuf, RaceRequirementsPacket> STREAM_CODEC =
        Requirements.Status.STREAM_CODEC.<List<Requirements.Status>>apply(ByteBufCodecs.list()).map(RaceRequirementsPacket::new, RaceRequirementsPacket::requirements);

    void handle(CustomPayloadEvent.Context context) {
        ClientRaces.receiveRequirements(this.requirements);
    }
}
