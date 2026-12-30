package me.starletboh.lethe.client.screen.widgets;

import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

import static me.starletboh.lethe.client.render.GuiUtils.styled;

public class CategoryButton extends ClickableWidget {

    private final Runnable onClick;
    private final Text tooltip;

    public CategoryButton(int x, int y, int width, int height, Text message, Runnable onClick, Text tooltip) {
        super(x, y, width, height, message);
        this.onClick = onClick;
        this.tooltip = tooltip;
    }

    public static Builder builder(Text message, Runnable onClick) {
        return new Builder(message, onClick);
    }

    public static class Builder {
        private static final int PADDING_X = 8;
        private static final int PADDING_Y = 5;

        private final Text message;
        private final Runnable onClick;
        private Text tooltip = Text.empty();
        private int x;
        private int y;

        private Builder(Text message, Runnable onClick) {
            this.message = message;
            this.onClick = onClick;
        }

        public Builder pos(int x, int y) {
            this.x = x;
            this.y = y;
            return this;
        }

        public Builder tooltip(Text tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        public CategoryButton build() {
            TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
            Text styledLabel = styled(message.getString());
            int width = textRenderer.getWidth(styledLabel) + PADDING_X * 2;
            int height = textRenderer.fontHeight + PADDING_Y * 2;

            return new CategoryButton(x, y, width, height, message, onClick, tooltip);
        }
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        int x = getX();
        int y = getY();

        RoundedRectState.draw(context, x, y, width, height, Theme.RADIUS, Theme.BG);
        if (isHovered()) {
            RoundedRectState.draw(context, x, y, width, height, Theme.RADIUS, Theme.BORDER);
        }
        RoundedRectState.border(context, x, y, width, height, Theme.RADIUS, Theme.BORDER_THICKNESS,
                isHovered() ? Theme.BORDER : Theme.BORDER_HOVER);

        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        Text label = styled(getMessage().getString());

        int textX = x + (width - textRenderer.getWidth(label)) / 2;
        int textY = y + (height - textRenderer.fontHeight) / 2;

        context.drawText(textRenderer, label, textX, textY, Theme.TEXT, false);

        if (isHovered() && !tooltip.getString().isEmpty()) {
            context.drawTooltip(textRenderer, tooltip, mouseX, mouseY);
        }
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        onClick.run();
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}