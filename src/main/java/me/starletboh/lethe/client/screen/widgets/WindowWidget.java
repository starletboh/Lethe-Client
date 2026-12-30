package me.starletboh.lethe.client.screen.widgets;

import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class WindowWidget extends ClickableWidget {
    private static final int TITLE = 18, PAD = 6, BTN = 14;

    public interface Preview {
        void draw(DrawContext context, int x, int y);
    }

    private final List<ClickableWidget> content = new ArrayList<>();
    private final Preview preview;
    private final int previewW, previewH;
    private ClickableWidget pressed, focused;
    private boolean moving;
    private double grabX, grabY;

    public WindowWidget(int x, int y, int width, Text title,
                        int previewW, int previewH, Preview preview) {
        super(x, y, width, TITLE + PAD, title);
        this.previewW = previewW;
        this.previewH = previewH;
        this.preview = preview;
    }

    public WindowWidget add(ClickableWidget widget) {
        content.add(widget);
        width = Math.max(width, widget.getWidth() + PAD * 2);
        height += widget.getHeight() + PAD;
        return this;
    }

    private void layout() {
        int y = getY() + TITLE + PAD;
        for (ClickableWidget w : content) {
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
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        layout();

        int x = getX();
        int y = getY();

        RoundedRectState.draw(context, x, y, width, height, Theme.RADIUS, Theme.BG);
        RoundedRectState.border(context, x, y, width, height, Theme.RADIUS, Theme.BORDER_THICKNESS, Theme.BORDER);

        context.drawText(client.textRenderer, getMessage(), x + PAD, y + 5, Theme.TEXT, false);
        context.drawCenteredTextWithShadow(client.textRenderer, "👁", eyeX() + BTN / 2, y + 5,
                over(mouseX, mouseY, eyeX()) ? Theme.TEXT : Theme.TEXT_MUTED);
        context.drawCenteredTextWithShadow(client.textRenderer, "✕", closeX() + BTN / 2, y + 5,
                over(mouseX, mouseY, closeX()) ? Theme.TEXT : Theme.TEXT_MUTED);

        for (ClickableWidget w : content) w.render(context, mouseX, mouseY, delta);

        if (preview != null && over(mouseX, mouseY, eyeX())) {
            int px = x + width + 4;
            if (px + previewW + 8 > context.getScaledWindowWidth()) px = x - previewW - 12;
            RoundedRectState.draw(context, px, y, previewW + 8, previewH + 8, Theme.RADIUS, Theme.BG_HOVER);
            RoundedRectState.border(context, px, y, previewW + 8, previewH + 8, Theme.RADIUS, Theme.BORDER_THICKNESS, Theme.BORDER);
            preview.draw(context, px + 4, y + 4);
        }
    }

    @Override
    public void onClick(Click event, boolean doubled) {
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
            for (ClickableWidget w : content) {
                if (w.mouseClicked(event, doubled)) {
                    pressed = w;
                    setContentFocus(w);
                    break;
                }
            }
        }
    }

    @Override
    protected void onDrag(Click event, double deltaX, double deltaY) {
        if (moving) setPosition((int) (event.x() - grabX), (int) (event.y() - grabY));
        else if (pressed != null) pressed.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public void onRelease(Click event) {
        if (pressed != null) pressed.mouseReleased(event);
        pressed = null;
        moving = false;
    }

    private void setContentFocus(ClickableWidget widget) {
        if (focused != null) focused.setFocused(false);
        focused = widget;
        if (focused != null) focused.setFocused(true);
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        return focused != null && focused.keyPressed(keyInput);
    }

    @Override
    public boolean charTyped(CharInput chr) {
        return focused != null && focused.charTyped(chr);
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}