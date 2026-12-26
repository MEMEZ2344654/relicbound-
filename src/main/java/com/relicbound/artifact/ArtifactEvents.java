package com.relicbound.artifact;

import com.relicbound.affix.ArtifactAffixes;
import com.relicbound.artifact.ability.AshenShroudAbility;
import com.relicbound.network.ArtifactsPacket;
import com.relicbound.network.ModNetwork;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Lets artifacts react to the world, and keeps what they remember between those moments. */
public final class ArtifactEvents {
    /** A place and time the Hourglass can return to. */
    public record Moment(ResourceKey<Level> dimension, Vec3 position, float yaw, float pitch, float health) {
    }

    /** Memories of one player. None of this is worth saving. */
    private static final class Memory {
        private final Deque<Moment> moments = new ArrayDeque<>();
        private int souls;
        private int lastSoulChange;
        private int shroudEnd;
        private int shroudLevel;
    }

    public static final int MAX_SOULS = 20;
    private static final int SOUL_FADE_TICKS = 400;
    private static final int TICKS_PER_MOMENT = 10;
    private static final int MOMENTS = 10;

    private static final Map<UUID, Memory> MEMORIES = new HashMap<>();

    private ArtifactEvents() {
    }

    public static void register() {
        LivingHealEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                event.setAmount(event.getAmount() * (1.0F - Math.min(1.0F, Artifacts.total(player, ArtifactAffixes.PARCHED))));
            }
            return false;
        });
        LivingDeathEvent.BUS.addListener(ArtifactEvents::onDeath);
        TickEvent.PlayerTickEvent.Post.BUS.addListener(ArtifactEvents::onPlayerTick);
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(event -> refresh(event.getEntity()));
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(event -> {
            ArtifactPouch.unload(event.getEntity());
            MEMORIES.remove(event.getEntity().getUUID());
        });
        PlayerEvent.PlayerRespawnEvent.BUS.addListener(event -> {
            MEMORIES.remove(event.getEntity().getUUID());
            refresh(event.getEntity());
        });
        PlayerEvent.PlayerChangedDimensionEvent.BUS.addListener(event -> refresh(event.getEntity()));
    }

    private static Memory memory(ServerPlayer player) {
        return MEMORIES.computeIfAbsent(player.getUUID(), key -> new Memory());
    }

    /** Also called when a player's level changes, because levels open slots. */
    public static void refresh(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            ArtifactPouch.of(serverPlayer).refresh();
        }
    }

    // --- Souls -----------------------------------------------------------------------------------------------------

    public static int souls(ServerPlayer player) {
        return memory(player).souls;
    }

    public static void setSouls(ServerPlayer player, int souls) {
        Memory memory = memory(player);
        memory.lastSoulChange = player.tickCount;
        if (memory.souls != souls) {
            memory.souls = souls;
            List<ItemStack> worn = new ArrayList<>();
            for (int slot = 0; slot < Artifacts.SLOTS; slot++) {
                worn.add(ArtifactPouch.of(player).getItem(slot).copy());
            }
            ModNetwork.sendToPlayer(player, new ArtifactsPacket(worn, souls));
        }
    }

    private static boolean keepsSouls(ServerPlayer player) {
        return Artifacts.total(player, ArtifactAffixes.SOUL_KEEPER) > 0.0F;
    }

    private static boolean onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Enemy && event.getSource().getEntity() instanceof ServerPlayer player && keepsSouls(player)) {
            setSouls(player, Math.min(MAX_SOULS, souls(player) + 1));
            player.level().sendParticles(ParticleTypes.SCULK_SOUL, event.getEntity().getX(), event.getEntity().getY(0.7), event.getEntity().getZ(), 4, 0.2, 0.3, 0.2, 0.03);
        }
        return false;
    }

    // --- Time and fire ---------------------------------------------------------------------------------------------

    /** The oldest moment still remembered, about five seconds ago, or null. Remembering starts over afterward. */
    public static @Nullable Moment takeMoment(ServerPlayer player) {
        Deque<Moment> moments = memory(player).moments;
        Moment oldest = moments.peekFirst();
        moments.clear();
        return oldest;
    }

    public static void startShroud(ServerPlayer player, int ticks, int level) {
        Memory memory = memory(player);
        memory.shroudEnd = player.tickCount + ticks;
        memory.shroudLevel = level;
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (!(event.player() instanceof ServerPlayer player) || !player.isAlive()) {
            return;
        }
        Memory memory = memory(player);
        if (player.tickCount % TICKS_PER_MOMENT == 0) {
            memory.moments.addLast(new Moment(player.level().dimension(), player.position(), player.getYRot(), player.getXRot(), player.getHealth()));
            if (memory.moments.size() > MOMENTS) {
                memory.moments.removeFirst();
            }
        }
        if (player.tickCount < memory.shroudEnd) {
            AshenShroudAbility.burn(player, memory.shroudLevel, player.tickCount);
        }
        if (memory.souls > 0 && player.tickCount - memory.lastSoulChange > SOUL_FADE_TICKS) {
            setSouls(player, keepsSouls(player) ? memory.souls - 1 : 0);
        }
    }

    /** A crooked line of sparks. */
    public static void drawLightning(ServerLevel level, Vec3 from, Vec3 to) {
        RandomSource random = level.getRandom();
        int steps = Math.max(3, (int) (from.distanceTo(to) * 4.0));
        for (int step = 0; step <= steps; step++) {
            Vec3 point = from.lerp(to, (double) step / steps);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, point.x + (random.nextDouble() - 0.5) * 0.3, point.y + (random.nextDouble() - 0.5) * 0.3,
                point.z + (random.nextDouble() - 0.5) * 0.3, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }
}
