package dev.sbwfx.platform;

import com.atsuishio.superbwarfare.api.event.ClientVehicleFireEvent;
import dev.sbwfx.FxParticles;
import dev.sbwfx.client.ClientTicker;
import dev.sbwfx.client.DustParticle;
import dev.sbwfx.client.EmitterDispatcher;
import dev.sbwfx.client.MuzzleFx;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Клиентские подписки Forge 1.20.1. Загружается только на физическом клиенте. */
public final class ClientHooks {
    private ClientHooks() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(ClientHooks::registerProviders);
        MinecraftForge.EVENT_BUS.addListener(ClientHooks::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(ClientHooks::onJoin);
        MinecraftForge.EVENT_BUS.addListener(ClientHooks::onLeave);
        MinecraftForge.EVENT_BUS.addListener(ClientHooks::onVehicleFire);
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

    private static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase == TickEvent.Phase.END) ClientTicker.tick();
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
