package com.relicbound.village;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.config.ServerConfig;
import com.relicbound.dungeon.DungeonManager;
import com.relicbound.npc.NpcProfession;
import com.relicbound.npc.VillageNpc;
import com.relicbound.progression.Progression;
import com.relicbound.quest.Quests;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Knows all villages of one dimension. Villages of Minecraft are found by their bell when a player comes close. */
public final class SettlementManager extends SavedData {
    private static final Codec<SettlementManager> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Settlement.CODEC.listOf().fieldOf("villages").forGetter(manager -> manager.villages),
        Codec.LONG.optionalFieldOf("next_traveler", 0L).forGetter(manager -> manager.nextTraveler)
    ).apply(instance, SettlementManager::new));
    private static final SavedDataType<SettlementManager> TYPE =
        new SavedDataType<>("relicbound_villages", () -> new SettlementManager(List.of(), 0L), CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    /** Two villages never share their land. */
    private static final int MIN_DISTANCE = 2 * Settlement.RADIUS;
    private static final int ACTIVE_DISTANCE = 128;
    private static final int SEARCH_TICKS = 60;
    private static final int SEARCH_DISTANCE = 48;
    private static final int TRAVELER_DISTANCE = 18;
    private static final int MAX_SHOWN = 50;

    private final List<Settlement> villages;
    private long nextTraveler;
    /** The village each player is in, to greet them when they arrive. */
    private final Map<UUID, UUID> visitors = new HashMap<>();

    private SettlementManager(List<Settlement> villages, long nextTraveler) {
        this.villages = new ArrayList<>(villages);
        this.nextTraveler = nextTraveler;
    }

    public static SettlementManager get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    public List<Settlement> villages() {
        return this.villages;
    }

    public static @Nullable Settlement at(ServerLevel level, BlockPos pos) {
        return get(level).villages.stream().filter(village -> village.contains(pos)).findFirst().orElse(null);
    }

    public static @Nullable Settlement byId(ServerLevel level, UUID id) {
        return get(level).villages.stream().filter(village -> village.id().equals(id)).findFirst().orElse(null);
    }

    /** Villages a player has been to, the closest first. */
    public static List<VillageInfo> knownTo(ServerPlayer player) {
        return get(player.level()).villages.stream().filter(village -> village.isKnownTo(player))
            .sorted(Comparator.comparingDouble(village -> village.center().distSqr(player.blockPosition()))).limit(MAX_SHOWN)
            .map(village -> VillageInfo.of(village, player)).toList();
    }

    /** The best a player is thought of in any village of the world. */
    public static int bestReputation(ServerPlayer player) {
        int best = 0;
        for (ServerLevel level : player.level().getServer().getAllLevels()) {
            for (Settlement village : get(level).villages) {
                best = Math.max(best, village.reputation(player.getUUID()));
            }
        }
        return best;
    }

    /** Starts a village around a bell. Returns null if another one is too close. */
    public @Nullable Settlement found(ServerLevel level, BlockPos bell) {
        boolean taken = this.villages.stream().anyMatch(village -> Math.abs(village.center().getX() - bell.getX()) < MIN_DISTANCE
            && Math.abs(village.center().getZ() - bell.getZ()) < MIN_DISTANCE);
        if (taken) {
            return null;
        }
        Settlement village = Settlement.found(level, bell);
        this.villages.add(village);
        return village;
    }

    // --- Every tick ------------------------------------------------------------------------------------------------

    static void tick(ServerLevel level) {
        if (DungeonManager.isDungeon(level) || level.players().isEmpty()) {
            return;
        }
        SettlementManager manager = get(level);
        if (level.getGameTime() % SEARCH_TICKS == 0) {
            for (ServerPlayer player : List.copyOf(level.players())) {
                manager.lookAround(level, player);
            }
            manager.sendTraveler(level);
        }
        for (Settlement village : List.copyOf(manager.villages)) {
            boolean active = level.players().stream().anyMatch(player -> !player.isSpectator() && player.blockPosition().closerThan(village.center(), ACTIVE_DISTANCE));
            if (active && level.isLoaded(village.center())) {
                village.tick(level, village.playersIn(level));
                manager.setDirty();
            }
        }
    }

    private void lookAround(ServerLevel level, ServerPlayer player) {
        Settlement village = this.villages.stream().filter(known -> known.contains(player.blockPosition())).findFirst().orElse(null);
        if (village == null && ServerConfig.VILLAGE_DETECTION.get() && !player.isSpectator()) {
            BlockPos bell = level.getPoiManager().findClosest(type -> type.is(PoiTypes.MEETING), player.blockPosition(), SEARCH_DISTANCE, PoiManager.Occupancy.ANY).orElse(null);
            if (bell != null && level.structureManager().getStructureWithPieceAt(bell, StructureTags.VILLAGE).isValid()) {
                village = this.found(level, bell);
            }
        }
        if (village == null || !village.contains(player.blockPosition())) {
            this.visitors.remove(player.getUUID());
        } else if (!village.id().equals(this.visitors.put(player.getUUID(), village.id()))) {
            greet(player, village);
        }
    }

    private static void greet(ServerPlayer player, Settlement village) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(8, 45, 12));
        player.connection.send(new ClientboundSetSubtitleTextPacket(
            Component.translatable("gui.relicbound.village.arrive", village.level(), village.standing(player).displayName()).withStyle(ChatFormatting.GRAY)));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.literal(village.name()).withStyle(ChatFormatting.GOLD)));
        village.addReputation(player, 0);
        Progression.award(player, "progression/first_village");
        Quests.rememberVillage(player, village);
    }

    static void forget(UUID player, ServerLevel level) {
        get(level).visitors.remove(player);
    }

    // --- Traveling merchants ---------------------------------------------------------------------------------------

    /** Every now and then a merchant comes along, wherever players are. */
    private void sendTraveler(ServerLevel level) {
        if (level.dimensionType().hasCeiling() || !level.dimensionType().hasSkyLight() || !ServerConfig.TRAVELING_MERCHANTS.get()) {
            return;
        }
        long time = level.getGameTime();
        if (this.nextTraveler == 0L) {
            this.nextTraveler = time + 12000L;
            this.setDirty();
        }
        if (time < this.nextTraveler || !level.isBrightOutside()) {
            return;
        }
        List<ServerPlayer> outside = level.players().stream().filter(player -> !player.isSpectator() && level.canSeeSky(player.blockPosition())).toList();
        if (outside.isEmpty()) {
            return;
        }
        ServerPlayer player = outside.get(level.getRandom().nextInt(outside.size()));
        if (spawnTraveler(level, player) != null) {
            this.nextTraveler = time + (long) (24000.0 * ServerConfig.DAYS_BETWEEN_TRAVELERS.get() * (0.6 + 0.8 * level.getRandom().nextDouble()));
            this.setDirty();
        }
    }

    public static @Nullable VillageNpc spawnTraveler(ServerLevel level, ServerPlayer player) {
        for (int attempt = 0; attempt < 30; attempt++) {
            double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
            int x = player.getBlockX() + (int) (Math.cos(angle) * TRAVELER_DISTANCE);
            int z = player.getBlockZ() + (int) (Math.sin(angle) * TRAVELER_DISTANCE);
            if (!level.hasChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z))) {
                continue;
            }
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (Math.abs(pos.getY() - player.getBlockY()) < 10 && level.getFluidState(pos.below()).isEmpty() && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
                VillageNpc merchant = VillageNpc.spawnAlone(level, NpcProfession.WANDERER, pos);
                if (merchant != null) {
                    level.players().stream().filter(near -> near.distanceTo(merchant) < 64.0F)
                        .forEach(near -> near.sendSystemMessage(Component.translatable("gui.relicbound.traveler.arrived", merchant.getName()).withStyle(ChatFormatting.YELLOW)));
                }
                return merchant;
            }
        }
        return null;
    }
}
