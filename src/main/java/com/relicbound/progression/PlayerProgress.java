package com.relicbound.progression;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.skill.Skill;
import com.relicbound.skill.Skills;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Everything one player has achieved. It never changes; every step creates a new one.
 *
 * <p>Free points are not stored but worked out from level, bosses and what was spent, so they can never get out of step.
 *
 * @param xp             progress toward the next level
 * @param stats          points spent per stat
 * @param skills         names of learned skills
 * @param equippedSkill  name of the learned skill whose ability the skill key uses, or empty
 * @param bosses         kills per boss, by entity name
 * @param dungeons       wins per dungeon and difficulty, such as {@code forgotten_crypt/normal}
 */
public record PlayerProgress(int level, int xp, Map<PlayerStat, Integer> stats, Set<String> skills, String equippedSkill, Map<String, Integer> bosses,
                             Map<String, Integer> dungeons) {
    public static final int MAX_LEVEL = 50;
    public static final int STAT_POINTS_PER_LEVEL = 2;
    public static final PlayerProgress EMPTY = new PlayerProgress(1, 0, Map.of(), Set.of(), "", Map.of(), Map.of());

    public static final Codec<PlayerProgress> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.intRange(1, MAX_LEVEL).optionalFieldOf("level", 1).forGetter(PlayerProgress::level),
        Codec.INT.optionalFieldOf("xp", 0).forGetter(PlayerProgress::xp),
        Codec.unboundedMap(PlayerStat.CODEC, Codec.INT).optionalFieldOf("stats", Map.of()).forGetter(PlayerProgress::stats),
        Codec.STRING.listOf().<Set<String>>xmap(Set::copyOf, List::copyOf).optionalFieldOf("skills", Set.of()).forGetter(PlayerProgress::skills),
        Codec.STRING.optionalFieldOf("equipped_skill", "").forGetter(PlayerProgress::equippedSkill),
        Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("bosses", Map.of()).forGetter(PlayerProgress::bosses),
        Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("dungeons", Map.of()).forGetter(PlayerProgress::dungeons)
    ).apply(instance, PlayerProgress::new));

    public static final StreamCodec<ByteBuf, PlayerProgress> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public PlayerProgress {
        stats = Map.copyOf(stats);
        skills = Set.copyOf(skills);
        bosses = Map.copyOf(bosses);
        dungeons = Map.copyOf(dungeons);
    }

    /** XP needed to go from the given level to the next. */
    public static int xpForNext(int level) {
        return (int) Math.round(40.0 + 8.0 * Math.pow(level, 1.5));
    }

    public boolean isMaxLevel() {
        return this.level >= MAX_LEVEL;
    }

    public int stat(PlayerStat stat) {
        return this.stats.getOrDefault(stat, 0);
    }

    public int freeStatPoints() {
        return (this.level - 1) * STAT_POINTS_PER_LEVEL - this.stats.values().stream().mapToInt(Integer::intValue).sum();
    }

    /** One point per level, and one for the first kill of every kind of boss. */
    public int freeSkillPoints() {
        return this.level - 1 + this.bosses.size()
            - this.skills.stream().map(Skills::get).mapToInt(skill -> skill == null ? 0 : skill.cost()).sum();
    }

    public boolean knows(Skill skill) {
        return this.skills.contains(skill.name());
    }

    /** Whether the skill can be learned next, not counting its price. */
    public boolean canReach(Skill skill) {
        return !this.knows(skill) && (skill.requires().isEmpty() || skill.requires().stream().anyMatch(this.skills::contains));
    }

    public int bossKills(String boss) {
        return this.bosses.getOrDefault(boss, 0);
    }

    public int dungeonClears(String dungeon) {
        return this.dungeons.getOrDefault(dungeon, 0);
    }

    // --- Steps -----------------------------------------------------------------------------------------------------

    /** Adds XP and goes up as many levels as it pays for. */
    public PlayerProgress withXp(int amount) {
        int newLevel = this.level;
        int newXp = this.xp + Math.max(0, amount);
        while (newLevel < MAX_LEVEL && newXp >= xpForNext(newLevel)) {
            newXp -= xpForNext(newLevel);
            newLevel++;
        }
        return new PlayerProgress(newLevel, newLevel >= MAX_LEVEL ? 0 : newXp, this.stats, this.skills, this.equippedSkill, this.bosses, this.dungeons);
    }

    public PlayerProgress withStat(PlayerStat stat, int points) {
        Map<PlayerStat, Integer> changed = new HashMap<>(this.stats);
        changed.put(stat, points);
        return new PlayerProgress(this.level, this.xp, changed, this.skills, this.equippedSkill, this.bosses, this.dungeons);
    }

    public PlayerProgress withSkill(Skill skill) {
        Set<String> changed = new HashSet<>(this.skills);
        changed.add(skill.name());
        // The first ability a player learns is ready to use right away.
        String equipped = this.equippedSkill.isEmpty() && skill.ability() != null ? skill.name() : this.equippedSkill;
        return new PlayerProgress(this.level, this.xp, this.stats, changed, equipped, this.bosses, this.dungeons);
    }

    public PlayerProgress withEquippedSkill(String skill) {
        return new PlayerProgress(this.level, this.xp, this.stats, this.skills, skill, this.bosses, this.dungeons);
    }

    public PlayerProgress withBossKill(String boss) {
        Map<String, Integer> changed = new HashMap<>(this.bosses);
        changed.merge(boss, 1, Integer::sum);
        return new PlayerProgress(this.level, this.xp, this.stats, this.skills, this.equippedSkill, changed, this.dungeons);
    }

    public PlayerProgress withDungeonClear(String dungeon) {
        Map<String, Integer> changed = new HashMap<>(this.dungeons);
        changed.merge(dungeon, 1, Integer::sum);
        return new PlayerProgress(this.level, this.xp, this.stats, this.skills, this.equippedSkill, this.bosses, changed);
    }

    /** Gives back every spent point. Level and bosses stay. */
    public PlayerProgress withPointsReset() {
        return new PlayerProgress(this.level, this.xp, Map.of(), Set.of(), "", this.bosses, this.dungeons);
    }

    /** Jumps to a level. Points are given back if the new level could not have paid for them. */
    public PlayerProgress withLevel(int newLevel) {
        PlayerProgress changed = new PlayerProgress(Math.clamp(newLevel, 1, MAX_LEVEL), 0, this.stats, this.skills, this.equippedSkill, this.bosses, this.dungeons);
        return changed.freeStatPoints() < 0 || changed.freeSkillPoints() < 0 ? changed.withPointsReset() : changed;
    }
}
