package dev.sbwfx.client;

import dev.sbwfx.common.FxSettings;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import static dev.sbwfx.client.Fx.r;

/**
 * Переработанные взрывы (п.3). Вызывается миксином из
 * {@code ParticleTool.spawnExplosionParticlesClient} — то есть строго на клиенте и
 * только когда SuperbWarfare сам просит нарисовать взрыв (дополнительных пакетов нет).
 * Оригинальные вспышки/огонь/искры SBW остаются, добавляются:
 * <ul>
 *   <li>кольцо пыли по земле (на песке/гравии/земле — значительно гуще и шире);</li>
 *   <li>выброс поднятой пыли;</li>
 *   <li>тёмный дымовой столб, который ветер уносит в сторону;</li>
 *   <li>длинно живущая дымка;</li>
 *   <li>комья земли и осыпание стены, если рядом есть стена;</li>
 *   <li>звук оседающих обломков.</li>
 * </ul>
 */
public final class ExplosionFx {
    private ExplosionFx() {}

    private static final int SOOT = 0x464646;

    public static void onExplosion(String type, Level lvl, Vec3 pos) {
        if (!FxSettings.explosionEffects || !(lvl instanceof ClientLevel level)) return;
        ClientTicker.ensureLevel(level);

        final float I;  // интенсивность
        final float R;  // условный радиус
        switch (type) {
            case "MINI" -> { I = 0.35f; R = 1.5f; }
            case "SMALL" -> { I = 0.6f; R = 2.5f; }
            case "MEDIUM" -> { I = 1.0f; R = 4.0f; }
            case "LARGE" -> { I = 1.6f; R = 6.0f; }
            case "HUGE" -> { I = 2.2f; R = 9.0f; }
            case "GIANT" -> { I = 3.0f; R = 13.0f; }
            default -> { I = 4.0f; R = 18.0f; }
        }
        float q = FxBudget.quality(pos.x, pos.y, pos.z);
        if (q <= 0f) return;

        Ground g = Ground.find(level, pos.x, pos.y, pos.z, (int) (R * 1.4f) + 3);
        Surface sf = null;
        float gf = 0f; // «насколько взрыв прижат к земле»
        double gy = pos.y;
        if (g.found && !g.water) {
            sf = Surface.of(g.state, level, g.pos);
            gy = g.y;
            double h = Math.max(0.0, pos.y - gy);
            gf = (float) Math.max(0.0, Math.min(1.0, 1.0 - h / (R * 1.6 + 1.0)));
        }

        if (sf != null && gf > 0.05f) groundBurst(level, pos, gy, I, R, sf, gf, q);
        smokeColumn(level, pos, I, R, q, sf, gf);
        haze(level, pos, I, q, sf);
        probeWall(level, pos, I, R);

        if (sf != null && gf > 0.05f) {
            FxSound.rubble(level, pos.x, gy, pos.z, g.state, I);
        }
        FxSound.rumble(level, pos.x, pos.y, pos.z, I);
    }

    private static void groundBurst(ClientLevel level, Vec3 pos, double gy, float I, float R,
                                    Surface sf, float gf, float q) {
        float d = sf.density;
        float sp = sf.spread;
        // кольцо ударной пыли: чем «пыльнее» материал, тем гуще и дальше
        int ring = FxBudget.count(14f * I * d * gf, q);
        for (int i = 0; i < ring; i++) {
            double a = FxBudget.RAND.nextDouble() * Math.PI * 2;
            double dist = r(0f, R * 0.5f) * sp;
            double v = r(0.10f, 0.32f) * (0.6f + 0.5f * I) * Math.min(sp, 1.7f);
            Fx.dust(level, pos.x + Math.cos(a) * dist, gy + r(0.15f, 0.7f), pos.z + Math.sin(a) * dist,
                    Math.cos(a) * v, r(0.01f, 0.04f), Math.sin(a) * v,
                    r(1.8f, 3.6f) * (0.6f + 0.5f * I) * (0.8f + 0.3f * sp), sf.color, sf.opacity,
                    (int) r(260, 520), 1.3f, 0.0011f, 1.0f);
        }
        // поднятая пыль
        int lift = FxBudget.count(6f * I * d * gf, q);
        for (int i = 0; i < lift; i++) {
            Fx.dust(level, pos.x + r(-0.6f, 0.6f) * R * 0.3, gy + 0.3, pos.z + r(-0.6f, 0.6f) * R * 0.3,
                    r(-0.04f, 0.04f), r(0.08f, 0.2f), r(-0.04f, 0.04f),
                    r(2.0f, 3.4f) * (0.6f + 0.5f * I) * sp, sf.color, sf.opacity * 0.9f,
                    (int) r(320, 560), 1.7f, 0.003f, 1.2f);
        }
        // комья грунта
        BlockState st = level.getBlockState(BlockPos.containing(pos.x, gy - 0.1, pos.z));
        int chips = FxBudget.count(10f * I * gf, q);
        BlockPos gp = BlockPos.containing(pos.x, gy - 0.1, pos.z);
        for (int i = 0; i < chips; i++) {
            Fx.chip(level, st, gp, pos.x + r(-0.5f, 0.5f), gy + 0.2, pos.z + r(-0.5f, 0.5f),
                    r(-0.35f, 0.35f) * Math.sqrt(I), r(0.3f, 0.85f) * Math.sqrt(I), r(-0.35f, 0.35f) * Math.sqrt(I),
                    (int) r(25, 55));
        }
    }

