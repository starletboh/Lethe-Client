package me.starletboh.lunartweaks.client.mixin;

import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.mods.ModManager;
import me.starletboh.lunartweaks.client.mods.custom.CpsMod;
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
        if(LunartweaksClient.MC.player == null) return;
        if(LunartweaksClient.MC.level == null) return;
        if (cps == null || !cps.isEnabled()) return;
        if (action != 1) return;





        if (rawButtonInfo.button() == 0) {
            cps.registerLeftClick();
        } else if (rawButtonInfo.button() == 1) {
            cps.registerRightClick();
        }
    }
}