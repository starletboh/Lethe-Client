package me.starletboh.lethe.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import me.starletboh.lethe.client.mods.custom.OverlaysFixMod;
import me.starletboh.lethe.client.network.BlockListPayload;

import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectMixin {
    @Inject(method = "submitFire", at = @At("HEAD"))
    private static void lowerFire(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, TextureAtlasSprite sprite, CallbackInfo ci) {
        poseStack.pushPose();

        OverlaysFixMod mod = OverlaysFixMod.active();
        if (mod == null || BlockListPayload.isBlocked(mod.getId() + ".fireLower")) return;

        poseStack.translate(0f, -mod.getSettings().getInt("fireLower", 30) / 100f, 0f);
    }

    @Inject(method = "submitWater", at = @At("HEAD"), cancellable = true)
    private static void clearWater(PlayerRenderState.WaterOverlay waterOverlay, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CallbackInfo ci) {
        OverlaysFixMod mod = OverlaysFixMod.active();
        if (mod != null && mod.isOptionActive("clearWater")) ci.cancel();
    }
    @Inject(method = "submitFire", at = @At("RETURN"))
    private static void restoreFire(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, TextureAtlasSprite sprite, CallbackInfo ci) {

        poseStack.popPose();
    }


}