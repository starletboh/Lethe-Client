package me.starletboh.lunartweaks.client.render;

import com.github.weisj.jsvg.parser.SVGLoader;
import com.github.weisj.jsvg.view.ViewBox;
import com.mojang.blaze3d.platform.NativeImage;
import me.starletboh.lunartweaks.client.LunartweaksClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class SvgIcons {
    private static final Map<String, Identifier> CACHE = new HashMap<>();

    private SvgIcons() {}

    public static void draw(GuiGraphicsExtractor g, String name, int x, int y, int size, int color) {
        int pixels = size * (int) Minecraft.getInstance().getWindow().getGuiScale();
        Identifier id = CACHE.computeIfAbsent(name + "_" + pixels, key -> load(name, key, pixels));
        g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, 0, 0, size, size, size, size, color);
    }

    private static Identifier load(String name, String key, int pixels) {
        var url = Objects.requireNonNull(
                SvgIcons.class.getResource("/assets/lunartweaks/icons/" + name + ".svg"),
                "Missing icon " + name);
        var document = Objects.requireNonNull(new SVGLoader().load(url), "Bad SVG " + name);

        BufferedImage buffer = new BufferedImage(pixels, pixels, BufferedImage.TYPE_INT_ARGB);
        var g2 = buffer.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        document.render(null, g2, new ViewBox(0, 0, pixels, pixels));
        g2.dispose();

        NativeImage image = new NativeImage(pixels, pixels, true);
        for (int x = 0; x < pixels; x++) {
            for (int y = 0; y < pixels; y++) image.setPixel(x, y, buffer.getRGB(x, y));
        }

        Identifier id = Identifier.fromNamespaceAndPath(LunartweaksClient.MOD_ID, "icons/" + key);
        Minecraft.getInstance().getTextureManager()
                .register(id, new DynamicTexture(() -> key, image));
        return id;
    }
}