package com.relicbound.skill.ability;

import com.relicbound.ability.Ability;
import com.relicbound.network.ModNetwork;
import com.relicbound.network.OreSensePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** Delver: shows ores through walls for a while. The player's own client finds and draws them. */
public final class OreSenseAbility extends Ability {
    public OreSenseAbility() {
        super("ore_sense", 60);
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        ModNetwork.sendToPlayer(player, new OreSensePacket(200 + 40 * level));
        player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.7F, 1.6F);
        return true;
    }
}
