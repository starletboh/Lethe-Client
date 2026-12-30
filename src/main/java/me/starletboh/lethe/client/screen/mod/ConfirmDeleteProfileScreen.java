
package me.starletboh.lethe.client.screen.mod;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.render.GuiUtils;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import me.starletboh.lethe.client.screen.widgets.ButtonWidget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.jspecify.annotations.NonNull;

public class ConfirmDeleteProfileScreen extends Screen {

    private final Screen parent;
    private final String profile;

    private static final int PANEL_WIDTH = 230;
    private static final int PANEL_HEIGHT = 105;

    public ConfirmDeleteProfileScreen(
            String profile,
            Screen parent
    ) {
        super(Component.literal("Delete Profile"));
        this.profile = profile;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int centerY = height / 2;

        int startX = centerX - 80;
        int buttonY = centerY + 18;

        addRenderableWidget(ButtonWidget.builder(GuiUtils.styled("YES"), button -> {
                            if (ModManager.deleteProfile(profile)) {
                                if (parent instanceof ProfileScreen screen) {
                                    screen.refreshProfiles();
                                }

                                LetheClient.setScreen(parent);
                            }}).bounds(startX, buttonY, 75, 20).build());

        addRenderableWidget(ButtonWidget.builder(GuiUtils.styled("NO"), button -> LetheClient.setScreen(parent)).
                bounds(startX + 85, buttonY, 75, 20).build());
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int x = (width - PANEL_WIDTH) / 2;
        int y = (height - PANEL_HEIGHT) / 2;

        RoundedRectState.draw(graphics, x, y, PANEL_WIDTH, PANEL_HEIGHT, Theme.RADIUS, Theme.BG);

        RoundedRectState.border(graphics, x, y, PANEL_WIDTH, PANEL_HEIGHT, Theme.RADIUS, Theme.BORDER_THICKNESS, Theme.BORDER);

        graphics.centeredText(font, Component.literal("Delete profile?"), width / 2, y + 12, Theme.TEXT);

        graphics.centeredText(font, Component.literal(profile), width / 2, y + 27, Theme.TEXT);

        graphics.centeredText(font, Component.literal("This cannot be undone!"), width / 2, y + 43, Theme.TEXT);


        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        LetheClient.setScreen(parent);
    }
}
