package dev.fluti.visuals.mixin;

import dev.fluti.visuals.feature.SkyFx;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.WeightedAttributeList;
import net.minecraft.world.attribute.WorldEnvironmentAttributeAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * У 1.21.11 небо й туман беруться з «атрибутів середовища», а не зі старих методів світу.
 * Підміняємо лише sky_color та fog_color і лише якщо оригінал є числом (захист від іншого типу).
 */
@Mixin(WorldEnvironmentAttributeAccess.class)
public abstract class SkyAttributeMixin {
    @Inject(method = "getAttributeValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/world/attribute/WeightedAttributeList;)Ljava/lang/Object;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private void fluti$pos(EnvironmentAttribute<?> attribute, Vec3d pos, WeightedAttributeList pool, CallbackInfoReturnable<Object> cir) {
        fluti$apply(attribute, cir);
    }

    @Inject(method = "getAttributeValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;)Ljava/lang/Object;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private void fluti$plain(EnvironmentAttribute<?> attribute, CallbackInfoReturnable<Object> cir) {
        fluti$apply(attribute, cir);
    }

    @Unique
    private static void fluti$apply(EnvironmentAttribute<?> a, CallbackInfoReturnable<Object> cir) {
        if (!(cir.getReturnValue() instanceof Integer)) return;
        if (a != EnvironmentAttributes.SKY_COLOR_VISUAL && a != EnvironmentAttributes.FOG_COLOR_VISUAL) return;
        int rgb = SkyFx.rgb();
        if (rgb >= 0) cir.setReturnValue(0xFF000000 | rgb);
    }
}
