package com.relicbound.npc;

import com.relicbound.quest.Quest;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

/**
 * Everything a client shows while its player talks to someone.
 *
 * @param entity       the NPC's entity id
 * @param villageName  empty for travelers
 * @param reputation   points with their village
 * @param speech       what they just said
 * @param question     number of the question they want answered, or -1
 * @param canAsk       whether they have a question for the player today
 */
public record NpcView(int entity, String name, NpcProfession profession, Personality personality, String villageName, int villageLevel, int reputation,
                      Component speech, int question, boolean canAsk, List<Entry> quests) {
    /** A quest as this NPC sees it. */
    public record Entry(Quest quest, State state) {
    }

    public enum State {
        /** Can be taken. */
        OFFER,
        /** Taken, but not done yet. */
        ACTIVE,
        /** Can be handed in here. */
        READY
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, NpcView> STREAM_CODEC = StreamCodec.ofMember(NpcView::write, NpcView::read);

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entity);
        buffer.writeUtf(this.name);
        buffer.writeEnum(this.profession);
        buffer.writeEnum(this.personality);
        buffer.writeUtf(this.villageName);
        buffer.writeVarInt(this.villageLevel);
        buffer.writeVarInt(this.reputation);
        ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buffer, this.speech);
        buffer.writeVarInt(this.question);
        buffer.writeBoolean(this.canAsk);
        buffer.writeCollection(this.quests, (target, entry) -> {
            Quest.STREAM_CODEC.encode(buffer, entry.quest);
            target.writeEnum(entry.state);
        });
    }

    private static NpcView read(RegistryFriendlyByteBuf buffer) {
        return new NpcView(buffer.readVarInt(), buffer.readUtf(), buffer.readEnum(NpcProfession.class), buffer.readEnum(Personality.class), buffer.readUtf(),
            buffer.readVarInt(), buffer.readVarInt(), ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buffer), buffer.readVarInt(), buffer.readBoolean(),
            buffer.readList(source -> new Entry(Quest.STREAM_CODEC.decode(buffer), source.readEnum(State.class))));
    }
}
