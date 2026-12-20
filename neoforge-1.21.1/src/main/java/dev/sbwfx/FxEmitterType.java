package dev.sbwfx;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class FxEmitterType extends ParticleType<FxEmitterOptions> {
    public FxEmitterType() {
        super(true);
    }

    @Override
    public MapCodec<FxEmitterOptions> codec() {
        return FxEmitterOptions.CODEC;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, FxEmitterOptions> streamCodec() {
        return FxEmitterOptions.STREAM_CODEC;
    }
}
