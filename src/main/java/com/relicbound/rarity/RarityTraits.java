package com.relicbound.rarity;

import com.mojang.serialization.DynamicOps;
import com.relicbound.loot.GearRoller;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * What makes each rarity more than bigger numbers.
 *
 * <ul>
 * <li>Common: 25% more durability, see {@link Gear}
 * <li>Uncommon: more experience from mobs
 * <li>Rare: critical hits
 * <li>Epic: heals on kill
 * <li>Legendary: never breaks, see {@link Gear}
 * <li>Mythic: stays with its owner after death
 * <li>Cursed: more damage dealt and taken, and always one curse, see {@link GearRoller}
 * <li>Fortune: mobs sometimes drop twice as much
 * <li>Gold: kills and mined stone sometimes give gold nuggets
 * </ul>
 */
public final class RarityTraits {
    private static final float UNCOMMON_EXPERIENCE = 0.1F;
    private static final float RARE_CRIT_CHANCE = 0.05F;
    private static final float EPIC_HEAL = 1.0F;
    private static final float CURSED_DAMAGE_DEALT = 0.08F;
    private static final float CURSED_DAMAGE_TAKEN = 0.05F;
    private static final float FORTUNE_DOUBLE_DROPS = 0.1F;
    private static final float GOLD_KILL_CHANCE = 0.25F;
    private static final float GOLD_MINE_CHANCE = 0.03F;

    private static final String SOULBOUND_KEY = "relicbound:soulbound";

    private RarityTraits() {
    }

    public static void register() {
        LivingDeathEvent.BUS.addListener(RarityTraits::onDeath);
        LivingDropsEvent.BUS.addListener(RarityTraits::onDrops);
        PlayerEvent.PlayerRespawnEvent.BUS.addListener(RarityTraits::onRespawn);
    }

    private static int count(List<RolledGear> gear, Rarity rarity) {
        int count = 0;
        for (RolledGear item : gear) {
            if (item.rarity() == rarity) {
                count++;
            }
        }
        return count;
    }

    public static float damageBonus(List<RolledGear> gear) {
        return count(gear, Rarity.CURSED) * CURSED_DAMAGE_DEALT;
    }

    public static float extraDamageTaken(List<RolledGear> gear) {
        return count(gear, Rarity.CURSED) * CURSED_DAMAGE_TAKEN;
    }

    public static float critChance(List<RolledGear> gear) {
        return count(gear, Rarity.RARE) * RARE_CRIT_CHANCE;
    }

    public static float experienceBonus(List<RolledGear> gear) {
        return count(gear, Rarity.UNCOMMON) * UNCOMMON_EXPERIENCE;
    }

    public static void onStoneMined(ServerLevel level, BlockPos pos, List<RolledGear> gear) {
        if (level.getRandom().nextFloat() < count(gear, Rarity.GOLD) * GOLD_MINE_CHANCE) {
            Block.popResource(level, pos, new ItemStack(Items.GOLD_NUGGET));
        }
    }

    private static void onDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof LivingEntity killer && killer != event.getEntity() && !killer.level().isClientSide()) {
            int epic = count(Gear.active(killer, killer.getMainHandItem()), Rarity.EPIC);
            if (epic > 0) {
                killer.heal(epic * EPIC_HEAL);
            }
        }
    }

    private static void onDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            keepSoulbound(player, event);
        } else if (event.getEntity() instanceof Enemy && event.getSource().getEntity() instanceof ServerPlayer killer) {
            addExtraDrops(event, killer);
        }
    }

    private static void addExtraDrops(LivingDropsEvent event, ServerPlayer killer) {
        LivingEntity mob = event.getEntity();
        ServerLevel level = killer.level();
        List<RolledGear> gear = Gear.active(killer, killer.getMainHandItem());
        if (level.getRandom().nextFloat() < count(gear, Rarity.FORTUNE) * FORTUNE_DOUBLE_DROPS) {
            for (ItemEntity drop : List.copyOf(event.getDrops())) {
                // Gear is left out, so nothing valuable can be duplicated.
                if (drop.getItem().isStackable()) {
                    event.getDrops().add(new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), drop.getItem().copy()));
                }
            }
        }
        if (level.getRandom().nextFloat() < count(gear, Rarity.GOLD) * GOLD_KILL_CHANCE) {
            ItemStack nuggets = new ItemStack(Items.GOLD_NUGGET, 1 + level.getRandom().nextInt(3));
            event.getDrops().add(new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), nuggets));
        }
    }

    /** Stored with the player instead of in memory, so nothing is lost if they leave before respawning. */
    private static void keepSoulbound(ServerPlayer player, LivingDropsEvent event) {
        List<ItemStack> kept = new ArrayList<>(readSoulbound(player));
        event.getDrops().removeIf(drop -> {
            RolledGear gear = Gear.get(drop.getItem());
            return gear != null && gear.rarity() == Rarity.MYTHIC && kept.add(drop.getItem().copy());
        });
        if (!kept.isEmpty()) {
            ItemStack.CODEC.listOf().encodeStart(ops(player), kept).ifSuccess(tag -> {
                // Forge copies this part of a player's data to the body they respawn in.
                CompoundTag persisted = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
                persisted.put(SOULBOUND_KEY, tag);
                player.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, persisted);
            }).ifError(error -> event.getDrops().addAll(kept.stream()
                .map(stack -> new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), stack)).toList()));
        }
    }

    private static List<ItemStack> readSoulbound(ServerPlayer player) {
        Tag tag = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG).get(SOULBOUND_KEY);
        return tag == null ? List.of() : ItemStack.CODEC.listOf().parse(ops(player), tag).result().orElse(List.of());
    }

    private static DynamicOps<Tag> ops(ServerPlayer player) {
        return player.registryAccess().createSerializationContext(NbtOps.INSTANCE);
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            List<ItemStack> kept = readSoulbound(player);
            player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG).remove(SOULBOUND_KEY);
            kept.forEach(stack -> player.getInventory().placeItemBackInInventory(stack.copy()));
        }
    }
}
