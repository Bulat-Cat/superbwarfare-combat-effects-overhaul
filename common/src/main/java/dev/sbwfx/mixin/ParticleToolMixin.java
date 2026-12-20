package dev.sbwfx.mixin;

import com.atsuishio.superbwarfare.tools.ParticleTool;
import dev.sbwfx.client.ExplosionFx;
import dev.sbwfx.common.FxSettings;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * П.3. Перерабатываем клиентскую отрисовку взрывов SBW.
 * <ul>
 *   <li>{@code spawnExplosionParticlesClient} — точка, куда приходит каждый взрыв
 *       (пакет ExplosionParticleMessage); добавляем нашу пыль/дым/осыпание.</li>
 *   <li>{@code sendParticleClient} — внутренний помощник; подавляем только ванильные
 *       «мультяшные» клубы дыма (CAMPFIRE_COSY_SMOKE / LARGE_SMOKE), вспышки и огонь SBW остаются.</li>
 * </ul>
 */
@Mixin(value = ParticleTool.class, remap = false)
public abstract class ParticleToolMixin {

    @Inject(method = "spawnExplosionParticlesClient", at = @At("HEAD"), remap = false, require = 0)
    private static void sbwfx$onExplosion(ParticleTool.ParticleType type, Level level, Vec3 pos, CallbackInfo ci) {
        ExplosionFx.onExplosion(type.name(), level, pos);
    }

    @Inject(method = "sendParticleClient", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void sbwfx$dropVanillaSmoke(Level level, ParticleOptions particle,
                                        double x, double y, double z, int count,
                                        double xDist, double yDist, double zDist, double maxSpeed,
                                        CallbackInfo ci) {
        if (FxSettings.replaceVanillaSmoke && FxSettings.explosionEffects
                && (particle == ParticleTypes.CAMPFIRE_COSY_SMOKE || particle == ParticleTypes.LARGE_SMOKE)) {
            ci.cancel();
        }
    }
}
