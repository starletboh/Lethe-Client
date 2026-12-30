package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.mods.HudMod;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.render.GuiUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;

public class PingMod extends HudMod {

    public PingMod() {
        super("Ping", "ping", defaultSettings(), Category.UTILITY,
                20, 20, 30, 15, true, 0xFF000000, 0xFFFFFFFF, false, 1);
    }

    private static ModSettings defaultSettings() {
        return new ModSettings();
    }

    @Override
    protected void renderContent(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        var player = client.player;
        ClientPlayNetworkHandler networkHandler = client.getNetworkHandler();

        int ping = 0;
        if (player != null && networkHandler != null) {
            PlayerListEntry entry = networkHandler.getPlayerListEntry(player.getUuid());
            if (entry != null) {
                ping = entry.getLatency();
            }
        }

        String label = "[" + ping + "ms]";
        Text text = getFont() ? GuiUtils.styled(label) : Text.literal(label);

        var textRenderer = client.textRenderer;
        int x = (getBaseWidth() - GuiUtils.getWidth(text)) / 2;
        int y = (getBaseHeight() - textRenderer.fontHeight) / 2;

        context.drawText(textRenderer, text, x, y, getTextColor(), false);
    }
}