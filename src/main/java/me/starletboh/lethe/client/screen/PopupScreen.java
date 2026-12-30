package me.starletboh.lethe.client.screen;

import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.widgets.IconButton;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

import java.util.List;

public class PopupScreen extends Screen {
    private static final int TITLE = 30, PAD = 8;

    private final Screen parent;
    private final List<ClickableWidget> content;
    private int boxX, boxY, boxW, boxH;

    public PopupScreen(Text title, Screen parent, ClickableWidget... content) {
        super(title);
        this.parent = parent;
        this.content = List.of(content);
    }

    @Override
    protected void init() {
        boxW = 120;
        boxH = TITLE;
        for (ClickableWidget w : content) {
            boxW = Math.max(boxW, w.getWidth() + PAD * 2);
            boxH += w.getHeight() + PAD;
        }
        boxX = (width - boxW) / 2;
        boxY = (height - boxH) / 2;

        int y = boxY + TITLE;
        for (ClickableWidget w : content) {
            w.setPosition(boxX + (boxW - w.getWidth()) / 2, y);
            addDrawableChild(w);
            y += w.getHeight() + PAD;
        }

        addDrawableChild(new IconButton(
                boxX + 5,
                boxY + 5,
                "back",
                Text.literal("Close"),
                this::close,
                Text.empty(),
                false
        ));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (parent != null) {
            parent.render(context, -1, -1, delta);
        }

        RoundedRectState.draw(context, 0, 0, width, height, 0, 0x99000000);

        RoundedRectState.draw(context, boxX, boxY, boxW, boxH, Theme.RADIUS, Theme.BG);
        RoundedRectState.border(context, boxX, boxY, boxW, boxH, Theme.RADIUS, Theme.BORDER_THICKNESS, Theme.BORDER);

        context.drawCenteredTextWithShadow(textRenderer, title, boxX + boxW / 2, boxY + 11, Theme.TEXT);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void close() {
        ModManager.save();
        if (client != null) {
            client.setScreen(parent);
        }
    }
}