package dev.sbwfx.mixin;

import com.atsuishio.superbwarfare.client.renderer.TextureBrightnessHandler;
import dev.sbwfx.common.FxSettings;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * П.1. SuperbWarfare рисует остов уничтоженной техники через
 * {@code TextureBrightnessHandler.getBrightenedTexture(texture, 0.3f)} — копию текстуры
 * с множителем яркости 0.3 (отсюда «чернота»). Мы возвращаем исходную текстуру:
 * цвет техники остаётся прежним, а «разрушение» показывают частицы (WreckTracker).
 * Метод вызывается из GeoVehicleRenderer и VehicleRenderer — достаточно одного перехвата.
 */
@Mixin(value = TextureBrightnessHandler.class, remap = false)
public abstract class TextureBrightnessHandlerMixin {

    @Inject(method = "getBrightenedTexture", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void sbwfx$keepOriginalTexture(ResourceLocation original, float multiplier,
                                           CallbackInfoReturnable<ResourceLocation> cir) {
        if (FxSettings.keepWreckTexture) {
            cir.setReturnValue(original);
        }
    }
}
