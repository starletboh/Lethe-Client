package me.starletboh.lunartweaks.client.mods.custom;

import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.mods.HudMod;
import me.starletboh.lunartweaks.client.mods.HudRenderable;
import me.starletboh.lunartweaks.client.mods.Mod;
import me.starletboh.lunartweaks.client.mods.ModSettings;
import me.starletboh.lunartweaks.client.render.GuiUtils;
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
    protected void onEnable() {
        System.out.println(getName() + " enabled");

    }



    @Override
    protected void onDisable() {

        System.out.println(getName() + " disabled");

    }


    @Override
    public void renderContent(GuiGraphicsExtractor graphics) {
        String fps = String.valueOf(LunartweaksClient.MC.getFps());

        Component component = getFont()
                ? GuiUtils.styled(fps)
                : Component.literal(fps);

        int x = (getBaseWidth() - GuiUtils.getWidth(component)) / 2;
        int y = (getBaseHeight() - LunartweaksClient.MC.font.lineHeight) / 2;

        graphics.text(
                LunartweaksClient.MC.font,
                component,
                x,
                y,
                getTextColor()
        );
    }
}