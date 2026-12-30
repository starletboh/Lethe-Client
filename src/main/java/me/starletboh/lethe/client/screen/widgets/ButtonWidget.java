package me.starletboh.lethe.client.screen.widgets;

import me.starletboh.lethe.client.render.GuiUtils;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.input.AbstractInput;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

@Environment(EnvType.CLIENT)
public abstract class ButtonWidget extends PressableWidget {
    public static final int SMALL_WIDTH = 120;
    public static final int DEFAULT_WIDTH = 150;
    public static final int BIG_WIDTH = 200;
    public static final int DEFAULT_HEIGHT = 20;
    public static final int DEFAULT_SPACING = 8;
    protected static final CreateNarration DEFAULT_NARRATION = Supplier::get;
    protected final OnPress onPress;
    protected final CreateNarration createNarration;

    public static Builder builder(Text message, OnPress onPress) {
        return new Builder(message, onPress);
    }

    protected ButtonWidget(int x, int y, int width, int height, Text message, OnPress onPress, CreateNarration createNarration) {
        super(x, y, width, height, message);
        this.onPress = onPress;
        this.createNarration = createNarration;
    }

    @Override
    public void onPress(AbstractInput input) {
        this.onPress.onPress(this);
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        this.onPress(click);
    }

    protected MutableText getNarrationMessage() {
        return this.createNarration.createNarrationMessage(() -> Text.translatable("gui.narrate.button", this.getMessage()));
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        builder.put(NarrationPart.TITLE, this.getNarrationMessage());
        if (this.active) {
            builder.put(NarrationPart.USAGE, Text.translatable(
                    this.isFocused() ? "narration.button.usage.focused" : "narration.button.usage.hovered"
            ));
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Plain extends ButtonWidget {
        protected Plain(int x, int y, int width, int height, Text message, OnPress onPress, CreateNarration createNarration) {
            super(x, y, width, height, message, onPress, createNarration);
        }

        public static Text styled(Text text) {
            return text.copy().styled(style -> style.withFont(GuiUtils.FONT));
        }

        @Override
        protected void drawIcon(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
            boolean hover = mouseX >= this.getX() && mouseX < this.getX() + this.width
                    && mouseY >= this.getY() && mouseY < this.getY() + this.getHeight();
            RoundedRectState.draw(context, this.getX(), this.getY(), this.width, this.height,
                    Theme.RADIUS, hover ? Theme.BG_HOVER : Theme.BG);
            RoundedRectState.border(context, this.getX(), this.getY(), this.width, this.height,
                    Theme.RADIUS, Theme.BORDER_THICKNESS, hover ? Theme.BORDER_HOVER : Theme.BORDER);

            Text text = styled(getMessage());
            TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
            int textWidth = textRenderer.getWidth(text);
            int textHeight = textRenderer.fontHeight;

            context.drawText(
                    textRenderer,
                    text,
                    this.getX() + (this.width - textWidth) / 2,
                    this.getY() + (this.height - textHeight) / 2,
                    Theme.TEXT,
                    false
            );
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private final Text message;
        private final OnPress onPress;
        private @Nullable Tooltip tooltip;
        private int x;
        private int y;
        private int width = 150;
        private int height = 20;
        private CreateNarration createNarration;

        public Builder(Text message, OnPress onPress) {
            this.createNarration = ButtonWidget.DEFAULT_NARRATION;
            this.message = message;
            this.onPress = onPress;
        }

        public Builder pos(int x, int y) {
            this.x = x;
            this.y = y;
            return this;
        }

        public Builder width(int width) {
            this.width = width;
            return this;
        }

        public Builder size(int width, int height) {
            this.width = width;
            this.height = height;
            return this;
        }

        public Builder bounds(int x, int y, int width, int height) {
            return this.pos(x, y).size(width, height);
        }

        public Builder tooltip(@Nullable Tooltip tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        public Builder createNarration(CreateNarration createNarration) {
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
        MutableText createNarrationMessage(Supplier<MutableText> defaultNarrationSupplier);
    }

    @Environment(EnvType.CLIENT)
    public interface OnPress {
        void onPress(ButtonWidget button);
    }
}