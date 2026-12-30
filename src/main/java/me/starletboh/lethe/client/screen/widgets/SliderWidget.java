package me.starletboh.lethe.client.screen.widgets;

import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public abstract class SliderWidget extends ClickableWidget.InactivityIndicatingWidget {
    protected static final int TEXT_MARGIN = 2;
    public static final int DEFAULT_HEIGHT = 20;
    protected static final int HANDLE_WIDTH = 8;
    protected double value;
    protected boolean canChangeValue;
    private boolean dragging;

    public SliderWidget(int x, int y, int width, int height, Text message, double initialValue) {
        super(x, y, width, height, message);
        this.value = initialValue;
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        builder.put(NarrationPart.TITLE, getNarrationMessage(this.getMessage()));
        if (this.active) {
            if (this.isFocused()) {
                builder.put(NarrationPart.USAGE, Text.translatable(
                        this.canChangeValue
                                ? "narration.slider.usage.focused"
                                : "narration.slider.usage.focused.keyboard_cannot_change_value"
                ));
            } else {
                builder.put(NarrationPart.USAGE, Text.translatable("narration.slider.usage.hovered"));
            }
        }
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        int x = this.getX();
        int y = this.getY();
        boolean hover = mouseX >= x && mouseX < x + this.width
                && mouseY >= y && mouseY < y + this.getHeight();

        RoundedRectState.draw(context, x, y, this.width, this.height,
                Theme.RADIUS, hover ? Theme.BG_HOVER : Theme.BG);
        RoundedRectState.border(context, x, y, this.width, this.height,
                Theme.RADIUS, Theme.BORDER_THICKNESS, Theme.BORDER);

        int handleX = x + (int) (this.value * (double) (this.width - HANDLE_WIDTH));
        RoundedRectState.border(context, handleX, y, HANDLE_WIDTH, this.height,
                Theme.RADIUS, Theme.BORDER_THICKNESS, hover ? Theme.BORDER_HOVER : Theme.BORDER);

        MinecraftClient client = MinecraftClient.getInstance();
        int textX = x + this.width / 2;
        int textY = y + (this.height - 8) / 2;
        context.drawCenteredTextWithShadow(client.textRenderer, this.getMessage(), textX, textY, Theme.TEXT);
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        this.dragging = this.active;
        this.setValueFromMouse(click);
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        this.canChangeValue = focused;
    }

    public boolean keyPressed(KeyInput keyInput) {
        int key = keyInput.key();
        if (key == 257 || key == 32 || key == 335) {
            this.canChangeValue = !this.canChangeValue;
            return true;
        }
        if (this.canChangeValue) {
            boolean left = key == 263;
            boolean right = key == 262;
            if (left || right) {
                double direction = left ? -1.0D : 1.0D;
                this.setValue(this.value + direction / (double) (this.width - HANDLE_WIDTH));
                return true;
            }
        }
        return false;
    }

    private void setValueFromMouse(Click click) {
        this.setValue((click.x() - (double) (this.getX() + 4)) / (double) (this.width - HANDLE_WIDTH));
    }

    protected void setValue(double newValue) {
        double oldValue = this.value;
        this.value = Math.clamp(newValue, 0.0D, 1.0D);
        if (oldValue != this.value) {
            this.applyValue();
        }
        this.updateMessage();
    }

    @Override
    protected void onDrag(Click click, double dx, double dy) {
        this.setValueFromMouse(click);
        super.onDrag(click, dx, dy);
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
    }

    @Override
    public void onRelease(Click click) {
        this.dragging = false;
        super.playDownSound(MinecraftClient.getInstance().getSoundManager());
    }

    protected abstract void updateMessage();

    protected abstract void applyValue();
}