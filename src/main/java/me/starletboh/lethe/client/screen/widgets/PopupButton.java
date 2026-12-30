package me.starletboh.lethe.client.screen.widgets;

import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import org.joml.Matrix3x2fStack;

public class PopupButton extends ClickableWidget {
    public interface Preview {
        void draw(DrawContext context, int x, int y);
    }

    private final Runnable open;
    private final Preview preview;
    private final int previewW, previewH;

    public PopupButton(Text label, Runnable open, int previewW, int previewH, Preview preview) {
        super(0, 0, 200, 20, label);
        this.open = open;
        this.previewW = previewW;
        this.previewH = previewH;
        this.preview = preview;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        int x = getX();
        int y = getY();

        RoundedRectState.draw(context, x, y, width, height, Theme.RADIUS,
                isHovered() ? Theme.BG_HOVER : Theme.BG);
        RoundedRectState.border(context, x, y, width, height, Theme.RADIUS, Theme.BORDER_THICKNESS, Theme.BORDER);

        context.drawCenteredTextWithShadow(
                MinecraftClient.getInstance().textRenderer,
                getMessage(),
                x + width / 2,
                y + 6,
                Theme.TEXT
        );

        if (isHovered() && preview != null) {
            Matrix3x2fStack matrices = context.getMatrices();
            matrices.pushMatrix();
            matrices.translate(getRight() - 20, y + 2);
            matrices.scale(16.0F / previewW, 16.0F / previewH);
            preview.draw(context, 0, 0);
            matrices.popMatrix();
        }
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        open.run();
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}