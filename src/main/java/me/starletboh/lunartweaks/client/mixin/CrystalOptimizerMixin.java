package me.starletboh.lunartweaks.client.mixin;

import me.starletboh.lunartweaks.client.mods.ModManager;
import me.starletboh.lunartweaks.client.mods.custom.CrystalOptimizer;

import me.starletboh.lunartweaks.client.util.CrystalData;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Objects;

@Mixin(MultiPlayerGameMode.class)
public class CrystalOptimizerMixin {

    @Inject(method = "attack", at = @At("TAIL"))
    private void onAttack(Player player, Entity entity, CallbackInfo ci) {
        if (!(entity instanceof EndCrystal)) return;
        if (!Objects.requireNonNull(ModManager.getMod(CrystalOptimizer.class)).isActive()) return;
        boolean enabled = ModManager.getRegisteredMods().stream()
                .anyMatch(mod -> mod.getId().equals("crystal_optimizer") && mod.isEnabled());
        if (!enabled || !CrystalData.canDestroyCrystal(player)) return;


        entity.remove(Entity.RemovalReason.KILLED);

    }
}