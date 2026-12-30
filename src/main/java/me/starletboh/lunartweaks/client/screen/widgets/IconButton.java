package me.starletboh.lunartweaks.client.screen.widgets;

import me.starletboh.lunartweaks.client.render.RoundedRectState;
import me.starletboh.lunartweaks.client.render.SvgIcons;
import me.starletboh.lunartweaks.client.screen.Theme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class IconButton extends AbstractWidget {
    private final String icon;
    private final Runnable action;

    public IconButton(int x, int y, String icon, Component label, Runnable action) {
        super(x, y, 20, 20, label);
        this.icon = icon;
        this.action = action;
    }

    @Override
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        RoundedRectState.draw(g, getX(), getY(), width, height, Theme.RADIUS,
                isHovered() ? Theme.BG_HOVER : Theme.BG);
        SvgIcons.draw(g, icon, getX() + 4, getY() + 4, 12, Theme.TEXT);
    }

    @Override
    public void onClick(@NonNull MouseButtonEvent event, boolean doubleClick) {
        action.run();
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}