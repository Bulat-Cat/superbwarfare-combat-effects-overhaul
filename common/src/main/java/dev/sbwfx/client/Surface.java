package dev.sbwfx.client;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Классификация материала: цвет пыли, плотность и «охват».
 * Песок/гравий/земля поднимают пыль значительно гуще и на большей площади (п.3).
 */
public final class Surface {
    public final int color;
    /** множитель количества частиц */
    public final float density;
    /** множитель радиуса/размера облаков */
    public final float spread;
    /** множитель непрозрачности */
    public final float opacity;

    private Surface(int color, float density, float spread, float opacity) {
        this.color = color;
        this.density = density;
        this.spread = spread;
        this.opacity = opacity;
    }

    private static final Surface SAND = new Surface(0xDBC98F, 2.0f, 1.6f, 0.62f);
    private static final Surface RED_SAND = new Surface(0xBE6B3F, 2.0f, 1.6f, 0.62f);
    private static final Surface DIRT = new Surface(0x8A6D4B, 1.7f, 1.4f, 0.58f);
    private static final Surface GRAVEL = new Surface(0x9B9893, 1.6f, 1.3f, 0.55f);
    private static final Surface SNOW = new Surface(0xF0F4F7, 1.4f, 1.2f, 0.55f);
    private static final Surface WOOD = new Surface(0x9C7B4E, 0.8f, 0.8f, 0.45f);

    public static Surface of(BlockState st, BlockGetter level, BlockPos pos) {
        if (st.is(Blocks.RED_SAND) || st.is(Blocks.RED_SANDSTONE)) return RED_SAND;
        if (st.is(BlockTags.SAND)) return SAND;
        if (st.is(Blocks.GRAVEL)) return GRAVEL;
        if (st.is(BlockTags.DIRT) || st.is(Blocks.CLAY) || st.is(Blocks.FARMLAND) || st.is(Blocks.DIRT_PATH)) return DIRT;
        if (st.is(BlockTags.SNOW)) return SNOW;
        if (st.is(BlockTags.PLANKS) || st.is(BlockTags.LOGS)) return WOOD;
        int rgb = 0;
        try {
            rgb = st.getMapColor(level, pos).col;
        } catch (Throwable ignored) {
        }
        if (rgb == 0) rgb = 0xA8A8A6;
        // стена/камень: светло-серая пыль с лёгким оттенком материала
        int c = mix(0xA8A8A6, rgb, 0.35f);
        return new Surface(c, 1.0f, 1.0f, 0.52f);
    }

    public static int mix(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (r << 16) | (g << 8) | bl;
    }
}
