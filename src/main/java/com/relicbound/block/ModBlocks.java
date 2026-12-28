package com.relicbound.block;

import com.relicbound.Relicbound;
import com.relicbound.item.ModItems;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Function;
import com.relicbound.soul.ResurrectionShrineBlock;

/** Every block added by the mod. */
public final class ModBlocks {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Relicbound.MOD_ID);

    public static final RegistryObject<Block> RUNESTEEL_BLOCK = registerWithItem("runesteel_block", Block::new,
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_CYAN)
            .strength(5.0F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.METAL)
    );

    public static final RegistryObject<ArmorBenchBlock> ARMOR_BENCH = registerWithItem("armor_bench", ArmorBenchBlock::new,
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.DEEPSLATE)
            .strength(3.5F, 6.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.NETHERITE_BLOCK)
            .noOcclusion()
    );

    /** Built into dungeons, and craftable for players who like the look. */
    public static final RegistryObject<Block> CRYPT_BRICKS = registerWithItem("crypt_bricks", Block::new, bricks(MapColor.DEEPSLATE));
    public static final RegistryObject<CrumblingWallBlock> CRACKED_CRYPT_BRICKS = registerWithItem("cracked_crypt_bricks", CrumblingWallBlock::new, crackedBricks(MapColor.DEEPSLATE));
    public static final RegistryObject<Block> FOUNDRY_BRICKS = registerWithItem("foundry_bricks", Block::new, bricks(MapColor.TERRACOTTA_BROWN));
    public static final RegistryObject<CrumblingWallBlock> CRACKED_FOUNDRY_BRICKS = registerWithItem("cracked_foundry_bricks", CrumblingWallBlock::new, crackedBricks(MapColor.TERRACOTTA_BROWN));
    public static final RegistryObject<Block> SANCTUM_BRICKS = registerWithItem("sanctum_bricks", Block::new, bricks(MapColor.COLOR_PURPLE));
    public static final RegistryObject<CrumblingWallBlock> CRACKED_SANCTUM_BRICKS = registerWithItem("cracked_sanctum_bricks", CrumblingWallBlock::new, crackedBricks(MapColor.COLOR_PURPLE));

    public static final RegistryObject<DungeonGateBlock> DUNGEON_GATE = registerWithItem("dungeon_gate", DungeonGateBlock::new,
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.DEEPSLATE)
            .strength(5.0F, 1200.0F)
            .requiresCorrectToolForDrops()
            .sound(SoundType.DEEPSLATE_BRICKS)
            .lightLevel(state -> state.getValue(DungeonGateBlock.ACTIVE) ? 13 : 4)
            .noOcclusion()
    );

    /** Parts of dungeons. They can not be broken or moved, and only the creative inventory has them. */
    public static final RegistryObject<RuneBarrierBlock> RUNE_BARRIER = registerWithItem("rune_barrier", RuneBarrierBlock::new,
        unbreakable(MapColor.COLOR_CYAN).lightLevel(state -> 7).noOcclusion().sound(SoundType.AMETHYST));
    public static final RegistryObject<VaultDoorBlock> VAULT_DOOR = registerWithItem("vault_door", VaultDoorBlock::new,
        unbreakable(MapColor.GOLD).sound(SoundType.NETHERITE_BLOCK));
    public static final RegistryObject<RiftBlock> RIFT = registerWithItem("rift", RiftBlock::new,
        unbreakable(MapColor.COLOR_PURPLE).lightLevel(state -> 11).noCollision().noOcclusion().sound(SoundType.GLASS));
    public static final RegistryObject<SpoilsChestBlock> SPOILS_CHEST = registerWithItem("spoils_chest", SpoilsChestBlock::new,
        unbreakable(MapColor.GOLD).lightLevel(state -> 10).noOcclusion().sound(SoundType.NETHERITE_BLOCK));
    public static final RegistryObject<RuneTileBlock> RUNE_TILE = registerWithItem("rune_tile", RuneTileBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(2.0F, 6.0F).sound(SoundType.DEEPSLATE_TILES)
            .lightLevel(state -> state.getValue(RuneTileBlock.LIT) ? 12 : 0));
    public static final RegistryObject<GlyphStoneBlock> GLYPH_STONE = registerWithItem("glyph_stone", GlyphStoneBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(2.0F, 6.0F).sound(SoundType.DEEPSLATE_TILES).lightLevel(state -> 6));
    public static final RegistryObject<SpikeTrapBlock> SPIKE_TRAP = registerWithItem("spike_trap", SpikeTrapBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.METAL).noOcclusion());
    public static final RegistryObject<FlameVentBlock> FLAME_VENT = registerWithItem("flame_vent", FlameVentBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.METAL)
            .lightLevel(state -> state.getValue(FlameVentBlock.LIT) ? 14 : 3));
    public static final RegistryObject<DartLauncherBlock> DART_LAUNCHER = registerWithItem("dart_launcher", DartLauncherBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0F, 6.0F).sound(SoundType.STONE));

    public static final RegistryObject<CursedAltarBlock> CURSED_ALTAR = registerWithItem("cursed_altar", CursedAltarBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(5.0F, 1200.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE_BRICKS)
            .lightLevel(state -> 7).noOcclusion());
    public static final RegistryObject<CursedMonolithBlock> CURSED_MONOLITH = registerWithItem("cursed_monolith", CursedMonolithBlock::new,
        unbreakable(MapColor.COLOR_BLACK).lightLevel(state -> state.getValue(CursedMonolithBlock.STATE) == CursedMonolithBlock.State.SPENT ? 2 : 10)
            .noOcclusion().sound(SoundType.DEEPSLATE_BRICKS));

    public static final RegistryObject<ResurrectionShrineBlock> RESURRECTION_SHRINE = registerWithItem("resurrection_shrine", ResurrectionShrineBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(5.0F, 1200.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE_BRICKS)
            .lightLevel(state -> 4 + 2 * state.getValue(ResurrectionShrineBlock.CHARGES)).noOcclusion());

    /** Stand in the hidden places of the elements. */
    public static final RegistryObject<ElementalAltarBlock> ELEMENTAL_ALTAR = registerWithItem("elemental_altar", ElementalAltarBlock::new,
        unbreakable(MapColor.DEEPSLATE).lightLevel(state -> 11).noOcclusion().sound(SoundType.LODESTONE));
    public static final RegistryObject<ResonantStoneBlock> RESONANT_STONE = registerWithItem("resonant_stone", ResonantStoneBlock::new,
        unbreakable(MapColor.DEEPSLATE).lightLevel(state -> state.getValue(ResonantStoneBlock.LIT) ? 14 : 4).sound(SoundType.DEEPSLATE_TILES));

    // The realms. Everything here can be mined, and most of it is good for building.
    public static final RegistryObject<Block> RIFT_STONE = registerWithItem("rift_stone", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(8.0F, 1200.0F).requiresCorrectToolForDrops().sound(SoundType.LODESTONE).lightLevel(state -> 3));
    public static final RegistryObject<RiftPortalBlock> RIFT_PORTAL = register("rift_portal", RiftPortalBlock::new,
        unbreakable(MapColor.COLOR_PURPLE).strength(-1.0F).lightLevel(state -> 12).noCollision().noOcclusion().sound(SoundType.GLASS));

    public static final RegistryObject<Block> GLOAMSTONE = registerWithItem("gloamstone", Block::new, realmStone(MapColor.WARPED_WART_BLOCK));
    public static final RegistryObject<Block> GLOAM_SOIL = registerWithItem("gloam_soil", Block::new, soil(MapColor.TERRACOTTA_CYAN));
    public static final RegistryObject<Block> GLOAM_TURF = registerWithItem("gloam_turf", Block::new, soil(MapColor.WARPED_NYLIUM).sound(SoundType.NYLIUM));
    public static final RegistryObject<Block> GLOAMSTONE_BRICKS = registerWithItem("gloamstone_bricks", Block::new, bricks(MapColor.WARPED_WART_BLOCK));
    public static final RegistryObject<Block> VERDITE_ORE = registerWithItem("verdite_ore", properties -> new DropExperienceBlock(UniformInt.of(3, 6), properties),
        realmOre(MapColor.WARPED_WART_BLOCK));
    public static final RegistryObject<RotatedPillarBlock> GLOAMCAP_STEM = registerWithItem("gloamcap_stem", RotatedPillarBlock::new, wood(MapColor.COLOR_LIGHT_BLUE));
    public static final RegistryObject<Block> GLOAMCAP_BLOCK = registerWithItem("gloamcap_block", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.6F).sound(SoundType.SHROOMLIGHT).lightLevel(state -> 11));
    public static final RegistryObject<Block> GLOAMCAP_PLANKS = registerWithItem("gloamcap_planks", Block::new, wood(MapColor.COLOR_LIGHT_BLUE));
    public static final RegistryObject<RealmPlantBlock> GLOAM_FERN = registerWithItem("gloam_fern", RealmPlantBlock::new, plant(MapColor.WARPED_NYLIUM, 0).replaceable());
    public static final RegistryObject<RealmPlantBlock> GLIMMERBLOOM = registerWithItem("glimmerbloom", RealmPlantBlock::new, plant(MapColor.COLOR_CYAN, 9));

    public static final RegistryObject<Block> SKYSTONE = registerWithItem("skystone", Block::new, realmStone(MapColor.QUARTZ));
    public static final RegistryObject<Block> SKY_TURF = registerWithItem("sky_turf", Block::new, soil(MapColor.COLOR_LIGHT_BLUE).sound(SoundType.GRASS));
    public static final RegistryObject<Block> SKYSTONE_BRICKS = registerWithItem("skystone_bricks", Block::new, bricks(MapColor.QUARTZ));
    public static final RegistryObject<Block> ZEPHYRITE_ORE = registerWithItem("zephyrite_ore", properties -> new DropExperienceBlock(UniformInt.of(4, 8), properties),
        realmOre(MapColor.QUARTZ));
    public static final RegistryObject<RotatedPillarBlock> WINDWOOD_LOG = registerWithItem("windwood_log", RotatedPillarBlock::new, wood(MapColor.QUARTZ));
    public static final RegistryObject<TintedParticleLeavesBlock> WINDWOOD_LEAVES = registerWithItem("windwood_leaves",
        properties -> new TintedParticleLeavesBlock(0.02F, properties),
        BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(0.2F).randomTicks().sound(SoundType.AZALEA_LEAVES).noOcclusion().ignitedByLava()
            .isValidSpawn((state, level, pos, type) -> false).isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)
            .pushReaction(PushReaction.DESTROY).isRedstoneConductor((state, level, pos) -> false));
    public static final RegistryObject<Block> WINDWOOD_PLANKS = registerWithItem("windwood_planks", Block::new, wood(MapColor.QUARTZ));
    public static final RegistryObject<CloudBlock> CLOUD = registerWithItem("cloud", CloudBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.2F).sound(SoundType.WOOL).noOcclusion()
            .isValidSpawn((state, level, pos, type) -> false).isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false));
    public static final RegistryObject<RealmPlantBlock> SKY_GRASS = registerWithItem("sky_grass", RealmPlantBlock::new, plant(MapColor.COLOR_LIGHT_BLUE, 0).replaceable());
    public static final RegistryObject<RealmPlantBlock> SKYBELL = registerWithItem("skybell", RealmPlantBlock::new, plant(MapColor.COLOR_LIGHT_BLUE, 7));

    public static final RegistryObject<Block> UMBRAL_ROCK = registerWithItem("umbral_rock", Block::new, realmStone(MapColor.COLOR_BLACK));
    public static final RegistryObject<Block> UMBRAL_CRUST = registerWithItem("umbral_crust", Block::new, realmStone(MapColor.COLOR_PURPLE).sound(SoundType.SCULK));
    public static final RegistryObject<Block> UMBRAL_BRICKS = registerWithItem("umbral_bricks", Block::new, bricks(MapColor.COLOR_BLACK));
    public static final RegistryObject<Block> UMBRITE_ORE = registerWithItem("umbrite_ore", properties -> new DropExperienceBlock(UniformInt.of(5, 10), properties),
        realmOre(MapColor.COLOR_BLACK).strength(6.0F, 9.0F));
    public static final RegistryObject<Block> UMBRAL_CRYSTAL = registerWithItem("umbral_crystal", Block::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).strength(1.5F).requiresCorrectToolForDrops().sound(SoundType.AMETHYST).lightLevel(state -> 12));
    public static final RegistryObject<RealmPlantBlock> VOID_BRAMBLE = registerWithItem("void_bramble", RealmPlantBlock::new, plant(MapColor.COLOR_PURPLE, 5));

    private ModBlocks() {
    }

    public static void register(BusGroup modBusGroup) {
        BLOCKS.register(modBusGroup);
    }

    public static int count() {
        return BLOCKS.getEntries().size();
    }

    private static BlockBehaviour.Properties bricks(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(2.5F, 8.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE_BRICKS);
    }

    private static BlockBehaviour.Properties realmStone(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(1.8F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE);
    }

    private static BlockBehaviour.Properties realmOre(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(4.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE).lightLevel(state -> 5);
    }

    private static BlockBehaviour.Properties soil(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(0.6F).sound(SoundType.ROOTED_DIRT);
    }

    private static BlockBehaviour.Properties wood(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(2.0F, 3.0F).sound(SoundType.NETHER_WOOD);
    }

    private static BlockBehaviour.Properties plant(MapColor color, int light) {
        return BlockBehaviour.Properties.of().mapColor(color).noCollision().instabreak().sound(SoundType.GRASS).lightLevel(state -> light)
            .offsetType(BlockBehaviour.OffsetType.XZ).ignitedByLava().pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties crackedBricks(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(0.8F, 1.0F).sound(SoundType.DEEPSLATE_BRICKS);
    }

    private static BlockBehaviour.Properties unbreakable(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(-1.0F, 3600000.0F).noLootTable().pushReaction(PushReaction.BLOCK)
            .isValidSpawn((state, level, pos, type) -> false);
    }

    /** Registers a block and the item used to place it, both under the same name. */
    private static <B extends Block> RegistryObject<B> registerWithItem(
        String name, Function<BlockBehaviour.Properties, B> factory, BlockBehaviour.Properties properties
    ) {
        RegistryObject<B> block = register(name, factory, properties);
        ModItems.registerBlockItem(name, block);
        return block;
    }

    private static <B extends Block> RegistryObject<B> register(String name, Function<BlockBehaviour.Properties, B> factory, BlockBehaviour.Properties properties) {
        return BLOCKS.register(name, () -> factory.apply(properties.setId(BLOCKS.key(name))));
    }
}
