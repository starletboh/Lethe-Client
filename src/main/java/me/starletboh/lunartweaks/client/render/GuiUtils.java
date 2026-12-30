package me.starletboh.lunartweaks.client.render;

import me.starletboh.lunartweaks.client.LunartweaksClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

import static me.starletboh.lunartweaks.client.LunartweaksClient.MOD_ID;

public final class GuiUtils {
    private GuiUtils() {}

    public static void drawRoundedRect(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
        for (int row = 0; row < h; row++) {
            int i = inset(row, h, r);
            g.fill(x + i, y + row, x + w - i, y + row + 1, color);
        }
    }

    public static void drawRoundedBorder(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
        for (int row = 0; row < h; row++) {
            int i = inset(row, h, r);
            if (row == 0 || row == h - 1) {
                g.fill(x + i, y + row, x + w - i, y + row + 1, color);
                continue;
            }
            int neighbor = row < h / 2 ? row - 1 : row + 1;
            int edge = Math.max(1, inset(neighbor, h, r) - i);
            g.fill(x + i, y + row, x + i + edge, y + row + 1, color);
            g.fill(x + w - i - edge, y + row, x + w - i, y + row + 1, color);
        }
    }

    private static int inset(int row, int h, int r) {
        int d = Math.min(row, h - 1 - row);
        if (d >= r) return 0;
        double dy = r - d - 0.5;
        return (int) Math.round(r - Math.sqrt(r * r - dy * dy));
    }

    public static final FontDescription FONT = new FontDescription.Resource(
            Identifier.fromNamespaceAndPath(MOD_ID, "monasaansmedium"));

    public static Component styled(String text) {
        int colon = text.indexOf(':');

        MutableComponent component;

        if (colon >= 0) {
            String key = MOD_ID + ".text." + text.substring(0, colon).trim();
            String value = text.substring(colon + 1).trim();

            component = Component.translatable(key)
                    .append(Component.literal(" : " + value));
        } else {
            component = Component.literal(text);
        }

        return component.withStyle(style -> style.withFont(FONT));
    }
    public static int getWidth(Component component) {
        return LunartweaksClient.MC.font.width(component);
    }
}