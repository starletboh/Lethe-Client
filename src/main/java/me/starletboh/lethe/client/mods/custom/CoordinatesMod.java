package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.mods.HudMod;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.render.GuiUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public class CoordinatesMod extends HudMod {

    public CoordinatesMod() {
        super("Coordinates", "coords_mod", defaultSettings(), Category.UTILITY,
                30, 40, 75, 20, false, 0x00000000, 0xFFFFFFFF, false, 1);
    }

    private static ModSettings defaultSettings() {
        return new ModSettings();
    }



    @Override
    protected void renderContent(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        var player = client.player;
        if (player == null) return;

        int x = (int) player.getX();
        int y = (int) player.getY();
        int z = (int) player.getZ();

        String coords = "[%s, %s, %s]".formatted(x, y, z);
        Text text = getFont() ? GuiUtils.styled(coords) : Text.literal(coords);

        var textRenderer = client.textRenderer;
        int dx = (getBaseWidth() - GuiUtils.getWidth(text)) / 2;
        int dy = (getBaseHeight() - textRenderer.fontHeight) / 2;

        context.drawText(textRenderer, text, dx, dy, getTextColor(), false);
    }
}