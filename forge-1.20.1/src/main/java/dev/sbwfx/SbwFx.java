package dev.sbwfx;

import dev.sbwfx.platform.ClientHooks;
import dev.sbwfx.platform.ServerHooks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(SbwFx.MODID)
public final class SbwFx {
    public static final String MODID = "sbwfx";

    public SbwFx() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        FxParticles.PARTICLES.register(modBus);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, FxConfig.SPEC);
        modBus.addListener((ModConfigEvent e) -> {
            if (e.getConfig().getSpec() == FxConfig.SPEC) FxConfig.bake();
        });

        ServerHooks.register();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientHooks.register(modBus);
        }
    }
}
