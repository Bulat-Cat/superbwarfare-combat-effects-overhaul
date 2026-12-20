package dev.sbwfx.platform;

import com.atsuishio.superbwarfare.api.event.ClientVehicleFireEvent;
import dev.sbwfx.FxParticles;
import dev.sbwfx.client.ClientTicker;
import dev.sbwfx.client.DustParticle;
import dev.sbwfx.client.EmitterDispatcher;
import dev.sbwfx.client.MuzzleFx;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

/** Клиентские подписки NeoForge 1.21.1. Загружается только на физическом клиенте. */
public final class ClientHooks {
    private ClientHooks() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(ClientHooks::registerProviders);
        NeoForge.EVENT_BUS.addListener(ClientHooks::onClientTick);
        NeoForge.EVENT_BUS.addListener(ClientHooks::onJoin);
        NeoForge.EVENT_BUS.addListener(ClientHooks::onLeave);
        NeoForge.EVENT_BUS.addListener(ClientHooks::onVehicleFire);
    }

    private static void registerProviders(RegisterParticleProvidersEvent e) {
        // спрайты облаков пыли (частицы создаются напрямую, провайдер лишь запоминает SpriteSet)
        e.registerSpriteSet(FxParticles.DUST.get(), sprites -> {
            DustParticle.sprites = sprites;
            return (opts, level, x, y, z, xd, yd, zd) -> null;
        });
        // эмиттер: ничего не рисует, а запускает локальную генерацию эффектов
        e.registerSpecial(FxParticles.EMITTER.get(), (opts, level, x, y, z, xd, yd, zd) -> {
            EmitterDispatcher.dispatch(level, opts.kind(), x, y, z, opts.scale(), opts.nx(), opts.ny(), opts.nz(), opts.stateId());
            return null;
        });
    }

    private static void onClientTick(ClientTickEvent.Post e) {
        ClientTicker.tick();
    }

    private static void onJoin(EntityJoinLevelEvent e) {
        if (e.getLevel() instanceof ClientLevel) ClientTicker.onEntityJoin(e.getEntity());
    }

    private static void onLeave(EntityLeaveLevelEvent e) {
        if (e.getLevel() instanceof ClientLevel) ClientTicker.onEntityLeave(e.getEntity());
    }

    private static void onVehicleFire(ClientVehicleFireEvent e) {
        MuzzleFx.handle(e.getVehicle(), e.getShooter(), e.getWeaponName());
    }
}
