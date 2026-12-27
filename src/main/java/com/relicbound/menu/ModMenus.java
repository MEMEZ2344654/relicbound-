package com.relicbound.menu;

import com.relicbound.Relicbound;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Every menu added by the mod. The matching screens are registered on the client. */
public final class ModMenus {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, Relicbound.MOD_ID);

    public static final RegistryObject<MenuType<ArmorBenchMenu>> ARMOR_BENCH = MENUS.register("armor_bench",
        () -> new MenuType<>(ArmorBenchMenu::new, FeatureFlags.VANILLA_SET));

    public static final RegistryObject<MenuType<ArtifactMenu>> ARTIFACTS = MENUS.register("artifacts",
        () -> new MenuType<>(ArtifactMenu::new, FeatureFlags.VANILLA_SET));
    public static final RegistryObject<MenuType<CursedAltarMenu>> CURSED_ALTAR = MENUS.register("cursed_altar",
        () -> new MenuType<>(CursedAltarMenu::new, FeatureFlags.VANILLA_SET));

    private ModMenus() {
    }

    public static void register(BusGroup modBusGroup) {
        MENUS.register(modBusGroup);
    }
}
