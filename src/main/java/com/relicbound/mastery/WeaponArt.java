package com.relicbound.mastery;

import com.relicbound.ability.Ability;
import com.relicbound.race.ability.Moves;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/** Something special that a mastered weapon can do. */
public final class WeaponArt extends Ability {
    private final Moves.Move[] moves;

    WeaponArt(String name, int cooldownSeconds, Moves.Move... moves) {
        super(name, cooldownSeconds);
        this.moves = moves;
    }

    @Override
    public boolean activate(ServerPlayer player, int level) {
        return this.perform(player, level, null);
    }

    /** @param target whoever was hit, for those that come with a strike */
    boolean perform(ServerPlayer player, int power, @Nullable LivingEntity target) {
        return Moves.perform(player, power, this.name(), target, this.moves);
    }
}
