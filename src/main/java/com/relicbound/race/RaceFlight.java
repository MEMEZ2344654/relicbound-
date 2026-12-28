package com.relicbound.race;

import com.relicbound.config.ServerConfig;
import com.relicbound.dungeon.DungeonManager;
import com.relicbound.network.ModNetwork;
import com.relicbound.network.RaceFlightPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Abilities;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import com.relicbound.soul.Downed;
import com.relicbound.soul.Ghosts;

/**
 * Lets races with wings fly like in creative mode. If the server wants it, wings tire in the air and rest on the ground, and
 * tired players sink slowly instead of falling. Everything is decided here, on the server.
 */
public final class RaceFlight {
    /** Remembers that flying came from here, so that nobody else's permission to fly is ever taken away. */
    private static final String GRANTED_KEY = "relicbound:wings";
    private static final String IN_AIR_KEY = "relicbound:wings_open";
    private static final String ENERGY_KEY = "relicbound:wing_energy";

    private static final float SPEED = 0.05F;
    private static final int TICKS_TO_REST = 100;
    /** Share of energy that is needed to take off again after running out. */
    private static final float TAKE_OFF = 0.25F;
    private static final int ENERGY_LOST_WHEN_HURT = 30;
    private static final int FLAP_TICKS = 14;
    private static final int SYNC_TICKS = 5;

    private static final class State {
        private final ServerPlayer owner;
        private float energy;
        private boolean tired;
        private boolean toldAboutDungeon;
        private int sentEnergy = -1;
        private int sentMax = -1;

        private State(ServerPlayer owner, float energy) {
            this.owner = owner;
            this.energy = energy;
        }
    }

    private static final Map<UUID, State> STATES = new HashMap<>();
    /** Players who were told that they can fly since they joined. */
    private static final Set<UUID> TOLD = new HashSet<>();

    private RaceFlight() {
    }

    /** How long someone of this form can fly, in ticks. 0 if they cannot. */
    static int maxTicks(@Nullable ActiveRace race) {
        return race == null || !ServerConfig.RACE_FLIGHT.get() ? 0 : (int) Math.round(race.form().flight() * 20.0 * ServerConfig.RACE_FLIGHT_TIME.get());
    }

    private static CompoundTag saved(ServerPlayer player) {
        return player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
    }

