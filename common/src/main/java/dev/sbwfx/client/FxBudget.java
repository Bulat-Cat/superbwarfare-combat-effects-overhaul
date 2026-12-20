package dev.sbwfx.client;

import dev.sbwfx.common.FxSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * Бюджет частиц и LOD. Все эффекты — только на клиенте, сервер ничего не считает.
 * quality() учитывает: настройку «Частицы» Minecraft, дальность до камеры и
 * текущую заполненность лимита частиц аддона.
 */
public final class FxBudget {
    private FxBudget() {}

    public static final RandomSource RAND = RandomSource.create();
    static int active;

    public static void reset() {
        active = 0;
    }

    public static boolean canSpawn() {
        return active < FxSettings.maxParticles;
    }

    /** Множитель количества частиц [0..~2]; 0 — эффект не создавать вовсе. */
    public static float quality(double x, double y, double z) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return 0f;
        float s;
        ParticleStatus st = mc.options.particles().get();
        if (st == ParticleStatus.ALL) s = 1f;
        else if (st == ParticleStatus.DECREASED) s = 0.55f;
        else s = 0.2f;

        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        double dist = Math.sqrt(cam.distanceToSqr(x, y, z));
        double max = FxSettings.effectDistance;
        if (dist > max) return 0f;
        if (dist > 64.0) s *= (float) (1.0 - 0.55 * ((dist - 64.0) / Math.max(1.0, max - 64.0)));

        float fill = active / (float) Math.max(1, FxSettings.maxParticles);
        if (fill > 0.6f) s *= Math.max(0.05f, 1f - (fill - 0.6f) / 0.4f * 0.9f);
        return s * (float) FxSettings.densityMul;
    }

    /** Стохастическое округление base*quality. */
    public static int count(float base, float quality) {
        float v = base * quality;
        int n = (int) v;
        if (RAND.nextFloat() < v - n) n++;
        return n;
    }

    public static float rnd(float min, float max) {
        return min + (max - min) * RAND.nextFloat();
    }
}
