package net.weirdninja9.neo_prism.init;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.weirdninja9.neo_prism.NeoPrism;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES;
    public static final RegistryObject<SimpleParticleType> FLAME;
    public static final RegistryObject<SimpleParticleType> SOUL_FLAME;

    static {
        PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, NeoPrism.MOD_ID);
        FLAME = PARTICLES.register("flame", () -> new SimpleParticleType(true));
        SOUL_FLAME = PARTICLES.register("soul_flame", () -> new SimpleParticleType(true));
    }

    public static void register(IEventBus eventBus) {
        PARTICLES.register(eventBus);
    }
}