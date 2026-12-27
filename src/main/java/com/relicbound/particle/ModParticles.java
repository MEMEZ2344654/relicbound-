package com.relicbound.particle;

import com.relicbound.Relicbound;
import com.relicbound.primordial.PrimordialElement;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Every particle added by the mod. Textures are listed in {@code assets/relicbound/particles}. */
public final class ModParticles {
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, Relicbound.MOD_ID);

    private static final Map<PrimordialElement, RegistryObject<SimpleParticleType>> MOTES = new EnumMap<>(PrimordialElement.class);

    static {
        for (PrimordialElement element : PrimordialElement.values()) {
            MOTES.put(element, PARTICLES.register(element.getSerializedName() + "_mote", () -> new SimpleParticleType(false)));
        }
    }

    private ModParticles() {
    }

    public static void register(BusGroup modBusGroup) {
        PARTICLES.register(modBusGroup);
    }

    /** A bit of an element: a splinter of stone, a flame, a drop, a breath of air, a spark, a shred of shadow or a glint. */
    public static SimpleParticleType of(PrimordialElement element) {
        return MOTES.get(element).get();
    }
}
