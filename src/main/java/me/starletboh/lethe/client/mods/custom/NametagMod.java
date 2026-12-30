package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.Mod;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.mods.SettingInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

public class NametagMod extends Mod {
    private static final FontDescription LOGO_FONT = new FontDescription.Resource(
            Identifier.fromNamespaceAndPath(LetheClient.MOD_ID, "logo"));

    public NametagMod() {
        super("Nametag", "nametag", defaultSettings(), Category.UTILITY);

        addOption(new SettingInfo.Toggle("showLogo"));
        addOption(new SettingInfo.ColorInput("nameColor"));
    }
    private static ModSettings defaultSettings() {
        ModSettings modSettings = new ModSettings();
        modSettings.set("showLogo", true);
        modSettings.set("nameColor", 0xFFFFFFFF);
        return modSettings;
    }
    public Component decorate(String name) {
        var result = Component.empty();
        if (getSettings().getBoolean("showLogo", true)) {

            result.append(Component.literal("\uE000")
                    .withStyle(style -> style.withFont(LOGO_FONT).withColor(0xFFFFFF)));
            result.append(" ");
        }
        int color = getSettings().getInt("nameColor", 0xFFFFFFFF) & 0xFFFFFF;
        return result.append(Component.literal(name).withColor(color));
    }
}