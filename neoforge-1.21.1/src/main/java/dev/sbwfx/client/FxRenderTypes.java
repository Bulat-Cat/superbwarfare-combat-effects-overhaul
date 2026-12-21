package dev.sbwfx.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.texture.TextureManager;

/**
 * Типы отрисовки частиц аддона (NeoForge 1.21.1).
 *
 * SMOKE_NO_DEPTH_WRITE — ванильная полупрозрачная отрисовка частиц
 * (PARTICLE_SHEET_TRANSLUCENT: шейдер, атлас частиц, blend), но с depthMask(false):
 * частицы тестируются по глубине относительно мира (блоки их закрывают),
 * но сами глубину не пишут, поэтому не вырезают друг друга прозрачными краями.
 *
 * В 1.21.1 у ParticleRenderType нет end(): ParticleEngine сам рисует буфер,
 * а в конце render() вызывает RenderSystem.depthMask(true).
 */
public final class FxRenderTypes {
    private FxRenderTypes() {}

    public static final ParticleRenderType SMOKE_NO_DEPTH_WRITE = new ParticleRenderType() {
        @Override
        public BufferBuilder begin(Tesselator tesselator, TextureManager textureManager) {
            // шейдер, текстура, blend и tesselator.begin(QUADS, PARTICLE)
            BufferBuilder builder = ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT.begin(tesselator, textureManager);
            // не пишем в буфер глубины (в vanilla здесь depthMask(true))
            RenderSystem.depthMask(false);
            return builder;
        }

        @Override
        public String toString() {
            return "sbwfx:smoke_no_depth_write";
        }
    };
}
