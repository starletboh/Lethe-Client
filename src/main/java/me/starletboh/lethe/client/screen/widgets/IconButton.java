
package me.starletboh.lethe.client.screen.widgets;

import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.render.SvgIcons;
import me.starletboh.lethe.client.screen.Theme;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

public class IconButton extends ClickableWidget {

    private final String icon;
    private final Runnable action;
    private final Text hoverMessage;
    private final boolean showBorder;

    public IconButton(
            int x,
            int y,
            String icon,
            Text label,
            Runnable action,
            Text hoverMessage,
            boolean border
    ) {
        super(x, y, 20, 20, label);

        this.icon = icon;
        this.action = action;
        this.hoverMessage = hoverMessage;
        this.showBorder = border;
    }

    @Override
    protected void renderWidget(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {
        int bgColor = isHovered()
                ? Theme.BG_HOVER
                : Theme.BG;

        RoundedRectState.draw(
                context,
                getX(), getY(),
                width, height,
                Theme.RADIUS,
                bgColor
        );

        // SVG icon
        SvgIcons.draw(
                context,
                icon,
                getX() + 2,
                getY() + 2,
                16,
                0xFFFFFFFF
        );

        if (showBorder) {
            int borderColor = isHovered()
                    ? Theme.BORDER_HOVER
                    : Theme.BORDER;

            RoundedRectState.border(
                    context,
                    getX(), getY(),
                    width, height,
                    Theme.RADIUS,
                    Theme.BORDER_THICKNESS,
                    borderColor
            );
        }

        if (isHovered() && hoverMessage != null
                && !hoverMessage.getString().isEmpty()) {

            context.drawTooltip(
                    net.minecraft.client.MinecraftClient.getInstance().textRenderer,
                    hoverMessage,
                    mouseX,
                    mouseY
            );
        }
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        action.run();
    }

    @Override
    protected void appendClickableNarrations(
            NarrationMessageBuilder builder
    ) {
        appendDefaultNarrations(builder);
    }
}
