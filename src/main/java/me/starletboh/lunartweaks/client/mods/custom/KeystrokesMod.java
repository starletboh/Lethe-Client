package me.starletboh.lunartweaks.client.mods.custom;

import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.mods.HudMod;
import me.starletboh.lunartweaks.client.mods.ModSettings;
import me.starletboh.lunartweaks.client.mods.SettingInfo;
import me.starletboh.lunartweaks.client.render.GuiUtils;
import me.starletboh.lunartweaks.client.render.RoundedRectState;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class KeystrokesMod extends HudMod {

    public KeystrokesMod() {
        super("Keystrokes", "keystrokes", new ModSettings(), Category.UTILITY,
                10, 40,
                64, 70,
                false,
                0x90000000,
                0xFFFFFFFF,
                false, 1);

        getSettings().set("pressedColor", 0xC0FFFFFF);
        addOption(new SettingInfo.ColorInput("pressedColor"));
    }

    @Override
    protected void renderContent(GuiGraphicsExtractor g) {
        var options = LunartweaksClient.MC.options;
        int x = 0; int y = 0;


        key(g, options.keyUp, label(options.keyUp), x + 22, y, 20, 20);


        key(g, options.keyLeft, label(options.keyLeft), x, y + 22, 20, 20);
        key(g, options.keyDown, label(options.keyDown), x + 22, y + 22, 20, 20);
        key(g, options.keyRight, label(options.keyRight), x + 44, y + 22, 20, 20);


        key(g, options.keyAttack, "LMB", x, y + 44, 31, 14);
        key(g, options.keyUse, "RMB", x + 33, y + 44, 31, 14);


        key(g, options.keyJump, "---", x, y + 60, 64, 10);
    }

    private static String label(KeyMapping key) {
        return key.getTranslatedKeyMessage().getString().toUpperCase();
    }

    private void key(GuiGraphicsExtractor g, KeyMapping key, String text, int x, int y, int w, int h) {
        boolean down = key.isDown();
        int fill = down ? getSettings().getInt("pressedColor", 0xC0FFFFFF) : getBgColor();
        int textColor = down ? 0xFF000000 : getTextColor();

        RoundedRectState.draw(g, x, y, w, h, 3, fill);

        var font = LunartweaksClient.MC.font;
        Component component = getFont() ? GuiUtils.styled(text) : Component.literal(text);
        g.text(font, component, x + (w - font.width(component)) / 2, y + (h - 8) / 2, textColor, false);
    }
}