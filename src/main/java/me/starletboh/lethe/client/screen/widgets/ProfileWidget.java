package me.starletboh.lethe.client.screen.widgets;

import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.input.MouseInput;

import java.util.function.Consumer;

import static me.starletboh.lethe.client.render.GuiUtils.styled;

public class ProfileWidget extends ClickableWidget {

    private final String profile;
    private final Consumer<String> onDelete;

    public ProfileWidget(
            int x, int y, int width, int height,
            String profile,
            Consumer<String> onDelete
    ) {
        super(x, y, width, height, styled(profile));
        this.profile = profile;
        this.onDelete = onDelete;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        int x = getX();
        int y = getY();

        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;

        boolean active = profile.equalsIgnoreCase(ModManager.getActiveProfile());

        RoundedRectState.draw(context, x, y, width, height, Theme.RADIUS, isHovered() ? Theme.BG_HOVER : Theme.BG);
        RoundedRectState.border(context, x, y, width, height, Theme.RADIUS, Theme.BORDER_THICKNESS,
                active ? Theme.BORDER : Theme.BORDER_HOVER);

        context.drawCenteredTextWithShadow(textRenderer, getMessage(), x + width / 2, y + 10, Theme.TEXT);

        String status = active ? "Active" : "Switch";

        RoundedRectState.draw(context, x + 6, y + height - 20, width - 12, 14, Theme.RADIUS,
                active ? Theme.ENABLED : Theme.DISABLED);
        context.drawCenteredTextWithShadow(textRenderer, styled(status), x + width / 2, y + height - 17, Theme.TEXT);
    }

    public static Builder builder(String profile) {
        return new Builder(profile);
    }

    public static class Builder {

        private static final int PADDING = 12;

        private final String profile;

        private int x;
        private int y;
        private int width;

        private Consumer<String> onDelete = ignored -> {};

        private Builder(String profile) {
            this.profile = profile;
        }

        public Builder pos(int x, int y) {
            this.x = x;
            this.y = y;
            return this;
        }

        public Builder width(int width) {
            this.width = width;
            return this;
        }

        public Builder onDelete(Consumer<String> onDelete) {
            this.onDelete = onDelete;
            return this;
        }

        public ProfileWidget build() {
            TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;

            int textWidth = Math.max(textRenderer.getWidth(styled(profile)), Math.max(textRenderer.getWidth(styled("Active")),
                    textRenderer.getWidth(styled("Switch"))));

            int widgetWidth = width > 0
                    ? width
                    : textWidth + PADDING * 2;

            int height = textRenderer.fontHeight + 38;

            return new ProfileWidget(
                    x, y, widgetWidth, height,
                    profile, onDelete
            );
        }
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        boolean active = profile.equalsIgnoreCase(ModManager.getActiveProfile());

        if (click.buttonInfo().button() == 0) {
            if (!active) {
                ModManager.setActiveProfile(profile);
            }
        } else if (click.buttonInfo().button() == 1) {
            if (!active) {
                onDelete.accept(profile);
            }
        }
    }

    @Override
    protected boolean isValidClickButton(MouseInput input) {
        return input.button() == 0 || input.button() == 1;
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}