package me.starletboh.lethe.client.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.mods.custom.CpsMod;
import me.starletboh.lethe.client.mods.custom.ZoomMod;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseMixin {

    @Inject(method = "onButton", at = @At("TAIL"))
    private void onButton(long handle, MouseButtonInfo rawButtonInfo, int action, CallbackInfo ci) {
        CpsMod cps = ModManager.getMod(CpsMod.class);
        if(LetheClient.MC.player == null) return;
        if(LetheClient.MC.level == null) return;
        if (cps == null || !cps.isEnabled()) return;
        if (action != 1) return;





        if (rawButtonInfo.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            cps.registerLeftClick();
        } else if (rawButtonInfo.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            cps.registerRightClick();
        }
    }
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void onScroll(long windowPointer, double xOffset, double yOffset, CallbackInfo ci) {
        if (LetheClient.MC.player == null || LetheClient.MC.level == null) return;
        if (LetheClient.getScreen() != null) return;

        ZoomMod zoom = ZoomMod.active();
        if (zoom != null && zoom.isZooming() && zoom.isOptionActive("scrollZoom")) {
            zoom.adjustZoom(yOffset);
            ci.cancel();
        }
    }
}