package com.relicbound.realm.feature;

import com.relicbound.Relicbound;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;

/** Things that grow in the realms. Where and how often is set in data files under {@code worldgen}. */
public final class ModFeatures {
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, Relicbound.MOD_ID);

    static {
        FEATURES.register("gloamcap", GloamcapFeature::new);
        FEATURES.register("cloud", CloudFeature::new);
        FEATURES.register("umbral_crystal", CrystalFeature::new);
    }

    private ModFeatures() {
    }

    public static void register(BusGroup modBusGroup) {
        FEATURES.register(modBusGroup);
    }
}
