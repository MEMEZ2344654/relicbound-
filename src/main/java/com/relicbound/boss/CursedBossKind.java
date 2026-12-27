package com.relicbound.boss;

import com.mojang.serialization.Codec;
import com.relicbound.armor.MaterialCost;
import com.relicbound.config.ServerConfig;
import com.relicbound.entity.ModEntities;
import com.relicbound.item.ModItems;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.function.Supplier;

/** The bosses that monoliths can wake. Each has places of its own. */
public enum CursedBossKind implements StringRepresentable {
    /** Guards the artifacts of flesh and greed. */
    TYRANT(ModEntities.BLOODTHORN_TYRANT),
    /** Guards the artifacts of mind and time. */
    WATCHER(ModEntities.ABYSSAL_WATCHER),
    /** The rulers of the realms. */
    ROOTFATHER(ModEntities.ROOTFATHER, () -> ModItems.ELDER_SEED.get()),
    HERALD(ModEntities.TEMPEST_HERALD, () -> ModItems.STORM_IDOL.get()),
    UNMADE(ModEntities.THE_UNMADE, () -> ModItems.VOID_EFFIGY.get());

    public static final Codec<CursedBossKind> CODEC = StringRepresentable.fromEnum(CursedBossKind::values);

    private final Supplier<? extends EntityType<? extends CursedBoss>> type;
    private final @Nullable Supplier<? extends Item> offering;

    CursedBossKind(Supplier<? extends EntityType<? extends CursedBoss>> type) {
        this(type, null);
    }

    CursedBossKind(Supplier<? extends EntityType<? extends CursedBoss>> type, @Nullable Supplier<? extends Item> offering) {
        this.type = type;
        this.offering = offering;
    }

    public boolean rulesRealm() {
        return this.offering != null;
    }

    /** What it takes to wake the boss. */
    public MaterialCost price() {
        return this.offering == null ? new MaterialCost(ModItems.CURSED_SHARD, ServerConfig.MONOLITH_COST.get()) : new MaterialCost(this.offering, 1);
    }

    public int recoveryMinutes() {
        return (this.offering == null ? ServerConfig.MONOLITH_RECOVERY_MINUTES : ServerConfig.RULER_RECOVERY_MINUTES).get();
    }

    public EntityType<? extends CursedBoss> type() {
        return this.type.get();
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