    private static void save(ServerPlayer player, CompoundTag tag) {
        player.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, tag);
    }

    private static State state(ServerPlayer player, int max) {
        State state = STATES.get(player.getUUID());
        if (state == null || state.owner != player) {
            state = new State(player, Math.min(max, saved(player).getFloatOr(ENERGY_KEY, max)));
            STATES.put(player.getUUID(), state);
        }
        return state;
    }

    static void tick(ServerPlayer player) {
        ActiveRace race = Races.of(player);
        int max = maxTicks(race);
        if (max <= 0) {
            ground(player);
            State old = STATES.remove(player.getUUID());
            if (old != null && old.sentMax > 0) {
                ModNetwork.sendToPlayer(player, new RaceFlightPacket(0, 0));
            }
            return;
        }
        State state = state(player, max);
        // Creative players and spectators fly as they always do. Dungeons are meant to be walked through.
        if (Downed.isDowned(player)) {
            ground(player);
            return;
        }
        if (Ghosts.isGhost(player)) {
            return;
        }
        boolean dungeon = DungeonManager.isDungeon(player.level()) && !ServerConfig.RACE_DUNGEON_FLIGHT.get();
        if (!player.gameMode().isSurvival() || dungeon) {
            ground(player);
            if (dungeon && !state.toldAboutDungeon) {
                player.sendSystemMessage(Component.translatable("gui.relicbound.race.flight.dungeon").withStyle(ChatFormatting.GRAY));
            }
            state.toldAboutDungeon = dungeon;
            state.energy = max;
            state.tired = false;
            sync(player, state, max);
            return;
        }
        state.toldAboutDungeon = false;
        Abilities abilities = player.getAbilities();
        boolean unlimited = !ServerConfig.RACE_TIRING_WINGS.get();
        if (abilities.flying) {
            state.energy = state.energy - 1.0F;
            effects(player);
        } else if (player.onGround() || player.isInWater() || player.isPassenger()) {
            state.energy += (float) max / TICKS_TO_REST;
        }
        state.energy = unlimited ? max : Math.clamp(state.energy, 0.0F, max);
        if (state.energy <= 0.0F) {
            state.tired = true;
        } else if (state.energy >= max * TAKE_OFF) {
            state.tired = false;
        }
        if (state.tired) {
            ground(player);
            if (!player.onGround() && !player.isInWater()) {
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 10, 0, true, false, false));
            }
        } else {
            release(player);
        }
        sync(player, state, max);
    }

    private static void effects(ServerPlayer player) {
        if (player.tickCount % FLAP_TICKS == 0) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.25F, 1.3F);
            player.level().sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.2, player.getZ(), 2, 0.3, 0.05, 0.3, 0.01);
        }
    }

    /** Allows flying, unless something else does already. */
    private static void release(ServerPlayer player) {
        Abilities abilities = player.getAbilities();
        CompoundTag tag = saved(player);
        boolean granted = tag.getBooleanOr(GRANTED_KEY, false);
        if (abilities.mayfly && (!granted || abilities.getFlyingSpeed() == SPEED)) {
            return;
        }
        abilities.mayfly = true;
        if (tag.getBooleanOr(IN_AIR_KEY, false)) {
            // They left while flying.
            abilities.flying = !player.onGround();
            tag.remove(IN_AIR_KEY);
        }
        abilities.setFlyingSpeed(SPEED);
        player.onUpdateAbilities();
        if (TOLD.add(player.getUUID())) {
            player.sendSystemMessage(Component.translatable("gui.relicbound.race.flight.ready").withStyle(ChatFormatting.GRAY));
        }
        tag.putBoolean(GRANTED_KEY, true);
        save(player, tag);
    }

    /** Takes back what {@link #release} gave. */
    private static void ground(ServerPlayer player) {
        CompoundTag tag = saved(player);
        if (!tag.getBooleanOr(GRANTED_KEY, false)) {
            return;
        }
        Abilities abilities = player.getAbilities();
        abilities.setFlyingSpeed(SPEED);
        if (player.gameMode().isSurvival()) {
            boolean falling = abilities.flying;
            abilities.mayfly = false;
            abilities.flying = false;
            if (falling) {
                // Whatever the reason was, nobody should die from it.
                player.resetFallDistance();
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, true, false, false));
            }
        }
        player.onUpdateAbilities();
        TOLD.remove(player.getUUID());
        tag.remove(GRANTED_KEY);
        save(player, tag);
    }

    private static void sync(ServerPlayer player, State state, int max) {
        int energy = Math.round(state.energy);
        if (max != state.sentMax || energy != state.sentEnergy && (player.tickCount % SYNC_TICKS == 0 || energy == max || energy == 0)) {
            state.sentEnergy = energy;
            state.sentMax = max;
            ModNetwork.sendToPlayer(player, new RaceFlightPacket(energy, max));
        }
    }

    /** Hits in the air make wings tire sooner. */
    static void onHurt(ServerPlayer player) {
        State state = STATES.get(player.getUUID());
        if (state != null && state.owner == player && player.getAbilities().flying && ServerConfig.RACE_TIRING_WINGS.get()) {
            state.energy = Math.max(0.0F, state.energy - ENERGY_LOST_WHEN_HURT);
        }
    }

    /** Leaving and coming back is not a way to rest. */
    static void unload(ServerPlayer player) {
        State state = STATES.remove(player.getUUID());
        TOLD.remove(player.getUUID());
        if (state != null && state.owner == player) {
            CompoundTag tag = saved(player);
            tag.putFloat(ENERGY_KEY, state.energy);
            if (player.getAbilities().flying && tag.getBooleanOr(GRANTED_KEY, false)) {
                tag.putBoolean(IN_AIR_KEY, true);
            }
            save(player, tag);
        }
    }
}
