package me.starletboh.lethe.client.screen.widgets;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.Mod;
import me.starletboh.lethe.client.network.BlockListPayload;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.input.MouseInput;

import static me.starletboh.lethe.client.render.GuiUtils.styled;

public class ModWidget extends ClickableWidget {
    private static final int BLOCKED_COLOR = 0xFF555555;

    private final Mod mod;

    public ModWidget(int x, int y, int width, int height, Mod mod) {
        super(x, y, width, height, styled(mod.getName()));
        this.mod = mod;
    }

    private boolean isBlocked() {
        return BlockListPayload.isBlocked(mod.getId());
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        int x = getX();
        int y = getY();
        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;

        RoundedRectState.draw(context, x, y, width, height, Theme.RADIUS, isHovered() ? Theme.BG_HOVER : Theme.BG);
        RoundedRectState.border(context, x, y, width, height, Theme.RADIUS, Theme.BORDER_THICKNESS,
                isHovered() ? Theme.BORDER_HOVER : Theme.BORDER);

        context.drawCenteredTextWithShadow(textRenderer, getMessage(), x + width / 2, y + 10, Theme.TEXT);

        String status;
        int statusColor;
        if (isBlocked()) {
            status = "Blocked";
            statusColor = BLOCKED_COLOR;
        } else if (mod.isEnabled()) {
            status = "Enabled";
            statusColor = Theme.ENABLED;
        } else {
            status = "Disabled";
            statusColor = Theme.DISABLED;
        }

        RoundedRectState.draw(context, x + 6, y + height - 20, width - 12, 14, Theme.RADIUS, statusColor);
        context.drawCenteredTextWithShadow(textRenderer, styled(status), x + width / 2, y + height - 17, Theme.TEXT);
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        int button = click.buttonInfo().button();
        if (button == 0) {
            if (!isBlocked()) mod.toggle();
        } else if (button == 1) {
            MinecraftClient client = MinecraftClient.getInstance();
            mod.createSettingsScreen(LetheClient.getScreen());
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

    public static Builder builder(Mod mod) {
        return new Builder(mod);
    }

    public static class Builder {
        private static final int PADDING = 12;

        private final Mod mod;
        private int x;
        private int y;
        private int width;

        private Builder(Mod mod) {
            this.mod = mod;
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

        public ModWidget build() {
            TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;

            int textWidth = textRenderer.getWidth(styled(mod.getName()));
            for (String status : new String[]{"Enabled", "Disabled", "Blocked"}) {
                textWidth = Math.max(textWidth, textRenderer.getWidth(styled(status)));
            }

            int finalWidth = width > 0 ? width : textWidth + PADDING * 2;
            int height = textRenderer.fontHeight + 38;

            return new ModWidget(x, y, finalWidth, height, mod);
        }
    }
}