package com.relicbound.progression;

import com.relicbound.Relicbound;
import com.relicbound.race.RaceTrial;
import com.relicbound.race.Races;
import com.relicbound.skill.ability.ExcavateAbility;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;

/** Where progression XP comes from, and when progress is sent to players. */
public final class ProgressionEvents {
    /** Mobs that count as bosses. Data packs and other mods can add theirs. */
    public static final TagKey<EntityType<?>> BOSSES =
        TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "bosses"));
    private static final TagKey<Block> RICH_ORES =
        TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "rich_ores"));

    private static final double MONSTER_XP = 4.0;
    private static final double MONSTER_XP_PER_HEALTH = 0.3;
    private static final double MAX_MONSTER_XP = 60.0;
    private static final double BOSS_XP = 300.0;
    private static final double FIRST_BOSS_XP = 500.0;
    /** Bosses grow with players, so what they are worth does, too. */
    private static final double BOSS_XP_PER_LEVEL = 6.0;
    private static final double BOSS_SHARE_DISTANCE = 64.0;
    private static final double ORE_XP = 4.0;
    private static final double RICH_ORE_XP = 15.0;
    private static final double FISHING_XP = 6.0;
    private static final double BREEDING_XP = 4.0;

    private ProgressionEvents() {
    }

    public static void register() {
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(event -> sync(event.getEntity()));
        PlayerEvent.PlayerChangedDimensionEvent.BUS.addListener(event -> sync(event.getEntity()));
        PlayerEvent.PlayerRespawnEvent.BUS.addListener(ProgressionEvents::onRespawn);
        LivingDeathEvent.BUS.addListener(ProgressionEvents::onDeath);
        BlockEvent.BreakEvent.BUS.addListener(ProgressionEvents::onBlockBroken);
        ItemFishedEvent.BUS.addListener(event -> {
            give(event.getEntity(), FISHING_XP);
        });
        BabyEntitySpawnEvent.BUS.addListener(event -> {
            give(event.getCausedByPlayer(), BREEDING_XP);
        });
        AdvancementEvent.AdvancementEarnEvent.BUS.addListener(ProgressionEvents::onAdvancement);
    }

    private static void give(Player player, double xp) {
        if (player instanceof ServerPlayer serverPlayer) {
            Progression.addXp(serverPlayer, xp);
        }
    }

    private static void sync(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            Progression.sync(serverPlayer);
        }
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event.getEntity());
        if (!event.isEndConquered()) {
            // The new body was healed before it had its extra hearts.
            event.getEntity().setHealth(event.getEntity().getMaxHealth());
        }
    }

    private static void onDeath(LivingDeathEvent event) {
        LivingEntity mob = event.getEntity();
        if (!(event.getSource().getEntity() instanceof ServerPlayer killer) || killer == mob) {
            return;
        }
        if (mob.getType().is(BOSSES)) {
            for (ServerPlayer player : killer.level().players()) {
                if (player == killer || player.isAlive() && !player.isSpectator() && player.distanceToSqr(mob) < BOSS_SHARE_DISTANCE * BOSS_SHARE_DISTANCE) {
                    rewardBossKill(player, mob.getType());
                }
            }
        } else if (mob instanceof Enemy) {
            Progression.addXp(killer, Math.min(MONSTER_XP + mob.getMaxHealth() * MONSTER_XP_PER_HEALTH, MAX_MONSTER_XP));
        }
    }

    private static void rewardBossKill(ServerPlayer player, EntityType<?> type) {
        String boss = EntityType.getKey(type).toString();
        boolean first = Progression.get(player).bossKills(boss) == 0;
        Progression.addBossKill(player, boss);
        Progression.addXp(player, BOSS_XP + BOSS_XP_PER_LEVEL * Progression.get(player).level() + (first ? FIRST_BOSS_XP : 0.0));
        Progression.award(player, "progression/first_boss");
        PlayerProgress progress = Progression.get(player);
        boolean all = BuiltInRegistries.ENTITY_TYPE.get(BOSSES).stream().flatMap(bosses -> bosses.stream())
            .allMatch(holder -> progress.bossKills(EntityType.getKey(holder.value()).toString()) > 0);
        if (all) {
            Progression.award(player, "progression/all_bosses");
        }
    }

    private static void onBlockBroken(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }
        BlockState state = event.getState();
        // With Silk Touch the ore comes back as a block, so it could be mined for XP forever.
        if (!player.hasInfiniteMaterials() && state.is(Tags.Blocks.ORES) && player.hasCorrectToolForDrops(state) && !hasSilkTouch(player)) {
            Progression.addXp(player, state.is(RICH_ORES) ? RICH_ORE_XP : ORE_XP);
            Races.onTrial(player, RaceTrial.MINED_ORE);
        }
        ExcavateAbility.onBlockBroken(player, event.getPos(), state);
    }

    private static boolean hasSilkTouch(ServerPlayer player) {
        return EnchantmentHelper.getItemEnchantmentLevel(
            player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), player.getMainHandItem()) > 0;
    }

    private static void onAdvancement(AdvancementEvent.AdvancementEarnEvent event) {
        // Recipes have no display. Our own level milestones would feed back into themselves.
        event.getAdvancement().value().display().ifPresent(display -> {
            if (!event.getAdvancement().id().toString().startsWith(Relicbound.MOD_ID + ":progression/")) {
                give(event.getEntity(), display.getType() == AdvancementType.CHALLENGE ? 100.0 : display.getType() == AdvancementType.GOAL ? 30.0 : 10.0);
            }
        });
    }
}
