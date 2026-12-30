package me.starletboh.lunartweaks.client.mods.custom;

import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.mods.HudMod;
import me.starletboh.lunartweaks.client.mods.HudRenderable;
import me.starletboh.lunartweaks.client.mods.Mod;
import me.starletboh.lunartweaks.client.mods.ModSettings;
import me.starletboh.lunartweaks.client.render.GuiUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;

import java.util.Objects;

public class PingMod extends HudMod implements HudRenderable {

    public PingMod() {
        super("Ping", "ping", defaultSettings(),Category.UTILITY, 20, 20 , 30, 15, true, 0xFF000000, 0xFFFFFFFF, false, 1);
    }

    private static ModSettings defaultSettings() {

        return new ModSettings();
    }

    @Override
    protected void onEnable() {
        System.out.println(getName() + " enabled");

    }



    @Override
    protected void onDisable() {

        System.out.println(getName() + " disabled");

    }


    @Override
    protected void renderContent(GuiGraphicsExtractor graphics) {
        var player = LunartweaksClient.MC.player;
        var connection = LunartweaksClient.MC.getConnection();


        int ping = 0;
        if (player != null && connection != null) {
            var info = connection.getPlayerInfo(player.getUUID());
            if (info != null) ping = info.getLatency();
        }

        String text = "[" + ping + "ms]";
        Component component = getFont() ? GuiUtils.styled(text) : Component.literal(text);

        var font = LunartweaksClient.MC.font;
        int x = (getBaseWidth() - GuiUtils.getWidth(component)) / 2;
        int y = (getBaseHeight() - LunartweaksClient.MC.font.lineHeight) / 2;

        graphics.text(font, component, x, y, getTextColor());
    }
}