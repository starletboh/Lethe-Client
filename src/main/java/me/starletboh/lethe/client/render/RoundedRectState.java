
package me.starletboh.lethe.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import me.starletboh.lethe.client.mixin.GuiGraphicsAccessor;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.TextureSetup;
import org.joml.Matrix3x2f;

public record RoundedRectState(
        Matrix3x2f pose,
        int x, int y,
        int w, int h,
        int radius,
        int thickness,
        int color,
        ScreenRect scissor
) implements SimpleGuiElementRenderState {

    public static ScreenRect clip;

    public static void draw(
            DrawContext g,
            int x, int y,
            int w, int h,
            int radius,
            int color
    ) {
        border(g, x, y, w, h, radius, 0, color);
    }

    public static void border(
            DrawContext g,
            int x, int y,
            int w, int h,
            int radius,
            int thickness,
            int color
    ) {
        int r = Math.min(radius, Math.min(w, h) / 2);

        RoundedRectState state = new RoundedRectState(
                new Matrix3x2f(g.getMatrices()),
                x, y, w, h,
                r, thickness, color,
                clip
        );


        ((GuiGraphicsAccessor) (Object) g)
                .lethe$getState()
                .addSimpleElement(state);
    }

    @Override
    public void setupVertices(VertexConsumer consumer) {
        vertex(consumer, x,     y,     -w, -h);
        vertex(consumer, x,     y + h, -w,  h);
        vertex(consumer, x + w, y + h,  w,  h);
        vertex(consumer, x + w, y,     w, -h);
    }

    private void vertex(
            VertexConsumer consumer,
            int vx, int vy,
            int localX, int localY
    ) {
        consumer.vertex(pose, vx, vy)
                .color(color)
                .texture(localX, localY)
                .overlay(w, h)
                .light(radius * 2, thickness * 2);
    }

    @Override
    public RenderPipeline pipeline() {
        return ModPipelines.ROUNDED;
    }

    @Override
    public TextureSetup textureSetup() {
        return TextureSetup.empty();
    }

    @Override
    public ScreenRect scissorArea() {
        return scissor;
    }

    @Override
    public ScreenRect bounds() {
        ScreenRect area = new ScreenRect(x, y, w, h).transform(pose);

        return scissor == null
                ? area
                : scissor.intersection(area);
    }
}
