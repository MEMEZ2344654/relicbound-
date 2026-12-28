package com.relicbound.soul;

import com.relicbound.Relicbound;
import com.relicbound.config.ServerConfig;
import com.relicbound.network.FallenPacket;
import com.relicbound.network.ModNetwork;
import com.relicbound.progression.Progression;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.Races;
import com.relicbound.race.ability.LastingEffects;
import com.relicbound.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Players who would have died lie on the ground instead for a while. Friends can help them up, some items and the
 * {@link DeathGift} of their race can, too. If nothing of that happens in time, they die as they always would have. In dungeons
 * that means that the group loses a life.
 */
public final class Downed {
    private static final class State {
        private final ServerPlayer owner;
        /** What brought them down, for the message if they die. */
        private final DamageSource source;
        private final int total;
        private int left;
        private float progress;
        private int giftTicks;
        private final boolean gift;
        /** Who is helping, and when they did last. */
        private final Map<UUID, Integer> helpers = new HashMap<>();
        private boolean dying;

        private State(ServerPlayer owner, DamageSource source, int total, int left, boolean gift) {
            this.owner = owner;
            this.source = source;
            this.total = total;
            this.left = left;
            this.gift = gift;
        }
    }

    private static final String LEFT_KEY = "relicbound:downed";
    private static final String WARD_KEY = "relicbound:death_ward";
    private static final String GIFT_KEY = "relicbound:death_gift";
    private static final Identifier SLOW = Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "downed/speed");
    private static final Identifier NO_JUMP = Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "downed/jump");

    private static final int SYNC_TICKS = 5;
    private static final double NOTICE_DISTANCE = 128.0;
    private static final double HELP_DISTANCE = 4.0;
    /** Holding the button helps every four ticks. */
    private static final int HELP_TICKS = 7;
    private static final int INTERRUPTED_TICKS = 20;
    private static final int FRENZY_SECONDS = 10;
    private static final int GHOST_SECONDS = 10;
    private static final double BLOOD_DISTANCE = 16.0;

    private static final Map<UUID, State> STATES = new HashMap<>();
    /** Orcs who are too angry to fall, and until when. */
    private static final Map<UUID, Integer> FRENZIES = new HashMap<>();
    /** Helpers who were hurt, and until when they cannot go on. */
    private static final Map<UUID, Integer> INTERRUPTED = new HashMap<>();
    /** Who was told last about someone who is down, so that they are told when it is over. */
    private static final Set<UUID> INFORMED = new HashSet<>();

    private Downed() {
    }

    public static boolean isDowned(ServerPlayer player) {
        State state = STATES.get(player.getUUID());
        return state != null && state.owner == player;
    }

    private static CompoundTag saved(ServerPlayer player) {
        return player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
    }

    private static void save(ServerPlayer player, CompoundTag tag) {
        player.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, tag);
    }

    // --- Falling ---------------------------------------------------------------------------------------------------

    /** A player is about to die. Returns true if they do not, at least not yet. */
    static boolean onDeath(ServerPlayer player, DamageSource source) {
        State state = STATES.get(player.getUUID());
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || state != null && state.dying) {
            return false;
        }
        if (Ghosts.isGhost(player) || state != null) {
            player.setHealth(1.0F);
            return true;
        }
        CompoundTag tag = saved(player);
        if (tag.getBooleanOr(WARD_KEY, false)) {
            ward(player, false);
            rise(player, 1.0F);
            player.displayClientMessage(Component.translatable("gui.relicbound.downed.warded").withStyle(ChatFormatting.AQUA), true);
            return true;
        }
        if (FRENZIES.containsKey(player.getUUID())) {
            player.setHealth(1.0F);
            return true;
        }
        DeathGift gift = readyGift(player);
        if (gift == DeathGift.TOO_ANGRY) {
            useGift(player);
            FRENZIES.put(player.getUUID(), player.tickCount + FRENZY_SECONDS * 20);
            player.setHealth(Math.max(1.0F, player.getMaxHealth() * 0.1F));
            player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, FRENZY_SECONDS * 20, 2));
            player.addEffect(new MobEffectInstance(MobEffects.SPEED, FRENZY_SECONDS * 20, 1));
            player.level().playSound(null, player.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.2F, 0.8F);
            player.displayClientMessage(Component.translatable("gui.relicbound.downed.frenzy", FRENZY_SECONDS).withStyle(ChatFormatting.RED), true);
            return true;
        }
        if (gift == DeathGift.GHOST_WALK) {
            useGift(player);
            player.setHealth(1.0F);
            Ghosts.start(player, GHOST_SECONDS, ghost -> rise(ghost, DeathGift.GHOST_WALK.health()));
            return true;
        }
        if (!ServerConfig.DOWNED.get()) {
            return false;
        }
        fall(player, source, gift);
        return true;
    }

    private static void fall(ServerPlayer player, DamageSource source, @Nullable DeathGift gift) {
        boolean alone = player.level().players().stream().noneMatch(other -> other != player && other.isAlive() && !other.isSpectator() && !isDowned(other) && other.distanceTo(player) < NOTICE_DISTANCE);
        ActiveRace race = Races.of(player);
        float patience = race == null ? 1.0F : race.race().gift().map(DeathGift::patience).orElse(1.0F);
        int ticks = Math.round((alone ? ServerConfig.DOWNED_ALONE_SECONDS : ServerConfig.DOWNED_SECONDS).get() * 20 * patience);
        if (gift != null) {
            // There must be time for it.
            ticks = Math.max(ticks, (gift.seconds() + 6) * 20);
        }
        STATES.put(player.getUUID(), new State(player, source, ticks, ticks, gift != null));
        lieDown(player);
        for (ServerPlayer other : player.level().players()) {
            if (other != player && other.distanceTo(player) < NOTICE_DISTANCE) {
                other.sendSystemMessage(Component.translatable("gui.relicbound.downed.notice", player.getDisplayName(), Math.round(other.distanceTo(player))).withStyle(ChatFormatting.RED));
            }
        }
        player.level().playSound(null, player.blockPosition(), ModSounds.PLAYER_DOWNED.get(), SoundSource.PLAYERS, 1.2F, 1.0F);
        Progression.award(player, "soul/downed");
    }

    private static void lieDown(ServerPlayer player) {
        player.setHealth(1.0F);
        player.stopRiding();
        player.stopUsingItem();
        player.clearFire();
        player.removeEffect(MobEffects.POISON);
        player.removeEffect(MobEffects.WITHER);
        LastingEffects.unload(player);
        if (player.gameMode().isSurvival() && player.getAbilities().flying) {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
        player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(32.0), mob -> mob.getTarget() == player).forEach(mob -> mob.setTarget(null));
    }

    // --- Getting up ------------------------------------------------------------------------------------------------

    /** The gift of the player's race, if they can use it now. */
    private static @Nullable DeathGift readyGift(ServerPlayer player) {
        ActiveRace race = Races.of(player);
        if (race == null || !ServerConfig.DEATH_GIFTS.get()) {
            return null;
        }
        long now = player.level().getServer().overworld().getGameTime();
        return now < saved(player).getLongOr(GIFT_KEY, Long.MIN_VALUE) ? null : race.race().gift().orElse(null);
    }

    private static void useGift(ServerPlayer player) {
        CompoundTag tag = saved(player);
        tag.putLong(GIFT_KEY, player.level().getServer().overworld().getGameTime() + ServerConfig.DEATH_GIFT_MINUTES.get() * 60L * 20L);
        save(player, tag);
        Progression.award(player, "soul/gift");
    }

    /** Protects a player from the next death. */
    public static void ward(ServerPlayer player, boolean warded) {
        CompoundTag tag = saved(player);
        if (warded) {
            tag.putBoolean(WARD_KEY, true);
        } else {
            tag.remove(WARD_KEY);
        }
        save(player, tag);
    }

    /** @param helper who made it possible, or the player */
    public static void standUp(ServerPlayer player, float health, ServerPlayer helper) {
        if (!isDowned(player)) {
            return;
        }
        end(player);
        rise(player, health);
        if (helper != player) {
            helper.displayClientMessage(Component.translatable("gui.relicbound.downed.helped", player.getDisplayName()).withStyle(ChatFormatting.GREEN), true);
            player.displayClientMessage(Component.translatable("gui.relicbound.downed.helped_by", helper.getDisplayName()).withStyle(ChatFormatting.GREEN), true);
            Progression.award(helper, "soul/helping_hand");
        }
    }

    private static void rise(ServerPlayer player, float health) {
        player.setHealth(Math.max(1.0F, player.getMaxHealth() * Math.min(1.0F, health)));
        player.clearFire();
        player.setAirSupply(player.getMaxAirSupply());
        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 2));
        shineUp(player, false);
    }

    static void shineUp(ServerPlayer player, boolean great) {
        ServerLevel level = player.level();
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY(0.5), player.getZ(), great ? 120 : 40, 0.4, 0.8, 0.4, great ? 0.5 : 0.25);
        if (great) {
            level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 2.0, player.getZ(), 80, 0.2, 2.5, 0.2, 0.02);
        }
        level.playSound(null, player.blockPosition(), great ? ModSounds.SOUL_RAISED.get() : ModSounds.PLAYER_REVIVED.get(), SoundSource.PLAYERS, 1.2F, 1.0F);
    }

    /** Takes a player out of this state, whatever comes next. */
    private static void end(ServerPlayer player) {
        STATES.remove(player.getUUID());
        CompoundTag tag = saved(player);
        tag.remove(LEFT_KEY);
        save(player, tag);
        player.setForcedPose(null);
        modify(player, false);
        sendTo(player);
    }

    private static void modify(ServerPlayer player, boolean downed) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeInstance jump = player.getAttribute(Attributes.JUMP_STRENGTH);
        ActiveRace race = Races.of(player);
        boolean hops = race != null && race.race().gift().filter(gift -> gift == DeathGift.SURVIVING_CORE).isPresent();
        if (!downed || hops) {
            speed.removeModifier(SLOW);
            jump.removeModifier(NO_JUMP);
        } else if (!speed.hasModifier(SLOW)) {
            speed.addTransientModifier(new AttributeModifier(SLOW, -0.7, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            jump.addTransientModifier(new AttributeModifier(NO_JUMP, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    // --- Helping ---------------------------------------------------------------------------------------------------

    /** Someone holds the button while they look at a player who is down. */
    static void help(ServerPlayer helper, ServerPlayer target) {
        State state = STATES.get(target.getUUID());
        if (state != null && !isDowned(helper) && !Ghosts.isGhost(helper) && INTERRUPTED.getOrDefault(helper.getUUID(), 0) <= helper.level().getServer().getTickCount()) {
            state.helpers.put(helper.getUUID(), helper.level().getServer().getTickCount());
        }
    }

    /** Whoever gets hurt while helping has to start over. */
    static void onHurt(ServerPlayer player) {
        if (!ServerConfig.DOWNED_INTERRUPT.get()) {
            return;
        }
        for (State state : STATES.values()) {
            if (state.helpers.remove(player.getUUID()) != null) {
                state.progress = 0.0F;
                INTERRUPTED.put(player.getUUID(), player.level().getServer().getTickCount() + INTERRUPTED_TICKS);
                player.displayClientMessage(Component.translatable("gui.relicbound.downed.interrupted").withStyle(ChatFormatting.RED), true);
            }
        }
    }

    /** Uses what the player carries to get up. */
    public static void useItem(ServerPlayer player) {
        ItemStack stack = ResurrectionItem.findForSelf(player);
        if (stack.getItem() instanceof ResurrectionItem item) {
            item.useOnDowned(player, stack, player);
        }
    }

    public static void giveUp(ServerPlayer player) {
        State state = STATES.get(player.getUUID());
        if (state != null) {
            bleedOut(player, state);
        }
    }

    /** Something died. For orcs and vampires that makes a difference. */
    static void onKill(LivingEntity dead, @Nullable ServerPlayer killer) {
        if (killer != null && FRENZIES.remove(killer.getUUID()) != null) {
            DeathGift.TOO_ANGRY.celebrate(killer);
            rise(killer, DeathGift.TOO_ANGRY.health());
        }
        if (!(dead.level() instanceof ServerLevel level)) {
            return;
        }
        for (State state : List.copyOf(STATES.values())) {
            ActiveRace race = Races.of(state.owner);
            if (state.gift && state.owner != dead && state.owner.level() == level && race != null && race.race().gift().filter(gift -> gift == DeathGift.BLOOD_CALL).isPresent() && state.owner.distanceTo(dead) < BLOOD_DISTANCE) {
                standUpByGift(state.owner, DeathGift.BLOOD_CALL);
            }
        }
    }

    private static void standUpByGift(ServerPlayer player, DeathGift gift) {
        useGift(player);
        standUp(player, gift.health(), player);
        gift.celebrate(player);
    }

    // --- Every tick ------------------------------------------------------------------------------------------------

    static void tick(ServerPlayer player) {
        Integer frenzy = FRENZIES.get(player.getUUID());
        if (frenzy != null && player.tickCount >= frenzy) {
            FRENZIES.remove(player.getUUID());
            if (player.isAlive() && ServerConfig.DOWNED.get()) {
                fall(player, player.damageSources().generic(), null);
            }
        }
        State state = STATES.get(player.getUUID());
        if (state == null || state.dying) {
            return;
        }
        if (state.owner != player || !player.isAlive() || player.isSpectator() || player.isCreative()) {
            end(player);
            return;
        }
        player.setForcedPose(Pose.SWIMMING);
        modify(player, true);
        player.setHealth(1.0F);
        player.setSprinting(false);
        if (player.tickCount % 20 == 0) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 0.8F, 1.3F);
            player.level().sendParticles(ParticleTypes.SCULK_SOUL, player.getX(), player.getY() + 0.4, player.getZ(), 2, 0.3, 0.1, 0.3, 0.02);
        }

        ServerPlayer helper = progress(player, state);
        if (state.progress >= 1.0F && helper != null) {
            ActiveRace race = Races.of(helper);
            float bonus = race == null ? 0.0F : race.race().gift().map(DeathGift::helpHealth).orElse(0.0F);
            standUp(player, ServerConfig.DOWNED_HEALTH.get().floatValue() + bonus, helper);
            return;
        }
        if (helper == null) {
            state.left--;
        }
        ActiveRace race = Races.of(player);
        DeathGift gift = race == null || !state.gift ? null : race.race().gift().orElse(null);
        if (gift != null && gift.seconds() > 0 && gift.works(player) && ++state.giftTicks >= gift.seconds() * 20 || gift == DeathGift.DETERMINATION && state.left <= 0) {
            standUpByGift(player, gift);
            return;
        }
        if (state.left <= 0) {
            bleedOut(player, state);
            return;
        }
        if (player.tickCount % SYNC_TICKS == 0) {
            CompoundTag tag = saved(player);
            tag.putInt(LEFT_KEY, state.left);
            save(player, tag);
        }
    }

    /** Returns one of those who are helping right now, or null. */
    private static @Nullable ServerPlayer progress(ServerPlayer player, State state) {
        int now = player.level().getServer().getTickCount();
        state.helpers.values().removeIf(last -> now - last > HELP_TICKS);
        ServerPlayer helping = null;
        for (UUID id : state.helpers.keySet()) {
            ServerPlayer helper = player.level().getServer().getPlayerList().getPlayer(id);
            if (helper != null && helper.isAlive() && helper.level() == player.level() && helper.distanceTo(player) < HELP_DISTANCE && !isDowned(helper)) {
                ActiveRace race = Races.of(helper);
                state.progress += (race == null ? 1.0F : race.race().gift().map(DeathGift::helpSpeed).orElse(1.0F)) / (float) Math.max(1.0, ServerConfig.DOWNED_HELP_SECONDS.get() * 20.0);
                helping = helper;
                if (player.tickCount % 4 == 0) {
                    player.level().sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 0.5, player.getZ(), 3, 0.4, 0.3, 0.4, 0.0);
                }
            }
        }
        if (helping == null) {
            state.progress = Math.max(0.0F, state.progress - 0.02F);
        }
        return helping;
    }

    private static void bleedOut(ServerPlayer player, State state) {
        state.dying = true;
        player.setForcedPose(null);
        modify(player, false);
        player.setHealth(0.0F);
        player.die(state.source);
        end(player);
    }

    // --- Joining and leaving ---------------------------------------------------------------------------------------

    static void onJoin(ServerPlayer player) {
        int left = saved(player).getIntOr(LEFT_KEY, 0);
        if (left > 0 && player.isAlive()) {
            STATES.put(player.getUUID(), new State(player, player.damageSources().generic(), Math.max(left, ServerConfig.DOWNED_SECONDS.get() * 20), left, false));
        }
    }

    static void unload(ServerPlayer player) {
        STATES.remove(player.getUUID());
        FRENZIES.remove(player.getUUID());
        INTERRUPTED.remove(player.getUUID());
        INFORMED.remove(player.getUUID());
    }

    static void clear() {
        STATES.clear();
        FRENZIES.clear();
        INTERRUPTED.clear();
        INFORMED.clear();
    }

    /** Tells everyone who is close about those who are down. */
    static void sendTo(ServerPlayer player) {
        List<FallenPacket.Fallen> fallen = STATES.values().stream().filter(state -> !state.dying && state.owner.level() == player.level() && state.owner.distanceTo(player) < NOTICE_DISTANCE).map(state -> describe(state, player)).toList();
        boolean wasInformed = fallen.isEmpty() ? INFORMED.remove(player.getUUID()) : !INFORMED.add(player.getUUID());
        if (wasInformed || !fallen.isEmpty()) {
            ModNetwork.sendToPlayer(player, new FallenPacket(fallen));
        }
    }

    private static FallenPacket.Fallen describe(State state, ServerPlayer viewer) {
        Component gift = Component.empty();
        Component item = Component.empty();
        if (state.owner == viewer) {
            ActiveRace race = Races.of(viewer);
            DeathGift own = race == null || !state.gift ? null : race.race().gift().orElse(null);
            if (own != null) {
                boolean works = own.seconds() > 0 && own.works(viewer);
                int left = own.seconds() - state.giftTicks / 20;
                gift = own.seconds() < 0 ? own.displayName() : works ? Component.translatable("gui.relicbound.downed.gift", own.displayName(), left) : Component.translatable("gift.relicbound." + own.getSerializedName() + ".needs");
            }
            ItemStack stack = ResurrectionItem.findForSelf(viewer);
            item = stack.isEmpty() ? Component.empty() : stack.getHoverName();
        }
        return new FallenPacket.Fallen(state.owner.getUUID(), state.owner.getDisplayName(), state.owner.position(), state.left, state.total, Math.min(1.0F, state.progress), gift, item);
    }
}
