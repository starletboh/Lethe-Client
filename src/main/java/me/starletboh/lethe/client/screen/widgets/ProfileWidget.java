
package me.starletboh.lethe.client.screen.widgets;

import com.mojang.blaze3d.platform.InputConstants;
import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

import static me.starletboh.lethe.client.render.GuiUtils.styled;

public class ProfileWidget extends AbstractWidget {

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
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        int x = getX();
        int y = getY();

        Font font = LetheClient.MC.font;

        boolean active = profile.equalsIgnoreCase(ModManager.getActiveProfile());

        RoundedRectState.draw(graphics, x, y, width, height, Theme.RADIUS, isHovered() ? Theme.BG_HOVER : Theme.BG);

        RoundedRectState.border(graphics, x, y, width, height, Theme.RADIUS, Theme.BORDER_THICKNESS, active ? Theme.BORDER : Theme.BORDER_HOVER);

        graphics.centeredText(font, getMessage(), x + width / 2, y + 10, Theme.TEXT);

        String status = active ? "Active" : "Switch";

        RoundedRectState.draw(graphics, x + 6, y + height - 20, width - 12, 14, Theme.RADIUS, active ? Theme.ENABLED : Theme.DISABLED);
        graphics.centeredText(font, styled(status), x + width / 2, y + height - 17, Theme.TEXT);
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
            Font font = LetheClient.MC.font;

            int textWidth = Math.max(font.width(styled(profile)), Math.max(font.width(styled("Active")),
                    font.width(styled("Switch"))));

            int widgetWidth = width > 0
                    ? width
                    : textWidth + PADDING * 2;

            int height = font.lineHeight + 38;

            return new ProfileWidget(
                    x, y, widgetWidth, height,
                    profile, onDelete
            );
        }
    }

    @Override
    public void onClick(
            @NonNull MouseButtonEvent event,
            boolean doubleClick
    ) {
        boolean active = profile.equalsIgnoreCase(
                ModManager.getActiveProfile()
        );

        if (event.buttonInfo().button() == InputConstants.MOUSE_BUTTON_LEFT) {
            if (!active) {
                ModManager.setActiveProfile(profile);
            }

        } else if (event.buttonInfo().button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            if (!active) {
                onDelete.accept(profile);
            }
        }
    }

    @Override
    protected boolean isValidClickButton(MouseButtonInfo info) {
        return info.button() == InputConstants.MOUSE_BUTTON_LEFT || info.button() == InputConstants.MOUSE_BUTTON_RIGHT;
    }

    @Override
    protected void updateWidgetNarration(
            @NonNull NarrationElementOutput output
    ) {
        defaultButtonNarrationText(output);
    }
}
