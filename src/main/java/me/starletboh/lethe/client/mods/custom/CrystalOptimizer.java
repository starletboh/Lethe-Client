package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.mods.Mod;
import me.starletboh.lethe.client.mods.ModSettings;

public class CrystalOptimizer extends Mod {

    public CrystalOptimizer() {
        super("Crystal Optimizer", "crystal_optimizer", defaultSettings(), Category.COMBAT);
    }

    private static ModSettings defaultSettings() {

        return new ModSettings();
    }



}