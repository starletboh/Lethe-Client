package me.starletboh.lunartweaks.client.screen.widgets;

import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.render.GuiUtils;

import me.starletboh.lunartweaks.client.render.RoundedRectState;
import me.starletboh.lunartweaks.client.screen.Theme;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;

import net.minecraft.network.chat.Component;

import org.jspecify.annotations.NonNull;

import static me.starletboh.lunartweaks.client.render.GuiUtils.styled;

public class CategoryButton extends AbstractWidget {


    private final Runnable onClick;
    private final Component tooltip;
    public CategoryButton(int x, int y, int width, int height, Component message, Runnable onClick, Component tooltip) {
        super(x, y, width, height, message);
        this.onClick = onClick;
        this.tooltip = tooltip;
    }
    public static Builder builder(Component message, Runnable onClick) {
        return new Builder(message, onClick);
    }

    public static class Builder {
        private static final int PADDING_X = 8;
        private static final int PADDING_Y = 5;

        private final Component message;
        private final Runnable onClick;
        private Component tooltip = Component.empty();
        private int x;
        private int y;

        private Builder(Component message, Runnable onClick) {
            this.message = message;
            this.onClick = onClick;
        }

        public Builder pos(int x, int y) {
            this.x = x;
            this.y = y;
            return this;
        }

        public Builder tooltip(Component tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        public CategoryButton build() {
            Font font = LunartweaksClient.MC.font;
            int width = font.width(styled(message.getString())) + PADDING_X * 2;
            int height = font.lineHeight + PADDING_Y * 2;

            return new CategoryButton(x, y, width, height, message, onClick, tooltip);
        }
    }
    @Override
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        int x = getX();
        int y = getY();

        RoundedRectState.draw(graphics, x, y, width, height, 5, Theme.BG);
        if (isHovered()) {
            RoundedRectState.draw(graphics, x, y, width, height, 5, Theme.BORDER);
        }
        RoundedRectState.border(graphics, x, y, width, height, 5, Theme.BORDER_THICKNESS,
                isHovered() ? Theme.BORDER : Theme.BORDER_HOVER);

        Font font = LunartweaksClient.MC.font;
        Component label = styled(getMessage().getString());

        int textX = x + (width - font.width(label)) / 2;
        int textY = y + (height - font.lineHeight) / 2;

        graphics.text(font, label, textX, textY, Theme.TEXT);

        if (isHovered() && !tooltip.equals(Component.empty())) {
            graphics.setTooltipForNextFrame(LunartweaksClient.MC.font, tooltip, mouseX, mouseY);
        }
    }

    @Override
    public void onClick(@NonNull MouseButtonEvent event, boolean doubleClick) {
        onClick.run();
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}