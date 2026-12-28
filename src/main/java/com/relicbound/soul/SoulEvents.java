package com.relicbound.soul;

import com.relicbound.item.ModItems;
import com.relicbound.primordial.PrimordialPassives;
import com.relicbound.race.ability.UndyingGuard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.listener.Priority;

import java.util.List;

/** Connects falling, ghosts and souls to the game. */
public final class SoulEvents {
    private static final float FRAGMENT_CHANCE = 0.04F;

    private SoulEvents() {
    }

    public static void register() {
        // Before dungeons take a life, but after everything that lets a player go on fighting.
        LivingDeathEvent.BUS.addListener(Priority.HIGHEST, event -> event.getEntity() instanceof ServerPlayer player
            && (UndyingGuard.onDeath(event) || PrimordialPassives.onDeath(player, event.getSource()) || Downed.onDeath(player, event.getSource())));
        // Only what nobody prevented gets here.
        LivingDeathEvent.BUS.addListener(Priority.LOWEST, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                Souls.onDeath(player);
            } else {
                Downed.onKill(event.getEntity(), event.getSource().getEntity() instanceof ServerPlayer killer ? killer : null);
            }
            return false;
        });
        LivingDropsEvent.BUS.addListener(Priority.LOWEST, SoulEvents::onDrops);
        LivingExperienceDropEvent.BUS.addListener(Priority.LOWEST, event -> {
            if (event.getEntity() instanceof ServerPlayer player && Souls.keepExperience(player)) {
                event.setDroppedExperience(0);
            }
        });

        TickEvent.PlayerTickEvent.Post.BUS.addListener(event -> {
            if (event.player() instanceof ServerPlayer player) {
                Downed.tick(player);
                Ghosts.tick(player);
                if (player.tickCount % 5 == 0) {
                    Downed.sendTo(player);
                }
            }
        });
        TickEvent.ServerTickEvent.Post.BUS.addListener(event -> {
            Souls.tick(event.server());
        });
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                Ghosts.end(player);
                Downed.onJoin(player);
            }
        });
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                Ghosts.end(player);
                Downed.unload(player);
            }
        });
        PlayerEvent.PlayerRespawnEvent.BUS.addListener(Priority.LOW, event -> {
            if (event.getEntity() instanceof ServerPlayer player && !event.isEndConquered()) {
                Souls.onRespawn(player);
            }
        });
        ServerStoppedEvent.BUS.addListener(event -> {
            Downed.clear();
            Souls.clear();
        });

        LivingAttackEvent.BUS.addListener(event -> {
            boolean helpless = event.getEntity() instanceof ServerPlayer player && isHelpless(player) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY);
            return helpless || event.getSource().getEntity() instanceof ServerPlayer attacker && isHelpless(attacker);
        });
        LivingDamageEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player && event.getAmount() > 0.0F) {
                Downed.onHurt(player);
            }
        });
        LivingHealEvent.BUS.addListener(event -> event.getEntity() instanceof ServerPlayer player && Downed.isDowned(player));
        LivingChangeTargetEvent.BUS.addListener(event -> event.getNewTarget() instanceof ServerPlayer player && isHelpless(player));

        AttackEntityEvent.BUS.addListener(SoulEvents::isBlocked);
        PlayerEvent.BreakSpeed.BUS.addListener(SoulEvents::isBlocked);
        PlayerInteractEvent.LeftClickBlock.BUS.addListener(SoulEvents::isBlocked);
        PlayerInteractEvent.RightClickItem.BUS.addListener(SoulEvents::isBlocked);
        PlayerInteractEvent.RightClickBlock.BUS.addListener(SoulEvents::isBlocked);
        PlayerInteractEvent.EntityInteractSpecific.BUS.addListener(SoulEvents::isBlocked);
        PlayerInteractEvent.EntityInteract.BUS.addListener(SoulEvents::onInteract);
    }

    /** Downed players and ghosts can neither do anything nor be hurt. */
    private static boolean isHelpless(ServerPlayer player) {
        return Downed.isDowned(player) || Ghosts.isGhost(player);
    }

    /** Returning true cancels what the player tries to do. */
    private static boolean isBlocked(PlayerEvent event) {
        return event.getEntity() instanceof ServerPlayer player ? isHelpless(player) : ClientFallen.isDowned(event.getEntity().getUUID());
    }

    private static boolean onInteract(PlayerInteractEvent.EntityInteract event) {
        if (isBlocked(event)) {
            return true;
        }
        if (!(event.getTarget() instanceof Player target)) {
            return false;
        }
        if (target instanceof ServerPlayer downed && event.getEntity() instanceof ServerPlayer helper) {
            if (!Downed.isDowned(downed)) {
                return false;
            }
            ItemStack stack = event.getItemStack();
            if (!(stack.getItem() instanceof ResurrectionItem item) || !item.useOnDowned(helper, stack, downed)) {
                Downed.help(helper, downed);
            }
        } else if (!ClientFallen.isDowned(target.getUUID())) {
            return false;
        }
        event.setCancellationResult(InteractionResult.CONSUME);
        return true;
    }

    private static boolean onDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            List<ItemStack> items = event.getDrops().stream().map(drop -> drop.getItem().copy()).toList();
            if (Souls.keepItems(player, items)) {
                event.getDrops().clear();
            }
        } else if (event.getEntity().getType().is(EntityTypeTags.UNDEAD) && event.getSource().getEntity() instanceof ServerPlayer && event.getEntity().getRandom().nextFloat() < FRAGMENT_CHANCE) {
            event.getDrops().add(new ItemEntity(event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), new ItemStack(ModItems.SOUL_FRAGMENT.get())));
        }
        return false;
    }
}
