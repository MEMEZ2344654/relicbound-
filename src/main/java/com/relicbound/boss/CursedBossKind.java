package com.relicbound.boss;

import com.mojang.serialization.Codec;
import com.relicbound.entity.ModEntities;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;

import java.util.Locale;
import java.util.function.Supplier;

/** The bosses that guard artifacts. Each sleeps in shrines of its own. */
public enum CursedBossKind implements StringRepresentable {
    /** Guards the artifacts of flesh and greed. */
    TYRANT(ModEntities.BLOODTHORN_TYRANT),
    /** Guards the artifacts of mind and time. */
    WATCHER(ModEntities.ABYSSAL_WATCHER);

    public static final Codec<CursedBossKind> CODEC = StringRepresentable.fromEnum(CursedBossKind::values);

    private final Supplier<? extends EntityType<? extends CursedBoss>> type;

    CursedBossKind(Supplier<? extends EntityType<? extends CursedBoss>> type) {
        this.type = type;
    }

    public EntityType<? extends CursedBoss> type() {
        return this.type.get();
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
