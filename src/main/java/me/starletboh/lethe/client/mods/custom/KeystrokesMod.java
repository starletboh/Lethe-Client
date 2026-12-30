package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.mods.HudMod;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.mods.SettingInfo;
import me.starletboh.lethe.client.render.GuiUtils;
import me.starletboh.lethe.client.render.RoundedRectState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;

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
    protected void renderContent(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        GameOptions options = client.options;
        if (options == null) return;

        int x = 0;
        int y = 0;

        key(context, client, options.forwardKey, label(options.forwardKey), x + 22, y, 20, 20);

        key(context, client, options.leftKey, label(options.leftKey), x, y + 22, 20, 20);
        key(context, client, options.backKey, label(options.backKey), x + 22, y + 22, 20, 20);
        key(context, client, options.rightKey, label(options.rightKey), x + 44, y + 22, 20, 20);

        key(context, client, options.attackKey, "LMB", x, y + 44, 31, 14);
        key(context, client, options.useKey, "RMB", x + 33, y + 44, 31, 14);

        key(context, client, options.jumpKey, "---", x, y + 60, 64, 10);
    }

    private static String label(KeyBinding key) {
        return key.getBoundKeyLocalizedText().getString().toUpperCase();
    }

    private void key(DrawContext context, MinecraftClient client, KeyBinding key, String text,
                     int x, int y, int w, int h) {
        boolean down = key.isPressed();
        int fill = down ? getSettings().getInt("pressedColor", 0xC0FFFFFF) : getBgColor();
        int textColor = down ? 0xFF000000 : getTextColor();

        RoundedRectState.draw(context, x, y, w, h, 3, fill);

        var textRenderer = client.textRenderer;
        Text labelText = getFont() ? GuiUtils.styled(text) : Text.literal(text);
        int textX = x + (w - textRenderer.getWidth(labelText)) / 2;
        int textY = y + (h - 8) / 2;

        context.drawText(textRenderer, labelText, textX, textY, textColor, false);
    }
}