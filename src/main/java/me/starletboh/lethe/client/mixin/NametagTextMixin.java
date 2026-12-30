package me.starletboh.lethe.client.mixin;

import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.mods.custom.NametagMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class NametagTextMixin {
    @Inject(method = "getDisplayName(Lnet/minecraft/entity/Entity;)Lnet/minecraft/text/Text;",
            at = @At("RETURN"), cancellable = true)
    private void lethe$decorateOwnName(Entity entity, CallbackInfoReturnable<Text> cir) {
        NametagMod mod = ModManager.getMod(NametagMod.class);
        var player = MinecraftClient.getInstance().player;
        if (mod != null && mod.isActive() && entity == player && player != null) {
            cir.setReturnValue(mod.decorate(player.getName().getString()));
        }
    }
}