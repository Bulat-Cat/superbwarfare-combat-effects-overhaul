package dev.sbwfx;

import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleType;

public class FxEmitterType extends ParticleType<FxEmitterOptions> {
    @SuppressWarnings("deprecation")
    public FxEmitterType() {
        super(true, FxEmitterOptions.DESERIALIZER);
    }

    @Override
    public Codec<FxEmitterOptions> codec() {
        return FxEmitterOptions.CODEC;
    }
}
