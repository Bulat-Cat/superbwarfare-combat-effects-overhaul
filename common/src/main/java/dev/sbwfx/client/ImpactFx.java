package dev.sbwfx.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.state.BlockState;

import static dev.sbwfx.client.Fx.r;

/**
 * Эффекты попадания снаряда.
 * <ul>
 *   <li>Земля/песок/гравий (нормаль вверх): плотное кольцо пыли на большой площади + выброс вверх.</li>
 *   <li>Стена: материал (текстура самого блока) высыпается НАРУЖУ вдоль нормали,
 *       а если за стеной есть полость (комната) — осыпается и ВНУТРЬ (п.4).</li>
 *   <li>Все облака сносятся ветром и живут долго (п.6).</li>
 * </ul>
 *
 * @param scale 1.0 — снаряд танка; БТР/БМП (small_cannon_shell) ≈ 0.4
 */
public final class ImpactFx {
    private ImpactFx() {}

    private static final int SMOKE_DARK = 0x4A4A4A;

    public static void blockImpact(ClientLevel level, double x, double y, double z,
                                   float nx, float ny, float nz,
                                   BlockState st, BlockPos bp, float scale) {
        if (st.isAir()) return;
        float q = FxBudget.quality(x, y, z);
        if (q <= 0f) return;
        Surface sf = Surface.of(st, level, bp);
        float s = Math.max(0.15f, scale);

        if (ny > 0.5f) {
            groundImpact(level, x, y, z, st, bp, sf, s, q);
        } else {
            wallImpact(level, x, y, z, nx, ny, nz, st, bp, sf, s, q);
        }
        if (s >= 0.7f) {
            // тёмный дымок от самого снаряда
            int n = FxBudget.count(2.2f * s, q);
            for (int i = 0; i < n; i++) {
                Fx.dust(level, x + nx * 0.3 + r(-0.3f, 0.3f), y + ny * 0.3 + r(0f, 0.4f), z + nz * 0.3 + r(-0.3f, 0.3f),
                        nx * 0.04, 0.03 + ny * 0.03, nz * 0.04,
                        r(1.0f, 1.8f) * (0.6f + 0.4f * s), SMOKE_DARK, 0.5f, (int) r(260, 460), 1.8f, 0.004f, 1.3f);
            }
        }
        FxSound.rubble(level, x, y, z, st, s);
    }

    private static void groundImpact(ClientLevel level, double x, double y, double z,
                                     BlockState st, BlockPos bp, Surface sf, float s, float q) {
        float d = sf.density;
        // кольцо пыли по земле: гуще и шире на песке/гравии/земле
        int ring = FxBudget.count(9f * s * d, q);
        for (int i = 0; i < ring; i++) {
            double a = FxBudget.RAND.nextDouble() * Math.PI * 2;
            double sp = r(0.08f, 0.26f) * Math.sqrt(s) * sf.spread;
            double off = r(0f, 0.6f) * sf.spread;
            Fx.dust(level, x + Math.cos(a) * off, y + r(0.1f, 0.5f), z + Math.sin(a) * off,
                    Math.cos(a) * sp, r(0.005f, 0.03f), Math.sin(a) * sp,
                    r(1.2f, 2.8f) * (0.5f + 0.6f * s) * sf.spread, sf.color, sf.opacity,
                    (int) r(240, 460), 1.3f, 0.0009f, 1.0f);
        }
        // выброс вверх (поднятая пыль, дальше разносится ветром)
        int up = FxBudget.count(4f * s * d, q);
        for (int i = 0; i < up; i++) {
            Fx.dust(level, x + r(-0.5f, 0.5f), y + 0.3, z + r(-0.5f, 0.5f),
                    r(-0.03f, 0.03f), r(0.06f, 0.15f), r(-0.03f, 0.03f),
                    r(1.4f, 2.4f) * (0.6f + 0.5f * s) * sf.spread, sf.color, sf.opacity * 0.9f,
                    (int) r(300, 540), 1.6f, 0.003f, 1.2f);
        }
        // комья земли
        int chips = FxBudget.count(7f * s, q);
        for (int i = 0; i < chips; i++) {
            Fx.chip(level, st, bp, x + r(-0.3f, 0.3f), y + 0.1, z + r(-0.3f, 0.3f),
                    r(-0.25f, 0.25f) * Math.sqrt(s), r(0.2f, 0.55f) * Math.sqrt(s), r(-0.25f, 0.25f) * Math.sqrt(s),
                    (int) r(20, 50));
        }
    }

