package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.HudMod;
import me.starletboh.lethe.client.mods.HudRenderable;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.render.GuiUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class FPSMod extends HudMod implements HudRenderable {

    public FPSMod() {
        super("FPS", "fps_mod", defaultSettings(), Category.UTILITY,
                0, 0, 25, 15, false, 0x00000000, 0xFFFFFFFF, true, 1);
    }

    private static ModSettings defaultSettings() {

        return new ModSettings();
    }




    @Override
    public void renderContent(GuiGraphicsExtractor graphics) {
        String fps = String.valueOf(LetheClient.MC.getFps());

        Component component = getFont()
                ? GuiUtils.styled(fps)
                : Component.literal(fps);

        int x = (getBaseWidth() - GuiUtils.getWidth(component)) / 2;
        int y = (getBaseHeight() - LetheClient.MC.font.lineHeight) / 2;

        graphics.text(
                LetheClient.MC.font,
                component,
                x,
                y,
                getTextColor()
        );
    }
}