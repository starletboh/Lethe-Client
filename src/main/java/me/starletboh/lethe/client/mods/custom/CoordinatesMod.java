package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.HudMod;
import me.starletboh.lethe.client.mods.HudRenderable;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.render.GuiUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class CoordinatesMod extends HudMod implements HudRenderable {

    public CoordinatesMod() {
        super("Coordinates", "coords_mod", defaultSettings(), Category.UTILITY,
                30, 40, 75, 20, false, 0x00000000, 0xFFFFFFFF, false, 1);

    }

    private static ModSettings defaultSettings() {

        return new ModSettings();
    }

    @Override
    protected void onEnable() {
        System.out.println(getName() + " enabled");

    }

    @Override
    public void tick() {


        if (getSettings().getBoolean("showStatus", true)) {

        }
    }

    @Override
    protected void onDisable() {

        System.out.println(getName() + " disabled");

    }


    @Override
    protected void renderContent(GuiGraphicsExtractor graphicsExtractor) {
        var player = LetheClient.MC.player;
        if (player == null) return;
        int x = (int) LetheClient.MC.player.getX();
        int y = (int) LetheClient.MC.player.getY();
        int z = (int) LetheClient.MC.player.getZ();

        String coords = "[%s, %s, %s]".formatted(x,y,z);
        Component component = Component.literal(coords);
        if(getFont()) component = GuiUtils.styled(coords);
        int dx = (getBaseWidth() - GuiUtils.getWidth(component)) / 2;
        int dy = (getBaseHeight() - LetheClient.MC.font.lineHeight) / 2;
        graphicsExtractor.text(LetheClient.MC.font, component,dx, dy, getTextColor());


    }
}