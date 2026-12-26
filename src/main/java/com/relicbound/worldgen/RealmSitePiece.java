package com.relicbound.worldgen;

import com.relicbound.Relicbound;
import com.relicbound.block.CursedMonolithBlock;
import com.relicbound.block.ModBlocks;
import com.relicbound.entity.ModEntities;
import com.relicbound.realm.Realm;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

import java.util.function.Supplier;

/** Builds an arena or a ruin in the style of its realm. Each chunk of it is built on its own, so all randomness depends on the position. */
public final class RealmSitePiece extends StructurePiece {
    static final int ARENA_RADIUS = 20;
    static final int RUIN_RADIUS = 6;

    private static final int ARENA_HEIGHT = 16;
    private static final int UNDERSIDE = 18;
    private static final int PILLARS = 8;
    private static final int PILLAR_DISTANCE = 16;

    /**
     * @param growth mixed into the floor. Nothing that trees grow on
     * @param guard  appears in ruins
     */
    private record Style(Supplier<? extends Block> stone, Supplier<? extends Block> bricks, Supplier<? extends Block> pillar, Supplier<? extends Block> light,
                         Supplier<? extends Block> growth, Supplier<? extends EntityType<?>> guard) {
        static Style of(Realm realm) {
            return switch (realm) {
                case GLOAMWILD -> new Style(ModBlocks.GLOAMSTONE, ModBlocks.GLOAMSTONE_BRICKS, ModBlocks.GLOAMCAP_STEM, ModBlocks.GLOAMCAP_BLOCK, ModBlocks.GLOAM_SOIL, ModEntities.SPORELING);
                case SKYREACH -> new Style(ModBlocks.SKYSTONE, ModBlocks.SKYSTONE_BRICKS, ModBlocks.SKYSTONE_BRICKS, () -> Blocks.SEA_LANTERN, () -> Blocks.CALCITE, ModEntities.STORMGUARD);
                case UMBRAL_EXPANSE -> new Style(ModBlocks.UMBRAL_ROCK, ModBlocks.UMBRAL_BRICKS, ModBlocks.UMBRAL_ROCK, ModBlocks.UMBRAL_CRYSTAL, () -> Blocks.CRYING_OBSIDIAN, ModEntities.UMBRAL_HUSK);
            };
        }
    }

    private final BlockPos middle;
    private final Realm realm;
    private final boolean arena;

    /** @param middle the ground in the middle */
    RealmSitePiece(BlockPos middle, Realm realm, boolean arena) {
        super(ModStructures.REALM_SITE_PIECE.get(), 0, box(middle, arena));
        this.middle = middle;
        this.realm = realm;
        this.arena = arena;
    }

    RealmSitePiece(CompoundTag tag) {
        super(ModStructures.REALM_SITE_PIECE.get(), tag);
        this.middle = tag.read("middle", BlockPos.CODEC).orElse(this.boundingBox.getCenter());
        this.realm = Realm.values()[Math.floorMod(tag.getIntOr("realm", 0), Realm.values().length)];
        this.arena = tag.getBooleanOr("arena", false);
    }

    private static BoundingBox box(BlockPos middle, boolean arena) {
        int radius = arena ? ARENA_RADIUS : RUIN_RADIUS;
        return new BoundingBox(middle.getX() - radius, middle.getY() - UNDERSIDE, middle.getZ() - radius, middle.getX() + radius, middle.getY() + ARENA_HEIGHT, middle.getZ() + radius);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.store("middle", BlockPos.CODEC, this.middle);
        tag.putInt("realm", this.realm.ordinal());
        tag.putBoolean("arena", this.arena);
    }

    /** One chunk of the site. */
    private record Site(WorldGenLevel level, BoundingBox chunk) {
        void set(BlockPos pos, BlockState state) {
            if (this.chunk.isInside(pos)) {
                this.level.setBlock(pos, state, Block.UPDATE_CLIENTS);
            }
        }

        void set(BlockPos pos, Supplier<? extends Block> block) {
            this.set(pos, block.get().defaultBlockState());
        }
    }

