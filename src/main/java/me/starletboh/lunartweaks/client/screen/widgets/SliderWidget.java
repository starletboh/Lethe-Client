package me.starletboh.lunartweaks.client.screen.widgets;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import me.starletboh.lunartweaks.client.render.RoundedRectState;
import me.starletboh.lunartweaks.client.screen.Theme;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiGraphicsExtractor.HoveredTextEffects;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

@Environment(EnvType.CLIENT)
public abstract class SliderWidget extends AbstractWidget.WithInactiveMessage {

    protected static final int TEXT_MARGIN = 2;
    public static final int DEFAULT_HEIGHT = 20;
    protected static final int HANDLE_WIDTH = 8;
    private static final int HANDLE_HALF_WIDTH = 4;
    protected double value;
    protected boolean canChangeValue;
    private boolean dragging;

    public SliderWidget(final int x, final int y, final int width, final int height, final Component message, final double initialValue) {
        super(x, y, width, height, message);
        this.value = initialValue;
    }



    protected MutableComponent createNarrationMessage() {
        return Component.translatable("gui.narrate.slider", new Object[]{this.getMessage()});
    }

    public void updateWidgetNarration(final NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, this.createNarrationMessage());
        if (this.active) {
            if (this.isFocused()) {
                if (this.canChangeValue) {
                    output.add(NarratedElementType.USAGE, Component.translatable("narration.slider.usage.focused"));
                } else {
                    output.add(NarratedElementType.USAGE, Component.translatable("narration.slider.usage.focused.keyboard_cannot_change_value"));
                }
            } else {
                output.add(NarratedElementType.USAGE, Component.translatable("narration.slider.usage.hovered"));
            }
        }

    }

    public void extractWidgetRenderState(final @NonNull GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
        boolean hover = mouseX >= this.getX() && mouseX < this.getX() + this.width
                && mouseY >= this.getY()  && mouseY < this.getY() + this.getHeight();
        RoundedRectState.draw(graphics, this.getX(), this.getY(), this.getWidth(), this.getHeight(), Theme.RADIUS, hover ? Theme.BG_HOVER : Theme.BG);
        RoundedRectState.border(graphics, this.getX(), this.getY(), this.getWidth(), this.getHeight(), Theme.RADIUS, Theme.BORDER_THICKNESS, Theme.BORDER);


        RoundedRectState.border(graphics,  this.getX() + (int)(this.value * (double)(this.width - 8)), this.getY(), 8, this.getHeight(), Theme.RADIUS, Theme.BORDER_THICKNESS ,hover ? Theme.BORDER_HOVER : Theme.BORDER);

        this.extractScrollingStringOverContents(graphics.textRendererForWidget(this, HoveredTextEffects.NONE), this.getMessage(), 2);
        this.handleCursor(graphics);
    }

    protected void handleCursor(final GuiGraphicsExtractor graphics) {
        if (this.isHovered()) {
            graphics.requestCursor(this.isActive() ? (this.dragging ? CursorTypes.RESIZE_EW : CursorTypes.POINTING_HAND) : CursorTypes.NOT_ALLOWED);
        }

    }

    public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
        this.dragging = this.active;
        this.setValueFromMouse(event);
    }

    public void setFocused(final boolean focused) {
        super.setFocused(focused);
        if (!focused) {
            this.canChangeValue = false;
        } else {
            InputType lastInputType = Minecraft.getInstance().getLastInputType();
            if (lastInputType == InputType.MOUSE || lastInputType == InputType.KEYBOARD_TAB) {
                this.canChangeValue = true;
            }

        }
    }

    public boolean keyPressed(final KeyEvent event) {
        if (event.isSelection()) {
            this.canChangeValue = !this.canChangeValue;
            return true;
        } else {
            if (this.canChangeValue) {
                boolean left = event.isLeft();
                boolean right = event.isRight();
                if (left || right) {
                    float direction = left ? -1.0F : 1.0F;
                    this.setValue(this.value + (double)(direction / (float)(this.width - 8)));
                    return true;
                }
            }

            return false;
        }
    }

    private void setValueFromMouse(final MouseButtonEvent event) {
        this.setValue((event.x() - (double)(this.getX() + 4)) / (double)(this.width - 8));
    }

    protected void setValue(final double newValue) {
        double oldValue = this.value;
        this.value = Mth.clamp(newValue, (double)0.0F, (double)1.0F);
        if (oldValue != this.value) {
            this.applyValue();
        }

        this.updateMessage();
    }

    protected void onDrag(final MouseButtonEvent event, final double dx, final double dy) {
        this.setValueFromMouse(event);
        super.onDrag(event, dx, dy);
    }

    public void playDownSound(final SoundManager soundManager) {
    }

    public void onRelease(final MouseButtonEvent event) {
        this.dragging = false;
        super.playDownSound(Minecraft.getInstance().getSoundManager());
    }

    protected abstract void updateMessage();

    protected abstract void applyValue();
}
