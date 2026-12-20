package dev.sbwfx.common;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

/**
 * Масштаб эффекта в зависимости от id сущности-снаряда SuperbWarfare.
 * Порядок важен: более специфичные подстроки идут раньше
 * ({@code small_cannon_shell} содержит {@code cannon_shell}).
 * Возвращает 0 для пуль и всего, что не должно давать «тяжёлых» эффектов.
 */
public final class ProjectileProfiles {
    private ProjectileProfiles() {}

    private static final String[] KEYS = {
            "small_cannon", "cannon_shell", "mortar", "gun_grenade", "rpg_rocket",
            "small_rocket", "medium_rocket", "mk_84", "mk_82", "sc_250", "sc_50", "bor_57",
            "ptkm", "missile", "agm_65", "kh_39"
    };
    private static final float[] SCALES = {
            0.40f, 1.00f, 0.80f, 0.35f, 0.75f,
            0.50f, 0.85f, 2.20f, 1.70f, 1.60f, 1.10f, 1.50f,
            0.60f, 1.10f, 1.20f, 1.20f
    };

    /** @param path путь id сущности без namespace, например {@code cannon_shell} */
    public static float scaleFor(String path) {
        for (int i = 0; i < KEYS.length; i++) {
            if (path.contains(KEYS[i])) return SCALES[i];
        }
        return 0f;
    }

    private static final Map<EntityType<?>, Float> CACHE = new ConcurrentHashMap<>();

    /** Кэшированный масштаб по типу сущности (дешёвый вызов на горячем пути). */
    public static float scaleOf(EntityType<?> type) {
        return CACHE.computeIfAbsent(type, t -> scaleFor(BuiltInRegistries.ENTITY_TYPE.getKey(t).getPath()));
    }
}
