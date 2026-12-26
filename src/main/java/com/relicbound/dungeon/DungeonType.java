package com.relicbound.dungeon;

import com.mojang.serialization.Codec;
import com.relicbound.boss.DungeonBoss;
import com.relicbound.entity.ModEntities;
import com.relicbound.progression.PlayerProgress;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/** The dungeons. Each has its own look, mobs and boss. What a new one is built from is set in {@link DungeonTheme}. */
public enum DungeonType implements StringRepresentable {
    FORGOTTEN_CRYPT(1, 0x63D6C2, ModEntities.GRAVELORD, List.of(ModEntities.CRYPTBOUND, ModEntities.CRYPTBOUND, ModEntities.WAILING_SHADE)),
    EMBER_FOUNDRY(10, 0xFF8A3C, ModEntities.CINDERFORGE_COLOSSUS, List.of(ModEntities.SLAGLING, ModEntities.SLAGLING, ModEntities.FORGE_SENTINEL)),
    HOLLOW_SANCTUM(20, 0xB98CFF, ModEntities.HOLLOW_ARCHMAGE, List.of(ModEntities.LIVING_TOME, ModEntities.LIVING_TOME, ModEntities.RUNE_ACOLYTE));

    public static final Codec<DungeonType> CODEC = StringRepresentable.fromEnum(DungeonType::values);

    private final int level;
    private final int color;
    private final Supplier<? extends EntityType<? extends DungeonBoss>> boss;
    private final List<? extends Supplier<? extends EntityType<? extends Monster>>> mobs;

    DungeonType(int level, int color, Supplier<? extends EntityType<? extends DungeonBoss>> boss,
                List<? extends Supplier<? extends EntityType<? extends Monster>>> mobs) {
        this.level = level;
        this.color = color;
        this.boss = boss;
        this.mobs = mobs;
    }

    public int color() {
        return this.color;
    }

    public EntityType<? extends DungeonBoss> boss() {
        return this.boss.get();
    }

    /** Mobs in its fights. Listing one twice makes it twice as common. */
    public List<? extends Supplier<? extends EntityType<? extends Monster>>> mobs() {
        return this.mobs;
    }

    public int requiredLevel(DungeonDifficulty difficulty) {
        return this.level + difficulty.extraLevels();
    }

    /** The difficulty that must be beaten first, or null if there is none. */
    public static @Nullable DungeonDifficulty previous(DungeonDifficulty difficulty) {
        return difficulty.ordinal() == 0 ? null : DungeonDifficulty.values()[difficulty.ordinal() - 1];
    }

    public boolean isUnlocked(PlayerProgress progress, DungeonDifficulty difficulty) {
        DungeonDifficulty previous = previous(difficulty);
        return progress.level() >= this.requiredLevel(difficulty) && (previous == null || progress.dungeonClears(this.recordName(previous)) > 0);
    }

    /** The name under which a player's wins are counted. */
    public String recordName(DungeonDifficulty difficulty) {
        return this.getSerializedName() + "/" + difficulty.getSerializedName();
    }

    public Component displayName() {
        return Component.translatable("dungeon.relicbound." + this.getSerializedName()).withColor(this.color);
    }

    public Component description() {
        return Component.translatable("dungeon.relicbound." + this.getSerializedName() + ".description");
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
