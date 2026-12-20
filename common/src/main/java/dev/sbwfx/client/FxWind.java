package dev.sbwfx.client;

import dev.sbwfx.common.FxSettings;
import net.minecraft.client.multiplayer.ClientLevel;

/**
 * Имитация ветра. Полностью детерминирована от игрового времени и измерения,
 * поэтому не требует синхронизации по сети и не нагружает сервер.
 * Направление медленно «плывёт» (периоды в минуты), скорость меняется,
 * иногда налетают порывы; в дождь/грозу ветер сильнее.
 * Единицы: блоков за тик.
 */
public final class FxWind {
    private FxWind() {}

    private static double baseX, baseZ, time;

    public static void tick(ClientLevel level) {
        if (!FxSettings.windEnabled) {
            baseX = 0.004;
            baseZ = 0.0;
            time = level.getGameTime() / 20.0;
            return;
        }
        double t = level.getGameTime() / 20.0 * FxSettings.windChangeSpeed;
        double seed = (level.dimension().location().hashCode() & 0xFFFF) * 0.0001;
        double angle = seed * Math.PI * 2
                + 1.10 * Math.sin(t * 0.013 + seed)
                + 0.60 * Math.sin(t * 0.041 + 2.0)
                + 0.25 * Math.sin(t * 0.170);
        double speed = 0.022 + 0.016 * (0.5 + 0.5 * Math.sin(t * 0.027 + 1.0));
        double gust = Math.max(0.0, Math.sin(t * 0.31 + 0.7 * Math.sin(t * 0.05)));
        speed += 0.014 * gust * gust * gust;
        speed *= 1.0 + 0.35 * level.getRainLevel(1.0f) + 0.40 * level.getThunderLevel(1.0f);
        speed *= FxSettings.windStrength;
        baseX = Math.cos(angle) * speed;
        baseZ = Math.sin(angle) * speed;
        time = t;
    }

    /** Ветер в точке с небольшой пространственной неоднородностью (клубы не двигаются «строем»). */
    public static double x(double px, double pz) {
        return baseX * (1.0 + 0.30 * Math.sin(px * 0.043 + time * 0.9) * Math.cos(pz * 0.037 - time * 0.6));
    }

    public static double z(double px, double pz) {
        return baseZ * (1.0 + 0.30 * Math.cos(px * 0.041 - time * 0.7) * Math.sin(pz * 0.045 + time * 0.8));
    }

    public static double speed() {
        return Math.hypot(baseX, baseZ);
    }
}
