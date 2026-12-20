package dev.sbwfx.client;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

/** Точка входа клиентской логики; платформенные классы только вызывают эти методы. */
public final class ClientTicker {
    private ClientTicker() {}

    private static ClientLevel lastLevel;

    /** Сброс всего состояния при смене мира/измерения. */
    public static void ensureLevel(ClientLevel level) {
        if (level != lastLevel) {
            lastLevel = level;
            FxBudget.reset();
            WreckTracker.clear();
            FlybyTracker.clear();
            FxScheduler.clear();
            MuzzleFx.clear();
        }
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            lastLevel = null;
            return;
        }
        ensureLevel(level);
        if (mc.isPaused()) return;
        FxWind.tick(level);
        FxScheduler.tick();
        WreckTracker.tick(level);
        FlybyTracker.tick(level);
    }

    public static void onEntityJoin(Entity e) {
        if (!e.level().isClientSide() || !(e.level() instanceof ClientLevel level)) return;
        ensureLevel(level);
        if (e instanceof VehicleEntity) WreckTracker.onJoin(e);
        else FlybyTracker.onJoin(e);
    }

    public static void onEntityLeave(Entity e) {
        if (!e.level().isClientSide()) return;
        WreckTracker.onLeave(e);
        FlybyTracker.onLeave(e);
    }
}
