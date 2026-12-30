package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.Mod;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.mods.SettingInfo;
import net.minecraft.text.MutableText;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class NametagMod extends Mod {
    private static final StyleSpriteSource.Font LOGO_FONT = new StyleSpriteSource.Font(
            Identifier.of(LetheClient.MOD_ID, "logo"));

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

    public Text decorate(String name) {
        MutableText result = Text.empty();
        if (getSettings().getBoolean("showLogo", true)) {
            result.append(Text.literal("\uE000")
                    .styled(style -> style.withFont(LOGO_FONT).withColor(0xFFFFFF)));
            result.append(" ");
        }
        int color = getSettings().getInt("nameColor", 0xFFFFFFFF) & 0xFFFFFF;
        return result.append(Text.literal(name).withColor(color));
    }
}