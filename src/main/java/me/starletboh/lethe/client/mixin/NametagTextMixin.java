package me.starletboh.lethe.client.mixin;

import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.mods.custom.NametagMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class NametagTextMixin {
    @Inject(method = "getNameTag(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/network/chat/Component;",
            at = @At("RETURN"), cancellable = true)
    private void decorateOwnName(Entity entity, CallbackInfoReturnable<Component> cir) {
        NametagMod mod = ModManager.getMod(NametagMod.class);
        var player = Minecraft.getInstance().player;
        if (mod != null && mod.isActive() && entity == player) {
            assert player != null;
            cir.setReturnValue(mod.decorate(player.getName().getString()));
        }
    }
}