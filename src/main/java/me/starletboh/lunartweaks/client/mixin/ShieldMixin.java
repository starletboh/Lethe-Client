package me.starletboh.lunartweaks.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import me.starletboh.lunartweaks.client.mods.custom.OverlaysFixMod;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ShieldMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void lowerShield(AbstractClientPlayer player, float partial, float xRot,
                             InteractionHand hand, float attack, ItemStack stack, float equip,
                             PoseStack pose, SubmitNodeCollector collector, int light,
                             CallbackInfo ci) {
        pose.pushPose();
        OverlaysFixMod mod = OverlaysFixMod.active();

        if (mod != null && stack.getItem() instanceof ShieldItem) {
            pose.translate(0f, -mod.getSettings().getInt("shieldLower", 20) / 100f, 0f);
        }
    }

    @Inject(method = "renderArmWithItem", at = @At("RETURN"))
    private void restoreShield(AbstractClientPlayer player, float partial, float xRot,
                               InteractionHand hand, float attack, ItemStack stack, float equip,
                               PoseStack pose, SubmitNodeCollector collector, int light,
                               CallbackInfo ci) {
        pose.popPose();
    }
}