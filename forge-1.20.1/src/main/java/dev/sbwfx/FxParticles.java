package dev.sbwfx;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class FxParticles {
    private FxParticles() {}

    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, SbwFx.MODID);

    /** Невидимая частица-эмиттер (сервер -> клиент). */
    public static final RegistryObject<FxEmitterType> EMITTER = PARTICLES.register("emitter", FxEmitterType::new);
    /** Клуб пыли/дыма; создаётся только клиентом напрямую, но тип нужен для загрузки спрайтов. */
    public static final RegistryObject<SimpleParticleType> DUST = PARTICLES.register("dust", () -> new SimpleParticleType(true));
}
