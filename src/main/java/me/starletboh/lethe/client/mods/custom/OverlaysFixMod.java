package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.mods.Mod;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.mods.SettingInfo;

public class OverlaysFixMod extends Mod {
    public OverlaysFixMod() {
        super("Overlays", "overlays", defaultSettings(), Category.UTILITY);

        addOption(new SettingInfo.Slider("fireLower", 0, 50));
        addOption(new SettingInfo.Slider("shieldLower", 0, 50));
        addOption(new SettingInfo.Toggle("clearWater"));
        addOption(new SettingInfo.Toggle("clearScreen"));
    }

    private static ModSettings defaultSettings() {
        ModSettings modSettings = new ModSettings();
        modSettings.set("fireLower", 30);
        modSettings.set("shieldLower", 20);
        modSettings.set("clearWater", true);
        modSettings.set("clearScreen", true);
        return modSettings;
    }
    public static OverlaysFixMod active() {
        OverlaysFixMod mod = ModManager.getMod(OverlaysFixMod.class);
        return mod != null && mod.isActive() ? mod : null;
    }
}