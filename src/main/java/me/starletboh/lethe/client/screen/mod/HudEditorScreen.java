package me.starletboh.lethe.client.screen.mod;

import com.mojang.blaze3d.platform.InputConstants;
import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.HudMod;
import me.starletboh.lethe.client.mods.Mod;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class HudEditorScreen extends Screen {
    private static final int MIN_GRID = 4, MAX_GRID = 40;
    private static int gridSize = 10;

    private final Screen parent;
    private HudMod dragging;
    private double grabX, grabY;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("HUD Editor"));
        this.parent = parent;
    }


    private static int boxW(HudMod mod) {
        return (int) Math.max(8, mod.getBaseWidth() * mod.getScale());
    }

    private static int boxH(HudMod mod) {
        return (int) Math.max(8, mod.getBaseHeight() * mod.getScale());
    }
    private HudMod modAt(double x, double y) {

        for (Mod mod : ModManager.getRegisteredMods().reversed()) {
            if (mod instanceof HudMod hud && hud.isEnabled()
                    && x >= hud.getX() && x < hud.getX() + boxW(hud)
                    && y >= hud.getY() && y < hud.getY() + boxH(hud)) {
                return hud;
            }
        }
        return null;
    }


    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        g.fill(0, 0, width, height, 0x66000000);
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        super.extractRenderState(g, mouseX, mouseY, a);

        for (int x = 0; x < width; x += gridSize) g.fill(x, 0, x + 1, height, 0x30FFFFFF);
        for (int y = 0; y < height; y += gridSize) g.fill(0, y, width, y + 1, 0x30FFFFFF);

        HudMod hovered = dragging != null ? dragging : modAt(mouseX, mouseY);

        for (Mod mod : ModManager.getRegisteredMods()) {
            if (!(mod instanceof HudMod hud) || !hud.isEnabled()) continue;

            hud.renderHud(g);
            RoundedRectState.border(
                    g,
                    hud.getX(),
                    hud.getY(),
                    boxW(hud),
                    boxH(hud),
                    2,
                    1,
                    hud == hovered ? Theme.BORDER_HOVER : Theme.BORDER
            );
        }

        if (hovered != null) {
            g.setTooltipForNextFrame(font, Component.literal(hovered.getName()), mouseX, mouseY);
        }
        g.centeredText(font, "Grid: " + gridSize + "  |  Scroll to zoom, Shift for free move",
                width / 2, height - 14, Theme.TEXT_MUTED);
    }

    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
        HudMod mod = modAt(event.x(), event.y());
        if (mod == null) return super.mouseClicked(event, doubleClick);

        if (event.buttonInfo().button() == InputConstants.MOUSE_BUTTON_LEFT) {
            dragging = mod;
            grabX = event.x() - mod.getX();
            grabY = event.y() - mod.getY();
        } else if (event.buttonInfo().button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            mod.createSettingsScreen(this);
        }
        return true;
    }

    @Override
    public boolean mouseDragged(@NonNull MouseButtonEvent event, double dragX, double dragY) {
        if (dragging == null) return super.mouseDragged(event, dragX, dragY);

        int x = (int) Math.round(event.x() - grabX);
        int y = (int) Math.round(event.y() - grabY);

        if (!event.hasShiftDown()) {
            x = Math.round(x / (float) gridSize) * gridSize;
            y = Math.round(y / (float) gridSize) * gridSize;
        }

        dragging.setX(Math.clamp(
                x, 0, Math.max(0, width - boxW(dragging))
        ));

        dragging.setY(Math.clamp(
                y, 0, Math.max(0, height - boxH(dragging))
        ));
        return true;
    }

    @Override
    public boolean mouseReleased(@NonNull MouseButtonEvent event) {
        dragging = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        gridSize = Math.clamp(gridSize + (int) Math.signum(scrollY) * 2L, MIN_GRID, MAX_GRID);
        return true;
    }

    @Override
    public void onClose() {
        ModManager.save();
        LetheClient.setScreen(parent);
    }
}