    private RandomSource randomAt(int x, int y, int z) {
        return RandomSource.create(HashCommon.mix(this.middle.offset(x, y, z).asLong()));
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox chunk, ChunkPos chunkPos, BlockPos pivot) {
        Site site = new Site(level, chunk);
        Style style = Style.of(this.realm);
        if (this.arena) {
            this.buildArenaFloor(site, style);
            this.buildPillars(site, style);
            site.set(this.middle.above(2), ModBlocks.CURSED_MONOLITH.get().defaultBlockState().setValue(CursedMonolithBlock.KIND, this.realm.ruler()));
            this.placeChest(site, random, new BlockPos(PILLAR_DISTANCE + 1, 1, 0), Direction.WEST, "arena");
            this.placeChest(site, random, new BlockPos(-PILLAR_DISTANCE - 1, 1, 0), Direction.EAST, "arena");
        } else {
            this.buildRuin(site, style);
            this.placeChest(site, random, new BlockPos(RUIN_RADIUS - 2, 1, 0), Direction.WEST, "ruin");
            this.placeSpawner(site, style, random);
        }
    }

    private void buildArenaFloor(Site site, Style style) {
        for (int x = -ARENA_RADIUS; x <= ARENA_RADIUS; x++) {
            for (int z = -ARENA_RADIUS; z <= ARENA_RADIUS; z++) {
                double distance = Math.sqrt(x * x + z * z);
                RandomSource random = this.randomAt(x, 0, z);
                if (distance > ARENA_RADIUS - random.nextFloat() * 1.5F) {
                    continue;
                }
                for (int up = 1; up <= ARENA_HEIGHT; up++) {
                    site.set(this.middle.offset(x, up, z), Blocks.AIR.defaultBlockState());
                }
                boolean inlay = Math.abs(distance - 9.0) < 0.55;
                boolean light = inlay && (x + 64) % 3 == 0 && (z + 64) % 3 == 0;
                boolean rim = distance > ARENA_RADIUS - 2.2;
                site.set(this.middle.offset(x, 0, z), light ? style.light : inlay || rim ? style.bricks : random.nextInt(5) == 0 ? style.growth : random.nextInt(3) == 0 ? style.stone : style.bricks);
                this.buildUnderside(site, style, x, z, distance);
                // A low wall with four openings keeps fighters from being pushed off.
                boolean entrance = Math.abs(x) < 3 || Math.abs(z) < 3;
                if (rim && !entrance) {
                    site.set(this.middle.offset(x, 1, z), style.bricks);
                    if (random.nextInt(3) > 0) {
                        site.set(this.middle.offset(x, 2, z), style.bricks);
                    }
                }
                if (distance < 2.6) {
                    site.set(this.middle.offset(x, 1, z), distance < 1.0 ? style.light : style.bricks);
                }
            }
        }
    }

    /** The rock below gets thinner toward the edge, so it looks right on a hill as well as in the air. */
    private void buildUnderside(Site site, Style style, int x, int z, double distance) {
        int depth = (int) (UNDERSIDE * Math.sqrt(1.0 - Mth.square(distance / (ARENA_RADIUS + 1.0))) - this.randomAt(x, 1, z).nextInt(3));
        for (int down = 1; down <= Math.clamp(depth, 1, UNDERSIDE); down++) {
            BlockPos pos = this.middle.offset(x, -down, z);
            if (site.chunk.isInside(pos) && !site.level.getBlockState(pos).isRedstoneConductor(site.level, pos)) {
                site.set(pos, style.stone);
            }
        }
    }

