package me.starletboh.lethe.client.screen.widgets;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class LTLogoButton extends ClickableWidget {
    private static final Identifier LOGO = Identifier.of(
            LetheClient.MOD_ID, "textures/logo_lethe_no_bg.png");

    private final Runnable onClick;

    public LTLogoButton(int x, int y, int width, int height, Text message, Runnable onClick) {
        super(x, y, width, height, message);
        this.onClick = onClick;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        int x = getX();
        int y = getY();

        RoundedRectState.draw(context, x, y, width, height, Theme.RADIUS, 0xFF000000);
        if (isHovered()) {
            RoundedRectState.draw(context, x, y, width, height, Theme.RADIUS, 0x30FFFFFF);
        }
        RoundedRectState.border(context, x, y, width, height, Theme.RADIUS, Theme.BORDER_THICKNESS,
                isHovered() ? 0xFFFFFFFF : 0xFF444444);

        context.drawTexture(RenderPipelines.GUI_TEXTURED, LOGO, x, y, 0.0F, 0.0F, width, height, width, height);

        if (isHovered()) {
            MinecraftClient client = MinecraftClient.getInstance();
            context.drawTooltip(client.textRenderer, getMessage(), mouseX, mouseY);
        }
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        onClick.run();
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}