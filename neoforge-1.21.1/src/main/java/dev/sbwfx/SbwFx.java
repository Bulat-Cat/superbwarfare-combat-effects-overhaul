package dev.sbwfx;

import dev.sbwfx.platform.ClientHooks;
import dev.sbwfx.platform.ServerHooks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(SbwFx.MODID)
public final class SbwFx {
    public static final String MODID = "sbwfx";

    public SbwFx(IEventBus modBus, ModContainer container) {
        FxParticles.PARTICLES.register(modBus);

        container.registerConfig(ModConfig.Type.COMMON, FxConfig.SPEC);
        modBus.addListener((ModConfigEvent e) -> {
            if (e.getConfig().getSpec() == FxConfig.SPEC) FxConfig.bake();
        });

        ServerHooks.register();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientHooks.register(modBus);
        }
    }
}
