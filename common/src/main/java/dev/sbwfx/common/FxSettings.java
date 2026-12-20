package dev.sbwfx.common;

/**
 * Плоские статические значения настроек. Платформенные конфиги (Forge / NeoForge)
 * копируют сюда значения в {@code bake()}, поэтому общий код не зависит от
 * конкретного API конфигов и читает обычные поля (быстро, без обращений к spec).
 */
public final class FxSettings {
    private FxSettings() {}

    // --- переключатели возможностей ---
    public static volatile boolean keepWreckTexture = true;   // п.1  текстура остова не темнеет
    public static volatile boolean wreckEffects = true;       // п.1  эффекты уничтожения
    public static volatile boolean muzzleEffects = true;      // п.2  дым/пыль у орудия
    public static volatile boolean explosionEffects = true;   // п.3  новые взрывы
    public static volatile boolean replaceVanillaSmoke = true;// п.3  убрать старый ванильный дым из взрывов SBW
    public static volatile boolean impactEffects = true;      // п.4  осыпание материала стены
    public static volatile boolean flybyDust = true;          // п.5  пыль под пролетающим снарядом
    public static volatile boolean vehicleHitEffects = true;  // п.7  попадания в технику
    public static volatile boolean soundRework = true;        //      звуковой слой

    // --- ветер / жизнь частиц (п.6) ---
    public static volatile boolean windEnabled = true;
    public static volatile double windStrength = 1.0;
    public static volatile double windChangeSpeed = 1.0;
    public static volatile double lifetimeMul = 1.0;

    // --- производительность ---
    public static volatile double densityMul = 1.0;
    public static volatile int maxParticles = 2500;
    public static volatile int effectDistance = 160;   // клиент: дальше этого эффекты не создаются
    public static volatile int networkRange = 160;     // сервер: радиус рассылки эффектов попаданий
    public static volatile int wreckSmokeSeconds = 300;
    public static volatile double soundVolume = 1.0;
}
