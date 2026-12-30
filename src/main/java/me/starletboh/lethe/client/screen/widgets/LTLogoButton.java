package me.starletboh.lethe.client.screen.widgets;

import me.starletboh.lethe.client.LetheClient;

import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class LTLogoButton extends AbstractWidget {
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath(
            LetheClient.MOD_ID, "textures/logo_lethe_no_bg.png");

    private final Runnable onClick;

    public LTLogoButton(int x, int y, int width, int height, Component message, Runnable onClick) {
        super(x, y, width, height, message);
        this.onClick = onClick;
    }

    @Override
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        int x = getX();
        int y = getY();

        RoundedRectState.draw(graphics, x, y, width, height, 5, 0xFF000000);
        if (isHovered()) {
            RoundedRectState.draw(graphics, x, y, width, height, 5, 0x30FFFFFF);
        }
        RoundedRectState.border(graphics, x, y, width, height, 5, Theme.BORDER_THICKNESS,
                isHovered() ? 0xFFFFFFFF : 0xFF444444);


        graphics.blit(RenderPipelines.GUI_TEXTURED, LOGO, x, y, 0, 0,
                width, height, width, height,
                isHovered() ? 0xFFFFFFFF : 0xCCFFFFFF);

        if (isHovered()) {
            graphics.setTooltipForNextFrame(LetheClient.MC.font, getMessage(), mouseX, mouseY);
        }
    }

    @Override
    public void onClick(@NonNull MouseButtonEvent event, boolean doubleClick) {
        onClick.run();
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}