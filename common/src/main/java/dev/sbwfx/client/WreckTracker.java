package dev.sbwfx.client;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import dev.sbwfx.common.FxSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import static dev.sbwfx.client.Fx.r;

/**
 * Эффекты уничтожения техники (п.1). Текстура остова НЕ меняется (см. миксин
 * TextureBrightnessHandlerMixin) — вместо потемнения техника получает
 * «живые» эффекты:
 * <pre>
 *   0 .. 30 c   — пожар: чёрный дым, языки пламени, искры
 *   30 .. 120 c — густое тление
 *   120 c ..    — слабый светлый дымок до wreckSmokeSeconds
 * </pre>
 * Дым сносится ветром и тянется шлейфом, а не столбом. Отслеживаются только
 * сущности-техника, которые уже есть на клиенте (их единицы).
 */
public final class WreckTracker {
    private WreckTracker() {}

    private static final class S {
        final VehicleEntity v;
        int age = -1;           // -1 — ещё не wreck
        boolean seenAlive;
        int aliveTicks;

        S(VehicleEntity v) {
            this.v = v;
        }
    }

    private static final Map<Integer, S> MAP = new HashMap<>();

    public static void clear() {
        MAP.clear();
    }

    public static void onJoin(Entity e) {
        if (e instanceof VehicleEntity v) MAP.put(v.getId(), new S(v));
    }

    public static void onLeave(Entity e) {
        MAP.remove(e.getId());
    }

    public static void tick(ClientLevel level) {
        if (MAP.isEmpty() || !FxSettings.wreckEffects) return;
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double maxD = FxSettings.effectDistance;
        int maxAge = FxSettings.wreckSmokeSeconds * 20;

        Iterator<S> it = MAP.values().iterator();
        while (it.hasNext()) {
            S s = it.next();
            VehicleEntity v = s.v;
            if (v.isRemoved()) {
                it.remove();
                continue;
            }
            if (!v.isWreck()) {
                s.age = -1;
                if (++s.aliveTicks > 2) s.seenAlive = true;
                continue;
            }
            boolean fresh = false;
            if (s.age < 0) {
                // первое наблюдение wreck: если видели живым — это свежее уничтожение,
                // иначе остов уже стоял (загрузка чанка) — сразу фаза тления
                fresh = s.seenAlive;
                s.age = fresh ? 0 : 1800;
            } else {
                s.age++;
            }
            if (s.age > maxAge) continue;

            double d2 = cam.distanceToSqr(v.getX(), v.getY(), v.getZ());
            if (d2 > maxD * maxD) continue;
            int lod = 1 + (int) (Math.sqrt(d2) / 48.0);

            AABB bb = v.getBoundingBox();
            float size = (float) Math.max(0.6, Math.min(3.0, Math.max(bb.getXsize(), bb.getZsize()) / 3.0));
            if (fresh) destroyBurst(level, v, bb, size);
            emit(level, bb, size, s.age, lod);
        }
    }

    private static void emit(ClientLevel level, AABB bb, float size, int age, int lod) {
        float q = FxBudget.quality(bb.getCenter().x, bb.getCenter().y, bb.getCenter().z);
        if (q <= 0f) return;
        int phaseStep;
        if (age < 600) phaseStep = 2;
        else if (age < 2400) phaseStep = 4;
        else phaseStep = 10;
        if (age % (phaseStep * lod) != 0) return;

        double px = bb.minX + (bb.maxX - bb.minX) * r(0.2f, 0.8f);
        double pz = bb.minZ + (bb.maxZ - bb.minZ) * r(0.2f, 0.8f);
        double py = bb.minY + (bb.maxY - bb.minY) * r(0.55f, 1.0f);

        if (age < 600) {
            // пожар: густой чёрный дым + пламя
            int n = FxBudget.count(1.6f, q);
            for (int i = 0; i < n; i++) {
                Fx.dust(level, px, py, pz, r(-0.01f, 0.01f), 0.06, r(-0.01f, 0.01f),
                        r(1.4f, 2.4f) * size, 0x2E2E2E, 0.55f, (int) r(300, 480), 2.0f, 0.0055f, 1.4f);
            }
            if (q > 0.3f) {
                level.addParticle(ParticleTypes.FLAME, px, py - 0.2, pz, r(-0.01f, 0.01f), 0.02, r(-0.01f, 0.01f));
                if (age % 12 == 0) level.addParticle(ParticleTypes.LAVA, px, py, pz, 0, 0, 0);
            }
        } else if (age < 2400) {
            int n = FxBudget.count(1.0f, q);
            for (int i = 0; i < n; i++) {
                Fx.dust(level, px, py, pz, r(-0.008f, 0.008f), 0.04, r(-0.008f, 0.008f),
                        r(1.2f, 2.0f) * size, 0x444444, 0.45f, (int) r(300, 460), 1.8f, 0.0042f, 1.5f);
            }
        } else {
            int n = FxBudget.count(1.0f, q);
            for (int i = 0; i < n; i++) {
                Fx.dust(level, px, py, pz, 0, 0.02, 0, r(0.9f, 1.5f) * size, 0x9A9A9A, 0.3f,
                        (int) r(300, 440), 1.6f, 0.0025f, 1.7f);
            }
        }
    }

    /** Разовый всплеск в момент уничтожения. */
    private static void destroyBurst(ClientLevel level, VehicleEntity v, AABB bb, float size) {
        Vec3 c = bb.getCenter();
        float q = FxBudget.quality(c.x, c.y, c.z);
        if (q <= 0f) return;

        int smoke = FxBudget.count(10f * size, q);
        for (int i = 0; i < smoke; i++) {
            Fx.dust(level, c.x + r(-1f, 1f) * size, bb.maxY + r(-0.2f, 0.6f), c.z + r(-1f, 1f) * size,
                    r(-0.03f, 0.03f), r(0.06f, 0.14f), r(-0.03f, 0.03f),
                    r(2.0f, 3.8f) * size, 0x2A2A2A, 0.6f, (int) r(420, 760), 2.0f, 0.0052f, 1.4f);
        }
        Ground g = Ground.find(level, c.x, bb.minY + 0.5, c.z, 6);
        if (g.found && !g.water) {
            Surface sf = Surface.of(g.state, level, g.pos);
            int ring = FxBudget.count(14f * size * sf.density, q);
            for (int i = 0; i < ring; i++) {
                double a = FxBudget.RAND.nextDouble() * Math.PI * 2;
                double sp = r(0.12f, 0.34f) * Math.min(sf.spread, 1.6f);
                double dist = r(0.5f, 2.0f) * size;
                Fx.dust(level, c.x + Math.cos(a) * dist, g.y + r(0.15f, 0.6f), c.z + Math.sin(a) * dist,
                        Math.cos(a) * sp, r(0.01f, 0.04f), Math.sin(a) * sp,
                        r(2.0f, 3.8f) * size * sf.spread, sf.color, sf.opacity, (int) r(280, 520), 1.4f, 0.001f, 1.0f);
            }
        }
        int fire = FxBudget.count(12f * size, q);
        for (int i = 0; i < fire; i++) {
            level.addParticle(ParticleTypes.FLAME, c.x + r(-1f, 1f) * size, bb.maxY - 0.2, c.z + r(-1f, 1f) * size,
                    r(-0.08f, 0.08f), r(0.05f, 0.2f), r(-0.08f, 0.08f));
        }
    }
}
