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

    public static final RegistryObject<SoundEvent> GATE_OPEN = register("gate_open");
    public static final RegistryObject<SoundEvent> SEAL_BROKEN = register("seal_broken");
    public static final RegistryObject<SoundEvent> VAULT_OPEN = register("vault_open");
    public static final RegistryObject<SoundEvent> DUNGEON_WON = register("dungeon_won");
    public static final RegistryObject<SoundEvent> SPOILS_CLAIMED = register("spoils_claimed");
    public static final RegistryObject<SoundEvent> GRAVELORD_ROAR = register("gravelord_roar");
    public static final RegistryObject<SoundEvent> COLOSSUS_ROAR = register("colossus_roar");
    public static final RegistryObject<SoundEvent> ARCHMAGE_ROAR = register("archmage_roar");

    public static final RegistryObject<SoundEvent> ARTIFACT_WHISPER = register("artifact_whisper");
    public static final RegistryObject<SoundEvent> ALTAR_RITUAL = register("altar_ritual");
    public static final RegistryObject<SoundEvent> MONOLITH_AWAKEN = register("monolith_awaken");
    public static final RegistryObject<SoundEvent> TYRANT_ROAR = register("tyrant_roar");
    public static final RegistryObject<SoundEvent> WATCHER_ROAR = register("watcher_roar");

    public static final RegistryObject<SoundEvent> QUEST_ACCEPTED = register("quest_accepted");
    public static final RegistryObject<SoundEvent> QUEST_FINISHED = register("quest_finished");
    public static final RegistryObject<SoundEvent> VILLAGE_GROWS = register("village_grows");
    public static final RegistryObject<SoundEvent> VILLAGE_ALARM = register("village_alarm");

    public static final RegistryObject<SoundEvent> RIFT_OPEN = register("rift_open");
    public static final RegistryObject<SoundEvent> RIFT_TRAVEL = register("rift_travel");
    public static final RegistryObject<SoundEvent> ROOTFATHER_ROAR = register("rootfather_roar");
    public static final RegistryObject<SoundEvent> HERALD_ROAR = register("herald_roar");
    public static final RegistryObject<SoundEvent> UNMADE_ROAR = register("unmade_roar");
    public static final RegistryObject<SoundEvent> ECHO_AWAKEN = register("echo_awaken");

    public static final RegistryObject<SoundEvent> RACE_CHOSEN = register("race_chosen");
    public static final RegistryObject<SoundEvent> RACE_EVOLVED = register("race_evolved");

    private ModSounds() {
    }

    public static void register(BusGroup modBusGroup) {
        SOUNDS.register(modBusGroup);
    }

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, name)));
    }
}
