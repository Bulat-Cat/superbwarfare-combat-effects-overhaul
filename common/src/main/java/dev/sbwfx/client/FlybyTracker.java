package dev.sbwfx.client;

import dev.sbwfx.common.FxSettings;
import dev.sbwfx.common.ProjectileProfiles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;

import java.util.Iterator;
import java.util.Map;
import java.util.HashMap;

import static dev.sbwfx.client.Fx.r;

/**
 * Клубы пыли под пролетающим над землёй снарядом (п.5).
 * Полностью клиентская логика: на клиент «вступает» только то, что уже синхронизировано
 * ванильным трекингом сущностей. Отслеживаются лишь тяжёлые снаряды (снаряды орудий,
 * ракеты, мины, бомбы) — их единицы, поэтому цикл дешёвый.
 */
public final class FlybyTracker {
    private FlybyTracker() {}

    private static final class T {
        final Projectile p;
        final float scale;

        T(Projectile p, float scale) {
            this.p = p;
            this.scale = scale;
        }
    }

    private static final Map<Integer, T> TRACKED = new HashMap<>();
    private static final int MAX_PER_TICK = 24;

    public static void clear() {
        TRACKED.clear();
    }

    public static void onJoin(Entity e) {
        if (!FxSettings.flybyDust || !(e instanceof Projectile p)) return;
        float s = ProjectileProfiles.scaleOf(e.getType());
        if (s > 0f) TRACKED.put(e.getId(), new T(p, s));
    }

    public static void onLeave(Entity e) {
        TRACKED.remove(e.getId());
    }

    public static void tick(ClientLevel level) {
        if (TRACKED.isEmpty() || !FxSettings.flybyDust) return;
        int budget = MAX_PER_TICK;
        Iterator<T> it = TRACKED.values().iterator();
        while (it.hasNext() && budget > 0) {
            T t = it.next();
            Projectile e = t.p;
            if (e.isRemoved()) {
                it.remove();
                continue;
            }
            double cx = e.getX(), cy = e.getY(), cz = e.getZ();
            double dx = cx - e.xOld, dy = cy - e.yOld, dz = cz - e.zOld;
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (len < 0.5 || e.tickCount < 2) continue;
            float q = FxBudget.quality(cx, cy, cz);
            if (q <= 0f) continue;

            double hl = Math.hypot(dx, dz);
            if (hl < 0.05) continue;
            double sx = -dz / hl, sz = dx / hl; // горизонтальная перпендикулярь траектории
            int steps = (int) Math.max(1, Math.min(8, len / 2.5));
            for (int i = 1; i <= steps && budget > 0; i++) {
                double f = i / (double) steps;
                double px = e.xOld + dx * f, py = e.yOld + dy * f, pz = e.zOld + dz * f;
                Ground g = Ground.find(level, px, py, pz, 6);
                if (!g.found || g.water) continue;
                double h = py - g.y;
                if (h < -0.2 || h > 5.0) continue;
                Surface sf = Surface.of(g.state, level, g.pos);
                float close = (float) (1.0 - Math.max(0.0, h) / 5.5);
                int n = FxBudget.count(1.4f * t.scale * close * sf.density / Math.max(1, steps / 2), q);
                for (int k = 0; k < n && budget > 0; k++, budget--) {
                    double side = (FxBudget.RAND.nextBoolean() ? 1 : -1) * r(0.04f, 0.16f);
                    Fx.dust(level, px + r(-0.4f, 0.4f), g.y + r(0.1f, 0.5f), pz + r(-0.4f, 0.4f),
                            sx * side + dx / hl * 0.03, r(0.01f, 0.04f), sz * side + dz / hl * 0.03,
                            r(1.4f, 3.0f) * (0.5f + 0.5f * t.scale) * sf.spread, sf.color, sf.opacity * 0.85f,
                            (int) r(180, 380), 1.5f, 0.0008f, 1.0f);
                }
            }
        }
    }
}
