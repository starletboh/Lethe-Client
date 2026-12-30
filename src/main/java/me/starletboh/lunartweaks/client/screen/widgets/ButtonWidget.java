package me.starletboh.lunartweaks.client.screen.widgets;

import java.util.function.Supplier;

import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.render.GuiUtils;
import me.starletboh.lunartweaks.client.render.RoundedRectState;
import me.starletboh.lunartweaks.client.screen.Theme;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiGraphicsExtractor.HoveredTextEffects;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public abstract class ButtonWidget extends AbstractButton {
    public static final int SMALL_WIDTH = 120;
    public static final int DEFAULT_WIDTH = 150;
    public static final int BIG_WIDTH = 200;
    public static final int DEFAULT_HEIGHT = 20;
    public static final int DEFAULT_SPACING = 8;
    protected static final CreateNarration DEFAULT_NARRATION = (defaultNarrationSupplier) -> (MutableComponent)defaultNarrationSupplier.get();
    protected final OnPress onPress;
    protected final CreateNarration createNarration;

    public static Builder builder(final Component message, final OnPress onPress) {
        return new Builder(message, onPress);
    }

    protected ButtonWidget(final int x, final int y, final int width, final int height, final Component message, final OnPress onPress, final CreateNarration createNarration) {
        super(x, y, width, height, message);
        this.onPress = onPress;
        this.createNarration = createNarration;
    }

    public void onPress(final InputWithModifiers input) {
        this.onPress.onPress(this);
    }

    protected MutableComponent createNarrationMessage() {
        return this.createNarration.createNarrationMessage(() -> super.createNarrationMessage());
    }

    public void updateWidgetNarration(final NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }

    @Environment(EnvType.CLIENT)
    public static class Plain extends ButtonWidget {
        protected Plain(final int x, final int y, final int width, final int height, final Component message, final OnPress onPress, final CreateNarration createNarration) {
            super(x, y, width, height, message, onPress, createNarration);
        }
        public static Component styled(Component component) {
            return component.copy()
                    .withStyle(style -> style.withFont(GuiUtils.FONT));
        }
        protected void extractContents(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
            boolean hover = mouseX >= this.getX() && mouseX < this.getX() + this.width
                    && mouseY >= this.getY()  && mouseY < this.getY() + this.getHeight();
            RoundedRectState.draw(graphics, this.getX(), this.getY(), this.width, this.height, Theme.RADIUS, hover ? Theme.BG_HOVER : Theme.BG);
            RoundedRectState.border(graphics, this.getX(), this.getY(), this.width, this.height, Theme.RADIUS, Theme.BORDER_THICKNESS, hover ? Theme.BORDER_HOVER : Theme.BORDER);
            Component text = styled(getMessage());

            int textWidth = LunartweaksClient.MC.font.width(text);
            int textHeight = LunartweaksClient.MC.font.lineHeight;

            graphics.text(
                    LunartweaksClient.MC.font,
                    text,
                    this.getX() + (this.width - textWidth) / 2,
                    this.getY() + (this.height - textHeight) / 2,
                    Theme.TEXT
            );


        }
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private final Component message;
        private final OnPress onPress;
        private @Nullable Tooltip tooltip;
        private int x;
        private int y;
        private int width = 150;
        private int height = 20;
        private CreateNarration createNarration;

        public Builder(final Component message, final OnPress onPress) {
            this.createNarration = ButtonWidget.DEFAULT_NARRATION;
            this.message = message;
            this.onPress = onPress;
        }

        public Builder pos(final int x, final int y) {
            this.x = x;
            this.y = y;
            return this;
        }

        public Builder width(final int width) {
            this.width = width;
            return this;
        }

        public Builder size(final int width, final int height) {
            this.width = width;
            this.height = height;
            return this;
        }

        public Builder bounds(final int x, final int y, final int width, final int height) {
            return this.pos(x, y).size(width, height);
        }

        public Builder tooltip(final @Nullable Tooltip tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        public Builder createNarration(final CreateNarration createNarration) {
            this.createNarration = createNarration;
            return this;
        }

        public ButtonWidget build() {
            ButtonWidget button = new Plain(this.x, this.y, this.width, this.height, this.message, this.onPress, this.createNarration);
            button.setTooltip(this.tooltip);
            return button;
        }
    }

    @Environment(EnvType.CLIENT)
    public interface CreateNarration {
        MutableComponent createNarrationMessage(Supplier<MutableComponent> defaultNarrationSupplier);
    }

    @Environment(EnvType.CLIENT)
    public interface OnPress {
        void onPress(final ButtonWidget button);
    }
}
