package me.starletboh.lethe.client.screen.widgets;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.render.GuiUtils;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.render.SvgIcons;
import me.starletboh.lethe.client.screen.Theme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class IconButton extends AbstractWidget {
    private final String icon;
    private final Runnable action;
    private final Component hoverMessage;
    private final boolean showBorder;
    public IconButton(int x, int y, String icon, Component label, Runnable action, Component hoverMessage, boolean border) {
        super(x, y, 20, 20, label);
        this.icon = icon;
        this.action = action;
        this.hoverMessage = hoverMessage;
        this.showBorder = border;
    }

    @Override
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        RoundedRectState.draw(g, getX(), getY(), width, height, Theme.RADIUS,
                isHovered() ? Theme.BG_HOVER : Theme.BG);
        if(showBorder) RoundedRectState.border(g, getX(), getY(), width, height, Theme.RADIUS,Theme.BORDER_THICKNESS,
                isHovered() ? Theme.BORDER_HOVER : Theme.BORDER);
        SvgIcons.draw(g, icon, getX() + 4, getY() + 4, 12, Theme.TEXT);
        if (isHovered() && !this.hoverMessage.equals(Component.empty())) {
            g.setTooltipForNextFrame(LetheClient.MC.font, hoverMessage, mouseX, mouseY);
        }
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