    private static void wallImpact(ClientLevel level, double x, double y, double z,
                                   float nx, float ny, float nz,
                                   BlockState st, BlockPos bp, Surface sf, float s, float q) {
        // ---- НАРУЖУ ----
        int spray = FxBudget.count(7f * s * sf.density, q);
        for (int i = 0; i < spray; i++) {
            double sp = r(0.10f, 0.28f) * (0.7 + 0.4 * s);
            boolean falling = i % 3 == 0; // часть пыли «осыпается» вниз вдоль стены
            Fx.dust(level, x + nx * 0.15 + r(-0.35f, 0.35f), y + ny * 0.15 + r(-0.2f, 0.6f), z + nz * 0.15 + r(-0.35f, 0.35f),
                    nx * sp + r(-0.03f, 0.03f), falling ? -0.02 : r(0.0f, 0.04f), nz * sp + r(-0.03f, 0.03f),
                    r(1.0f, 2.2f) * (0.5f + 0.6f * s) * sf.spread, sf.color, sf.opacity,
                    (int) r(220, 420), 1.4f, falling ? 0.0f : 0.0012f, 1.0f);
        }
        int outChips = FxBudget.count(10f * s, q);
        for (int i = 0; i < outChips; i++) {
            double sp = r(0.10f, 0.42f) * Math.sqrt(s);
            Fx.chip(level, st, bp, x + nx * 0.1 + r(-0.3f, 0.3f), y + r(-0.2f, 0.4f), z + nz * 0.1 + r(-0.3f, 0.3f),
                    nx * sp + r(-0.08f, 0.08f), r(0.02f, 0.2f), nz * sp + r(-0.08f, 0.08f), (int) r(25, 60));
        }

        // ---- ВНУТРЬ (если за стеной полость — комната, проём, коридор) ----
        Direction in = Direction.getNearest(-nx, -ny, -nz);
        BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();
        for (int k = 1; k <= 3; k++) {
            mp.set(bp.getX() + in.getStepX() * k, bp.getY() + in.getStepY() * k, bp.getZ() + in.getStepZ() * k);
            if (!level.hasChunkAt(mp)) break;
            BlockState inner = level.getBlockState(mp);
            if (!inner.getCollisionShape(level, mp).isEmpty()) continue;
            if (!inner.getFluidState().isEmpty()) break;
            // грань воздушной ячейки, обращённая к стене
            // по оси стены — грань ячейки; по остальным осям — реальная точка попадания внутри ячейки
            double fx = in.getAxis() == Direction.Axis.X
                    ? mp.getX() + 0.5 - in.getStepX() * 0.5 : Math.max(mp.getX() + 0.1, Math.min(mp.getX() + 0.9, x));
            double fy = in.getAxis() == Direction.Axis.Y
                    ? mp.getY() + 0.5 - in.getStepY() * 0.5 : Math.max(mp.getY() + 0.1, Math.min(mp.getY() + 0.9, y));
            double fz = in.getAxis() == Direction.Axis.Z
                    ? mp.getZ() + 0.5 - in.getStepZ() * 0.5 : Math.max(mp.getZ() + 0.1, Math.min(mp.getZ() + 0.9, z));

            int inDust = FxBudget.count(6f * s * sf.density, q);
            for (int i = 0; i < inDust; i++) {
                double sp = r(0.04f, 0.12f) * (0.7 + 0.5 * s);
                Fx.dust(level, fx + r(-0.35f, 0.35f), fy + r(-0.3f, 0.3f), fz + r(-0.35f, 0.35f),
                        in.getStepX() * sp + r(-0.02f, 0.02f), r(-0.01f, 0.03f), in.getStepZ() * sp + r(-0.02f, 0.02f),
                        r(1.3f, 2.4f) * (0.5f + 0.5f * s) * sf.spread, sf.color, sf.opacity,
                        (int) r(300, 520), 1.5f, 0.0006f, 0.8f);
            }
            int inChips = FxBudget.count(9f * s, q);
            for (int i = 0; i < inChips; i++) {
                double sp = r(0.08f, 0.30f) * Math.sqrt(s);
                Fx.chip(level, st, bp, fx + r(-0.3f, 0.3f), fy + r(-0.3f, 0.3f), fz + r(-0.3f, 0.3f),
                        in.getStepX() * sp + r(-0.06f, 0.06f), r(0.0f, 0.15f), in.getStepZ() * sp + r(-0.06f, 0.06f),
                        (int) r(30, 70));
            }
            break;
        }
    }

    /** Попадание в технику: танк — полный эффект, БТР/БМП — заметно меньше (scale ≈ 0.4). */
    public static void vehicleHit(ClientLevel level, double x, double y, double z,
                                  float nx, float ny, float nz, float scale) {
        float q = FxBudget.quality(x, y, z);
        if (q <= 0f) return;
        float s = Math.max(0.15f, scale);

        // тёмный дым от попадания
        int smoke = FxBudget.count(5f * s, q);
        for (int i = 0; i < smoke; i++) {
            Fx.dust(level, x + r(-0.3f, 0.3f), y + r(0f, 0.4f), z + r(-0.3f, 0.3f),
                    nx * 0.03 + r(-0.02f, 0.02f), r(0.04f, 0.09f), nz * 0.03 + r(-0.02f, 0.02f),
                    r(1.0f, 2.0f) * (0.5f + 0.7f * s), SMOKE_DARK, 0.5f,
                    (int) (r(240, 460) * (0.6f + 0.4f * s)), 1.8f, 0.0045f, 1.3f);
        }
        // облачко краски/пыли с брони
        int dust = FxBudget.count(6f * s, q);
        for (int i = 0; i < dust; i++) {
            double sp = r(0.08f, 0.26f);
            Fx.dust(level, x, y + r(0f, 0.3f), z,
                    nx * sp + r(-0.05f, 0.05f), r(0.0f, 0.05f), nz * sp + r(-0.05f, 0.05f),
                    r(0.9f, 1.8f) * (0.5f + 0.6f * s), 0x8C8A84, 0.45f, (int) r(160, 320), 1.4f, 0.0012f, 1.0f);
        }
        // искры (ванильные, короткоживущие)
        int sparks = FxBudget.count(5f * s, q);
        for (int i = 0; i < sparks; i++) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z,
                    nx * 0.2 + r(-0.25f, 0.25f), r(0.0f, 0.3f), nz * 0.2 + r(-0.25f, 0.25f));
        }
    }

}
