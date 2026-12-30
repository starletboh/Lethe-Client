package me.starletboh.lethe.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.starletboh.lethe.client.mods.custom.ZoomMod;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
public class CameraMixin {
    @ModifyReturnValue(method = "getFov", at = @At("RETURN"), require = 0)
    private float lethe$applyZoom(float fov) {
        ZoomMod mod = ZoomMod.active();
        return mod != null ? mod.getFovMultiplier(fov) : fov;
    }
}