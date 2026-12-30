package me.starletboh.lethe.client.mixin;

import me.starletboh.lethe.client.mods.custom.ZoomMod;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class CameraMixin {
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void lethe$applyZoom(float partialTicks, CallbackInfoReturnable<Float> cir) {
        ZoomMod mod = ZoomMod.active();
        if (mod != null) {
            cir.setReturnValue(mod.getFovMultiplier(cir.getReturnValue()));
        }
    }
}