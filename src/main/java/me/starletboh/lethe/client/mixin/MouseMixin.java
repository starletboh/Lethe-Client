package me.starletboh.lethe.client.mixin;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.mods.custom.CpsMod;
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





        if (rawButtonInfo.button() == 0) {
            cps.registerLeftClick();
        } else if (rawButtonInfo.button() == 1) {
            cps.registerRightClick();
        }
    }
}