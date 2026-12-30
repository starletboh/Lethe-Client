package me.starletboh.lethe.client.mixin;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.mods.custom.NametagMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public class OwnNametagMixin {
    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z",
            at = @At("HEAD"), cancellable = true)
    private void showOwnName(LivingEntity entity, double distanceToCameraSq, CallbackInfoReturnable<Boolean> cir) {
        NametagMod mod = ModManager.getMod(NametagMod.class);
        if (mod != null && mod.isActive() && entity == Minecraft.getInstance().player
                && !LetheClient.MC.gui.hud.isHidden()) {
            cir.setReturnValue(true);
        }
    }
}