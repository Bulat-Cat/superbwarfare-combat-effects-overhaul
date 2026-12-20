package dev.sbwfx.platform;

import com.atsuishio.superbwarfare.api.event.ProjectileHitEvent;
import dev.sbwfx.server.ServerFx;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;

/** Подписка на публичные события SBW (сервер). */
public final class ServerHooks {
    private ServerHooks() {}

    public static void register() {
        // LOWEST: реагируем после всех остальных; отменённые другими модами попадания игнорируются
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, ServerHooks::onHitBlock);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, ServerHooks::onHitEntity);
    }

    private static void onHitBlock(ProjectileHitEvent.HitBlock e) {
        ServerFx.onBlockHit(e.getProjectile(), e.getPos(), e.getState(), e.getFace(), e.getHitVec());
    }

    private static void onHitEntity(ProjectileHitEvent.HitEntity e) {
        ServerFx.onEntityHit(e.getProjectile(), e.getTarget(), e.getHitVec());
    }
}
