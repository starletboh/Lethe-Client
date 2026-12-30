package me.starletboh.lunartweaks.client.screen.widgets;

import me.starletboh.lunartweaks.client.render.GuiUtils;
import me.starletboh.lunartweaks.client.render.RoundedRectState;
import me.starletboh.lunartweaks.client.screen.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.function.Consumer;

public class ChoiceWidget extends AbstractWidget {
    private static final int ROW = 16;

    private final List<String> choices;
    private final Consumer<String> onChange;
    private String selected;
    private boolean open;

    public ChoiceWidget(Component label, List<String> choices, String selected, Consumer<String> onChange) {
        super(0, 0, 150, 20, label);
        this.choices = choices;
        this.selected = selected;
        this.onChange = onChange;
    }


    private int listY() {
        int listHeight = choices.size() * ROW;
        int screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
        return getY() + height + listHeight > screenHeight ? getY() - listHeight : getY() + height;
    }

    private void drawRow(GuiGraphicsExtractor g, String text, int y, int h, int color) {

        RoundedRectState.draw(g, getX(), y, width, h, Theme.RADIUS, color);
        if(!open) RoundedRectState.border(g, getX(), y, width, h, Theme.RADIUS, Theme.BORDER_THICKNESS, Theme.BORDER);

        g.centeredText(Minecraft.getInstance().font, GuiUtils.styled(text),
                getX() + width / 2, y + (h - 8) / 2, Theme.TEXT);
    }

    @Override
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        drawRow(g, selected + (open ? "  ^" : "  >"), getY(), height,
                isHovered() ? Theme.BG_HOVER : Theme.BG);
    }

    public void extractList(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        if (!open) return;
        g.nextStratum(); // draw above everything so far

        for (int i = 0; i < choices.size(); i++) {
            int y = listY() + i * ROW;
            boolean hover = mouseX >= getX() && mouseX < getX() + width
                    && mouseY >= y && mouseY < y + ROW;
            String choice = choices.get(i);

            drawRow(g, choice, y, ROW,
                    hover ? 0xFF444444 : choice.equals(selected) ? 0xFF2E5E9E : 0xFF202020);
        }
    }


    public boolean listClicked(MouseButtonEvent event) {
        if (!open || isMouseOver(event.x(), event.y())) return false;
        open = false;

        double y = event.y() - listY();
        if (event.x() < getX() || event.x() >= getX() + width
                || y < 0 || y >= choices.size() * ROW) return false;

        selected = choices.get((int) (y / ROW));
        onChange.accept(selected);
        playDownSound(Minecraft.getInstance().getSoundManager());
        return true;
    }

    @Override
    public void onClick(@NonNull MouseButtonEvent event, boolean doubleClick) {
        open = !open;
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}