package me.starletboh.lethe.client.mixin;

import me.starletboh.lethe.client.mods.custom.OverlaysFixMod;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class ShieldMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void lethe$lowerShield(AbstractClientPlayerEntity player, float tickDelta, float pitch,
                                   Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                   MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                                   CallbackInfo ci) {
        matrices.push();
        OverlaysFixMod mod = OverlaysFixMod.active();

        if (mod != null && item.getItem() instanceof ShieldItem) {
            matrices.translate(0.0F, -mod.getSettings().getInt("shieldLower", 20) / 100.0F, 0.0F);
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void lethe$restoreShield(AbstractClientPlayerEntity player, float tickDelta, float pitch,
                                     Hand hand, float swingProgress, ItemStack item, float equipProgress,
                                     MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                                     CallbackInfo ci) {
        matrices.pop();
    }
}