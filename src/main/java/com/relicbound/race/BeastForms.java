package com.relicbound.race;

import com.relicbound.config.ServerConfig;
import com.relicbound.network.BeastFormPacket;
import com.relicbound.network.ModNetwork;
import com.relicbound.network.StaminaPacket;
import com.relicbound.progression.PlayerStat;
import com.relicbound.progression.Progression;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Stamina, which pays for the abilities of all races, and the animal forms of beastfolk, which use it up. What a form does is up
 * to the race's traits, which can ask for it with {@link RaceCondition#HALF_BEAST} and {@link RaceCondition#FULL_BEAST}.
 */
public final class BeastForms {
    public enum Form {
        NONE(0.0F),
        /** Hands and feet of an animal. */
        HALF(4.0F),
        /** All animal. */
        FULL(5.5F);

        private final float drainPerSecond;

        Form(float drainPerSecond) {
            this.drainPerSecond = drainPerSecond;
        }

        public float drainPerSecond() {
            return this.drainPerSecond;
        }

        public static Form byIndex(int index) {
            return index < 0 || index >= values().length ? NONE : values()[index];
        }
    }

    private static final String STAMINA_KEY = "relicbound:stamina";
    private static final float STAMINA_PER_STAGE = 25.0F;
    private static final float RECOVERY_PER_SECOND = 6.0F;
    /** Those with much stamina get this share of it back every second instead. */
    private static final float RECOVERY_SHARE = 0.045F;
    /** Moves that need a moment before stamina comes back. */
    private static final int REST_TICKS = 30;
    /** Share of stamina that exhausted players need before they can use any again. */
    private static final float RECOVERED = 0.3F;
    private static final int EXHAUSTED_TICKS = 60;
    private static final int SYNC_TICKS = 5;

    private static final class State {
        private final ServerPlayer owner;
        private float stamina;
        private Form form = Form.NONE;
        private boolean exhausted;
        private int restUntil;
        private int sentStamina = -1;
        private int sentMax = -1;

        private State(ServerPlayer owner, float stamina) {
            this.owner = owner;
            this.stamina = stamina;
        }
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    private BeastForms() {
    }

    /** 0 for races without stamina. */
    static float maxStamina(ServerPlayer player) {
        ActiveRace race = Races.of(player);
        return race == null || race.race().stamina() <= 0 || race.needsElement() ? 0.0F
            : race.race().stamina() + Progression.get(player).level() + STAMINA_PER_STAGE * race.stage() + RaceEffects.stamina(player)
                + (float) ((Progression.get(player).stat(PlayerStat.STAMINA) + Races.stat(player, PlayerStat.STAMINA)) * PlayerStat.STAMINA.perPoint());
    }

    private static @Nullable State state(ServerPlayer player) {
        float max = maxStamina(player);
        State state = STATES.get(player.getUUID());
        if (state != null && (max <= 0.0F || state.owner != player)) {
            // The race changed, or the player died and came back.
            STATES.remove(player.getUUID());
            if (state.form != Form.NONE) {
                broadcast(player, Form.NONE);
            }
            if (max <= 0.0F) {
                ModNetwork.sendToPlayer(player, new StaminaPacket(0, 0));
            }
            state = null;
        }
        if (state == null && max > 0.0F) {
            CompoundTag saved = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
            state = new State(player, Math.min(max, saved.getFloatOr(STAMINA_KEY, max)));
            saved.remove(STAMINA_KEY);
            STATES.put(player.getUUID(), state);
        }
        return state;
    }

    public static Form form(ServerPlayer player) {
        State state = STATES.get(player.getUUID());
        return state == null || state.owner != player ? Form.NONE : state.form;
    }

    public static float stamina(ServerPlayer player) {
        State state = state(player);
        return state == null ? 0.0F : state.stamina;
    }

    /** Whether a player can pay for a move now. Always true for moves that cost nothing. */
    public static boolean canSpend(ServerPlayer player, int cost) {
        State state = state(player);
        return cost <= 0 || state != null && !state.exhausted && state.stamina >= cost;
    }

    public static void spend(ServerPlayer player, int cost) {
        State state = state(player);
        if (state != null && cost > 0) {
            state.stamina = Math.max(0.0F, state.stamina - cost);
            state.restUntil = player.tickCount + REST_TICKS;
        }
    }

