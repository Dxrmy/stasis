package dev.kmric.stasis.mixin;

import net.minecraft.client.Minecraft;
import org.polyfrost.compose.minecraft.platform.HostEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = HostEvents.class, remap = false)
public abstract class HostEventsMixin {
    @Inject(method = "postFrameStart", at = @At("HEAD"), cancellable = true, remap = false)
    private static void stasis$skipFrameStartWhenNoScreen(CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.gui != null && mc.gui.screen() == null) {
            ci.cancel();
        }
    }

    @Inject(method = "postFrameEnd", at = @At("HEAD"), cancellable = true, remap = false)
    private static void stasis$skipFrameEndWhenNoScreen(CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.gui != null && mc.gui.screen() == null) {
            ci.cancel();
        }
    }
}
