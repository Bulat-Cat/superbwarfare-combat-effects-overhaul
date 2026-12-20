package dev.sbwfx.client;

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import dev.sbwfx.common.FxSettings;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static dev.sbwfx.client.Fx.r;

/**
 * Дым и пыль при выстреле орудия танка / БТР / БМП (п.2, п.7).
 * Хук — публичное событие SBW {@code ClientVehicleFireEvent}: оно приходит на клиент,
 * поэтому сервер ничего дополнительно не считает и не отправляет.
 * Пулемёты игнорируются; у БТР/БМП эффект ~45% от танкового.
 */
public final class MuzzleFx {
    private MuzzleFx() {}

    private static final Map<Integer, Long> LAST = new HashMap<>();

    public static void clear() {
        LAST.clear();
    }

    private static float vehicleScale(VehicleEntity v) {
        VehicleType t = v.getVehicleType();
        if (t == VehicleType.TANK) return 1.0f;
        if (t == VehicleType.ARTILLERY) return 1.1f;
        if (t == VehicleType.APC) return 0.45f;
        return 0f;
    }

    public static void handle(VehicleEntity v, Entity shooter, String weaponName) {
        if (!FxSettings.muzzleEffects) return;
        if (!(v.level() instanceof ClientLevel level)) return;
        ClientTicker.ensureLevel(level);

        float scale = vehicleScale(v);
        if (scale <= 0f) return;
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(v.getType()).getPath();
        if (id.contains("prism") || id.contains("annihilator")) return; // лучевое оружие

        if (weaponName != null) {
            String n = weaponName.toLowerCase(Locale.ROOT);
            boolean gun = n.equals("cannon") || n.equals("main") || n.contains("cannon") || n.contains("howitzer");
            if (!gun) return; // пулемёты, ракеты и т.п. — не трогаем
        } else if (v.getVehicleType() != VehicleType.TANK) {
            return;
        }

        long now = level.getGameTime();
        Long last = LAST.get(v.getId());
        int cooldown = scale >= 1f ? 8 : 5;
        if (last != null && now - last < cooldown) return;
        LAST.put(v.getId(), now);
        if (LAST.size() > 128) LAST.clear();

        Vec3 pos;
        Vec3 dir;
        try {
            if (weaponName != null) {
                pos = v.getShootPos(weaponName, 1f);
                dir = v.getShootVec(weaponName, 1f);
            } else {
                pos = v.getShootPos(shooter, 1f);
                dir = v.getShootVec(shooter, 1f);
            }
        } catch (Throwable t) {
            return;
        }
        if (pos == null || dir == null || dir.lengthSqr() < 1.0e-6) return;
        spawn(level, pos, dir.normalize(), scale);
    }

