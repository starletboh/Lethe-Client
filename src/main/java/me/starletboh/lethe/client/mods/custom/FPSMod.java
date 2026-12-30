package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.mods.HudMod;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.render.GuiUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public class FPSMod extends HudMod {

    public FPSMod() {
        super("FPS", "fps_mod", defaultSettings(), Category.UTILITY,
                0, 0, 25, 15, false, 0x00000000, 0xFFFFFFFF, true, 1);
    }

    private static ModSettings defaultSettings() {
        return new ModSettings();
    }

    @Override
    protected void renderContent(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        String fps = String.valueOf(client.getCurrentFps());

        Text text = getFont()
                ? GuiUtils.styled(fps)
                : Text.literal(fps);

        var textRenderer = client.textRenderer;
        int x = (getBaseWidth() - GuiUtils.getWidth(text)) / 2;
        int y = (getBaseHeight() - textRenderer.fontHeight) / 2;

        context.drawText(
                textRenderer,
                text,
                x,
                y,
                getTextColor(),
                false
        );
    }
}