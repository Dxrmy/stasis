package dev.kmric.stasis.mixin;

import dev.isxander.zoomify.Zoomify;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Zoomify.class, remap = false)
public abstract class ZoomifyMixin {
    @Inject(method = "getZoomDivisor", at = @At("HEAD"), cancellable = true, remap = false)
    private static void stasis$fastPathIdleZoom(float tickDelta, CallbackInfoReturnable<Float> cir) {
        Zoomify inst = Zoomify.INSTANCE;
        if (!inst.getZooming() && !inst.getSecondaryZooming() && inst.getPreviousZoomDivisor() == 1.0) {
            cir.setReturnValue(1.0F);
        }
    }
}
