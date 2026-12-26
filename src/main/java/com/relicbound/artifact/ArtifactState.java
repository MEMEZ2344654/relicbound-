package com.relicbound.artifact;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * How far an artifact has come. It never changes; each step returns a new one.
 *
 * @param xp        XP toward the next level
 * @param empowered upgrades that made the powers stronger
 * @param tempered  upgrades that made the curse weaker
 */
public record ArtifactState(int level, int xp, int empowered, int tempered) {
    public static final int MAX_LEVEL = 10;
    public static final int MAX_UPGRADES = 3;
    /** Upgrades become available at levels 3, 6 and 9. */
    private static final int LEVELS_PER_UPGRADE = 3;

    private static final float POWER_PER_LEVEL = 0.07F;
    private static final float POWER_PER_UPGRADE = 0.2F;
    private static final float CURSE_PER_UPGRADE = 0.25F;

    public static final ArtifactState NEW = new ArtifactState(1, 0, 0, 0);

    public static final Codec<ArtifactState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.intRange(1, MAX_LEVEL).optionalFieldOf("level", 1).forGetter(ArtifactState::level),
        Codec.INT.optionalFieldOf("xp", 0).forGetter(ArtifactState::xp),
        Codec.intRange(0, MAX_UPGRADES).optionalFieldOf("empowered", 0).forGetter(ArtifactState::empowered),
        Codec.intRange(0, MAX_UPGRADES).optionalFieldOf("tempered", 0).forGetter(ArtifactState::tempered)
    ).apply(instance, ArtifactState::new));

    public static final StreamCodec<ByteBuf, ArtifactState> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, ArtifactState::level,
        ByteBufCodecs.VAR_INT, ArtifactState::xp,
        ByteBufCodecs.VAR_INT, ArtifactState::empowered,
        ByteBufCodecs.VAR_INT, ArtifactState::tempered,
        ArtifactState::new
    );

    public static int xpForNext(int level) {
        return (int) Math.round(80.0 + 60.0 * Math.pow(level, 1.3));
    }

    public boolean isMaxLevel() {
        return this.level >= MAX_LEVEL;
    }

    public ArtifactState withXp(int gained) {
        int newLevel = this.level;
        int newXp = this.xp + gained;
        while (newLevel < MAX_LEVEL && newXp >= xpForNext(newLevel)) {
            newXp -= xpForNext(newLevel);
            newLevel++;
        }
        return new ArtifactState(newLevel, newLevel == MAX_LEVEL ? 0 : newXp, this.empowered, this.tempered);
    }

    public ArtifactState withLevel(int newLevel) {
        return new ArtifactState(newLevel, 0, this.empowered, this.tempered);
    }

    public ArtifactState withUpgrade(boolean empower) {
        return new ArtifactState(this.level, this.xp, this.empowered + (empower ? 1 : 0), this.tempered + (empower ? 0 : 1));
    }

    public int upgrades() {
        return this.empowered + this.tempered;
    }

    /** The level the next upgrade needs. */
    public int nextUpgradeLevel() {
        return (this.upgrades() + 1) * LEVELS_PER_UPGRADE;
    }

    public boolean canUpgrade() {
        return this.upgrades() < MAX_UPGRADES && this.level >= this.nextUpgradeLevel();
    }

    /** Multiplies everything good about the artifact. */
    public float power() {
        return 1.0F + POWER_PER_LEVEL * (this.level - 1) + POWER_PER_UPGRADE * this.empowered;
    }

    /** Multiplies everything bad about it. The curse never goes away completely. */
    public float curse() {
        return 1.0F - CURSE_PER_UPGRADE * this.tempered;
    }

    /** Strength of the active ability, from 0 to 5. */
    public int abilityLevel() {
        return Math.min(5, this.level / 3 + this.empowered);
    }
}
