package com.relicbound.block;

import com.relicbound.Relicbound;
import com.relicbound.item.ModItems;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Function;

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
        RegistryObject<B> block = BLOCKS.register(name, () -> factory.apply(properties.setId(BLOCKS.key(name))));
        ModItems.registerBlockItem(name, block);
        return block;
    }
}
