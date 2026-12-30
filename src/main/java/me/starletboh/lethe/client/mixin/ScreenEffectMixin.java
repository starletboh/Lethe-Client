package me.starletboh.lethe.client.mixin;

import me.starletboh.lethe.client.mods.custom.OverlaysFixMod;
import me.starletboh.lethe.client.network.BlockListPayload;
import net.minecraft.client.MinecraftClient;

import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class ScreenEffectMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void lethe$lowerFire(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                        Sprite sprite, CallbackInfo ci) {
        matrices.push();

        OverlaysFixMod mod = OverlaysFixMod.active();
        if (mod == null || BlockListPayload.isBlocked(mod.getId() + ".fireLower")) return;

        matrices.translate(0.0F, -mod.getSettings().getInt("fireLower", 30) / 100.0F, 0.0F);
    }

    @Inject(method = "renderUnderwaterOverlay", at = @At("HEAD"), cancellable = true)
    private static void lethe$clearWater(MinecraftClient client, MatrixStack matrices,
                                         VertexConsumerProvider vertexConsumers, CallbackInfo ci) {
        OverlaysFixMod mod = OverlaysFixMod.active();
        if (mod != null && mod.isOptionActive("clearWater")) {
            matrices.push();
            ci.cancel();
        }
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void lethe$restoreFire(MatrixStack matrices, VertexConsumerProvider vertexConsumers,
                                          Sprite sprite, CallbackInfo ci) {
        matrices.pop();
    }
}