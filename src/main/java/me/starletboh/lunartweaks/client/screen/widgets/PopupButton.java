package me.starletboh.lunartweaks.client.screen.widgets;

import me.starletboh.lunartweaks.client.render.RoundedRectState;
import me.starletboh.lunartweaks.client.screen.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class PopupButton extends AbstractWidget {
    public interface Preview {
        void draw(GuiGraphicsExtractor g, int x, int y);
    }

    private final Runnable open;
    private final Preview preview;
    private final int previewW, previewH;

    public PopupButton(Component label, Runnable open, int previewW, int previewH, Preview preview) {
        super(0, 0, 200, 20, label);
        this.open = open;
        this.previewW = previewW;
        this.previewH = previewH;
        this.preview = preview;
    }

    @Override
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        RoundedRectState.draw(g, getX(), getY(), width, height, Theme.RADIUS,
                isHovered() ? Theme.BG_HOVER : Theme.BG);
        RoundedRectState.border(g, getX(), getY(), width, height, Theme.RADIUS, 1, Theme.BORDER);
        g.centeredText(Minecraft.getInstance().font, getMessage(),
                getX() + width / 2, getY() + 6, Theme.TEXT);

        if (isHovered()) {

            g.pose().pushMatrix();
            g.pose().translate(getRight() - 20, getY() + 2);
            g.pose().scale(16f / previewW, 16f / previewH);
            preview.draw(g, 0, 0);
            g.pose().popMatrix();
        }
    }

    @Override
    public void onClick(@NonNull MouseButtonEvent event, boolean doubleClick) {
        open.run();
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}