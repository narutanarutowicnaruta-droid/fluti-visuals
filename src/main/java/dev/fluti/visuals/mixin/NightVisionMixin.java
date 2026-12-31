package dev.fluti.visuals.mixin;

import dev.fluti.visuals.config.ConfigManager;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Applies the vanilla night-vision lightmap locally without giving the player a potion effect. */
@Mixin(GameRenderer.class)
public abstract class NightVisionMixin {
    @Inject(method = "getNightVisionStrength", at = @At("HEAD"), cancellable = true)
    private static void fluti$forceNightVision(LivingEntity entity, float tickProgress, CallbackInfoReturnable<Float> cir) {
        if (ConfigManager.get().nightVision) {
            cir.setReturnValue(1.0F);
        }
    }
}