    private static void spawn(ClientLevel level, Vec3 pos, Vec3 dir, float scale) {
        float q = FxBudget.quality(pos.x, pos.y, pos.z);
        if (q <= 0f) return;

        Vec3 up = new Vec3(0, 1, 0);
        Vec3 side = dir.cross(up);
        if (side.lengthSqr() < 1.0e-4) side = new Vec3(1, 0, 0);
        side = side.normalize();
        Vec3 vert = side.cross(dir).normalize();

        // 1) струя пороховых газов вперёд
        int jet = FxBudget.count(9f * scale, q);
        for (int i = 0; i < jet; i++) {
            double sp = r(0.22f, 0.65f) * (0.6 + 0.5 * scale);
            double sx = r(-1f, 1f) * 0.10 * sp, sy = r(-1f, 1f) * 0.10 * sp;
            double len = r(0f, 1.4f) * scale;
            Fx.dust(level, pos.x + dir.x * len, pos.y + dir.y * len, pos.z + dir.z * len,
                    dir.x * sp + side.x * sx + vert.x * sy,
                    dir.y * sp + side.y * sx + vert.y * sy,
                    dir.z * sp + side.z * sx + vert.z * sy,
                    r(0.8f, 1.6f) * (0.5f + 0.8f * scale), 0xCFCFCF, 0.5f,
                    (int) r(130, 250), 2.2f, 0.0015f, 1.2f);
        }
        // 2) боковой выхлоп дульного тормоза
        int blast = FxBudget.count(3f * scale, q);
        for (int i = 0; i < blast; i++) {
            double sgn = (i % 2 == 0) ? 1 : -1;
            double sp = r(0.18f, 0.4f) * (0.6 + 0.5 * scale);
            Fx.dust(level, pos.x, pos.y, pos.z,
                    side.x * sp * sgn + dir.x * 0.1, side.y * sp * sgn + 0.01, side.z * sp * sgn + dir.z * 0.1,
                    r(0.8f, 1.5f) * (0.5f + 0.8f * scale), 0xC4C4C4, 0.42f,
                    (int) r(140, 260), 2.0f, 0.001f, 1.2f);
        }
        // 3) дым, остающийся у самого ствола и уплывающий по ветру
        int smoke = FxBudget.count(3f * scale, q);
        for (int i = 0; i < smoke; i++) {
            Fx.dust(level, pos.x + dir.x * r(0f, 0.6f), pos.y + dir.y * r(0f, 0.6f), pos.z + dir.z * r(0f, 0.6f),
                    dir.x * 0.025 + r(-0.01f, 0.01f), 0.012, dir.z * 0.025 + r(-0.01f, 0.01f),
                    r(0.5f, 1.0f) * (0.5f + 0.8f * scale), 0xB4B4B4, 0.36f,
                    (int) r(200, 380), 1.8f, 0.0012f, 1.6f);
        }
        // 4) пыль у земли вокруг орудия: ударная волна выбивает грунт и толкает его вперёд
        Ground g = Ground.find(level, pos.x, pos.y, pos.z, 8);
        if (!g.found || g.water) return;
        double h = pos.y - g.y;
        if (h > 6.5) return;
        Surface sf = Surface.of(g.state, level, g.pos);
        float k = (float) Math.max(0.25, Math.min(1.0, 1.0 - h / 7.0));
        double hl = Math.hypot(dir.x, dir.z);
        double fx = hl > 0.2 ? dir.x / hl : 0, fz = hl > 0.2 ? dir.z / hl : 0;

        int ring = FxBudget.count(10f * scale * sf.density * k, q);
        for (int i = 0; i < ring; i++) {
            double a = FxBudget.RAND.nextDouble() * Math.PI * 2;
            double dist = r(0.4f, 2.6f) * scale * sf.spread;
            double v = r(0.10f, 0.32f) * Math.min(sf.spread, 1.6f);
            Fx.dust(level, pos.x + Math.cos(a) * dist, g.y + r(0.15f, 0.6f), pos.z + Math.sin(a) * dist,
                    Math.cos(a) * v + fx * 0.14, r(0.01f, 0.035f), Math.sin(a) * v + fz * 0.14,
                    r(1.5f, 3.2f) * (0.5f + 0.6f * scale) * sf.spread, sf.color, sf.opacity,
                    (int) r(240, 480), 1.4f, 0.0008f, 1.0f);
        }
        if (hl > 0.2) {
            int fwd = FxBudget.count(5f * scale * sf.density * k, q);
            for (int i = 0; i < fwd; i++) {
                double dist = r(1f, 5f) * scale;
                double v = r(0.2f, 0.5f);
                Fx.dust(level, pos.x + fx * dist, g.y + r(0.2f, 0.6f), pos.z + fz * dist,
                        fx * v + r(-0.04f, 0.04f), r(0.01f, 0.03f), fz * v + r(-0.04f, 0.04f),
                        r(1.8f, 3.4f) * (0.5f + 0.6f * scale) * sf.spread, sf.color, sf.opacity * 0.9f,
                        (int) r(280, 520), 1.6f, 0.0009f, 1.0f);
            }
        }
    }
}
