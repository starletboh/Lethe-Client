package me.starletboh.lethe.client.screen.widgets;

import me.starletboh.lethe.client.render.GuiUtils;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

import java.util.List;
import java.util.function.Consumer;

public class ChoiceWidget extends ClickableWidget {
    private static final int ROW = 16;

    private final List<String> choices;
    private final Consumer<String> onChange;
    private String selected;
    private boolean open;

    public ChoiceWidget(Text label, List<String> choices, String selected, Consumer<String> onChange) {
        super(0, 0, 150, 20, label);
        this.choices = choices;
        this.selected = selected;
        this.onChange = onChange;
    }

    private int listY() {
        int listHeight = choices.size() * ROW;
        int screenHeight = MinecraftClient.getInstance().getWindow().getScaledHeight();
        return getY() + height + listHeight > screenHeight ? getY() - listHeight : getY() + height;
    }

    private void drawRow(DrawContext context, String text, int y, int h, int color) {
        RoundedRectState.draw(context, getX(), y, width, h, Theme.RADIUS, color);
        if (!open) {
            RoundedRectState.border(context, getX(), y, width, h, Theme.RADIUS, Theme.BORDER_THICKNESS, Theme.BORDER);
        }

        context.drawCenteredTextWithShadow(
                MinecraftClient.getInstance().textRenderer,
                GuiUtils.styled(text),
                getX() + width / 2,
                y + (h - 8) / 2,
                Theme.TEXT
        );
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        drawRow(context, selected + (open ? "  ^" : "  >"), getY(), height,
                isHovered() ? Theme.BG_HOVER : Theme.BG);
    }

    public void renderList(DrawContext context, int mouseX, int mouseY) {
        if (!open) return;

        for (int i = 0; i < choices.size(); i++) {
            int y = listY() + i * ROW;
            boolean hover = mouseX >= getX() && mouseX < getX() + width
                    && mouseY >= y && mouseY < y + ROW;
            String choice = choices.get(i);

            drawRow(context, choice, y, ROW,
                    hover ? 0xFF444444 : choice.equals(selected) ? 0xFF2E5E9E : 0xFF202020);
        }
    }

    public boolean listClicked(Click click) {
        if (!open || isMouseOver(click.x(), click.y())) return false;
        open = false;

        double y = click.y() - listY();
        if (click.x() < getX() || click.x() >= getX() + width
                || y < 0 || y >= choices.size() * ROW) return false;

        selected = choices.get((int) (y / ROW));
        onChange.accept(selected);
        playDownSound(MinecraftClient.getInstance().getSoundManager());
        return true;
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        open = !open;
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}