package me.starletboh.lethe.client.mixin;

import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.mods.custom.CpsMod;
import me.starletboh.lethe.client.mods.custom.ZoomMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {

    @Inject(method = "onMouseButton", at = @At("TAIL"))
    private void lethe$onMouseButton(long window, MouseInput input, int action, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        CpsMod cps = ModManager.getMod(CpsMod.class);
        if (cps == null || !cps.isEnabled()) return;
        if (action != GLFW.GLFW_PRESS) return;

        int button = input.button();
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            cps.registerLeftClick();
        } else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            cps.registerRightClick();
        }
    }

    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void lethe$onMouseScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;
        if (client.currentScreen != null) return;

        ZoomMod zoom = ZoomMod.active();
        if (zoom != null && zoom.isZooming() && zoom.isOptionActive("scrollZoom")) {
            zoom.adjustZoom(vertical);
            ci.cancel();
        }
    }
}