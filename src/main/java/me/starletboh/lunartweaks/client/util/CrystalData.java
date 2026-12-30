package me.starletboh.lunartweaks.client.util;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class CrystalData {


    public static boolean canDestroyCrystal(Player player) {

        var weakness = player.getEffect(MobEffects.WEAKNESS);
        if (weakness == null) return true;


        double baseDamage = player.getAttributeValue(Attributes.ATTACK_DAMAGE);


        double weaknessPenalty = 4.0D * (weakness.getAmplifier() + 1);


        if (baseDamage > weaknessPenalty + 5.0D) return true;


        double strengthBonus = 0;
        var strength = player.getEffect(MobEffects.STRENGTH);
        if (strength != null) {
            strengthBonus = 3.0D * (strength.getAmplifier() + 1);
        }

        return (baseDamage + strengthBonus - weaknessPenalty) > 0.0D;
    }
}