    private void buildPillars(Site site, Style style) {
        for (int pillar = 0; pillar < PILLARS; pillar++) {
            double angle = Math.PI * 2.0 * (pillar + 0.5) / PILLARS;
            int x = (int) Math.round(Math.cos(angle) * PILLAR_DISTANCE);
            int z = (int) Math.round(Math.sin(angle) * PILLAR_DISTANCE);
            RandomSource random = this.randomAt(x, 2, z);
            int height = 6 + random.nextInt(6);
            for (int up = 1; up <= height; up++) {
                // Umbral pillars lean inward, like fingers of a closing hand.
                double lean = this.realm == Realm.UMBRAL_EXPANSE ? Mth.square((double) up / 11.0) * 4.0 : 0.0;
                BlockPos pos = this.middle.offset((int) Math.round(x - Math.cos(angle) * lean), up, (int) Math.round(z - Math.sin(angle) * lean));
                boolean slim = this.realm == Realm.UMBRAL_EXPANSE && up > height - 3;
                for (int side = 0; side < (slim ? 1 : 4); side++) {
                    site.set(pos.offset(side % 2, 0, side / 2), up == height ? style.light : style.pillar);
                }
                if (this.realm == Realm.GLOAMWILD && up == height) {
                    for (int capX = -2; capX <= 3; capX++) {
                        for (int capZ = -2; capZ <= 3; capZ++) {
                            if (Mth.square(capX - 0.5) + Mth.square(capZ - 0.5) < 9.0) {
                                site.set(pos.offset(capX, 1, capZ), style.light);
                            }
                        }
                    }
                }
                if (this.realm == Realm.SKYREACH && (up == 1 || up == height - 1)) {
                    for (int side = 0; side < 16; side++) {
                        BlockPos collar = pos.offset(side % 4 - 1, 0, side / 4 - 1);
                        if (side % 4 != 0 && side % 4 != 3 || side / 4 != 0 && side / 4 != 3) {
                            site.set(collar, style.bricks);
                        }
                    }
                }
            }
        }
    }

    private void buildRuin(Site site, Style style) {
        for (int x = -RUIN_RADIUS; x <= RUIN_RADIUS; x++) {
            for (int z = -RUIN_RADIUS; z <= RUIN_RADIUS; z++) {
                RandomSource random = this.randomAt(x, 0, z);
                boolean corner = Math.abs(x) == RUIN_RADIUS && Math.abs(z) == RUIN_RADIUS;
                boolean wall = Math.abs(x) == RUIN_RADIUS || Math.abs(z) == RUIN_RADIUS;
                for (int up = 1; up <= 7; up++) {
                    site.set(this.middle.offset(x, up, z), Blocks.AIR.defaultBlockState());
                }
                for (int down = 0; down <= 5; down++) {
                    BlockPos pos = this.middle.offset(x, -down, z);
                    if (down == 0 || site.chunk.isInside(pos) && !site.level.getBlockState(pos).isRedstoneConductor(site.level, pos)) {
                        site.set(pos, down > 0 ? style.stone : random.nextInt(4) == 0 ? style.growth : style.bricks);
                    }
                }
                boolean door = Math.abs(z) < 2 && x == -RUIN_RADIUS;
                int height = corner ? 6 : wall && !door ? 1 + (int) (3.0 + 2.5 * Math.sin(x * 0.9 + z * 1.3)) - random.nextInt(2) : 0;
                for (int up = 1; up <= height; up++) {
                    boolean window = up == 2 && !corner && (x + z & 3) == 0;
                    if (!window) {
                        site.set(this.middle.offset(x, up, z), corner && up == height ? style.light : corner ? style.pillar : style.bricks);
                    }
                }
            }
        }
    }

    private void placeSpawner(Site site, Style style, RandomSource random) {
        BlockPos pos = this.middle.above();
        if (site.chunk.isInside(pos)) {
            site.set(pos, Blocks.SPAWNER.defaultBlockState());
            if (site.level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
                spawner.setEntityId(style.guard.get(), random);
            }
        }
    }

    private void placeChest(Site site, RandomSource random, BlockPos offset, Direction facing, String kind) {
        BlockPos pos = this.middle.offset(offset);
        if (site.chunk.isInside(pos)) {
            site.set(pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
            RandomizableContainer.setBlockEntityLootTable(site.level, random, pos, ResourceKey.create(Registries.LOOT_TABLE,
                Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "realm/" + this.realm.getSerializedName() + "_" + kind)));
        }
    }
}
