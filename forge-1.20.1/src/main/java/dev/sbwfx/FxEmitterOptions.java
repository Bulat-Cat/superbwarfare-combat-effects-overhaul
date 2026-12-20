package dev.sbwfx;

import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

/**
 * «Частица-эмиттер»: невидимая частица, которая на клиенте не создаётся вообще,
 * а лишь запускает локальную генерацию эффектов. Передаётся штатным пакетом
 * ClientboundLevelParticlesPacket — свой сетевой канал не нужен.
 */
public record FxEmitterOptions(int kind, float scale, float nx, float ny, float nz, int stateId)
        implements ParticleOptions {

    public static final Codec<FxEmitterOptions> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("kind").forGetter(FxEmitterOptions::kind),
            Codec.FLOAT.fieldOf("scale").forGetter(FxEmitterOptions::scale),
            Codec.FLOAT.fieldOf("nx").forGetter(FxEmitterOptions::nx),
            Codec.FLOAT.fieldOf("ny").forGetter(FxEmitterOptions::ny),
            Codec.FLOAT.fieldOf("nz").forGetter(FxEmitterOptions::nz),
            Codec.INT.fieldOf("state").forGetter(FxEmitterOptions::stateId)
    ).apply(i, FxEmitterOptions::new));

    @SuppressWarnings("deprecation")
    public static final ParticleOptions.Deserializer<FxEmitterOptions> DESERIALIZER = new ParticleOptions.Deserializer<>() {
        @Override
        public FxEmitterOptions fromCommand(ParticleType<FxEmitterOptions> type, StringReader reader) {
            return new FxEmitterOptions(0, 1f, 0f, 1f, 0f, 0);
        }

        @Override
        public FxEmitterOptions fromNetwork(ParticleType<FxEmitterOptions> type, FriendlyByteBuf buf) {
            return new FxEmitterOptions(buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
                    buf.readFloat(), buf.readVarInt());
        }
    };

    @Override
    public ParticleType<?> getType() {
        return FxParticles.EMITTER.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        buf.writeVarInt(kind);
        buf.writeFloat(scale);
        buf.writeFloat(nx);
        buf.writeFloat(ny);
        buf.writeFloat(nz);
        buf.writeVarInt(stateId);
    }

    @Override
    public String writeToString() {
        return SbwFx.MODID + ":emitter";
    }
}
