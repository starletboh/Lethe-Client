package me.starletboh.lunartweaks.client.screen.widgets;

import me.starletboh.lunartweaks.client.render.RoundedRectState;
import me.starletboh.lunartweaks.client.screen.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

public class WindowWidget extends AbstractWidget {
    private static final int TITLE = 18, PAD = 6, BTN = 14;

    public interface Preview {
        void draw(GuiGraphicsExtractor g, int x, int y);
    }

    private final List<AbstractWidget> content = new ArrayList<>();
    private final Preview preview;
    private final int previewW, previewH;
    private AbstractWidget pressed, focused;
    private boolean moving;
    private double grabX, grabY;

    public WindowWidget(int x, int y, int width, Component title,
                        int previewW, int previewH, Preview preview) {
        super(x, y, width, TITLE + PAD, title);
        this.previewW = previewW;
        this.previewH = previewH;
        this.preview = preview;
    }

    public WindowWidget add(AbstractWidget widget) {
        content.add(widget);
        width = Math.max(width, widget.getWidth() + PAD * 2);
        height += widget.getHeight() + PAD;
        return this;
    }

    private void layout() {
        int y = getY() + TITLE + PAD;
        for (AbstractWidget w : content) {
            w.setPosition(getX() + PAD, y);
            y += w.getHeight() + PAD;
        }
    }

    private boolean over(double mx, double my, int x) {
        return mx >= x && mx < x + BTN && my >= getY() + 2 && my < getY() + 2 + BTN;
    }

    private int closeX() { return getX() + width - BTN - 2; }
    private int eyeX() { return closeX() - BTN - 2; }

    @Override
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        var font = Minecraft.getInstance().font;
        layout();

        RoundedRectState.draw(g, getX(), getY(), width, height, Theme.RADIUS, Theme.BG);
        RoundedRectState.border(g, getX(), getY(), width, height, Theme.RADIUS, 1, Theme.BORDER);
        g.text(font, getMessage(), getX() + PAD, getY() + 5, Theme.TEXT);
        g.centeredText(font, "👁", eyeX() + BTN / 2, getY() + 5,
                over(mouseX, mouseY, eyeX()) ? Theme.TEXT : Theme.TEXT_MUTED);
        g.centeredText(font, "✕", closeX() + BTN / 2, getY() + 5,
                over(mouseX, mouseY, closeX()) ? Theme.TEXT : Theme.TEXT_MUTED);

        for (AbstractWidget w : content) w.extractRenderState(g, mouseX, mouseY, a);

        if (over(mouseX, mouseY, eyeX())) {
            g.nextStratum();
            int px = getX() + width + 4;
            if (px + previewW + 8 > g.guiWidth()) px = getX() - previewW - 12;
            RoundedRectState.draw(g, px, getY(), previewW + 8, previewH + 8, Theme.RADIUS, Theme.BG_HOVER);
            preview.draw(g, px + 4, getY() + 4);
        }
    }

    @Override
    public void onClick(@NonNull MouseButtonEvent event, boolean doubleClick) {
        layout();
        pressed = null;
        setContentFocus(null);

        if (over(event.x(), event.y(), closeX())) {
            visible = active = false;
        } else if (event.y() < getY() + TITLE) {
            moving = !over(event.x(), event.y(), eyeX());
            grabX = event.x() - getX();
            grabY = event.y() - getY();
        } else {
            for (AbstractWidget w : content) {
                if (w.mouseClicked(event, doubleClick)) {
                    pressed = w;
                    setContentFocus(w);
                    break;
                }
            }
        }
    }

    private void setContentFocus(AbstractWidget widget) {
        if (focused != null) focused.setFocused(false);
        focused = widget;
        if (focused != null) focused.setFocused(true);
    }

    @Override
    public void onDrag(@NonNull MouseButtonEvent event, double dragX, double dragY) {
        if (moving) setPosition((int) (event.x() - grabX), (int) (event.y() - grabY));
        else if (pressed != null) pressed.mouseDragged(event, dragX, dragY);
    }

    @Override
    public void onRelease(@NonNull MouseButtonEvent event) {
        if (pressed != null) pressed.mouseReleased(event);
        pressed = null;
        moving = false;
    }

    @Override
    public boolean keyPressed(@NonNull KeyEvent event) {
        return focused != null && focused.keyPressed(event);
    }

    @Override
    public boolean charTyped(@NonNull CharacterEvent event) {
        return focused != null && focused.charTyped(event);
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}