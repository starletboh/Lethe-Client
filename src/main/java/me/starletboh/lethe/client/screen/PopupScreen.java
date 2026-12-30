package me.starletboh.lethe.client.screen;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.widgets.IconButton;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class PopupScreen extends Screen {
    private static final int TITLE = 30, PAD = 8;

    private final Screen parent;
    private final List<AbstractWidget> content;
    private int boxX, boxY, boxW, boxH;

    public PopupScreen(Component title, Screen parent, AbstractWidget... content) {
        super(title);
        this.parent = parent;
        this.content = List.of(content);
    }

    @Override
    protected void init() {
        boxW = 120;
        boxH = TITLE;
        for (AbstractWidget w : content) {
            boxW = Math.max(boxW, w.getWidth() + PAD * 2);
            boxH += w.getHeight() + PAD;
        }
        boxX = (width - boxW) / 2;
        boxY = (height - boxH) / 2;

        int y = boxY + TITLE;
        for (AbstractWidget w : content) {
            w.setPosition(boxX + (boxW - w.getWidth()) / 2, y);
            addRenderableWidget(w);
            y += w.getHeight() + PAD;
        }


        addRenderableWidget(new IconButton(boxX + 5, boxY + 5, "back",
                Component.literal("Close"), this::onClose, Component.empty(), false));
    }


    @Override
    public void extractBackground(final GuiGraphicsExtractor g) {
        if (parent != null) {
            Screen.extractBackgroundScreen(g, parent);
            g.nextStratum();
        }

        g.fillGradient(0, 0, width, height, 0x99000000, 0x99000000);
        RoundedRectState.draw(g, boxX, boxY, boxW, boxH, 8, Theme.BG);
        RoundedRectState.border(g, boxX, boxY, boxW, boxH, 8, 1, Theme.BORDER);

        int textX = boxX + boxW / 2 - font.width(title) / 2;
        g.text(font, title, textX, boxY + 11, Theme.TEXT, false);
    }

    @Override
    public void onClose() {
        ModManager.save();
        LetheClient.setScreen(parent);
    }
}