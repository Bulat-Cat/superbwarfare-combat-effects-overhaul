package dev.sbwfx;

import dev.sbwfx.common.FxSettings;
import net.minecraftforge.common.ForgeConfigSpec;

/** Конфиг (config/sbwfx-common.toml). Значения копируются в {@link FxSettings}. */
public final class FxConfig {
    private FxConfig() {}

    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.BooleanValue KEEP_WRECK_TEXTURE, WRECK_EFFECTS, MUZZLE, EXPLOSIONS,
            REPLACE_VANILLA_SMOKE, IMPACTS, FLYBY, VEHICLE_HITS, SOUND, WIND;
    private static final ForgeConfigSpec.DoubleValue WIND_STRENGTH, WIND_CHANGE, LIFETIME, DENSITY, SOUND_VOLUME;
    private static final ForgeConfigSpec.IntValue MAX_PARTICLES, EFFECT_DISTANCE, NETWORK_RANGE, WRECK_SECONDS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("features");
        KEEP_WRECK_TEXTURE = b.comment("Не затемнять текстуру уничтоженной техники").define("keepWreckTexture", true);
        WRECK_EFFECTS = b.comment("Огонь/дым над уничтоженной техникой").define("wreckEffects", true);
        MUZZLE = b.comment("Дым и пыль при выстреле танка/БТР/БМП").define("muzzleEffects", true);
        EXPLOSIONS = b.comment("Переработанные взрывы (пыль, дым, комья)").define("explosionEffects", true);
        REPLACE_VANILLA_SMOKE = b.comment("Убрать ванильный дым из взрывов SBW (вместо него наш)").define("replaceVanillaSmoke", true);
        IMPACTS = b.comment("Осыпание материала стен/земли при попаданиях (наружу и внутрь)").define("impactEffects", true);
        FLYBY = b.comment("Клубы пыли под пролетающими низко снарядами").define("flybyDust", true);
        VEHICLE_HITS = b.comment("Эффекты попадания снарядов в технику").define("vehicleHitEffects", true);
        SOUND = b.comment("Звуковой слой: осыпающиеся обломки, низкий гул взрывов").define("soundRework", true);
        b.pop();

        b.push("wind");
        WIND = b.comment("Включить имитацию ветра").define("windEnabled", true);
        WIND_STRENGTH = b.comment("Сила ветра").defineInRange("windStrength", 1.0, 0.0, 4.0);
        WIND_CHANGE = b.comment("Скорость смены направления/силы ветра").defineInRange("windChangeSpeed", 1.0, 0.0, 10.0);
        LIFETIME = b.comment("Множитель времени жизни частиц").defineInRange("lifetimeMultiplier", 1.0, 0.2, 4.0);
        b.pop();

        b.push("performance");
        DENSITY = b.comment("Множитель количества частиц").defineInRange("densityMultiplier", 1.0, 0.1, 2.0);
        MAX_PARTICLES = b.comment("Максимум одновременно живущих частиц аддона (клиент)").defineInRange("maxParticles", 2500, 200, 10000);
        EFFECT_DISTANCE = b.comment("Дальность создания эффектов на клиенте (блоки)").defineInRange("effectDistance", 160, 32, 512);
        NETWORK_RANGE = b.comment("Радиус рассылки эффектов попаданий сервером (блоки)").defineInRange("networkRange", 160, 32, 512);
        WRECK_SECONDS = b.comment("Сколько секунд над остовом идёт дым").defineInRange("wreckSmokeSeconds", 300, 10, 3600);
        SOUND_VOLUME = b.comment("Громкость звукового слоя").defineInRange("soundVolume", 1.0, 0.0, 2.0);
        b.pop();
        SPEC = b.build();
    }

    public static void bake() {
        FxSettings.keepWreckTexture = KEEP_WRECK_TEXTURE.get();
        FxSettings.wreckEffects = WRECK_EFFECTS.get();
        FxSettings.muzzleEffects = MUZZLE.get();
        FxSettings.explosionEffects = EXPLOSIONS.get();
        FxSettings.replaceVanillaSmoke = REPLACE_VANILLA_SMOKE.get();
        FxSettings.impactEffects = IMPACTS.get();
        FxSettings.flybyDust = FLYBY.get();
        FxSettings.vehicleHitEffects = VEHICLE_HITS.get();
        FxSettings.soundRework = SOUND.get();
        FxSettings.windEnabled = WIND.get();
        FxSettings.windStrength = WIND_STRENGTH.get();
        FxSettings.windChangeSpeed = WIND_CHANGE.get();
        FxSettings.lifetimeMul = LIFETIME.get();
        FxSettings.densityMul = DENSITY.get();
        FxSettings.maxParticles = MAX_PARTICLES.get();
        FxSettings.effectDistance = EFFECT_DISTANCE.get();
        FxSettings.networkRange = NETWORK_RANGE.get();
        FxSettings.wreckSmokeSeconds = WRECK_SECONDS.get();
        FxSettings.soundVolume = SOUND_VOLUME.get();
    }
}
