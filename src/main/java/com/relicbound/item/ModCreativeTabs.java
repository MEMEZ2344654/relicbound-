package com.relicbound.item;

import com.relicbound.Relicbound;
import com.relicbound.armor.ArmorSets;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** The mod's creative inventory tab. New items appear in it automatically. */
public final class ModCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Relicbound.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
        .title(Component.translatable("itemGroup.relicbound.main"))
        .withTabsBefore(CreativeModeTabs.COMBAT)
        .icon(() -> ModItems.RUNESTEEL_INGOT.get().getDefaultInstance())
        .displayItems((parameters, output) -> {
            ModItems.all().forEach(item -> output.accept(item.get()));
            ArmorSets.ALL.forEach(set -> output.accept(ArmorBoxItem.packNewSet(set, set.defaultMainColor(), set.defaultDesign())));
        })
        .build());

    private ModCreativeTabs() {
    }

    public static void register(BusGroup modBusGroup) {
        TABS.register(modBusGroup);
    }
}
