package com.relicbound.network;

import com.relicbound.progression.PlayerStat;
import com.relicbound.progression.Progression;
import com.relicbound.skill.Skill;
import com.relicbound.skill.Skills;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

/**
 * What a player does on the character screen. {@link Progression} checks points and requirements.
 *
 * @param target name of the stat or skill, or empty for a reset
 * @param amount points to put into a stat
 */
public record SpendPointsPacket(Action action, String target, int amount) {
    public enum Action {
        ADD_STAT,
        LEARN_SKILL,
        EQUIP_SKILL,
        RESET
    }

    private static final int MAX_NAME_LENGTH = 64;

    public static final StreamCodec<RegistryFriendlyByteBuf, SpendPointsPacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> {
            buffer.writeEnum(packet.action);
            buffer.writeUtf(packet.target, MAX_NAME_LENGTH);
            buffer.writeVarInt(packet.amount);
        },
        buffer -> new SpendPointsPacket(buffer.readEnum(Action.class), buffer.readUtf(MAX_NAME_LENGTH), buffer.readVarInt()));

    void handle(CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        Skill skill = Skills.get(this.target);
        switch (this.action) {
            case ADD_STAT -> {
                for (PlayerStat stat : PlayerStat.values()) {
                    if (stat.getSerializedName().equals(this.target)) {
                        Progression.addStat(player, stat, this.amount);
                    }
                }
            }
            case LEARN_SKILL -> {
                if (skill != null) {
                    Progression.learn(player, skill);
                }
            }
            case EQUIP_SKILL -> {
                if (skill != null) {
                    Progression.equip(player, skill);
                }
            }
            case RESET -> Progression.resetPoints(player);
        }
    }
}
