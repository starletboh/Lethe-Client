package me.starletboh.lethe.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import me.starletboh.lethe.client.mods.custom.OverlaysFixMod;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

@Mixin(ItemInHandLayer.class)
public abstract class ShieldMixin {

    @WrapOperation(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V"
            )
    )
    private void lowerShield(
            PoseStack poseStack,
            Operation<Void> original,
            ArmedEntityRenderState state,
            ItemStackRenderState item,
            ItemStack stack,
            HumanoidArm arm,
            PoseStack matrices,
            SubmitNodeCollector collector,
            int lightCoords
    ) {
        original.call(poseStack);

        OverlaysFixMod mod = OverlaysFixMod.active();

        if (mod != null && stack.getItem() instanceof ShieldItem) {
            poseStack.translate(
                    0.0F,
                    -mod.getSettings().getInt("shieldLower", 20) / 100.0F,
                    0.0F
            );
        }
    }
}