package com.relicbound.soul;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Everything lost souls carry. It is kept here and not in the {@link PlayerSoul} one sees, so that it can neither be lost with a
 * chunk nor be handed out twice: whoever takes a soul out of this list first gets what is in it.
 */
public final class SoulLedger extends SavedData {
    /**
     * @param experience  points of Minecraft's experience
     * @param progression progression XP
     */
    public record Soul(UUID id, UUID owner, String name, ResourceKey<Level> dimension, Vec3 place, int experience, int progression, List<ItemStack> items) {
        private static final Codec<Soul> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(Soul::id),
            UUIDUtil.CODEC.fieldOf("owner").forGetter(Soul::owner),
            Codec.STRING.fieldOf("name").forGetter(Soul::name),
            Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(Soul::dimension),
            Vec3.CODEC.fieldOf("place").forGetter(Soul::place),
            Codec.INT.optionalFieldOf("experience", 0).forGetter(Soul::experience),
            Codec.INT.optionalFieldOf("progression", 0).forGetter(Soul::progression),
            ItemStack.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(Soul::items)
        ).apply(instance, Soul::new));
    }

    private static final Codec<SoulLedger> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Soul.CODEC.listOf().optionalFieldOf("souls", List.of()).forGetter(ledger -> ledger.souls),
        Codec.unboundedMap(UUIDUtil.STRING_CODEC, GlobalPos.CODEC).optionalFieldOf("shrines", Map.of()).forGetter(ledger -> ledger.shrines)
    ).apply(instance, SoulLedger::new));
    private static final SavedDataType<SoulLedger> TYPE = new SavedDataType<>("relicbound_souls", () -> new SoulLedger(List.of(), Map.of()), CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    /** Oldest first. */
    private final List<Soul> souls;
    /** The shrine each player is bound to. */
    private final Map<UUID, GlobalPos> shrines;

    private SoulLedger(List<Soul> souls, Map<UUID, GlobalPos> shrines) {
        this.souls = new ArrayList<>(souls);
        this.shrines = new HashMap<>(shrines);
    }

    public static SoulLedger get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    void add(Soul soul) {
        this.souls.add(soul);
        this.setDirty();
    }

    public @Nullable Soul find(UUID id) {
        return this.souls.stream().filter(soul -> soul.id.equals(id)).findFirst().orElse(null);
    }

    public List<Soul> of(UUID owner) {
        return this.souls.stream().filter(soul -> soul.owner.equals(owner)).toList();
    }

    /** The one lost last, or null. */
    public @Nullable Soul latest(UUID owner) {
        List<Soul> own = this.of(owner);
        return own.isEmpty() ? null : own.getLast();
    }

    /** Takes a soul out. Returns null if someone else was faster. */
    @Nullable Soul take(UUID id) {
        Soul soul = this.find(id);
        if (soul != null) {
            this.souls.remove(soul);
            this.setDirty();
        }
        return soul;
    }

    public @Nullable GlobalPos shrine(UUID player) {
        return this.shrines.get(player);
    }

    void bind(UUID player, @Nullable GlobalPos shrine) {
        if (shrine == null) {
            this.shrines.remove(player);
        } else {
            this.shrines.put(player, shrine);
        }
        this.setDirty();
    }
}
