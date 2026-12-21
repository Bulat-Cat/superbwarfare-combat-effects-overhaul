package dev.sbwfx.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.texture.TextureManager;

/**
 * Типы отрисовки частиц аддона (Forge 1.20.1).
 *
 * SMOKE_NO_DEPTH_WRITE — ванильная полупрозрачная отрисовка частиц
 * (PARTICLE_SHEET_TRANSLUCENT: шейдер, атлас частиц, blend), но с depthMask(false):
 * частицы тестируются по глубине относительно мира (блоки их закрывают),
 * но сами глубину не пишут, поэтому не вырезают друг друга прозрачными краями.
 */
public final class FxRenderTypes {
    private FxRenderTypes() {}

    public static final ParticleRenderType SMOKE_NO_DEPTH_WRITE = new ParticleRenderType() {
        @Override
        public void begin(BufferBuilder builder, TextureManager textureManager) {
            // шейдер, текстура, blend, builder.begin(QUADS, PARTICLE)
            ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT.begin(builder, textureManager);
            // ...и отключаем запись в буфер глубины (в vanilla здесь depthMask(true))
            RenderSystem.depthMask(false);
        }

        @Override
        public void end(Tesselator tesselator) {
            // отрисовка накопленных квадов
            ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT.end(tesselator);
            // возвращаем запись глубины, чтобы не влиять на другие типы частиц
            RenderSystem.depthMask(true);
        }

        @Override
        public String toString() {
            return "sbwfx:smoke_no_depth_write";
        }
    };
}