    /** Takes a little stamina, for things that go on for a while. Returns false once there is none left. */
    public static boolean drain(ServerPlayer player, float amount) {
        State state = state(player);
        if (state == null || state.exhausted) {
            return false;
        }
        state.stamina = Math.max(0.0F, state.stamina - amount * ServerConfig.STAMINA_DRAIN.get().floatValue());
        state.restUntil = player.tickCount + REST_TICKS;
        return state.stamina > 0.0F;
    }

    /** Changes into a form, or back if the player is in it already. */
    public static boolean toggle(ServerPlayer player, Form form) {
        State state = state(player);
        if (state == null) {
            return false;
        }
        change(player, state, state.form == form ? Form.NONE : form);
        return true;
    }

    private static void change(ServerPlayer player, State state, Form form) {
        if (state.form == form) {
            return;
        }
        state.form = form;
        state.restUntil = player.tickCount + REST_TICKS;
        broadcast(player, form);
        RaceEffects.update(player);
        ActiveRace race = Races.of(player);
        player.level().sendParticles(ParticleTypes.POOF, player.getX(), player.getY(0.5), player.getZ(), 20, 0.4, 0.6, 0.4, 0.03);
        if (form != Form.NONE && race != null) {
            player.level().sendParticles(new DustParticleOptions(race.race().color(), 1.6F), player.getX(), player.getY(0.5), player.getZ(), 40, 0.5, 0.8, 0.5, 0.05);
            player.level().playSound(null, player.blockPosition(), form == Form.FULL ? SoundEvents.RAVAGER_ROAR : SoundEvents.POLAR_BEAR_WARNING, SoundSource.PLAYERS, 1.0F, 1.3F);
        } else {
            player.level().playSound(null, player.blockPosition(), SoundEvents.FOX_SNIFF, SoundSource.PLAYERS, 1.0F, 0.7F);
        }
    }

    static void tick(ServerPlayer player) {
        State state = state(player);
        if (state == null) {
            return;
        }
        float max = maxStamina(player);
        if (state.form != Form.NONE) {
            state.stamina -= state.form.drainPerSecond / 20.0F * ServerConfig.STAMINA_DRAIN.get().floatValue();
        } else if (player.tickCount >= state.restUntil) {
            state.stamina += Math.max(RECOVERY_PER_SECOND, max * RECOVERY_SHARE) / 20.0F * ServerConfig.STAMINA_RECOVERY.get().floatValue();
        }
        state.stamina = Math.clamp(state.stamina, 0.0F, max);
        if (state.stamina <= 0.0F && !state.exhausted) {
            state.exhausted = true;
            if (state.form != Form.NONE) {
                change(player, state, Form.NONE);
                player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, EXHAUSTED_TICKS, 0));
            }
            player.displayClientMessage(Component.translatable("gui.relicbound.stamina.exhausted").withStyle(ChatFormatting.RED), true);
        } else if (state.stamina >= max * RECOVERED) {
            state.exhausted = false;
        }
        int stamina = Math.round(state.stamina);
        if (Math.round(max) != state.sentMax || stamina != state.sentStamina && player.tickCount % SYNC_TICKS == 0) {
            state.sentStamina = stamina;
            state.sentMax = Math.round(max);
            ModNetwork.sendToPlayer(player, new StaminaPacket(stamina, state.sentMax));
        }
    }

    /** Back to normal, for example because the race changed. */
    static void end(ServerPlayer player) {
        State state = STATES.get(player.getUUID());
        if (state != null && state.owner == player) {
            change(player, state, Form.NONE);
        }
    }

    private static void broadcast(ServerPlayer player, Form form) {
        BeastFormPacket packet = new BeastFormPacket(player.getUUID(), form.ordinal());
        player.level().getServer().getPlayerList().getPlayers().forEach(other -> ModNetwork.sendToPlayer(other, packet));
    }

    /** Tells a new player what form everyone is in. */
    static void join(ServerPlayer player) {
        for (ServerPlayer other : player.level().getServer().getPlayerList().getPlayers()) {
            if (form(other) != Form.NONE) {
                ModNetwork.sendToPlayer(player, new BeastFormPacket(other.getUUID(), form(other).ordinal()));
            }
        }
    }

    /** Leaving and coming back is not a way to rest. */
    static void unload(ServerPlayer player) {
        State state = STATES.remove(player.getUUID());
        if (state != null && state.owner == player) {
            if (state.form != Form.NONE) {
                broadcast(player, Form.NONE);
            }
            CompoundTag saved = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
            saved.putFloat(STAMINA_KEY, state.stamina);
            player.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, saved);
        }
    }
}
