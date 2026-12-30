package me.starletboh.lethe.client.mixin;

import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.mods.custom.CrystalOptimizer;

import me.starletboh.lethe.client.util.CrystalData;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.event.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Objects;

@Mixin(ClientPlayerInteractionManager.class)
public class CrystalOptimizerMixin {

    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void onAttack(PlayerEntity player, Entity entity, CallbackInfo ci) {
        if (!(entity instanceof EndCrystalEntity)) return;
        if (!Objects.requireNonNull(ModManager.getMod(CrystalOptimizer.class)).isActive()) return;
        boolean enabled = ModManager.getRegisteredMods().stream()
                .anyMatch(mod -> mod.getId().equals("crystal_optimizer") && mod.isEnabled());
        if (!enabled || !CrystalData.canDestroyCrystal(player)) return;


        entity.remove(Entity.RemovalReason.KILLED);
        entity.emitGameEvent(GameEvent.ENTITY_DIE);
    }
}