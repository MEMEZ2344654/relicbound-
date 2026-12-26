package com.relicbound.village;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.config.ServerConfig;
import com.relicbound.entity.ModEntities;
import com.relicbound.npc.NpcNames;
import com.relicbound.npc.NpcProfession;
import com.relicbound.npc.VillageNpc;
import com.relicbound.progression.Progression;
import com.relicbound.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** A village that grows: it gains prosperity, reaches levels, puts up buildings and attracts new people. */
public final class Settlement {
    static final Codec<Settlement> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        UUIDUtil.CODEC.fieldOf("id").forGetter(village -> village.id),
        Codec.STRING.fieldOf("name").forGetter(village -> village.name),
        BlockPos.CODEC.fieldOf("center").forGetter(village -> village.center),
        Codec.INT.fieldOf("level").forGetter(village -> village.level),
        Codec.INT.fieldOf("prosperity").forGetter(village -> village.prosperity),
        Resident.CODEC.listOf().fieldOf("residents").forGetter(village -> village.residents),
        BuildingSite.CODEC.listOf().fieldOf("buildings").forGetter(village -> village.sites),
        StringRepresentable.fromEnum(BuildingType::values).listOf().fieldOf("planned").forGetter(village -> village.planned),
        Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.INT).fieldOf("reputation").forGetter(village -> village.reputation),
        Codec.LONG.fieldOf("next_event").forGetter(village -> village.nextEvent),
        VillageEvent.CODEC.optionalFieldOf("event").forGetter(village -> Optional.ofNullable(village.event))
    ).apply(instance, Settlement::new));

    public static final int MAX_LEVEL = 5;
    /** How far a village reaches from its middle. */
    public static final int RADIUS = 80;
    /** Prosperity needed for levels 2 to 5. */
    private static final int[] THRESHOLDS = {80, 240, 500, 900};

    private static final int TICKS_PER_UPDATE = 20;
    private static final int LOST_AFTER_TICKS = 1200;
    private static final int GRIEF_TICKS = 9600;
    private static final int TICKS_PER_PROSPERITY = 2400;
    private static final int SITE_RETRY_TICKS = 400;

    private final UUID id;
    private final String name;
    private final BlockPos center;
    private int level;
    private int prosperity;
    private final List<Resident> residents;
    private final List<BuildingSite> sites;
    /** Buildings that still need a place. */
    private final List<BuildingType> planned;
    private final Map<UUID, Integer> reputation;
    private long nextEvent;
    private @Nullable VillageEvent event;

    private Settlement(UUID id, String name, BlockPos center, int level, int prosperity, List<Resident> residents, List<BuildingSite> sites,
                       List<BuildingType> planned, Map<UUID, Integer> reputation, long nextEvent, Optional<VillageEvent> event) {
        this.id = id;
        this.name = name;
        this.center = center;
        this.level = Mth.clamp(level, 1, MAX_LEVEL);
        this.prosperity = prosperity;
        this.residents = new ArrayList<>(residents);
        this.sites = new ArrayList<>(sites);
        this.planned = new ArrayList<>(planned);
        this.reputation = new HashMap<>(reputation);
        this.nextEvent = nextEvent;
        this.event = event.orElse(null);
    }

    static Settlement found(ServerLevel level, BlockPos center) {
        Settlement village = new Settlement(UUID.randomUUID(), NpcNames.village(level.getRandom()), center.immutable(), 1, 0, List.of(), List.of(), List.of(), Map.of(),
            0L, Optional.empty());
        village.nextEvent = level.getGameTime() + village.eventDelay(level) / 2;
        village.residents.add(Resident.create(NpcProfession.STEWARD, center, level.getRandom()));
        village.residents.add(Resident.create(NpcProfession.MERCHANT, center, level.getRandom()));
        return village;
    }

    // --- Reading ---------------------------------------------------------------------------------------------------

    public UUID id() {
        return this.id;
    }

    public String name() {
        return this.name;
    }

    public BlockPos center() {
        return this.center;
    }

    public int level() {
        return this.level;
    }

    public int prosperity() {
        return this.prosperity;
    }

    /** Prosperity at which the next level is reached, or 0 at the highest level. */
    public int nextLevelAt() {
        return this.level >= MAX_LEVEL ? 0 : THRESHOLDS[this.level - 1];
    }

    public List<Resident> residents() {
        return this.residents;
    }

    public @Nullable Resident resident(NpcProfession profession) {
        return this.residents.stream().filter(resident -> resident.profession() == profession).findFirst().orElse(null);
    }

    public List<BuildingSite> sites() {
        return this.sites;
    }

    public @Nullable BuildingSite construction() {
        return this.sites.stream().filter(site -> !site.isFinished()).findFirst().orElse(null);
    }

    public @Nullable VillageEvent event() {
        return this.event;
    }

    public boolean isFestive() {
        return this.event != null && this.event.type() == VillageEventType.FESTIVAL;
    }

    public boolean isUnderAttack() {
        return this.event != null && this.event.type() == VillageEventType.RAID;
    }

    public boolean contains(BlockPos pos) {
        return Math.abs(pos.getX() - this.center.getX()) <= RADIUS && Math.abs(pos.getZ() - this.center.getZ()) <= RADIUS;
    }

    // --- Reputation and growth -------------------------------------------------------------------------------------

    public int reputation(UUID player) {
        return this.reputation.getOrDefault(player, 0);
    }

    /** Whether a player has ever been here. */
    boolean isKnownTo(ServerPlayer player) {
        return this.reputation.containsKey(player.getUUID());
    }

    public Reputation standing(ServerPlayer player) {
        return Reputation.of(this.reputation(player.getUUID()));
    }

    public void addReputation(ServerPlayer player, int points) {
        Reputation before = this.standing(player);
        this.reputation.put(player.getUUID(), Mth.clamp(this.reputation(player.getUUID()) + points, Reputation.MIN, Reputation.MAX));
        Reputation after = this.standing(player);
        if (before != after) {
            player.sendSystemMessage(Component.translatable("gui.relicbound.village.standing", this.name, after.displayName())
                .withStyle(after.ordinal() > before.ordinal() ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
        if (after.isAtLeast(Reputation.HONORED)) {
            Progression.award(player, "progression/honored");
        }
        if (after.isAtLeast(Reputation.EXALTED)) {
            Progression.award(player, "progression/exalted");
        }
    }

    public void addProsperity(ServerLevel world, int points) {
        int gained = points > 0 ? Math.max(1, (int) Math.round(points * ServerConfig.VILLAGE_GROWTH.get())) : points;
        // A village never falls back below the level it has.
        int floor = this.level == 1 ? 0 : THRESHOLDS[this.level - 2];
        this.prosperity = Math.max(floor, this.prosperity + gained);
        while (this.level < MAX_LEVEL && this.prosperity >= THRESHOLDS[this.level - 1]) {
            this.levelUp(world);
        }
    }

    private void levelUp(ServerLevel world) {
        this.level++;
        for (BuildingType type : BuildingType.values()) {
            if (type.villageLevel() == this.level) {
                this.planned.add(type);
            }
        }
        for (ServerPlayer player : this.playersIn(world)) {
            player.sendSystemMessage(Component.translatable("gui.relicbound.village.level_up", this.name, this.level).withStyle(ChatFormatting.GOLD));
            if (this.level >= 3) {
                Progression.award(player, "progression/growing_village");
            }
            if (this.level >= MAX_LEVEL) {
                Progression.award(player, "progression/thriving_village");
            }
        }
        world.playSound(null, this.center, ModSounds.VILLAGE_GROWS.get(), SoundSource.NEUTRAL, 3.0F, 1.0F);
    }

    /** For commands. */
    public void setLevel(ServerLevel world, int wanted) {
        while (this.level < wanted) {
            this.prosperity = Math.max(this.prosperity, THRESHOLDS[this.level - 1]);
            this.levelUp(world);
        }
    }

    public List<ServerPlayer> playersIn(ServerLevel world) {
        return world.players().stream().filter(player -> !player.isSpectator() && this.contains(player.blockPosition())).toList();
    }

    // --- Every tick ------------------------------------------------------------------------------------------------

    /** Only called while players are around. */
    void tick(ServerLevel world, List<ServerPlayer> players) {
        long time = world.getGameTime();
        int buildTicks = ServerConfig.BUILD_TICKS.get();
        BuildingSite site = this.construction();
        if (site != null && time % buildTicks == 0) {
            site.placeNext(world);
            if (site.isFinished()) {
                this.onBuilt(world, site);
            }
        }
        if (this.event != null && this.event.tick(world, this, players)) {
            this.event = null;
        }
        if (time % TICKS_PER_UPDATE != 0) {
            return;
        }
        this.residents.forEach(resident -> this.checkOn(world, resident));
        if (site == null && !this.planned.isEmpty() && time % SITE_RETRY_TICKS == 0) {
            this.planNext(world);
        }
        if (time % TICKS_PER_PROSPERITY == 0) {
            this.addProsperity(world, 1);
        }
        if (this.event == null && time >= this.nextEvent) {
            this.nextEvent = time + this.eventDelay(world);
            if (ServerConfig.VILLAGE_EVENTS.get()) {
                this.startEvent(world, VillageEvent.pick(world, this));
            }
        }
    }

    private long eventDelay(ServerLevel world) {
        return (long) (24000.0 * ServerConfig.DAYS_BETWEEN_EVENTS.get() * (0.6 + 0.8 * world.getRandom().nextDouble()));
    }

    /** Returns false if it can not happen right now. */
    public boolean startEvent(ServerLevel world, VillageEventType type) {
        if (this.event != null) {
            this.event.stop(world, this);
        }
        this.event = VillageEvent.start(world, this, type);
        return this.event != null;
    }

    /** Keeps everyone alive and in one piece. People whose body is gone get a new one. */
    private void checkOn(ServerLevel world, Resident resident) {
        if (world.getGameTime() < resident.returnsAt()) {
            return;
        }
        if (resident.entity() != null) {
            if (world.getEntity(resident.entity()) instanceof VillageNpc npc && npc.isAlive()) {
                resident.missing = 0;
                return;
            }
            // They may only be in a part of the world that is not loaded.
            resident.missing += TICKS_PER_UPDATE;
            if (resident.missing < LOST_AFTER_TICKS) {
                return;
            }
        }
        BlockPos place = this.standingRoom(world, resident.place());
        if (place == null) {
            return;
        }
        VillageNpc npc = ModEntities.VILLAGE_NPC.get().create(world, EntitySpawnReason.EVENT);
        if (npc != null) {
            npc.settle(this, resident);
            npc.snapTo(place.getX() + 0.5, place.getY(), place.getZ() + 0.5, world.getRandom().nextFloat() * 360.0F, 0.0F);
            world.addFreshEntity(npc);
            resident.setEntity(npc.getUUID());
            world.sendParticles(ParticleTypes.HAPPY_VILLAGER, npc.getX(), npc.getY(1.0), npc.getZ(), 12, 0.4, 0.5, 0.4, 0.0);
        }
    }

    /** A free spot at or near a position, or null while the area is not loaded. */
    private @Nullable BlockPos standingRoom(ServerLevel world, BlockPos wanted) {
        if (!world.isPositionEntityTicking(wanted)) {
            return null;
        }
        if (!wanted.equals(this.center) && isFree(world, wanted)) {
            return wanted;
        }
        for (int attempt = 0; attempt < 40; attempt++) {
            int x = wanted.getX() + world.getRandom().nextInt(13) - 6;
            int z = wanted.getZ() + world.getRandom().nextInt(13) - 6;
            BlockPos pos = new BlockPos(x, world.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (Math.abs(pos.getY() - wanted.getY()) < 6 && isFree(world, pos)) {
                return pos;
            }
        }
        return null;
    }

    private static boolean isFree(ServerLevel world, BlockPos pos) {
        BlockState below = world.getBlockState(pos.below());
        return below.isFaceSturdy(world, pos.below(), Direction.UP) && world.getBlockState(pos).getCollisionShape(world, pos).isEmpty()
            && world.getFluidState(pos).isEmpty() && world.getBlockState(pos.above()).getCollisionShape(world, pos.above()).isEmpty();
    }

    /** Someone who died is gone for good. After a while, someone new moves in. */
    public void onResidentDied(ServerLevel world, VillageNpc npc) {
        for (Resident resident : this.residents) {
            if (npc.getUUID().equals(resident.entity())) {
                resident.replace(world.getGameTime() + GRIEF_TICKS, world.getRandom());
            }
        }
    }

    // --- Building --------------------------------------------------------------------------------------------------

    private void planNext(ServerLevel world) {
        BuildingType type = this.planned.getFirst();
        BuildingSite site = ServerConfig.VILLAGE_BUILDINGS.get() ? BuildingSite.find(world, this, type) : null;
        if (site != null) {
            this.planned.removeFirst();
            this.sites.add(site);
            this.playersIn(world).forEach(player -> player.displayClientMessage(
                Component.translatable("gui.relicbound.village.building", this.name, type.displayName()).withStyle(ChatFormatting.YELLOW), true));
        } else {
            // There is no space, or building is turned off. People move in anyway, and the next building gets its chance.
            this.planned.removeFirst();
            if (this.isMissing(type)) {
                type.residents().forEach(profession -> this.moveIn(world, profession, this.center));
            }
            if (ServerConfig.VILLAGE_BUILDINGS.get() && world.getRandom().nextInt(4) != 0) {
                this.planned.addLast(type);
            }
        }
    }

    /** Whether nobody who belongs to a building lives here yet. */
    private boolean isMissing(BuildingType type) {
        long needed = 0;
        for (BuildingType other : BuildingType.values()) {
            if (other.villageLevel() <= type.villageLevel() && other.ordinal() <= type.ordinal()) {
                needed += other.residents().size();
            }
        }
        // The steward and the merchant were here from the start.
        return !type.residents().isEmpty() && this.residents.size() - 2 < needed;
    }

    private void onBuilt(ServerLevel world, BuildingSite site) {
        BuildingType type = site.type();
        if (type == BuildingType.STALL) {
            Resident merchant = this.resident(NpcProfession.MERCHANT);
            if (merchant != null) {
                merchant.setPlace(site.workplace());
            }
        } else if (type == BuildingType.MONUMENT) {
            Resident steward = this.resident(NpcProfession.STEWARD);
            if (steward != null) {
                steward.setPlace(site.workplace());
            }
        }
        if (this.isMissing(type)) {
            type.residents().forEach(profession -> this.moveIn(world, profession, site.workplace()));
        } else {
            // They already live here and were waiting for it.
            for (NpcProfession profession : type.residents()) {
                this.residents.stream().filter(resident -> resident.profession() == profession && resident.place().equals(this.center)).findFirst()
                    .ifPresent(resident -> resident.setPlace(site.workplace()));
            }
        }
        VillageEvent.launchFirework(world, site.origin().above(6));
        this.playersIn(world).forEach(player -> player.sendSystemMessage(
            Component.translatable("gui.relicbound.village.built", this.name, type.displayName()).withStyle(ChatFormatting.YELLOW)));
    }

    private void moveIn(ServerLevel world, NpcProfession profession, BlockPos place) {
        this.residents.add(Resident.create(profession, place, world.getRandom()));
    }

    /** Finishes everything that is planned. For commands. */
    public void buildEverything(ServerLevel world) {
        for (int attempt = 0; attempt < 40 && (!this.planned.isEmpty() || this.construction() != null); attempt++) {
            BuildingSite site = this.construction();
            if (site == null) {
                this.planNext(world);
                continue;
            }
            site.finish(world);
            if (!site.isFinished()) {
                return;
            }
            this.onBuilt(world, site);
        }
    }

    void onRemoved(ServerLevel world) {
        if (this.event != null) {
            this.event.stop(world, this);
        }
    }
}
