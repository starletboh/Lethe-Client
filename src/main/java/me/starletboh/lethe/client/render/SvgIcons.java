
package me.starletboh.lethe.client.render;

import com.github.weisj.jsvg.parser.SVGLoader;
import com.github.weisj.jsvg.view.ViewBox;

import me.starletboh.lethe.client.LetheClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class SvgIcons {

    private static final Map<String, Identifier> CACHE = new HashMap<>();

    private SvgIcons() {}

    public static void draw(
            DrawContext context,
            String name,
            int x,
            int y,
            int size,
            int color
    ) {
        MinecraftClient client = MinecraftClient.getInstance();

        int scale = Math.max(
                1,
                (int) Math.round(client.getWindow().getScaleFactor())
        );

        int pixels = Math.max(1, size * scale);

        String key = name + "_" + pixels + "_" + color;

        Identifier id = CACHE.computeIfAbsent(
                key,
                ignored -> load(client, name, key, pixels, color)
        );

        context.drawTexture(
                RenderPipelines.GUI_TEXTURED,
                id,
                x, y,
                0.0F, 0.0F,
                size, size,
                size, size
        );
    }

    private static Identifier load(
            MinecraftClient client,
            String name,
            String key,
            int pixels,
            int tint
    ) {
        var url = Objects.requireNonNull(
                SvgIcons.class.getResource(
                        "/assets/lethe/icons/" + name + ".svg"
                ),
                "Missing SVG icon: " + name
        );

        var document = Objects.requireNonNull(
                new SVGLoader().load(url),
                "Invalid SVG: " + name
        );

        BufferedImage buffer = new BufferedImage(
                pixels,
                pixels,
                BufferedImage.TYPE_INT_ARGB
        );

        var graphics = buffer.createGraphics();

        graphics.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        graphics.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY
        );

        document.render(
                null,
                graphics,
                new ViewBox(0, 0, pixels, pixels)
        );

        graphics.dispose();

        NativeImage image = new NativeImage(pixels, pixels, true);

        for (int py = 0; py < pixels; py++) {
            for (int px = 0; px < pixels; px++) {

                int argb = buffer.getRGB(px, py);

                int a = (argb >>> 24) & 255;
                int r = (argb >>> 16) & 255;
                int g = (argb >>> 8) & 255;
                int b = argb & 255;

                int ta = (tint >>> 24) & 255;
                int tr = (tint >>> 16) & 255;
                int tg = (tint >>> 8) & 255;
                int tb = tint & 255;

                a = a * ta / 255;
                r = r * tr / 255;
                g = g * tg / 255;
                b = b * tb / 255;

                int abgr =
                        (a << 24) |
                                (b << 16) |
                                (g << 8) |
                                r;

                image.setColor(px, py, abgr);
            }
        }

        Identifier id = Identifier.of(
                LetheClient.MOD_ID,
                "icons/" + key
        );

        client.getTextureManager().registerTexture(
                id,
                new NativeImageBackedTexture(
                        () -> "lethe_svg_" + key,
                        image
                )
        );

        return id;
    }
}
