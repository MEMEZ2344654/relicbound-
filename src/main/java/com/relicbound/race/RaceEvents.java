package com.relicbound.race;

import com.relicbound.race.ability.Breaths;
import com.relicbound.race.ability.FrozenFoes;
import com.relicbound.race.ability.LastingEffects;
import com.relicbound.race.ability.UndyingGuard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.listener.Priority;
import net.minecraftforge.registries.DataPackRegistryEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Connects races to the game, and holds players in place until they have chosen one. */
public final class RaceEvents {
    private static final int REMINDER_TICKS = 100;

    /** Where players who are choosing stand. */
    private static final Map<UUID, Vec3> HELD = new HashMap<>();

    private RaceEvents() {
    }

    public static void register() {
        DataPackRegistryEvent.NewRegistry.BUS.addListener(event -> {
            event.dataPackRegistry(Race.REGISTRY, Race.CODEC, Race.CODEC);
        });
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                Races.join(player);
            }
        });
        PlayerEvent.PlayerRespawnEvent.BUS.addListener(Priority.HIGH, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                RaceEffects.update(player);
            }
        });
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                Races.unload(player);
                RaceEffects.unload(player);
                RaceFlight.unload(player);
                BeastForms.unload(player);
                LastingEffects.unload(player);
                Breaths.unload(player);
                HELD.remove(player.getUUID());
            }
        });
        TickEvent.PlayerTickEvent.Post.BUS.addListener(RaceEvents::onTick);
        TickEvent.ServerTickEvent.Post.BUS.addListener(event -> {
            FrozenFoes.tick();
        });
        ServerStoppedEvent.BUS.addListener(event -> {
            FrozenFoes.clear();
        });
        LivingAttackEvent.BUS.addListener(RaceEvents::onAttacked);
        LivingHurtEvent.BUS.addListener(RaceEvents::onHurt);
        LivingDeathEvent.BUS.addListener(Priority.HIGH, UndyingGuard::onDeath);
        LivingDeathEvent.BUS.addListener(event -> {
            onDeath(event);
        });

        AttackEntityEvent.BUS.addListener(RaceEvents::isBlocked);
        PlayerEvent.BreakSpeed.BUS.addListener(RaceEvents::isBlocked);
        PlayerInteractEvent.LeftClickBlock.BUS.addListener(RaceEvents::isBlocked);
        PlayerInteractEvent.RightClickItem.BUS.addListener(RaceEvents::isBlocked);
        PlayerInteractEvent.RightClickBlock.BUS.addListener(RaceEvents::isBlocked);
        PlayerInteractEvent.EntityInteract.BUS.addListener(RaceEvents::isBlocked);
        PlayerInteractEvent.EntityInteractSpecific.BUS.addListener(RaceEvents::isBlocked);
    }

    /** Returning true cancels what the player tries to do. */
    private static boolean isBlocked(PlayerEvent event) {
        return event.getEntity() instanceof ServerPlayer player && Races.isChoosing(player);
    }

    private static void onTick(TickEvent.PlayerTickEvent.Post event) {
        if (!(event.player() instanceof ServerPlayer player)) {
            return;
        }
        if (Races.isChoosing(player)) {
            hold(player);
            return;
        }
        HELD.remove(player.getUUID());
        RaceEffects.tick(player);
        RaceFlight.tick(player);
        BeastForms.tick(player);
        LastingEffects.tick(player);
        Breaths.tick(player);
    }

    private static void hold(ServerPlayer player) {
        Vec3 place = HELD.computeIfAbsent(player.getUUID(), id -> player.position());
        // Falling is fine. Anything else is not.
        if (player.position().subtract(place).horizontalDistanceSqr() > 0.01 || player.getY() > place.y + 0.1) {
            // Someone else may have moved the player on purpose, such as a command or a dungeon that closed.
            if (player.position().distanceToSqr(place) > 64.0) {
                HELD.put(player.getUUID(), player.position());
            } else {
                player.teleportTo(place.x, Math.min(place.y, player.getY()), place.z);
            }
        } else if (player.getY() < place.y) {
            HELD.put(player.getUUID(), new Vec3(place.x, player.getY(), place.z));
        }
        player.resetFallDistance();
        if (player.tickCount % REMINDER_TICKS == 0) {
            Races.openMenu(player);
        }
    }

    /** Returning true cancels the attack. */
    private static boolean onAttacked(LivingAttackEvent event) {
        return FrozenFoes.preventsAttack(event.getSource()) || event.getEntity() instanceof ServerPlayer player && (Races.isChoosing(player) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
            || RaceEffects.ignores(player, event.getSource()));
    }

    private static void onHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            event.setAmount(event.getAmount() * RaceEffects.damageFactor(player, event.getSource()));
            RaceFlight.onHurt(player);
        }
    }

    private static void onDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player && player != event.getEntity()) {
            ActiveRace active = Races.of(player);
            if (active != null && active.race().trial().countsKill(player, event.getEntity(), event.getSource())) {
                Races.onTrial(player, active.race().trial());
            }
        }
    }
}
