package com.relicbound.block;

import com.relicbound.Relicbound;
import com.relicbound.item.ModItems;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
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

    private ModBlocks() {
    }

    public static void register(BusGroup modBusGroup) {
        BLOCKS.register(modBusGroup);
    }

    public static int count() {
        return BLOCKS.getEntries().size();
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
