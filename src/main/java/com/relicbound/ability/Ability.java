package com.relicbound.ability;

import com.relicbound.config.ServerConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** An active ability that a player triggers with a key. Armor sets and some items have one. */
public abstract class Ability {
    private final String name;
    private final int cooldownTicks;

    protected Ability(String name, int cooldownSeconds) {
        this.name = name;
        this.cooldownTicks = cooldownSeconds * 20;
    }

    public final String name() {
        return this.name;
    }

    /** Whether the cooldown only starts once the ability has ended. It then has to start it itself. */
    public boolean coolsDownLater() {
        return false;
    }

    public final int cooldownTicks() {
        return this.cooldownTicks;
    }

    public final Component displayName() {
        return Component.translatable("ability.relicbound." + this.name);
    }

    public final Component description() {
        return Component.translatable("ability.relicbound." + this.name + ".description");
    }

    /**
     * Runs the ability on the server.
     *
     * @param level how strong the ability is, from 0 to 5
     * @return false if nothing happened, in which case no cooldown starts
     */
    public abstract boolean activate(ServerPlayer player, int level);

    /** Finds what an ability may hurt: monsters, mobs attacking the player and, if the server allows it, other players. */
    protected static List<LivingEntity> targetsAround(ServerPlayer player, AABB area) {
        return player.level().getEntitiesOfClass(LivingEntity.class, area, target -> isTarget(player, target));
    }

    protected static boolean isTarget(ServerPlayer player, LivingEntity target) {
        if (target == player || !target.isAlive() || target.isSpectator() || target.isAlliedTo(player)) {
            return false;
        }
        if (target instanceof Player other) {
            return ServerConfig.ABILITIES_HURT_PLAYERS.get() && !other.isCreative() && player.canHarmPlayer(other);
        }
        if (target instanceof OwnableEntity pet && pet.getOwner() == player) {
            return false;
        }
        return target instanceof Enemy || target instanceof Mob mob && mob.getTarget() == player;
    }
}
