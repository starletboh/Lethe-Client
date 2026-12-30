package me.starletboh.lunartweaks.client.mods.custom;

import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.mods.HudRenderable;
import me.starletboh.lunartweaks.client.mods.Mod;
import me.starletboh.lunartweaks.client.mods.ModSettings;

import java.util.Objects;

public class CrystalOptimizer extends Mod {

    public CrystalOptimizer() {
        super("Crystal Optimizer", "crystal_optimizer", defaultSettings(), Category.COMBAT);
    }

    private static ModSettings defaultSettings() {

        return new ModSettings();
    }

    @Override
    protected void onEnable() {
        System.out.println(getName() + " enabled");

    }

    @Override
    public void tick() {
//        System.out.println(Objects.requireNonNull(LunartweaksClient.MC.getCurrentServer()).ping);


    }

    @Override
    protected void onDisable() {

        System.out.println(getName() + " disabled");

    }


}