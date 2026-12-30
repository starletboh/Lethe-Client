package me.starletboh.lethe.client.render;

import me.starletboh.lethe.client.LetheClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.MutableText;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import static me.starletboh.lethe.client.LetheClient.MOD_ID;

public final class GuiUtils {
    private GuiUtils() {}

    public static void drawRoundedRect(DrawContext context, int x, int y, int w, int h, int r, int color) {
        for (int row = 0; row < h; row++) {
            int i = inset(row, h, r);
            context.fill(x + i, y + row, x + w - i, y + row + 1, color);
        }
    }

    public static void drawRoundedBorder(DrawContext context, int x, int y, int w, int h, int r, int color) {
        for (int row = 0; row < h; row++) {
            int i = inset(row, h, r);
            if (row == 0 || row == h - 1) {
                context.fill(x + i, y + row, x + w - i, y + row + 1, color);
                continue;
            }
            int neighbor = row < h / 2 ? row - 1 : row + 1;
            int edge = Math.max(1, inset(neighbor, h, r) - i);
            context.fill(x + i, y + row, x + i + edge, y + row + 1, color);
            context.fill(x + w - i - edge, y + row, x + w - i, y + row + 1, color);
        }
    }

    private static int inset(int row, int h, int r) {
        int d = Math.min(row, h - 1 - row);
        if (d >= r) return 0;
        double dy = r - d - 0.5;
        return (int) Math.round(r - Math.sqrt(r * r - dy * dy));
    }

    public static final StyleSpriteSource.Font FONT = new StyleSpriteSource.Font(
            Identifier.of(MOD_ID, "monasaansmedium"));

    public static Text styled(String text) {
        int colon = text.indexOf(':');

        MutableText component;

        if (colon >= 0) {
            String key = MOD_ID + ".text." + text.substring(0, colon).trim();
            String value = text.substring(colon + 1).trim();

            component = Text.translatable(key)
                    .append(Text.literal(" : " + value));
        } else {
            component = Text.literal(text);
        }

        return component.styled(style -> style.withFont(FONT));
    }

    public static int getWidth(Text component) {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.textRenderer.getWidth(component);
    }
}