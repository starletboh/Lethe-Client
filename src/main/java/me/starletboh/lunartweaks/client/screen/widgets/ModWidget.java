package me.starletboh.lunartweaks.client.screen.widgets;

import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.mods.Mod;
import me.starletboh.lunartweaks.client.network.BlockListPayload;
import me.starletboh.lunartweaks.client.render.RoundedRectState;
import me.starletboh.lunartweaks.client.screen.Theme;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.jspecify.annotations.NonNull;

import static me.starletboh.lunartweaks.client.render.GuiUtils.styled;

public class ModWidget extends AbstractWidget {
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
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        int x = getX();
        int y = getY();
        Font font = LunartweaksClient.MC.font;

        RoundedRectState.draw(graphics, x, y, width, height, Theme.RADIUS,
                isHovered() ? Theme.BG_HOVER : Theme.BG);
        RoundedRectState.border(graphics, x, y, width, height, Theme.RADIUS, Theme.BORDER_THICKNESS,
                isHovered() ? Theme.BORDER_HOVER : Theme.BORDER);

        graphics.centeredText(font, getMessage(), x + width / 2, y + 10, Theme.TEXT);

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

        RoundedRectState.draw(graphics, x + 6, y + height - 20, width - 12, 14, Theme.RADIUS, statusColor);
        graphics.centeredText(font, styled(status), x + width / 2, y + height - 17, Theme.TEXT);
    }

    @Override
    public void onClick(@NonNull MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            if (!isBlocked()) mod.toggle();
        } else if (event.button() == 1) {
            mod.createSettingsScreen(LunartweaksClient.MC.screen);
        }
    }

    @Override
    protected boolean isValidClickButton(MouseButtonInfo info) {
        return info.button() == 0 || info.button() == 1;
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }

    public static Builder builder(Mod mod) {
        return new Builder(mod);
    }

    public static class Builder {
        private static final int PADDING = 12;

        private final Mod mod;
        private int x;
        private int y;
        private int width; // 0 means fit the text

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
            Font font = LunartweaksClient.MC.font;

            int textWidth = font.width(styled(mod.getName()));
            for (String status : new String[]{"Enabled", "Disabled", "Blocked"}) {
                textWidth = Math.max(textWidth, font.width(styled(status)));
            }

            int finalWidth = width > 0 ? width : textWidth + PADDING * 2;
            int height = font.lineHeight + 38;

            return new ModWidget(x, y, finalWidth, height, mod);
        }
    }
}