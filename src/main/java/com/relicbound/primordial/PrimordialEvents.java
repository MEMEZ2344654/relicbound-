package com.relicbound.primordial;

import com.relicbound.primordial.trial.Trials;
import java.util.Iterator;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.listener.Priority;

/** Connects the primordial items to the game. */
public final class PrimordialEvents {
    private static final int DELIVERY_TICKS = 40;

    private PrimordialEvents() {
    }

    public static void register() {
        TickEvent.PlayerTickEvent.Post.BUS.addListener(PrimordialEvents::onTick);
        AttackEntityEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof LivingEntity target && target.isAlive()) {
                PrimordialPassives.onStrike(player, target);
            }
        });
        LivingAttackEvent.BUS.addListener(PrimordialEvents::onAttacked);
        LivingHurtEvent.BUS.addListener(PrimordialEvents::onHurt);
        LivingDeathEvent.BUS.addListener(Priority.HIGH, PrimordialEvents::onDeath);
        LivingDropsEvent.BUS.addListener(Priority.HIGH, PrimordialEvents::onDrops);
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                PrimordialPassives.unload(player);
            }
        });
        ServerStoppedEvent.BUS.addListener(event -> {
            Primordials.forgetSightings();
        });
        Trials.register();
    }

    private static void onTick(TickEvent.PlayerTickEvent.Post event) {
        if (!(event.player() instanceof ServerPlayer player) || !player.isAlive()) {
            return;
        }
        PrimordialPassives.tick(player);
        if (player.tickCount % DELIVERY_TICKS == 0 && PrimordialLedger.get(player.level().getServer()).deliver(player)) {
            player.displayClientMessage(Component.translatable("gui.relicbound.primordial.returned").withStyle(ChatFormatting.GRAY), false);
        }
    }

    /** Returning true cancels the attack. */
    private static boolean onAttacked(LivingAttackEvent event) {
        return event.getEntity() instanceof ServerPlayer player && PrimordialPassives.ignores(player, event.getSource());
    }

    private static void onHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            event.setAmount(event.getAmount() * PrimordialPassives.damageTaken(player, event.getSource()));
        }
        if (event.getSource().getDirectEntity() instanceof ServerPlayer player && player != event.getEntity()
            && event.getSource().is(DamageTypes.PLAYER_ATTACK)) {
            event.setAmount(PrimordialPassives.strikeDamage(player, event.getEntity(), event.getAmount()));
        }
    }

    /** Returning true cancels the death. */
    private static boolean onDeath(LivingDeathEvent event) {
        return event.getEntity() instanceof ServerPlayer player && PrimordialPassives.onDeath(player, event.getSource());
    }

    /** They stay with their owner, whatever happens. */
    private static boolean onDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            for (Iterator<ItemEntity> drops = event.getDrops().iterator(); drops.hasNext(); ) {
                ItemEntity drop = drops.next();
                PrimordialBond bond = PrimordialItem.bond(drop.getItem());
                if (bond != null) {
                    PrimordialLedger.get(player.level().getServer()).sendHome(bond.owner(), drop.getItem());
                    drops.remove();
                }
            }
        }
        return false;
    }
}
