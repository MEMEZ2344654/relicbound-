package com.relicbound.realm;

import com.relicbound.Relicbound;
import com.relicbound.boss.CursedBossKind;
import com.relicbound.config.ServerConfig;
import com.relicbound.entity.ModEntities;
import com.relicbound.progression.PlayerProgress;
import com.relicbound.progression.Progression;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.function.Supplier;

/**
 * The mod's own dimensions, in the order players reach them. What they look like is set in data files under
 * {@code dimension}, {@code dimension_type} and {@code worldgen}.
 */
public enum Realm implements StringRepresentable {
    /** A forest of giant glowing mushrooms under an endless evening. */
    GLOAMWILD(0x5FE0C0, 15, ModEntities.GRAVELORD, 80),
    /** Islands above the clouds. */
    SKYREACH(0xBFE4FF, 25, ModEntities.ROOTFATHER, 130),
    /** What is left of a world that was taken apart. */
    UMBRAL_EXPANSE(0xB46BFF, 35, ModEntities.TEMPEST_HERALD, 90);

    private final int color;
    private final int requiredLevel;
    private final Supplier<? extends EntityType<?>> requiredBoss;
    private final int usualHeight;
    private final ResourceKey<Level> dimension;

    /**
     * @param requiredBoss must be beaten before a player may enter
     * @param usualHeight  where a portal is put if there is no ground
     */
    Realm(int color, int requiredLevel, Supplier<? extends EntityType<?>> requiredBoss, int usualHeight) {
        this.color = color;
        this.requiredLevel = requiredLevel;
        this.requiredBoss = requiredBoss;
        this.usualHeight = usualHeight;
        this.dimension = ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, this.getSerializedName()));
    }

    /** The realm a level belongs to, or null for all others. */
    public static @Nullable Realm of(Level level) {
        for (Realm realm : values()) {
            if (level.dimension() == realm.dimension) {
                return realm;
            }
        }
        return null;
    }

    public ResourceKey<Level> dimension() {
        return this.dimension;
    }

    public int color() {
        return this.color;
    }

    public int requiredLevel() {
        return this.requiredLevel;
    }

    public EntityType<?> requiredBoss() {
        return this.requiredBoss.get();
    }

    int usualHeight() {
        return this.usualHeight;
    }

    /** The boss that rules here. */
    public CursedBossKind ruler() {
        return switch (this) {
            case GLOAMWILD -> CursedBossKind.ROOTFATHER;
            case SKYREACH -> CursedBossKind.HERALD;
            case UMBRAL_EXPANSE -> CursedBossKind.UNMADE;
        };
    }

    public MutableComponent displayName() {
        return Component.translatable("realm.relicbound." + this.getSerializedName()).withColor(this.color);
    }

    /** Why a player may not enter yet, or null if nothing is in the way. */
    public @Nullable Component obstacle(ServerPlayer player) {
        if (player.hasInfiniteMaterials() || !ServerConfig.REALM_REQUIREMENTS.get()) {
            return null;
        }
        PlayerProgress progress = Progression.get(player);
        if (progress.level() < this.requiredLevel) {
            return Component.translatable("gui.relicbound.realm.level", this.displayName(), this.requiredLevel);
        }
        if (progress.bossKills(EntityType.getKey(this.requiredBoss()).toString()) == 0) {
            return Component.translatable("gui.relicbound.realm.boss", this.displayName(), this.requiredBoss().getDescription());
        }
        return null;
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
