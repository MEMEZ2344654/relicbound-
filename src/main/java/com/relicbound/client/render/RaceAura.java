package com.relicbound.client.render;

import com.relicbound.config.ClientConfig;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.Races;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.player.Player;

/** A few sparks in the color of their race around players who have reached its last form. */
public final class RaceAura {
    private static final int INTERVAL = 6;

    private RaceAura() {
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.isPaused() || !ClientConfig.RACE_AURAS.get()) {
            return;
        }
        for (Player player : minecraft.level.players()) {
            if ((player.tickCount + player.getId()) % INTERVAL != 0 || player.isInvisible() || player.isSpectator()) {
                continue;
            }
            ActiveRace race = Races.of(player);
            if (race == null || !race.isFinal() || race.stage() == 0) {
                continue;
            }
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0;
            minecraft.level.addParticle(new DustParticleOptions(race.race().color(), 0.8F), player.getX() + Math.cos(angle) * 0.6, player.getY() + player.getRandom().nextDouble() * 1.2,
                player.getZ() + Math.sin(angle) * 0.6, 0.0, 0.03, 0.0);
        }
    }
}
