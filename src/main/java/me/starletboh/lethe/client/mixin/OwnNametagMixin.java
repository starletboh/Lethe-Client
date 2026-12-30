package me.starletboh.lethe.client.mixin;

import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.mods.custom.NametagMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public class OwnNametagMixin {
    @Inject(method = "hasLabel(Lnet/minecraft/entity/LivingEntity;D)Z",
            at = @At("HEAD"), cancellable = true)
    private void lethe$showOwnName(LivingEntity entity, double distance, CallbackInfoReturnable<Boolean> cir) {
        NametagMod mod = ModManager.getMod(NametagMod.class);
        MinecraftClient client = MinecraftClient.getInstance();
        if (mod != null && mod.isActive() && entity == client.player
                && MinecraftClient.isHudEnabled()) {
            cir.setReturnValue(true);
        }
    }
}