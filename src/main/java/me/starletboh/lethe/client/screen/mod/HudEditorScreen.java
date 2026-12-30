package me.starletboh.lethe.client.screen.mod;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.HudMod;
import me.starletboh.lethe.client.mods.Mod;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditorScreen extends Screen {
    private static final int MIN_GRID = 4, MAX_GRID = 40;
    private static int gridSize = 10;

    private final Screen parent;
    private HudMod dragging;
    private double grabX, grabY;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD Editor"));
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
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        RoundedRectState.draw(context, 0, 0, width, height, 0, 0x66000000);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        super.render(context, mouseX, mouseY, deltaTicks);

        for (int x = 0; x < width; x += gridSize) RoundedRectState.draw(context, x, 0, 1, height, 0, 0x30FFFFFF);
        for (int y = 0; y < height; y += gridSize) RoundedRectState.draw(context, 0, y, width, 1, 0, 0x30FFFFFF);

        HudMod hovered = dragging != null ? dragging : modAt(mouseX, mouseY);

        for (Mod mod : ModManager.getRegisteredMods()) {
            if (!(mod instanceof HudMod hud) || !hud.isEnabled()) continue;

            hud.renderHud(context);
            RoundedRectState.border(
                    context,
                    hud.getX(),
                    hud.getY(),
                    boxW(hud),
                    boxH(hud),
                    0,
                    1,
                    hud == hovered ? Theme.BORDER_HOVER : Theme.BORDER
            );
        }

        if (hovered != null) {
            context.drawTooltip(textRenderer, Text.literal(hovered.getName()), mouseX, mouseY);
        }
        context.drawCenteredTextWithShadow(textRenderer,
                "Grid: " + gridSize + "  |  Scroll to zoom, Shift for free move",
                width / 2, height - 14, Theme.TEXT_MUTED);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        HudMod mod = modAt(click.x(), click.y());
        if (mod == null) return super.mouseClicked(click, doubled);

        int button = click.buttonInfo().button();
        if (button == 0) {
            dragging = mod;
            grabX = click.x() - mod.getX();
            grabY = click.y() - mod.getY();
        } else if (button == 1) {
            MinecraftClient client = MinecraftClient.getInstance();
            mod.createSettingsScreen(LetheClient.getScreen());
        }
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double dragX, double dragY) {
        if (dragging == null) return super.mouseDragged(click, dragX, dragY);

        int x = (int) Math.round(click.x() - grabX);
        int y = (int) Math.round(click.y() - grabY);

        if (!click.hasShift()) {
            x = Math.round(x / (float) gridSize) * gridSize;
            y = Math.round(y / (float) gridSize) * gridSize;
        }

        dragging.setX(Math.clamp(x, 0, Math.max(0, width - boxW(dragging))));
        dragging.setY(Math.clamp(y, 0, Math.max(0, height - boxH(dragging))));
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        gridSize = Math.clamp(gridSize + (int) Math.signum(verticalAmount) * 2L, MIN_GRID, MAX_GRID);
        return true;
    }

    @Override
    public void close() {
        ModManager.save();
        MinecraftClient.getInstance().setScreen(parent);
    }
}