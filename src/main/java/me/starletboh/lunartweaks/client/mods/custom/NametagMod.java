package me.starletboh.lunartweaks.client.mods.custom;

import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.mods.Mod;
import me.starletboh.lunartweaks.client.mods.ModSettings;
import me.starletboh.lunartweaks.client.mods.SettingInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

public class NametagMod extends Mod {
    private static final FontDescription LOGO_FONT = new FontDescription.Resource(
            Identifier.fromNamespaceAndPath(LunartweaksClient.MOD_ID, "logo"));

    public NametagMod() {
        super("Nametag", "nametag", new ModSettings(), Category.UTILITY);
        getSettings().set("showLogo", true);
        getSettings().set("nameColor", 0xFFFFFFFF);
        addOption(new SettingInfo.Toggle("showLogo"));
        addOption(new SettingInfo.ColorInput("nameColor"));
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