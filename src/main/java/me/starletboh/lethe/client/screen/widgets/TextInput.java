package me.starletboh.lethe.client.screen.widgets;

import me.starletboh.lethe.client.screen.Theme;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.sound.SoundManager;

import net.minecraft.text.MutableText;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

import net.minecraft.util.Formatting;
import net.minecraft.util.StringHelper;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class TextInput extends ClickableWidget {
    public static final Style DEFAULT_HINT_STYLE = Style.EMPTY.withColor(Formatting.DARK_GRAY);

    private final TextRenderer textRenderer;
    private String value = "";
    private int maxLength = 32;
    private boolean bordered = true;
    private boolean canLoseFocus = true;
    private boolean isEditable = true;
    private boolean centered = false;
    private boolean textShadow = true;
    private int displayPos;
    private int cursorPos;
    private int highlightPos;
    private int textColor = -2039584;
    private int textColorUneditable = -9408400;
    private @Nullable String suggestion;
    private @Nullable Consumer<String> responder;
    private final List<TextFormatter> formatters = new ArrayList<>();
    private @Nullable Text hint;
    private long focusedTime = Util.getMeasuringTimeMs();
    private int textX;
    private int textY;

    public TextInput(TextRenderer textRenderer, int x, int y, int width, int height, Text narration) {
        this(textRenderer, x, y, width, height, null, narration);
    }

    public TextInput(TextRenderer textRenderer, int x, int y, int width, int height, @Nullable TextInput oldBox, Text narration) {
        super(x, y, width, height, narration);
        this.textRenderer = textRenderer;
        if (oldBox != null) {
            this.setValue(oldBox.getValue());
        }
        this.updateTextPosition();
    }

    public void setResponder(Consumer<String> responder) {
        this.responder = responder;
    }

    protected MutableText getNarrationMessage() {
        return Text.translatable("gui.narrate.editBox", this.getMessage(), this.value);
    }

    public void setValue(String value) {
        this.value = value.length() > this.maxLength ? value.substring(0, this.maxLength) : value;
        this.moveCursorToEnd(false);
        this.setHighlightPos(this.cursorPos);
        this.onValueChange(this.value);
    }

    public String getValue() {
        return this.value;
    }

    public String getHighlighted() {
        int start = Math.min(this.cursorPos, this.highlightPos);
        int end = Math.max(this.cursorPos, this.highlightPos);
        return this.value.substring(start, end);
    }

    @Override
    public void setX(int x) {
        super.setX(x);
        this.updateTextPosition();
    }

    @Override
    public void setY(int y) {
        super.setY(y);
        this.updateTextPosition();
    }

    public void insertText(String input) {
        int start = Math.min(this.cursorPos, this.highlightPos);
        int end = Math.max(this.cursorPos, this.highlightPos);
        int maxInsertionLength = this.maxLength - this.value.length() - (start - end);
        if (maxInsertionLength > 0) {
            String text = StringHelper.stripInvalidChars(input);
            int insertionLength = text.length();
            if (maxInsertionLength < insertionLength) {
                if (Character.isHighSurrogate(text.charAt(maxInsertionLength - 1))) {
                    maxInsertionLength--;
                }
                text = text.substring(0, maxInsertionLength);
                insertionLength = maxInsertionLength;
            }
            this.value = new StringBuilder(this.value).replace(start, end, text).toString();
            this.setCursorPosition(start + insertionLength);
            this.setHighlightPos(this.cursorPos);
            this.onValueChange(this.value);
        }
    }

    private void onValueChange(String value) {
        if (this.responder != null) {
            this.responder.accept(value);
        }
        this.updateTextPosition();
    }

    private void deleteText(int dir, boolean wholeWord) {
        if (wholeWord) {
            this.deleteWords(dir);
        } else {
            this.deleteChars(dir);
        }
    }

    public void deleteWords(int dir) {
        if (!this.value.isEmpty()) {
            if (this.highlightPos != this.cursorPos) {
                this.insertText("");
            } else {
                this.deleteCharsToPos(this.getWordPosition(dir));
            }
        }
    }

    public void deleteChars(int dir) {
        this.deleteCharsToPos(this.getCursorPos(dir));
    }

    public void deleteCharsToPos(int pos) {
        if (!this.value.isEmpty()) {
            if (this.highlightPos != this.cursorPos) {
                this.insertText("");
            } else {
                int start = Math.min(pos, this.cursorPos);
                int end = Math.max(pos, this.cursorPos);
                if (start != end) {
                    this.value = new StringBuilder(this.value).delete(start, end).toString();
                    this.setCursorPosition(start);
                    this.onValueChange(this.value);
                    this.moveCursorTo(start, false);
                }
            }
        }
    }

    public int getWordPosition(int dir) {
        return this.getWordPosition(dir, this.getCursorPosition());
    }

    private int getWordPosition(int dir, int from) {
        return this.getWordPosition(dir, from, true);
    }

    private int getWordPosition(int dir, int from, boolean stripSpaces) {
        int result = from;
        boolean reverse = dir < 0;
        int abs = Math.abs(dir);

        for (int i = 0; i < abs; i++) {
            if (!reverse) {
                int length = this.value.length();
                result = this.value.indexOf(32, result);
                if (result == -1) {
                    result = length;
                } else {
                    while (stripSpaces && result < length && this.value.charAt(result) == ' ') {
                        result++;
                    }
                }
            } else {
                while (stripSpaces && result > 0 && this.value.charAt(result - 1) == ' ') {
                    result--;
                }
                while (result > 0 && this.value.charAt(result - 1) != ' ') {
                    result--;
                }
            }
        }
        return result;
    }

    public void moveCursor(int dir, boolean hasShiftDown) {
        this.moveCursorTo(this.getCursorPos(dir), hasShiftDown);
    }

    private int getCursorPos(int dir) {
        return Util.moveCursor(this.value, this.cursorPos, dir);
    }

    public void moveCursorTo(int pos, boolean extendSelection) {
        this.setCursorPosition(pos);
        if (!extendSelection) {
            this.setHighlightPos(this.cursorPos);
        }
        this.updateTextPosition();
    }

    public void setCursorPosition(int pos) {
        this.cursorPos = Math.clamp(pos, 0, this.value.length());
        this.scrollTo(this.cursorPos);
    }

    public void moveCursorToStart(boolean hasShiftDown) {
        this.moveCursorTo(0, hasShiftDown);
    }

    public void moveCursorToEnd(boolean hasShiftDown) {
        this.moveCursorTo(this.value.length(), hasShiftDown);
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        if (!this.isSelected() || !this.isFocused()) {
            return false;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        int key = keyInput.key();
        boolean ctrl = keyInput.hasCtrlOrCmd();
        boolean shift = keyInput.hasShift();

        if (key == 259) {
            if (this.isEditable) {
                this.deleteText(-1, ctrl);
            }
            return true;
        } else if (key == 261) {
            if (this.isEditable) {
                this.deleteText(1, ctrl);
            }
            return true;
        } else if (key == 262) {
            this.moveCursorTo(ctrl ? this.getWordPosition(1) : this.getCursorPos(1), shift);
            return true;
        } else if (key == 263) {
            this.moveCursorTo(ctrl ? this.getWordPosition(-1) : this.getCursorPos(-1), shift);
            return true;
        } else if (key == 268) {
            this.moveCursorToStart(shift);
            return true;
        } else if (key == 269) {
            this.moveCursorToEnd(shift);
            return true;
        } else if (keyInput.isSelectAll()) {
            this.moveCursorToEnd(false);
            this.setHighlightPos(0);
            return true;
        } else if (keyInput.isCopy()) {
            client.keyboard.setClipboard(this.getHighlighted());
            return true;
        } else if (keyInput.isPaste()) {
            if (this.isEditable()) {
                this.insertText(client.keyboard.getClipboard());
            }
            return true;
        } else if (keyInput.isCut()) {
            client.keyboard.setClipboard(this.getHighlighted());
            if (this.isEditable()) {
                this.insertText("");
            }
            return true;
        }
        return false;
    }

    public boolean canConsumeInput() {
        return this.isSelected() && this.isFocused() && this.isEditable();
    }

    @Override
    public boolean charTyped(CharInput chr) {
        if (!this.canConsumeInput()) {
            return false;
        }
        if (StringHelper.isValidChar(chr.codepoint())) {
            if (this.isEditable) {
                this.insertText(Character.toString(chr.codepoint()));
            }
            return true;
        }
        return false;
    }

    private int findClickedPositionInText(Click click) {
        int positionInText = Math.min((int) Math.floor(click.x()) - this.textX, this.getInnerWidth());
        String displayed = this.value.substring(this.displayPos);
        return this.displayPos + this.textRenderer.trimToWidth(displayed, positionInText).length();
    }

    private void selectWord(Click click) {
        int clickedPosition = this.findClickedPositionInText(click);
        int wordStart = this.getWordPosition(-1, clickedPosition);
        int wordEnd = this.getWordPosition(1, clickedPosition);
        this.moveCursorTo(wordStart, false);
        this.moveCursorTo(wordEnd, true);
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        if (doubled) {
            this.selectWord(click);
        } else {
            this.moveCursorTo(this.findClickedPositionInText(click), click.hasShift());
        }
    }

    @Override
    protected void onDrag(Click click, double dx, double dy) {
        this.moveCursorTo(this.findClickedPositionInText(click), true);
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        if (!this.visible) {
            return;
        }

        boolean hover = mouseX >= this.getX() && mouseX < this.getX() + this.width
                && mouseY >= this.getY() && mouseY < this.getY() + this.height;
        context.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height,
                hover ? Theme.BG_HOVER : Theme.BG);
        if (this.bordered) {
            drawBorder(context, this.getX(), this.getY(), this.width, this.height, Theme.BORDER);
        }

        int color = this.isEditable ? this.textColor : this.textColorUneditable;
        int relCursorPos = this.cursorPos - this.displayPos;
        String displayed = this.textRenderer.trimToWidth(this.value.substring(this.displayPos), this.getInnerWidth());
        boolean cursorOnScreen = relCursorPos >= 0 && relCursorPos <= displayed.length();
        boolean showCursor = this.isFocused() && ((Util.getMeasuringTimeMs() - this.focusedTime) / 500 % 2 == 0) && cursorOnScreen;
        int drawX = this.textX;
        int relHighlightPos = Math.clamp(this.highlightPos - this.displayPos, 0, displayed.length());

        if (!displayed.isEmpty()) {
            String half = cursorOnScreen ? displayed.substring(0, relCursorPos) : displayed;
            OrderedText ordered = this.applyFormat(half, this.displayPos);
            context.drawText(this.textRenderer, ordered, drawX, this.textY, color, this.textShadow);
            drawX += this.textRenderer.getWidth(ordered) + 1;
        }

        boolean insert = this.cursorPos < this.value.length() || this.value.length() >= this.getMaxLength();
        int cursorX = drawX;
        if (!cursorOnScreen) {
            cursorX = relCursorPos > 0 ? this.textX + this.width : this.textX;
        } else if (insert) {
            cursorX--;
            drawX--;
        }

        if (!displayed.isEmpty() && cursorOnScreen && relCursorPos < displayed.length()) {
            context.drawText(this.textRenderer, this.applyFormat(displayed.substring(relCursorPos), this.cursorPos),
                    drawX, this.textY, color, this.textShadow);
        }

        if (this.hint != null && displayed.isEmpty() && !this.isFocused()) {
            context.drawText(this.textRenderer, this.hint, drawX, this.textY, color, false);
        }

        if (!insert && this.suggestion != null) {
            context.drawText(this.textRenderer, this.suggestion, cursorX - 1, this.textY, -8355712, this.textShadow);
        }

        if (relHighlightPos != relCursorPos) {
            int highlightX = this.textX + this.textRenderer.getWidth(displayed.substring(0, relHighlightPos));
            int left = Math.min(cursorX, this.getX() + this.width);
            int right = Math.min(highlightX - 1, this.getX() + this.width);
            context.fill(left, this.textY - 1, right, this.textY + 1 + 9, 0x803399FF);
        }

        if (showCursor) {
            if (insert) {
                context.fill(cursorX, this.textY - 1, cursorX + 1, this.textY + 1 + 9, color);
            } else {
                context.drawText(this.textRenderer, "_", cursorX, this.textY, color, this.textShadow);
            }
        }
    }

    private OrderedText applyFormat(String text, int offset) {
        for (TextFormatter formatter : this.formatters) {
            OrderedText formatted = formatter.format(text, offset);
            if (formatted != null) {
                return formatted;
            }
        }
        return OrderedText.styledForwardsVisitedString(text, Style.EMPTY);
    }

    private void updateTextPosition() {
        if (this.textRenderer != null) {
            String displayed = this.textRenderer.trimToWidth(this.value.substring(this.displayPos), this.getInnerWidth());
            this.textX = this.getX() + (this.isCentered()
                    ? (this.getWidth() - this.textRenderer.getWidth(displayed)) / 2
                    : (this.bordered ? 4 : 0));
            this.textY = this.bordered ? this.getY() + (this.height - 8) / 2 : this.getY();
        }
    }

    public void setMaxLength(int maxLength) {
        this.maxLength = maxLength;
        if (this.value.length() > maxLength) {
            this.value = this.value.substring(0, maxLength);
            this.onValueChange(this.value);
        }
    }

    private int getMaxLength() {
        return this.maxLength;
    }

    public int getCursorPosition() {
        return this.cursorPos;
    }

    public boolean isBordered() {
        return this.bordered;
    }

    public void setBordered(boolean bordered) {
        this.bordered = bordered;
        this.updateTextPosition();
    }

    public void setTextColor(int textColor) {
        this.textColor = textColor;
    }

    public void setTextColorUneditable(int textColorUneditable) {
        this.textColorUneditable = textColorUneditable;
    }

    @Override
    public void setFocused(boolean focused) {
        if (this.canLoseFocus || focused) {
            super.setFocused(focused);
            if (focused) {
                this.focusedTime = Util.getMeasuringTimeMs();
            }
        }
    }

    private boolean isEditable() {
        return this.isEditable;
    }

    public void setEditable(boolean editable) {
        this.isEditable = editable;
    }

    private boolean isCentered() {
        return this.centered;
    }

    public void setCentered(boolean centered) {
        this.centered = centered;
        this.updateTextPosition();
    }

    public void setTextShadow(boolean textShadow) {
        this.textShadow = textShadow;
    }

    public void setInvertHighlightedTextColor(boolean invertHighlightedTextColor) {
    }

    public int getInnerWidth() {
        return this.isBordered() ? this.width - 8 : this.width;
    }

    public void setHighlightPos(int pos) {
        this.highlightPos = Math.clamp(pos, 0, this.value.length());
        this.scrollTo(this.highlightPos);
    }

    private void scrollTo(int pos) {
        if (this.textRenderer != null) {
            this.displayPos = Math.min(this.displayPos, this.value.length());
            int innerWidth = this.getInnerWidth();
            String displayed = this.textRenderer.trimToWidth(this.value.substring(this.displayPos), innerWidth);
            int lastPos = displayed.length() + this.displayPos;
            if (pos == this.displayPos) {
                this.displayPos -= this.textRenderer.trimToWidth(this.value, innerWidth, true).length();
            }
            if (pos > lastPos) {
                this.displayPos += pos - lastPos;
            } else if (pos <= this.displayPos) {
                this.displayPos -= this.displayPos - pos;
            }
            this.displayPos = Math.clamp(this.displayPos, 0, this.value.length());
        }
    }

    public void setCanLoseFocus(boolean canLoseFocus) {
        this.canLoseFocus = canLoseFocus;
    }

    public boolean isVisible() {
        return this.visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public void setSuggestion(@Nullable String suggestion) {
        this.suggestion = suggestion;
    }

    public int getScreenX(int charIndex) {
        return charIndex > this.value.length()
                ? this.getX()
                : this.getX() + this.textRenderer.getWidth(this.value.substring(0, charIndex));
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        builder.put(NarrationPart.TITLE, this.getNarrationMessage());
    }

    public void setHint(Text hint) {
        boolean hasNoStyle = hint.getStyle().equals(Style.EMPTY);
        this.hint = hasNoStyle ? hint.copy().setStyle(DEFAULT_HINT_STYLE) : hint;
    }

    private static void drawBorder(DrawContext context, int x, int y, int w, int h, int color) {
        context.fill(x, y, x + w, y + 1, color);
        context.fill(x, y + h - 1, x + w, y + h, color);
        context.fill(x, y + 1, x + 1, y + h - 1, color);
        context.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface TextFormatter {
        @Nullable OrderedText format(String text, int offset);
    }
}