package com.relicbound.mastery;

import com.relicbound.Relicbound;
import com.relicbound.ability.AbilityCooldowns;
import com.relicbound.affix.AffixRoll;
import com.relicbound.config.ServerConfig;
import com.relicbound.item.BossWeaponItem;
import com.relicbound.network.MasteryPacket;
import com.relicbound.network.ModNetwork;
import com.relicbound.primordial.PrimordialItem;
import com.relicbound.progression.Progression;
import com.relicbound.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/** The place to ask how well a player handles a kind of weapon, and to change it. */
public final class Masteries {
    private static final String KEY = "relicbound:mastery";
    private static final Identifier SPEED = Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "mastery/attack_speed");
    private static final Identifier FIST_DAMAGE = Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "mastery/fist_damage");
    /** Fists have no damage of their own that a bonus could multiply. */
    private static final double FIST_DAMAGE_PER_LEVEL = 0.2;
    private static final int LEVELS_PER_POWER = 5;
    private static final int BOSS_WEAPON_POWER = 2;
    private static final int PRIMORDIAL_POWER = 4;
    /** Character XP for every level of mastery, times that level. */
    private static final double CHARACTER_XP = 12.0;
    private static final int SYNC_TICKS = 20;

    private static final class State {
        private final Map<WeaponType, Mastery> masteries;
        private boolean unsaved;
        private boolean unsent = true;

        private State(Map<WeaponType, Mastery> masteries) {
            this.masteries = masteries;
        }
    }

    private static final Map<ServerPlayer, State> STATES = new WeakHashMap<>();
    private static Map<WeaponType, Mastery> clientMasteries = Map.of();

    private Masteries() {
    }

    // --- Asking ----------------------------------------------------------------------------------------------------

    public static Mastery get(Player player, WeaponType type) {
        Map<WeaponType, Mastery> all = player instanceof ServerPlayer serverPlayer ? state(serverPlayer).masteries : player.isLocalPlayer() ? clientMasteries : Map.of();
        return all.getOrDefault(type, Mastery.NEW);
    }

    /** Affixes that come with the weapon someone holds. */
    public static List<AffixRoll> rolls(ServerPlayer player, @Nullable ItemStack held) {
        // Someone who blocks also has what they know about shields.
        List<AffixRoll> rolls = new ArrayList<>();
        WeaponType type = held == null ? WeaponType.heldBy(player) : WeaponType.of(held);
        for (WeaponType one : WeaponType.values()) {
            if (one == type || one == WeaponType.SHIELD && WeaponType.of(player.getOffhandItem()) == WeaponType.SHIELD) {
                Mastery mastery = get(player, one);
                WeaponArts.Arts arts = WeaponArts.of(one);
                if (mastery.has(Mastery.Reward.PASSIVE_1)) {
                    arts.passive1().forEach((affix, value) -> rolls.add(new AffixRoll(affix, value)));
                }
                if (mastery.has(Mastery.Reward.PASSIVE_2)) {
                    arts.passive2().forEach((affix, value) -> rolls.add(new AffixRoll(affix, value)));
                }
            }
        }
        return rolls;
    }

    /** How strong what a weapon can do is. Weapons of bosses and primordial ones make more of it. */
    static int power(ServerPlayer player, WeaponType type) {
        Item item = player.getMainHandItem().getItem();
        return get(player, type).level() / LEVELS_PER_POWER + (item instanceof PrimordialItem ? PRIMORDIAL_POWER : item instanceof BossWeaponItem ? BOSS_WEAPON_POWER : 0);
    }

    /** What the key for techniques does right now, or null. */
    public static @Nullable WeaponArt onKey(Player player, boolean sneaking) {
        WeaponType type = WeaponType.heldBy(player);
        if (type == null || !ServerConfig.MASTERY.get()) {
            return null;
        }
        Mastery mastery = get(player, type);
        return sneaking && mastery.has(Mastery.Reward.LEGEND) ? WeaponArts.of(type).legend() : mastery.has(Mastery.Reward.TECHNIQUE) ? WeaponArts.of(type).technique() : null;
    }

    public static void useKey(ServerPlayer player) {
        WeaponType type = WeaponType.heldBy(player);
        WeaponArt art = onKey(player, player.isShiftKeyDown());
        if (art == null) {
            if (type != null && ServerConfig.MASTERY.get()) {
                AbilityCooldowns.tell(player, Component.translatable("gui.relicbound.mastery.locked", type.displayName(), Mastery.Reward.TECHNIQUE.level()));
            }
        } else if (AbilityCooldowns.tryActivate(player, art, power(player, type))) {
            addXp(player, type, 8);
        }
    }

    // --- Changing --------------------------------------------------------------------------------------------------

    private static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player, key -> new State(load(key)));
    }

    public static void addXp(ServerPlayer player, WeaponType type, double amount) {
        if (!ServerConfig.MASTERY.get() || player.isSpectator()) {
            return;
        }
        int gained = (int) Math.round(amount * ServerConfig.MASTERY_XP.get());
        Mastery before = get(player, type);
        if (gained > 0 && !before.isMaxLevel()) {
            change(player, type, before.withXp(gained));
        }
    }

    /** Counts something for the challenges of a weapon, and rewards players who finish a step. */
    static void count(ServerPlayer player, WeaponType type, Mastery.Challenge challenge) {
        if (!ServerConfig.MASTERY.get()) {
            return;
        }
        Mastery before = get(player, type);
        Mastery after = before.with(challenge, 1);
        change(player, type, after);
        int step = challenge.done(after.count(challenge));
        if (step > challenge.done(before.count(challenge))) {
            int xp = Mastery.Challenge.xp(step - 1);
            player.sendSystemMessage(Component.translatable("gui.relicbound.mastery.challenge_done", type.displayName(), challengeText(challenge, step - 1), xp).withStyle(ChatFormatting.GOLD));
            addXp(player, type, xp);
            Progression.addXp(player, xp);
            Progression.award(player, "mastery/challenge");
        }
    }

    public static Component challengeText(Mastery.Challenge challenge, int step) {
        return Component.translatable("gui.relicbound.mastery.challenge." + challenge.name().toLowerCase(Locale.ROOT), challenge.needed(step));
    }

    /** For commands. */
    public static void setLevel(ServerPlayer player, WeaponType type, int level) {
        change(player, type, get(player, type).withLevel(level), false);
    }

    private static void change(ServerPlayer player, WeaponType type, Mastery after) {
        change(player, type, after, true);
    }

    /** @param earned whether levels also count for the character */
    private static void change(ServerPlayer player, WeaponType type, Mastery after, boolean earned) {
        State state = state(player);
        Mastery before = state.masteries.getOrDefault(type, Mastery.NEW);
        state.masteries.put(type, after);
        state.unsaved = true;
        state.unsent = true;
        if (after.level() <= before.level()) {
            return;
        }
        flush(player, state);
        int xp = 0;
        for (int level = before.level() + 1; level <= after.level(); level++) {
            xp += (int) (CHARACTER_XP * level);
        }
        if (earned) {
            Progression.addXp(player, xp);
        }
        Component learned = null;
        for (Mastery.Reward reward : Mastery.Reward.values()) {
            if (after.has(reward) && !before.has(reward)) {
                learned = WeaponArts.rewardName(type, reward);
            }
        }
        player.displayClientMessage((learned == null ? Component.translatable("gui.relicbound.mastery.level_up", type.displayName(), after.level())
            : Component.translatable("gui.relicbound.mastery.learned", type.displayName(), after.level(), learned)).withColor(type.color()), true);
        player.level().sendParticles(new DustParticleOptions(type.color(), 1.3F), player.getX(), player.getY(0.6), player.getZ(), 40, 0.5, 0.7, 0.5, 0.0);
        player.level().playSound(null, player.blockPosition(), learned == null ? ModSounds.MASTERY_UP.get() : ModSounds.MASTERY_LEARNED.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
        if (after.has(Mastery.Reward.COMBO)) {
            Progression.award(player, "mastery/combo");
        }
        if (after.has(Mastery.Reward.TECHNIQUE)) {
            Progression.award(player, "mastery/technique");
        }
        if (after.isMaxLevel()) {
            Progression.award(player, "mastery/master");
            if (List.of(WeaponType.values()).stream().allMatch(one -> get(player, one).isMaxLevel())) {
                Progression.award(player, "mastery/all");
            }
        }
    }

    // --- Attributes, saving and sending ----------------------------------------------------------------------------

    static void tick(ServerPlayer player) {
        State state = state(player);
        if (player.tickCount % SYNC_TICKS == 0) {
            flush(player, state);
        }
        WeaponType type = ServerConfig.MASTERY.get() ? WeaponType.of(player.getMainHandItem()) : null;
        Mastery mastery = type == null ? Mastery.NEW : get(player, type);
        apply(player.getAttribute(Attributes.ATTACK_SPEED), SPEED, mastery.speedBonus(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        apply(player.getAttribute(Attributes.ATTACK_DAMAGE), FIST_DAMAGE, type == WeaponType.FISTS ? FIST_DAMAGE_PER_LEVEL * mastery.level() : 0.0, AttributeModifier.Operation.ADD_VALUE);
    }

    private static void apply(AttributeInstance attribute, Identifier id, double amount, AttributeModifier.Operation operation) {
        AttributeModifier old = attribute.getModifier(id);
        if (old == null ? amount != 0.0 : old.amount() != amount) {
            attribute.removeModifier(id);
            if (amount != 0.0) {
                attribute.addTransientModifier(new AttributeModifier(id, amount, operation));
            }
        }
    }

    private static void flush(ServerPlayer player, State state) {
        if (state.unsaved) {
            state.unsaved = false;
            Mastery.MAP_CODEC.encodeStart(NbtOps.INSTANCE, state.masteries).ifSuccess(tag -> {
                CompoundTag saved = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
                saved.put(KEY, tag);
                player.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, saved);
            });
        }
        if (state.unsent) {
            state.unsent = false;
            ModNetwork.sendToPlayer(player, new MasteryPacket(new EnumMap<>(state.masteries)));
        }
    }

    /** Writes down what was not saved yet, before the player leaves or gets a new body. */
    static void save(ServerPlayer player) {
        flush(player, state(player));
    }

    static void sync(ServerPlayer player) {
        state(player).unsent = true;
    }

    private static Map<WeaponType, Mastery> load(ServerPlayer player) {
        Tag tag = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG).get(KEY);
        return tag == null ? new EnumMap<>(WeaponType.class) : Mastery.MAP_CODEC.parse(NbtOps.INSTANCE, tag).result().orElseGet(() -> new EnumMap<>(WeaponType.class));
    }

    public static void receive(Map<WeaponType, Mastery> masteries) {
        clientMasteries = masteries;
    }

    public static void clearClient() {
        clientMasteries = Map.of();
    }
}
