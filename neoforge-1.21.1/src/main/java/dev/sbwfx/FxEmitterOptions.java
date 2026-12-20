package dev.sbwfx;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * «Частица-эмиттер»: невидимая частица, которая на клиенте не создаётся вообще,
 * а лишь запускает локальную генерацию эффектов. Передаётся штатным пакетом
 * ClientboundLevelParticlesPacket — свой сетевой канал не нужен.
 */
public record FxEmitterOptions(int kind, float scale, float nx, float ny, float nz, int stateId)
        implements ParticleOptions {

    public static final MapCodec<FxEmitterOptions> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            com.mojang.serialization.Codec.INT.fieldOf("kind").forGetter(FxEmitterOptions::kind),
            com.mojang.serialization.Codec.FLOAT.fieldOf("scale").forGetter(FxEmitterOptions::scale),
            com.mojang.serialization.Codec.FLOAT.fieldOf("nx").forGetter(FxEmitterOptions::nx),
            com.mojang.serialization.Codec.FLOAT.fieldOf("ny").forGetter(FxEmitterOptions::ny),
            com.mojang.serialization.Codec.FLOAT.fieldOf("nz").forGetter(FxEmitterOptions::nz),
            com.mojang.serialization.Codec.INT.fieldOf("state").forGetter(FxEmitterOptions::stateId)
    ).apply(i, FxEmitterOptions::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FxEmitterOptions> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, FxEmitterOptions::kind,
            ByteBufCodecs.FLOAT, FxEmitterOptions::scale,
            ByteBufCodecs.FLOAT, FxEmitterOptions::nx,
            ByteBufCodecs.FLOAT, FxEmitterOptions::ny,
            ByteBufCodecs.FLOAT, FxEmitterOptions::nz,
            ByteBufCodecs.VAR_INT, FxEmitterOptions::stateId,
            FxEmitterOptions::new);

    @Override
    public ParticleType<?> getType() {
        return FxParticles.EMITTER.get();
    }
}
