package me.starletboh.lunartweaks.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import me.starletboh.lunartweaks.client.mods.custom.OverlaysFixMod;
import me.starletboh.lunartweaks.client.network.BlockListPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectMixin {
    @Inject(method = "renderFire", at = @At("HEAD"))
    private static void lowerFire(PoseStack pose, MultiBufferSource buffers,
                                  TextureAtlasSprite sprite, CallbackInfo ci) {
        pose.pushPose();

        OverlaysFixMod mod = OverlaysFixMod.active();
        if (mod == null || BlockListPayload.isBlocked(mod.getId() + ".fireLower")) return;

        pose.translate(0f, -mod.getSettings().getInt("fireLower", 30) / 100f, 0f);
    }

    @Inject(method = "renderWater", at = @At("HEAD"), cancellable = true)
    private static void clearWater(Minecraft mc, PoseStack pose,
                                   MultiBufferSource buffers, CallbackInfo ci) {
        OverlaysFixMod mod = OverlaysFixMod.active();
        if (mod != null && mod.isOptionActive("clearWater")) ci.cancel();
    }
    @Inject(method = "renderFire", at = @At("RETURN"))
    private static void restoreFire(PoseStack pose, MultiBufferSource buffers,
                                    TextureAtlasSprite sprite, CallbackInfo ci) {

        pose.popPose();
    }


}