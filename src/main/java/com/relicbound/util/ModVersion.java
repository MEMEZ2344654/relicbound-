package com.relicbound.util;

import com.relicbound.Relicbound;
import net.minecraftforge.fml.ModList;

/** Reads the version of the running mod, so it is only ever written down in gradle.properties. */
public final class ModVersion {
    private ModVersion() {
    }

    public static String get() {
        return ModList.get().getModContainerById(Relicbound.MOD_ID)
            .map(container -> container.getModInfo().getVersion().toString())
            .orElse("unknown");
    }
}
