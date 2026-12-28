package com.relicbound.village;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.Relicbound;
import com.relicbound.entity.DungeonMobs;
import com.relicbound.entity.ModEntities;
import com.relicbound.item.ModItems;
import com.relicbound.npc.VillageNpc;
import com.relicbound.progression.Progression;
import com.relicbound.sound.ModSounds;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** An event that is going on in a village. */
public final class VillageEvent {
    static final Codec<VillageEvent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        StringRepresentable.fromEnum(VillageEventType::values).fieldOf("type").forGetter(event -> event.type),
        BlockPos.CODEC.fieldOf("place").forGetter(event -> event.place),
        Codec.LONG.fieldOf("started").forGetter(event -> event.started)
    ).apply(instance, VillageEvent::new));

    /** Marks monsters of an attack. Ones that are loaded from disk belong to an attack that is over. */
    public static final String RAIDER_TAG = "relicbound.raider";

    private static final int FESTIVAL_TICKS = 12000;
    private static final int STAR_TICKS = 24000;
    private static final int STAR_SIZE = 2;
    private static final int LANDING_TRIES = 240;
    private static final int WAVES = 3;
    private static final int WAVE_PAUSE_TICKS = 100;
    private static final int RAID_TICKS = 20 * 60 * 7;
    private static final int GIVE_UP_TICKS = 600;
    private static final double RAIDER_DISTANCE = 34.0;
    private static final float RAIDER_STRENGTH_PER_LEVEL = 0.03F;
    private static final int[] FIREWORK_COLORS = {0xFF5A5A, 0xFFC24A, 0x8FE08A, 0x6FC8FF, 0xC78BFF};
    private static final ResourceKey<LootTable> STAR_LOOT =
        ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "village/fallen_star"));

    private final VillageEventType type;
    private final BlockPos place;
    private final long started;

    // The state of an attack. It starts over after a restart.
    private final List<UUID> raiders = new ArrayList<>();
    private int wave;
    private int waveSize;
    private int pause = WAVE_PAUSE_TICKS;
    private int deserted;
    private @Nullable ServerBossEvent bar;

    private VillageEvent(VillageEventType type, BlockPos place, long started) {
        this.type = type;
        this.place = place;
        this.started = started;
    }

    public VillageEventType type() {
        return this.type;
    }

    /** Where it happens. */
    public BlockPos place() {
        return this.place;
    }

    // --- Starting and ending ---------------------------------------------------------------------------------------

    static VillageEventType pick(ServerLevel level, Settlement village) {
        // Very small villages could not defend themselves.
        boolean attack = village.level() >= 2 && level.getDifficulty() != Difficulty.PEACEFUL;
        List<VillageEventType> bag = new ArrayList<>();
        for (VillageEventType type : VillageEventType.values()) {
            for (int copy = 0; copy < type.weight() && (attack || type != VillageEventType.RAID); copy++) {
                bag.add(type);
            }
        }
        return bag.get(level.getRandom().nextInt(bag.size()));
    }

    static @Nullable VillageEvent start(ServerLevel level, Settlement village, VillageEventType type) {
        BlockPos place = village.center();
        if (type == VillageEventType.RAID && level.getDifficulty() == Difficulty.PEACEFUL) {
            return null;
        }
        if (type == VillageEventType.FALLEN_STAR) {
            place = findLandingSpot(level, village);
            if (place == null) {
                return null;
            }
            place = land(level, place);
        }
        VillageEvent event = new VillageEvent(type, place, level.getGameTime());
        Component text = type == VillageEventType.FALLEN_STAR
            ? Component.translatable("gui.relicbound.village_event.fallen_star", village.name(), place.getX(), place.getZ())
            : Component.translatable("gui.relicbound.village_event." + type.getSerializedName(), village.name());
        village.playersIn(level).forEach(player -> player.sendSystemMessage(text.copy().withColor(type.color())));
        level.playSound(null, village.center(), type == VillageEventType.RAID ? ModSounds.VILLAGE_ALARM.get() : ModSounds.VILLAGE_GROWS.get(), SoundSource.NEUTRAL, 4.0F, 1.0F);
        return event;
    }

    /** Returns true once it is over. */
    boolean tick(ServerLevel level, Settlement village, List<ServerPlayer> players) {
        long age = level.getGameTime() - this.started;
        return switch (this.type) {
            case FESTIVAL -> this.celebrate(level, village, age);
            case FALLEN_STAR -> this.shine(level, age);
            case RAID -> this.attack(level, village, players, age);
        };
    }

    void stop(ServerLevel level, Settlement village) {
        this.raiders.forEach(id -> {
            if (level.getEntity(id) instanceof Mob mob) {
                DungeonMobs.puff(level, mob);
                mob.discard();
            }
        });
        this.raiders.clear();
        if (this.bar != null) {
            this.bar.removeAllPlayers();
        }
    }

    // --- Festival --------------------------------------------------------------------------------------------------

    private boolean celebrate(ServerLevel level, Settlement village, long age) {
        RandomSource random = level.getRandom();
        if (age % 70 == 0) {
            launchFirework(level, surface(level, village.center().offset(random.nextInt(25) - 12, 0, random.nextInt(25) - 12)));
        }
        if (age % 12 == 0) {
            level.sendParticles(ParticleTypes.NOTE, village.center().getX() + random.nextInt(9) - 4, village.center().getY() + 2.2, village.center().getZ() + random.nextInt(9) - 4,
                1, 0.3, 0.3, 0.3, 1.0);
        }
        return age > FESTIVAL_TICKS;
    }

    static void launchFirework(ServerLevel level, BlockPos pos) {
        RandomSource random = level.getRandom();
        ItemStack rocket = new ItemStack(Items.FIREWORK_ROCKET);
        FireworkExplosion.Shape shape = FireworkExplosion.Shape.values()[random.nextInt(FireworkExplosion.Shape.values().length)];
        // Creeper faces would look like bad news.
        shape = shape == FireworkExplosion.Shape.CREEPER ? FireworkExplosion.Shape.STAR : shape;
        rocket.set(DataComponents.FIREWORKS, new Fireworks(1, List.of(new FireworkExplosion(shape,
            IntList.of(FIREWORK_COLORS[random.nextInt(FIREWORK_COLORS.length)]), IntList.of(FIREWORK_COLORS[random.nextInt(FIREWORK_COLORS.length)]), random.nextBoolean(), true))));
        level.addFreshEntity(new FireworkRocketEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, rocket));
    }

    private static BlockPos surface(ServerLevel level, BlockPos pos) {
        return new BlockPos(pos.getX(), level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()), pos.getZ());
    }

    // --- Fallen star -----------------------------------------------------------------------------------------------

    private static @Nullable BlockPos findLandingSpot(ServerLevel level, Settlement village) {
        for (int attempt = 0; attempt < LANDING_TRIES; attempt++) {
            double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
            double distance = 45.0 + level.getRandom().nextDouble() * 60.0;
            BlockPos ground = BuildingSite.groundFor(level, village.center().getX() + (int) (Math.cos(angle) * distance), village.center().getZ() + (int) (Math.sin(angle) * distance),
                village.center().getY(), STAR_SIZE, STAR_SIZE, Rotation.NONE, attempt > LANDING_TRIES / 2);
            if (ground != null && level.isPositionEntityTicking(ground)) {
                return ground;
            }
        }
        return null;
    }

    /** Returns the block below the barrel. */
    private static BlockPos land(ServerLevel level, BlockPos ground) {
        RandomSource random = level.getRandom();
        BuildingSite.fellTrees(level, ground, STAR_SIZE + 1);
        for (int x = -STAR_SIZE; x <= STAR_SIZE; x++) {
            for (int z = -STAR_SIZE; z <= STAR_SIZE; z++) {
                if (x * x + z * z > 5) {
                    continue;
                }
                BlockPos pos = new BlockPos(ground.getX() + x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ground.getX() + x, ground.getZ() + z) - 1, ground.getZ() + z);
                Block block = switch (random.nextInt(4)) {
                    case 0 -> Blocks.CRYING_OBSIDIAN;
                    case 1 -> Blocks.MAGMA_BLOCK;
                    case 2 -> Blocks.AMETHYST_BLOCK;
                    default -> Blocks.BLACKSTONE;
                };
                level.setBlockAndUpdate(pos, block.defaultBlockState());
            }
        }
        BlockPos core = new BlockPos(ground.getX(), level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ground.getX(), ground.getZ()), ground.getZ());
        level.setBlockAndUpdate(core, Blocks.BARREL.defaultBlockState());
        RandomizableContainer.setBlockEntityLootTable(level, random, core, STAR_LOOT);
        level.playSound(null, core, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.AMBIENT, 6.0F, 0.6F);
        level.playSound(null, core, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.AMBIENT, 6.0F, 1.2F);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, true, true, core.getX() + 0.5, core.getY() + 1.0, core.getZ() + 0.5, 2, 0.5, 0.5, 0.5, 0.0);
        if (level.getDifficulty() != Difficulty.PEACEFUL) {
            for (int guard = 0; guard < 4; guard++) {
                DungeonMobs.spawn(level, ModEntities.WAILING_SHADE.get(), surface(level, core.offset(random.nextInt(9) - 4, 0, random.nextInt(9) - 4)), 1.0F, 1.0F, false);
            }
        }
        return core.below();
    }

    /** A column of light shows the way. */
    private boolean shine(ServerLevel level, long age) {
        if (age % 10 == 0 && level.isLoaded(this.place)) {
            for (int height = 2; height < 60; height += 3) {
                level.sendParticles(ParticleTypes.END_ROD, true, true, this.place.getX() + 0.5, this.place.getY() + height, this.place.getZ() + 0.5, 1, 0.1, 1.0, 0.1, 0.0);
            }
            if (!level.getBlockState(this.place.above()).is(Blocks.BARREL)) {
                return true;
            }
        }
        return age > STAR_TICKS;
    }

    // --- Attack ----------------------------------------------------------------------------------------------------

    private boolean attack(ServerLevel level, Settlement village, List<ServerPlayer> players, long age) {
        if (this.bar == null) {
            this.bar = new ServerBossEvent(Component.empty(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
        }
        List.copyOf(this.bar.getPlayers()).stream().filter(player -> !players.contains(player)).forEach(this.bar::removePlayer);
        players.forEach(this.bar::addPlayer);

        this.raiders.removeIf(id -> !(level.getEntity(id) instanceof LivingEntity raider) || !raider.isAlive());
        this.deserted = players.stream().anyMatch(LivingEntity::isAlive) ? 0 : this.deserted + 1;
        if (age > RAID_TICKS || this.deserted > GIVE_UP_TICKS || level.getDifficulty() == Difficulty.PEACEFUL) {
            this.lose(level, village, players);
            return true;
        }
        if (this.raiders.isEmpty()) {
            if (this.wave == WAVES) {
                this.win(level, village, players);
                return true;
            }
            if (--this.pause <= 0) {
                this.wave++;
                this.pause = WAVE_PAUSE_TICKS;
                this.spawnWave(level, village, players);
            }
        }
        this.bar.setName(this.wave == 0 ? Component.translatable("gui.relicbound.raid.coming", village.name())
            : Component.translatable("gui.relicbound.raid.wave", village.name(), this.wave, WAVES));
        this.bar.setProgress(this.waveSize == 0 || this.raiders.isEmpty() ? this.wave == 0 ? 1.0F : 0.0F : Math.min(1.0F, (float) this.raiders.size() / this.waveSize));
        if (age % 200 == 199) {
            // Shows where the last ones hide.
            this.raiders.forEach(id -> {
                if (this.raiders.size() <= 3 && level.getEntity(id) instanceof LivingEntity raider) {
                    raider.setGlowingTag(true);
                }
            });
        }
        return false;
    }

    private void spawnWave(ServerLevel level, Settlement village, List<ServerPlayer> players) {
        int count = 3 + this.wave + village.level() + 2 * (Math.max(1, players.size()) - 1);
        int strongest = players.stream().mapToInt(player -> Progression.get(player).threat()).max().orElse(1);
        float strength = 1.0F + RAIDER_STRENGTH_PER_LEVEL * strongest;
        double direction = level.getRandom().nextDouble() * Math.PI * 2.0;
        for (int index = 0; index < count; index++) {
            double angle = direction + (level.getRandom().nextDouble() - 0.5) * 0.9;
            double distance = RAIDER_DISTANCE + level.getRandom().nextInt(6);
            BlockPos pos = surface(level, village.center().offset((int) (Math.cos(angle) * distance), 0, (int) (Math.sin(angle) * distance)));
            if (!level.isPositionEntityTicking(pos)) {
                continue;
            }
            Mob raider = DungeonMobs.spawn(level, this.raiderType(level.getRandom(), village.level(), index), pos, strength, strength, false);
            if (raider != null) {
                raider.addTag(RAIDER_TAG);
                VillageNpc.makeEnemy(raider, village.center());
                // Otherwise zombies and skeletons would burn before they arrive.
                if (raider.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                    raider.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
                    raider.setDropChance(EquipmentSlot.HEAD, 0.0F);
                }
                this.raiders.add(raider.getUUID());
            }
        }
        this.waveSize = this.raiders.size();
        level.playSound(null, village.center(), ModSounds.VILLAGE_ALARM.get(), SoundSource.NEUTRAL, 4.0F, 1.0F);
    }

    private EntityType<? extends Mob> raiderType(RandomSource random, int villageLevel, int index) {
        if (this.wave == WAVES && index == 0 && villageLevel >= 4) {
            return ModEntities.FORGE_SENTINEL.get();
        }
        int roll = random.nextInt(10);
        if (roll < 5) {
            return villageLevel >= 3 && random.nextBoolean() ? ModEntities.CRYPTBOUND.get() : EntityType.ZOMBIE;
        }
        return roll < 8 ? EntityType.SKELETON : EntityType.SPIDER;
    }

    private void win(ServerLevel level, Settlement village, List<ServerPlayer> players) {
        this.stop(level, village);
        int villageLevel = village.level();
        for (ServerPlayer player : players) {
            if (player.isAlive()) {
                player.sendSystemMessage(Component.translatable("gui.relicbound.raid.won", village.name()).withStyle(ChatFormatting.GREEN));
                village.addReputation(player, 20);
                Progression.addXp(player, 120.0 + 30.0 * villageLevel);
                Progression.award(player, "progression/village_defender");
                player.getInventory().placeItemBackInInventory(new ItemStack(Items.EMERALD, 4 + 2 * villageLevel));
                player.getInventory().placeItemBackInInventory(new ItemStack(villageLevel >= 4 ? ModItems.RUNED_KEY.get() : ModItems.RUSTED_KEY.get()));
            }
        }
        village.addProsperity(level, 30 + 5 * villageLevel);
        launchFirework(level, surface(level, village.center()));
    }

    private void lose(ServerLevel level, Settlement village, List<ServerPlayer> players) {
        this.stop(level, village);
        players.forEach(player -> player.sendSystemMessage(Component.translatable("gui.relicbound.raid.lost", village.name()).withStyle(ChatFormatting.RED)));
        village.addProsperity(level, -25);
    }
}