    private static void smokeColumn(ClientLevel level, Vec3 pos, float I, float R, float q, Surface sf, float gf) {
        // дымовой столб: единый тёмно-серый цвет, ветер быстро заставляет его «лечь»
        int n = FxBudget.count(7f * I, q);
        for (int i = 0; i < n; i++) {
            Fx.dust(level, pos.x + r(-0.4f, 0.4f) * R * 0.4, pos.y + r(0.2f, 0.9f) + i * 0.15,
                    pos.z + r(-0.4f, 0.4f) * R * 0.4,
                    r(-0.02f, 0.02f), r(0.05f, 0.12f), r(-0.02f, 0.02f),
                    r(1.6f, 2.8f) * (0.7f + 0.5f * I), SOOT, 0.55f,
                    (int) r(360, 660), 1.9f, 0.0048f * r(0.8f, 1.3f), 1.3f);
        }
        // у песчаных/земляных поверхностей часть столба — цвета пыли
        if (sf != null && gf > 0.2f) {
            int m = FxBudget.count(3f * I * sf.density * gf, q);
            for (int i = 0; i < m; i++) {
                Fx.dust(level, pos.x + r(-0.5f, 0.5f), pos.y + r(0.2f, 0.8f), pos.z + r(-0.5f, 0.5f),
                        r(-0.03f, 0.03f), r(0.06f, 0.14f), r(-0.03f, 0.03f),
                        r(2.2f, 3.6f) * (0.7f + 0.5f * I), Surface.mix(sf.color, SOOT, 0.25f), 0.5f,
                        (int) r(320, 620), 1.8f, 0.0035f, 1.2f);
            }
        }
    }

    private static void haze(ClientLevel level, Vec3 pos, float I, float q, Surface sf) {
        // широкая прозрачная дымка — держится дольше всего и уплывает по ветру
        int n = FxBudget.count(3f * I, q);
        int color = sf != null ? Surface.mix(sf.color, 0xBDBDBD, 0.5f) : 0xBDBDBD;
        for (int i = 0; i < n; i++) {
            Fx.dust(level, pos.x + r(-1f, 1f), pos.y + r(0.5f, 1.6f), pos.z + r(-1f, 1f),
                    r(-0.02f, 0.02f), r(0.01f, 0.04f), r(-0.02f, 0.02f),
                    r(3.5f, 6.5f) * (0.6f + 0.6f * I), color, 0.22f,
                    (int) r(520, 900), 1.5f, 0.0008f, 1.5f);
        }
    }

    /** Ищет ближайшую стену рядом со взрывом и осыпает её (наружу/внутрь). */
    private static void probeWall(ClientLevel level, Vec3 pos, float I, float R) {
        if (!FxSettings.impactEffects) return;
        double reach = 1.2 + R * 0.45;
        BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();
        double best = Double.MAX_VALUE;
        Direction bestDir = null;
        BlockPos bestPos = null;
        BlockState bestState = null;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            for (double s = 0.5; s <= reach; s += 0.5) {
                mp.set(pos.x + d.getStepX() * s, pos.y + 0.3, pos.z + d.getStepZ() * s);
                if (!level.hasChunkAt(mp)) break;
                BlockState st = level.getBlockState(mp);
                if (st.getFluidState().isEmpty() && !st.getCollisionShape(level, mp).isEmpty()) {
                    if (s < best) {
                        best = s;
                        bestDir = d;
                        bestPos = mp.immutable();
                        bestState = st;
                    }
                    break;
                }
            }
        }
        if (bestDir == null) return;
        boolean pos_ = bestDir.getAxisDirection() == Direction.AxisDirection.POSITIVE;
        double hx = pos.x, hz = pos.z;
        if (bestDir.getAxis() == Direction.Axis.X) hx = pos_ ? bestPos.getX() : bestPos.getX() + 1;
        else hz = pos_ ? bestPos.getZ() : bestPos.getZ() + 1;
        ImpactFx.blockImpact(level, hx, pos.y + 0.3, hz,
                -bestDir.getStepX(), 0f, -bestDir.getStepZ(), bestState, bestPos, I * 0.8f);
    }
}
