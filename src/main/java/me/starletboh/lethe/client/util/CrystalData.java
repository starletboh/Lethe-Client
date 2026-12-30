package me.starletboh.lethe.client.util;


import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;

public class CrystalData {


    public static boolean canDestroyCrystal(PlayerEntity player) {

        var weakness = player.getStatusEffect(StatusEffects.WEAKNESS);
        if (weakness == null) return true;


        double baseDamage = player.getAttributeValue(EntityAttributes.ATTACK_DAMAGE);


        double weaknessPenalty = 4.0D * (weakness.getAmplifier() + 1);


        if (baseDamage > weaknessPenalty + 5.0D) return true;


        double strengthBonus = 0;
        var strength = player.getStatusEffect(StatusEffects.STRENGTH);
        if (strength != null) {
            strengthBonus = 3.0D * (strength.getAmplifier() + 1);
        }

        return (baseDamage + strengthBonus - weaknessPenalty) > 0.0D;
    }
}