package com.relicbound.loot;

import com.relicbound.rarity.Gear;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.TradeWithVillagerEvent;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Gives a rarity to gear that players craft or buy, and keeps carried gear up to date.
 *
 * <p>When Minecraft announces a crafted item it may already have moved a copy into the inventory. So the item type is only
 * remembered here, and the finished item is rolled a moment later, once it is in the player's hands.
 */
public final class CraftedGear {
    private static final int TICKS_PER_CHECK = 5;

    private static final Map<Player, Set<Item>> PENDING = new WeakHashMap<>();

    private CraftedGear() {
    }

    public static void register() {
        PlayerEvent.ItemCraftedEvent.BUS.addListener(event -> remember(event.getEntity(), event.getCrafting()));
        TradeWithVillagerEvent.BUS.addListener(event -> remember(event.getEntity(), event.getMerchantOffer().getResult()));
        TickEvent.PlayerTickEvent.Post.BUS.addListener(CraftedGear::onPlayerTick);
    }

    private static void remember(Player player, ItemStack stack) {
        if (player instanceof ServerPlayer && GearRoller.canRoll(stack)) {
            PENDING.computeIfAbsent(player, key -> new HashSet<>()).add(stack.getItem());
        }
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (!(event.player() instanceof ServerPlayer player) || player.tickCount % TICKS_PER_CHECK != 0) {
            return;
        }
        Set<Item> pending = PENDING.remove(player);
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            finish(player, player.getInventory().getItem(slot), pending);
        }
        finish(player, player.containerMenu.getCarried(), pending);
    }

    private static void finish(ServerPlayer player, ItemStack stack, @Nullable Set<Item> pending) {
        if (pending != null && pending.contains(stack.getItem()) && Gear.get(stack) == null) {
            GearRoller.roll(stack, GearRoller.Source.CRAFTED, GearRoller.luck(player), 0, player.getRandom());
        }
        Gear.refresh(stack);
        Gear.updateDormant(stack, player);
    }
}
