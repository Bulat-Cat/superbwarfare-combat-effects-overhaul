package dev.sbwfx.client;

import dev.sbwfx.common.FxSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

/** Низкоуровневые функции создания частиц аддона. */
public final class Fx {
    private Fx() {}

    /**
     * Клуб пыли/дыма.
     *
     * @param size       диаметр в блоках
     * @param rgb        единый цвет клуба (текстура белая, цвет — тонировка)
     * @param alpha      максимальная непрозрачность (<1 — всегда полупрозрачно)
     * @param life       базовая жизнь в тиках (умножается на настройку lifetimeMul)
     * @param growth     во сколько раз (доп.) клуб вырастает к концу жизни
     * @param buoyancy   подъёмная сила (0.001 — стелется, 0.005 — столб дыма)
     * @param windFactor насколько сильно клуб сносит ветром
     */
    public static void dust(ClientLevel level, double x, double y, double z,
                            double vx, double vy, double vz,
                            float size, int rgb, float alpha, int life,
                            float growth, float buoyancy, float windFactor) {
        if (DustParticle.sprites == null || !FxBudget.canSpawn()) return;
        int l = Math.max(12, (int) (life * FxSettings.lifetimeMul * (0.85 + 0.3 * FxBudget.RAND.nextFloat())));
        Minecraft.getInstance().particleEngine.add(
                new DustParticle(level, x, y, z, vx, vy, vz, size, rgb, alpha, l, growth, buoyancy, windFactor));
    }

    /** Осколок материала блока (текстура самого блока) — «высыпающийся» материал. */
    public static void chip(ClientLevel level, BlockState st, BlockPos bp,
                            double x, double y, double z,
                            double vx, double vy, double vz, int life) {
        if (st.isAir() || st.getRenderShape() == RenderShape.INVISIBLE) return;
        TerrainParticle p = new TerrainParticle(level, x, y, z, 0, 0, 0, st).updateSprite(st, bp);
        p.setParticleSpeed(vx, vy, vz);
        p.setLifetime(life);
        Minecraft.getInstance().particleEngine.add(p);
    }

    public static float r(float min, float max) {
        return FxBudget.rnd(min, max);
    }
}
