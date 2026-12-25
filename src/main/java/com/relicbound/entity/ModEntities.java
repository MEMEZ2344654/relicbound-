package com.relicbound.entity;

import com.relicbound.Relicbound;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Every entity added by the mod. */
public final class ModEntities {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Relicbound.MOD_ID);

    public static final RegistryObject<EntityType<ArmorDisplay>> ARMOR_DISPLAY = ENTITIES.register("armor_display",
        () -> EntityType.Builder.<ArmorDisplay>of(ArmorDisplay::new, MobCategory.MISC)
            .noLootTable()
            .sized(0.5F, 1.975F)
            .eyeHeight(1.7775F)
            .clientTrackingRange(10)
            .build(ENTITIES.key("armor_display")));

    private ModEntities() {
    }

    public static void register(BusGroup modBusGroup) {
        ENTITIES.register(modBusGroup);
        EntityAttributeCreationEvent.BUS.addListener(event -> event.put(ARMOR_DISPLAY.get(), ArmorStand.createAttributes().build()));
    }
}
