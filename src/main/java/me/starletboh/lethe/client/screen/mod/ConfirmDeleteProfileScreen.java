package me.starletboh.lethe.client.screen.mod;

import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.render.GuiUtils;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import me.starletboh.lethe.client.screen.widgets.ButtonWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ConfirmDeleteProfileScreen extends Screen {

    private final Screen parent;
    private final String profile;

    private static final int PANEL_WIDTH = 230;
    private static final int PANEL_HEIGHT = 105;

    public ConfirmDeleteProfileScreen(String profile, Screen parent) {
        super(Text.literal("Delete Profile"));
        this.profile = profile;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int centerY = height / 2;

        int startX = centerX - 80;
        int buttonY = centerY + 18;

        addDrawableChild(ButtonWidget.builder(GuiUtils.styled("YES"), button -> {
            if (ModManager.deleteProfile(profile)) {
                if (parent instanceof ProfileScreen screen) {
                    screen.refreshProfiles();
                }
                close();
            }
        }).bounds(startX, buttonY, 75, 20).build());

        addDrawableChild(ButtonWidget.builder(GuiUtils.styled("NO"), button -> close())
                .bounds(startX + 85, buttonY, 75, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        int x = (width - PANEL_WIDTH) / 2;
        int y = (height - PANEL_HEIGHT) / 2;

        RoundedRectState.draw(context, x, y, PANEL_WIDTH, PANEL_HEIGHT, Theme.RADIUS, Theme.BG);
        RoundedRectState.border(context, x, y, PANEL_WIDTH, PANEL_HEIGHT, Theme.RADIUS, Theme.BORDER_THICKNESS, Theme.BORDER);

        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Delete profile?"), width / 2, y + 12, Theme.TEXT);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(profile), width / 2, y + 27, Theme.TEXT);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("This cannot be undone!"), width / 2, y + 43, Theme.TEXT);

        super.render(context, mouseX, mouseY, deltaTicks);
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }
}