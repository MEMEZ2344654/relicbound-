package com.relicbound.sound;

import com.relicbound.Relicbound;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Every sound added by the mod. Files and subtitles are listed in {@code assets/relicbound/sounds.json}. */
public final class ModSounds {
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Relicbound.MOD_ID);

    public static final RegistryObject<SoundEvent> ARMOR_BENCH_FORGE = register("armor_bench_forge");
    public static final RegistryObject<SoundEvent> ARMOR_BENCH_UPGRADE = register("armor_bench_upgrade");
    public static final RegistryObject<SoundEvent> ARMOR_BOX_OPEN = register("armor_box_open");
    public static final RegistryObject<SoundEvent> ARMOR_BOX_CLOSE = register("armor_box_close");
    public static final RegistryObject<SoundEvent> PRECIOUS_DROP = register("precious_drop");
    public static final RegistryObject<SoundEvent> LEVEL_UP = register("level_up");
    public static final RegistryObject<SoundEvent> SKILL_LEARNED = register("skill_learned");

    private ModSounds() {
    }

    public static void register(BusGroup modBusGroup) {
        SOUNDS.register(modBusGroup);
    }

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, name)));
    }
}
