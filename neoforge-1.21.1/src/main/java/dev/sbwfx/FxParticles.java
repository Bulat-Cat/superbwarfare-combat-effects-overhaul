package dev.sbwfx;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FxParticles {
    private FxParticles() {}

    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, SbwFx.MODID);

    /** Невидимая частица-эмиттер (сервер -> клиент). */
    public static final DeferredHolder<ParticleType<?>, FxEmitterType> EMITTER =
            PARTICLES.register("emitter", FxEmitterType::new);
    /** Клуб пыли/дыма; создаётся только клиентом напрямую, но тип нужен для загрузки спрайтов. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> DUST =
            PARTICLES.register("dust", () -> new SimpleParticleType(true));
}
