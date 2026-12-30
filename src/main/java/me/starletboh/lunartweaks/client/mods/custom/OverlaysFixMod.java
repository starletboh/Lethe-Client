package me.starletboh.lunartweaks.client.mods.custom;

import me.starletboh.lunartweaks.client.mods.Mod;
import me.starletboh.lunartweaks.client.mods.ModManager;
import me.starletboh.lunartweaks.client.mods.ModSettings;
import me.starletboh.lunartweaks.client.mods.SettingInfo;

public class OverlaysFixMod extends Mod {
    public OverlaysFixMod() {
        super("Overlays", "overlays", new ModSettings(), Category.UTILITY);
        getSettings().set("fireLower", 30);
        getSettings().set("shieldLower", 20);
        getSettings().set("clearWater", true);
        getSettings().set("clearScreen", true);
        addOption(new SettingInfo.Slider("fireLower", 0, 50));
        addOption(new SettingInfo.Slider("shieldLower", 0, 50));
        addOption(new SettingInfo.Toggle("clearWater"));
        addOption(new SettingInfo.Toggle("clearScreen"));
    }


    public static OverlaysFixMod active() {
        OverlaysFixMod mod = ModManager.getMod(OverlaysFixMod.class);
        return mod != null && mod.isActive() ? mod : null;
    }
}