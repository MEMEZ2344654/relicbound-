package com.relicbound.progression;

import com.relicbound.Relicbound;
import com.relicbound.affix.Affixes;
import com.relicbound.artifact.ArtifactEvents;
import com.relicbound.artifact.Artifacts;
import com.relicbound.config.ServerConfig;
import com.relicbound.network.ModNetwork;
import com.relicbound.network.ProgressPacket;
import com.relicbound.race.Races;
import com.relicbound.skill.Skill;
import com.relicbound.skill.Skills;
import com.relicbound.sound.ModSounds;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

/** Reads and changes players' progress. All changes go through here, on the server, and are saved and sent right away. */
public final class Progression {
    private static final String SAVE_KEY = "relicbound:progress";
    /** What each Paragon level adds. */
    public static final double PARAGON_HEALTH = 0.2;
    public static final double PARAGON_DAMAGE = 0.003;
    private static final Map<ServerPlayer, PlayerProgress> LOADED = new WeakHashMap<>();

    private Progression() {
    }

    /** Works on both sides. A client only knows its own player's progress. */
    public static PlayerProgress get(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            return LOADED.computeIfAbsent(serverPlayer, Progression::load);
        }
        return player.isLocalPlayer() ? ClientProgress.get() : PlayerProgress.EMPTY;
    }

    /** Whether a player may use gear that needs a level. */
    public static boolean meetsLevel(Player player, int requiredLevel) {
        return requiredLevel <= 1 || player.isCreative() || !ServerConfig.EQUIPMENT_REQUIREMENTS.get() || get(player).level() >= requiredLevel;
    }

    // --- Changes ---------------------------------------------------------------------------------------------------

    /** Gives XP, raised by settings, Wisdom and skills. */
    public static void addXp(ServerPlayer player, double amount) {
        Artifacts.addXp(player, amount);
        PlayerProgress before = get(player);
        if (amount <= 0.0 || before.isComplete() || before.isMaxLevel() && !ServerConfig.PARAGON_LEVELS.get() || player.isSpectator()) {
            return;
        }
        double bonus = (before.stat(PlayerStat.WISDOM) + Races.stat(player, PlayerStat.WISDOM)) * PlayerStat.WISDOM.perPoint() + Skills.total(before, Affixes.EXPERIENCE);
        int gained = Math.max(1, (int) Math.round(amount * (1.0 + bonus) * ServerConfig.XP_MULTIPLIER.get()));
        change(player, before.withXp(gained), gained);
    }

    public static void addStat(ServerPlayer player, PlayerStat stat, int points) {
        PlayerProgress before = get(player);
        int added = Math.min(points, Math.min(before.freeStatPoints(), PlayerStat.MAX_POINTS - before.stat(stat)));
        if (added > 0) {
            change(player, before.withStat(stat, before.stat(stat) + added), 0);
        }
    }

    public static void learn(ServerPlayer player, Skill skill) {
        PlayerProgress before = get(player);
        if (before.canReach(skill) && before.freeSkillPoints() >= skill.cost()) {
            change(player, before.withSkill(skill), 0);
            player.level().playSound(null, player.blockPosition(), ModSounds.SKILL_LEARNED.get(), SoundSource.PLAYERS, 0.7F, 1.0F);
            award(player, "progression/first_skill");
            if (skill.isMastery()) {
                award(player, "progression/mastery");
            }
        }
    }

    public static void equip(ServerPlayer player, Skill skill) {
        PlayerProgress before = get(player);
        if (before.knows(skill) && skill.ability() != null) {
            change(player, before.withEquippedSkill(skill.name()), 0);
        }
    }

    /** Gives back all points for a price in Minecraft experience levels. */
    public static void resetPoints(ServerPlayer player) {
        int price = ServerConfig.RESET_COST.get();
        PlayerProgress before = get(player);
        if (before.stats().isEmpty() && before.skills().isEmpty() && Races.data(player).powers().learned().isEmpty() || !player.hasInfiniteMaterials() && player.experienceLevel < price) {
            return;
        }
        if (!player.hasInfiniteMaterials()) {
            player.giveExperienceLevels(-price);
        }
        change(player, before.withPointsReset(), 0);
        Races.resetPowers(player);
    }

    /** Takes a share of the XP since the last level. Returns how much that was. */
    public static int loseXp(ServerPlayer player, double share) {
        int lost = (int) (get(player).xp() * share);
        if (lost > 0) {
            change(player, get(player).withoutXp(lost), 0);
        }
        return lost;
    }

    /** Gives back what {@link #loseXp} took. */
    public static void returnXp(ServerPlayer player, int amount) {
        if (amount > 0 && !get(player).isComplete()) {
            change(player, get(player).withXp(amount), amount);
        }
    }

    /** Replaces everything. For commands. */
    public static void set(ServerPlayer player, PlayerProgress progress) {
        change(player, progress, 0);
    }

    static void addBossKill(ServerPlayer player, String boss) {
        change(player, get(player).withBossKill(boss), 0);
    }

    public static void addEcho(ServerPlayer player, String boss, int tier) {
        change(player, get(player).withEcho(boss, tier), 0);
    }

    public static void addDungeonClear(ServerPlayer player, String dungeon) {
        change(player, get(player).withDungeonClear(dungeon), 0);
    }

    private static void change(ServerPlayer player, PlayerProgress after, int gainedXp) {
        PlayerProgress before = get(player);
        LOADED.put(player, after);
        save(player, after);
        applyAttributes(player);
        if (after.level() != before.level()) {
            ArtifactEvents.refresh(player);
        }
        if (after.level() < before.level()) {
            Races.checkPowers(player);
        }
        boolean levelUp = after.level() > before.level() || after.paragon() > before.paragon();
        ModNetwork.sendToPlayer(player, new ProgressPacket(after, gainedXp, levelUp));
        if (levelUp) {
            for (int level = before.level() + 1; level <= after.level(); level++) {
                // Only some levels are milestones. The others have no advancement, so nothing happens.
                award(player, "progression/level_" + level);
            }
            if (after.paragon() > 0) {
                award(player, "progression/paragon");
            }
            if (after.paragon() >= PlayerProgress.MAX_PARAGON) {
                award(player, "progression/paragon_complete");
            }
            player.level().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY(0.6), player.getZ(), 40, 0.4, 0.6, 0.4, 0.3);
            player.level().playSound(null, player.blockPosition(), ModSounds.LEVEL_UP.get(), SoundSource.PLAYERS, 0.9F, 1.0F);
        }
    }

    /** Sends everything again, for example after joining. */
    static void sync(ServerPlayer player) {
        applyAttributes(player);
        ModNetwork.sendToPlayer(player, new ProgressPacket(get(player), 0, false));
    }

    /** Brings attributes up to date after something else than progress changed, such as the race. */
    public static void refresh(ServerPlayer player) {
        applyAttributes(player);
    }

    /** Grants one of the advancements that the game can not check itself. */
    public static void award(ServerPlayer player, String name) {
        AdvancementHolder advancement = player.level().getServer().getAdvancements().get(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, name));
        if (advancement != null) {
            advancement.value().criteria().keySet().forEach(criterion -> player.getAdvancements().award(advancement, criterion));
        }
    }

    // --- Attributes ------------------------------------------------------------------------------------------------

    /**
     * Brings the player's attributes in line with stats and skills. The modifiers are saved with the player. Otherwise extra
     * hearts would be missing for a moment while joining, and Minecraft would cut the player's health down.
     */
    private static void applyAttributes(ServerPlayer player) {
        PlayerProgress progress = get(player);
        for (PlayerStat stat : PlayerStat.values()) {
            if (stat.attribute() != null) {
                apply(player, stat.attribute(), "stat/" + stat.getSerializedName(), stat.perPoint() * progress.stat(stat), stat.operation());
                apply(player, stat.attribute(), "race_stat/" + stat.getSerializedName(), stat.perPoint() * Races.stat(player, stat), stat.operation());
            }
        }
        for (Skill skill : Skills.all()) {
            boolean known = progress.knows(skill);
            for (int index = 0; index < skill.attributes().size(); index++) {
                Skill.AttributeBonus bonus = skill.attributes().get(index);
                apply(player, bonus.attribute(), "skill/" + skill.name() + "/" + index, known ? bonus.amount() : 0.0, bonus.operation());
            }
        }
        apply(player, Attributes.MAX_HEALTH, "paragon/health", PARAGON_HEALTH * progress.paragon(), AttributeModifier.Operation.ADD_VALUE);
        apply(player, Attributes.ATTACK_DAMAGE, "paragon/damage", PARAGON_DAMAGE * progress.paragon(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void apply(ServerPlayer player, Holder<Attribute> attribute, String name, double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        Identifier id = Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, name);
        if (amount == 0.0) {
            instance.removeModifier(id);
        } else {
            instance.addOrReplacePermanentModifier(new AttributeModifier(id, amount, operation));
        }
    }

    // --- Saving ----------------------------------------------------------------------------------------------------

    /** Kept in the part of a player's data that Forge carries over when they respawn. */
    private static void save(ServerPlayer player, PlayerProgress progress) {
        PlayerProgress.CODEC.encodeStart(NbtOps.INSTANCE, progress).ifSuccess(tag -> {
            CompoundTag persisted = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
            persisted.put(SAVE_KEY, tag);
            player.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, persisted);
        });
    }

    private static PlayerProgress load(ServerPlayer player) {
        Tag tag = player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG).get(SAVE_KEY);
        return tag == null ? PlayerProgress.EMPTY : PlayerProgress.CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(PlayerProgress.EMPTY);
    }
}
