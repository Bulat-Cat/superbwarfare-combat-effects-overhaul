package dev.sbwfx.server;

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import dev.sbwfx.FxEmitterOptions;
import dev.sbwfx.common.FxKind;
import dev.sbwfx.common.FxSettings;
import dev.sbwfx.common.ProjectileProfiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

/**
 * ЕДИНСТВЕННАЯ серверная логика аддона. Всё остальное — клиентское.
 * <p>
 * На событие попадания снаряда сервер отправляет ближайшим игрокам ОДНУ частицу-эмиттер
 * (≈25 байт, штатный пакет Minecraft). Клиент сам раскладывает её в десятки частиц.
 * Защита от нагрузки:
 * <ul>
 *   <li>пули/мелочь отсекаются сразу (scale == 0);</li>
 *   <li>глобальный лимит эффектов за тик и на технику;</li>
 *   <li>рассылка только игрокам в радиусе {@code networkRange};</li>
 *   <li>никаких тикающих сущностей, чанк-сканов и изменений блоков.</li>
 * </ul>
 */
public final class ServerFx {
    private ServerFx() {}

    private static long lastTick = Long.MIN_VALUE;
    private static int perTick;
    private static final int MAX_PER_TICK = 16;
    private static final Map<Integer, Long> VEHICLE_COOLDOWN = new HashMap<>();

    private static boolean allow(ServerLevel level) {
        long t = level.getGameTime();
        if (t != lastTick) {
            lastTick = t;
            perTick = 0;
        }
        return ++perTick <= MAX_PER_TICK;
    }

    public static void onBlockHit(Projectile p, BlockPos pos, BlockState state, Direction face, Vec3 hit) {
        if (!FxSettings.impactEffects || !(p.level() instanceof ServerLevel level)) return;
        float s = ProjectileProfiles.scaleOf(p.getType());
        if (s <= 0f || !state.getFluidState().isEmpty() || state.isAir()) return;
        if (!allow(level)) return;
        send(level, FxKind.BLOCK_IMPACT, hit, s, face.getStepX(), face.getStepY(), face.getStepZ(), Block.getId(state));
    }

    public static void onEntityHit(Projectile p, Entity target, Vec3 hit) {
        if (!FxSettings.vehicleHitEffects || !(p.level() instanceof ServerLevel level)) return;
        if (!(target instanceof VehicleEntity v)) return;
        float s = ProjectileProfiles.scaleOf(p.getType());
        if (s <= 0f) return;

        // танк — полный эффект, БТР/БМП (и прочая техника) — значительно меньше
        VehicleType type = v.getVehicleType();
        float factor = type == VehicleType.TANK ? 1.0f : (type == VehicleType.APC ? 0.45f : 0.35f);
        float scale = Math.max(0.2f, s * factor);

        long now = level.getGameTime();
        Long last = VEHICLE_COOLDOWN.get(v.getId());
        if (last != null && now - last < 4) return;
        VEHICLE_COOLDOWN.put(v.getId(), now);
        if (VEHICLE_COOLDOWN.size() > 256) VEHICLE_COOLDOWN.clear();
        if (!allow(level)) return;

        Vec3 dm = p.getDeltaMovement();
        Vec3 n = dm.lengthSqr() > 1.0e-6 ? dm.normalize().scale(-1) : new Vec3(0, 1, 0);
        send(level, FxKind.VEHICLE_HIT, hit, scale, (float) n.x, (float) n.y, (float) n.z, 0);
    }

    private static void send(ServerLevel level, int kind, Vec3 at, float scale, float nx, float ny, float nz, int stateId) {
        FxEmitterOptions opt = new FxEmitterOptions(kind, scale, nx, ny, nz, stateId);
        double r = FxSettings.networkRange;
        double r2 = r * r;
        for (ServerPlayer pl : level.players()) {
            if (pl.distanceToSqr(at.x, at.y, at.z) <= r2) {
                level.sendParticles(pl, opt, true, at.x, at.y, at.z, 0, 0.0, 0.0, 0.0, 1.0);
            }
        }
    }
}
