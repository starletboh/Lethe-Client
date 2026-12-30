package me.starletboh.lunartweaks.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.starletboh.lunartweaks.client.mixin.GuiGraphicsAccessor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2f;

public record RoundedRectState(Matrix3x2f pose, int x, int y, int w, int h,
                               int radius, int thickness, int color,
                               ScreenRectangle scissor) implements GuiElementRenderState {

    /** Set while drawing a scroll area, then reset to null. */
    public static ScreenRectangle clip;

    public static void draw(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius, int color) {
        border(g, x, y, w, h, radius, 0, color);
    }

    public static void border(GuiGraphicsExtractor g, int x, int y, int w, int h,
                              int radius, int thickness, int color) {
        int r = Math.min(radius, Math.min(w, h) / 2);
        ((GuiGraphicsAccessor) g).lunartweaks$getRenderState().addGuiElement(
                new RoundedRectState(new Matrix3x2f(g.pose()), x, y, w, h, r, thickness, color, clip));
    }

    @Override
    public void buildVertices(VertexConsumer consumer) {
        vertex(consumer, x, y, -w, -h);
        vertex(consumer, x, y + h, -w, h);
        vertex(consumer, x + w, y + h, w, h);
        vertex(consumer, x + w, y, w, -h);
    }

    // local values are sent doubled, so odd sizes keep their half pixel
    private void vertex(VertexConsumer consumer, int vx, int vy, int localX, int localY) {
        consumer.addVertexWith2DPose(pose, vx, vy)
                .setColor(color)
                .setUv(localX, localY)
                .setUv1(w, h)
                .setUv2(radius * 2, thickness * 2);
    }

    @Override
    public RenderPipeline pipeline() {
        return ModPipelines.ROUNDED;
    }

    @Override
    public TextureSetup textureSetup() {
        return TextureSetup.noTexture();
    }

    @Override
    public ScreenRectangle scissorArea() {
        return scissor;
    }

    @Override
    public ScreenRectangle bounds() {
        ScreenRectangle area = new ScreenRectangle(x, y, w, h).transformMaxBounds(pose);
        return scissor == null ? area : scissor.intersection(area);
    }
}