package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.HudMod;
import me.starletboh.lethe.client.mods.HudRenderable;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.render.GuiUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class PingMod extends HudMod implements HudRenderable {

    public PingMod() {
        super("Ping", "ping", defaultSettings(),Category.UTILITY, 20, 20 , 30, 15, true, 0xFF000000, 0xFFFFFFFF, false, 1);
    }

    private static ModSettings defaultSettings() {

        return new ModSettings();
    }




    @Override
    protected void renderContent(GuiGraphicsExtractor graphics) {
        var player = LetheClient.MC.player;
        var connection = LetheClient.MC.getConnection();


        int ping = 0;
        if (player != null && connection != null) {
            var info = connection.getPlayerInfo(player.getUUID());
            if (info != null) ping = info.getLatency();
        }

        String text = "[" + ping + "ms]";
        Component component = getFont() ? GuiUtils.styled(text) : Component.literal(text);

        var font = LetheClient.MC.font;
        int x = (getBaseWidth() - GuiUtils.getWidth(component)) / 2;
        int y = (getBaseHeight() - LetheClient.MC.font.lineHeight) / 2;

        graphics.text(font, component, x, y, getTextColor());
    }
}