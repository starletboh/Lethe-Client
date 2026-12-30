package me.starletboh.lunartweaks.client.mods;

import me.starletboh.lunartweaks.client.render.GuiUtils;
import me.starletboh.lunartweaks.client.render.RoundedRectState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;

public abstract class HudMod extends Mod implements HudRenderable{



    protected HudMod(String name, String id, ModSettings settings, Category category, int x, int y, int width, int height, boolean bg, int bgColor, int textColor, boolean useCustomFont, int scale) {
        super(name, id, settings, category);
        settings.set("x",x);
        settings.set("y",y);
        settings.set("width",width);
        settings.set("height",height);
        settings.set("scale",scale);
        settings.set("background", bg);
        settings.set("bgColor", bgColor);
        settings.set("textColor", textColor);
        settings.set("useCustomFont", useCustomFont);
        addOption(new SettingInfo.Slider("scale", 1, 10));
//        addOption(new SettingInfo.Slider("width", 10, 300));
//        addOption(new SettingInfo.Slider("height", 10, 300));

        addOption(new SettingInfo.Toggle("background"));
        addOption(new SettingInfo.Toggle("useCustomFont"));

        addOption(new SettingInfo.ColorInput("bgColor"));
        addOption(new SettingInfo.ColorInput("textColor"));


    }


    public void setTextColor(int textColor) {
        getSettings().set("textColor", textColor);
    }

    public int getTextColor() {
        return  getSettings().getInt("textColor", 0xFFFFFFFF);
    }

    public boolean getFont() {
        return getSettings().getBoolean("useCustomFont", false);
    }

    public void setFont(boolean useCustomFont) {
        getSettings().set("useCustomFont", useCustomFont);
    }

    public void setX(int x) {
        getSettings().set("x", x);
    }
    public void setY(int y) {
        getSettings().set("y", y);
    }
    public void setWidth(int width) {
        getSettings().set("width", width);
    }
    public void setHeight(int height) {
        getSettings().set("height", height);
    }
    public void setBg(boolean background) {
        getSettings().set("background", background);
    }

    public float getScale(){
        return getSettings().getInt("scale", 1);
    }
    public void setScale(float scale) {
        getSettings().set("scale", scale);
    }
    public void setBgColor(int bgColor) {
        getSettings().set("bgColor", bgColor);
    }

    public int getBaseWidth() {
        return Math.max(1, getSettings().getDefaultInt("width", 20));
    }

    public int getBaseHeight() {
        return Math.max(1, getSettings().getDefaultInt("height", 30));
    }

    public boolean getBg() {
        return  getSettings().getBoolean("background", false);
    }

    public int getBgColor() {
        return  getSettings().getInt("bgColor", 0x000000FF);
    }

    public int getY() {
        return  getSettings().getInt("y", 0);
    }


    public int getX() {
        return  getSettings().getInt("x", 0);
    }

    public int getWidth() {
        return  getSettings().getInt("width", 20);
    }

    public int getHeight() {
        return  getSettings().getInt("height", 30);
    }

    @Override
    public final void renderHud(GuiGraphicsExtractor graphics) {
        var pose = graphics.pose();

        pose.pushMatrix();

        try {
            pose.translate(getX(), getY());
            pose.scale(getScale(), getScale());

            renderBackground(graphics);
            renderContent(graphics);

        } finally {
            pose.popMatrix();
        }

    }

    private void renderBackground(GuiGraphicsExtractor graphics) {
        if (getBg()) {
            GuiUtils.drawRoundedRect(
                    graphics,
                    0, 0,
                    getBaseWidth(),
                    getBaseHeight(),
                    4,
                    getBgColor()
            );
        }
    }
    protected abstract void renderContent(GuiGraphicsExtractor graphicsExtractor);



}
