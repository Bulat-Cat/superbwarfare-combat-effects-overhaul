package dev.sbwfx.client;

import dev.sbwfx.common.FxSettings;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Звуковой слой без дополнительных .ogg: используются звуки материалов самих блоков.
 * <ul>
 *   <li>rubble — осыпающиеся обломки спустя доли секунды после попадания/взрыва,
 *       звук зависит от материала (камень, гравий, песок, дерево…);</li>
 *   <li>rumble — низкочастотный «гул» крупных взрывов с задержкой по расстоянию.</li>
 * </ul>
 * Дополняет, а не заменяет звуки SuperbWarfare.
 */
public final class FxSound {
    private FxSound() {}

    public static void rubble(ClientLevel level, double x, double y, double z, BlockState st, float intensity) {
        if (!FxSettings.soundRework || st.isAir()) return;
        float q = FxBudget.quality(x, y, z);
        if (q <= 0f) return;
        SoundEvent ev = st.getSoundType().getBreakSound();
        int n = (int) Math.max(2, Math.min(7, 2 + intensity * 2.2f));
        float vol = (float) FxSettings.soundVolume * Math.min(1f, 0.22f + 0.2f * intensity);
        for (int i = 0; i < n; i++) {
            final float v = vol * (1f - i * 0.1f);
            final float pitch = Fx.r(0.55f, 0.85f);
            final double ox = Fx.r(-1.5f, 1.5f), oz = Fx.r(-1.5f, 1.5f);
            FxScheduler.schedule(5 + i * 4 + (int) Fx.r(0, 8), () ->
                    level.playLocalSound(x + ox, y, z + oz, ev, SoundSource.BLOCKS, v, pitch, false));
        }
    }

    public static void rumble(ClientLevel level, double x, double y, double z, float intensity) {
        if (!FxSettings.soundRework || intensity < 0.9f) return;
        SoundEvent ev = Blocks.STONE.defaultBlockState().getSoundType().getBreakSound();
        float vol = (float) FxSettings.soundVolume * Math.min(2f, 0.5f * intensity);
        level.playLocalSound(x, y, z, ev, SoundSource.BLOCKS, vol, 0.35f + Fx.r(0f, 0.1f), true);
        FxScheduler.schedule(6, () ->
                level.playLocalSound(x, y, z, ev, SoundSource.BLOCKS, vol * 0.6f, 0.5f, true));
    }
}
