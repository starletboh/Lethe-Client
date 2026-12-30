package me.starletboh.lunartweaks.client.mods.custom;

import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.mods.*;
import me.starletboh.lunartweaks.client.render.GuiUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

public class CpsMod extends HudMod implements HudRenderable {

    public enum DisplayMode {
        LEFT_ONLY,
        RIGHT_ONLY,
        L_R,
        L_R_BRACKETED
    }

    private final Deque<Long> leftClicks = new ArrayDeque<>();
    private final Deque<Long> rightClicks = new ArrayDeque<>();

    public CpsMod() {
        super("CPS", "cps_mod", defaultSettings(), Category.COMBAT,
                60, 60, 60, 15, false, 0x00000000, 0xFFFFFFFF, false, 1);

        addOption(new SettingInfo.Choice(
                "displayMode",
                Arrays.stream(DisplayMode.values()).map(Enum::name).toList()
        ));
    }

    private static ModSettings defaultSettings() {
        ModSettings settings = new ModSettings();
        settings.set("displayMode", DisplayMode.L_R_BRACKETED);
        return settings;
    }

    @Override
    protected void onEnable() {
        leftClicks.clear();
        rightClicks.clear();
    }

    @Override
    protected void onDisable() {
        leftClicks.clear();
        rightClicks.clear();
    }


    public void registerLeftClick() {
        leftClicks.addLast(System.currentTimeMillis());
    }

    public void registerRightClick() {
        rightClicks.addLast(System.currentTimeMillis());
    }

    private void cleanClicks() {
        long now = System.currentTimeMillis();

        while (!leftClicks.isEmpty() && now - leftClicks.peekFirst() >= 1000) {
            leftClicks.removeFirst();
        }

        while (!rightClicks.isEmpty() && now - rightClicks.peekFirst() >= 1000) {
            rightClicks.removeFirst();
        }
    }

    private String getDisplayText() {
        int left = leftClicks.size();
        int right = rightClicks.size();

        return switch (getSettings().getEnum("displayMode", DisplayMode.L_R_BRACKETED)) {
            case LEFT_ONLY -> "L: " + left;
            case RIGHT_ONLY -> "R: " + right;
            case L_R -> "L: " + left + " R: " + right;
            case L_R_BRACKETED -> "[L: " + left + " | R: " + right + "]";
        };
    }

    @Override
    protected void renderContent(GuiGraphicsExtractor graphicsExtractor) {
        cleanClicks();

        String text = getDisplayText();

        Component component = getFont()
                ? GuiUtils.styled(text)
                : Component.literal(text);

        int textWidth = GuiUtils.getWidth(component);
        int textHeight = LunartweaksClient.MC.font.lineHeight;

        int x = (getBaseWidth() - textWidth) / 2;
        int y = (getBaseHeight() - textHeight) / 2;

        graphicsExtractor.text(
                LunartweaksClient.MC.font,
                component,
                x,
                y,
                getTextColor()
        );
    }
}