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
 * @param paragon        levels gained after the highest level
 * @param echoes         strongest echo beaten per ruler of a realm
 */
public record PlayerProgress(int level, int xp, Map<PlayerStat, Integer> stats, Set<String> skills, String equippedSkill, Map<String, Integer> bosses,
                             Map<String, Integer> dungeons, int paragon, Map<String, Integer> echoes) {
    public static final int MAX_LEVEL = 150;
    /** Up to this level there is a skill point for each. Race points go on to the end. */
    public static final int LAST_SKILL_POINT_LEVEL = 50;
    public static final int MAX_PARAGON = 100;
    /** Every so many Paragon levels there is another skill point. */
    public static final int PARAGON_PER_SKILL_POINT = 5;
    private static final int PARAGON_XP = 16500;
    private static final int PARAGON_XP_GROWTH = 150;
    public static final int STAT_POINTS_PER_LEVEL = 2;
    public static final PlayerProgress EMPTY = new PlayerProgress(1, 0, Map.of(), Set.of(), "", Map.of(), Map.of(), 0, Map.of());

    public static final Codec<PlayerProgress> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.intRange(1, MAX_LEVEL).optionalFieldOf("level", 1).forGetter(PlayerProgress::level),
        Codec.INT.optionalFieldOf("xp", 0).forGetter(PlayerProgress::xp),
        Codec.unboundedMap(PlayerStat.CODEC, Codec.INT).optionalFieldOf("stats", Map.of()).forGetter(PlayerProgress::stats),
        Codec.STRING.listOf().<Set<String>>xmap(Set::copyOf, List::copyOf).optionalFieldOf("skills", Set.of()).forGetter(PlayerProgress::skills),
        Codec.STRING.optionalFieldOf("equipped_skill", "").forGetter(PlayerProgress::equippedSkill),
        Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("bosses", Map.of()).forGetter(PlayerProgress::bosses),
        Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("dungeons", Map.of()).forGetter(PlayerProgress::dungeons),
        Codec.intRange(0, MAX_PARAGON).optionalFieldOf("paragon", 0).forGetter(PlayerProgress::paragon),
        Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("echoes", Map.of()).forGetter(PlayerProgress::echoes)
    ).apply(instance, PlayerProgress::new));

    public static final StreamCodec<ByteBuf, PlayerProgress> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public PlayerProgress {
        stats = Map.copyOf(stats);
        skills = Set.copyOf(skills);
        bosses = Map.copyOf(bosses);
        dungeons = Map.copyOf(dungeons);
        echoes = Map.copyOf(echoes);
    }

    /** XP needed to go from the given level to the next. */
    public static int xpForNext(int level) {
        return (int) Math.round(80.0 + 24.0 * Math.pow(level, 1.3));
    }

    /** XP needed for whatever comes next, a level or a Paragon level. */
    public int xpGoal() {
        return this.isMaxLevel() ? PARAGON_XP + PARAGON_XP_GROWTH * this.paragon : xpForNext(this.level);
    }

    /**
     * How strong enemies that grow with a player should be, as a level. After level 50 they grow half as fast.
     */
    public int threat() {
        return Math.min(this.level, 50) + Math.max(0, this.level - 50) / 2;
    }

    /** Whether there is nothing left to gain. */
    public boolean isComplete() {
        return this.isMaxLevel() && this.paragon >= MAX_PARAGON;
    }

    public int echo(String boss) {
        return this.echoes.getOrDefault(boss, 0);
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

    /** One point per level until {@link #LAST_SKILL_POINT_LEVEL}, and one for the first kill of every kind of boss. */
    public int freeSkillPoints() {
        return Math.min(this.level, LAST_SKILL_POINT_LEVEL) - 1 + this.bosses.size() + this.paragon / PARAGON_PER_SKILL_POINT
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
        PlayerProgress after = this.withXpAndParagon(this.level, this.xp + Math.max(0, amount), this.paragon);
        while (!after.isComplete() && after.xp >= after.xpGoal()) {
            int left = after.xp - after.xpGoal();
            after = after.isMaxLevel() ? after.withXpAndParagon(MAX_LEVEL, left, after.paragon + 1) : after.withXpAndParagon(after.level + 1, left, after.paragon);
        }
        return after.isComplete() ? after.withXpAndParagon(MAX_LEVEL, 0, MAX_PARAGON) : after;
    }

    /** Takes away XP that was collected since the last level. Levels are never lost. */
    PlayerProgress withoutXp(int amount) {
        return this.withXpAndParagon(this.level, Math.max(0, this.xp - amount), this.paragon);
    }

    private PlayerProgress withXpAndParagon(int newLevel, int newXp, int newParagon) {
        return new PlayerProgress(newLevel, newXp, this.stats, this.skills, this.equippedSkill, this.bosses, this.dungeons, newParagon, this.echoes);
    }

    public PlayerProgress withParagon(int newParagon) {
        return this.withXpAndParagon(this.level, 0, Math.clamp(newParagon, 0, MAX_PARAGON));
    }

    /** Remembers an echo if it is stronger than all before. */
    public PlayerProgress withEcho(String boss, int tier) {
        Map<String, Integer> changed = new HashMap<>(this.echoes);
        changed.merge(boss, tier, Math::max);
        return new PlayerProgress(this.level, this.xp, this.stats, this.skills, this.equippedSkill, this.bosses, this.dungeons, this.paragon, changed);
    }

    public PlayerProgress withStat(PlayerStat stat, int points) {
        Map<PlayerStat, Integer> changed = new HashMap<>(this.stats);
        changed.put(stat, points);
        return new PlayerProgress(this.level, this.xp, changed, this.skills, this.equippedSkill, this.bosses, this.dungeons, this.paragon, this.echoes);
    }

    public PlayerProgress withSkill(Skill skill) {
        Set<String> changed = new HashSet<>(this.skills);
        changed.add(skill.name());
        // The first ability a player learns is ready to use right away.
        String equipped = this.equippedSkill.isEmpty() && skill.ability() != null ? skill.name() : this.equippedSkill;
        return new PlayerProgress(this.level, this.xp, this.stats, changed, equipped, this.bosses, this.dungeons, this.paragon, this.echoes);
    }

    public PlayerProgress withEquippedSkill(String skill) {
        return new PlayerProgress(this.level, this.xp, this.stats, this.skills, skill, this.bosses, this.dungeons, this.paragon, this.echoes);
    }

    public PlayerProgress withBossKill(String boss) {
        Map<String, Integer> changed = new HashMap<>(this.bosses);
        changed.merge(boss, 1, Integer::sum);
        return new PlayerProgress(this.level, this.xp, this.stats, this.skills, this.equippedSkill, changed, this.dungeons, this.paragon, this.echoes);
    }

    public PlayerProgress withDungeonClear(String dungeon) {
        Map<String, Integer> changed = new HashMap<>(this.dungeons);
        changed.merge(dungeon, 1, Integer::sum);
        return new PlayerProgress(this.level, this.xp, this.stats, this.skills, this.equippedSkill, this.bosses, changed, this.paragon, this.echoes);
    }

    /** Gives back every spent point. Level and bosses stay. */
    public PlayerProgress withPointsReset() {
        return new PlayerProgress(this.level, this.xp, Map.of(), Set.of(), "", this.bosses, this.dungeons, this.paragon, this.echoes);
    }

    /** Jumps to a level. Points are given back if the new level could not have paid for them. */
    public PlayerProgress withLevel(int newLevel) {
        PlayerProgress changed = new PlayerProgress(Math.clamp(newLevel, 1, MAX_LEVEL), 0, this.stats, this.skills, this.equippedSkill, this.bosses, this.dungeons,
            newLevel >= MAX_LEVEL ? this.paragon : 0, this.echoes);
        return changed.freeStatPoints() < 0 || changed.freeSkillPoints() < 0 ? changed.withPointsReset() : changed;
    }
}
