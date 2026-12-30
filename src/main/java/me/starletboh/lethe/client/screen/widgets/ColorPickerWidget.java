package me.starletboh.lethe.client.screen.widgets;

import com.mojang.blaze3d.platform.NativeImage;
import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;


import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

public class ColorPickerWidget extends AbstractWidget {
    private static final int SIZE = 80, BAR = 10, GAP = 4;
    private static final int VALUE_X = SIZE + GAP;
    private static final int ALPHA_X = VALUE_X + BAR + GAP;
    private static final int PREVIEW_X = ALPHA_X + BAR + GAP;
    private static final int RECENT_X = PREVIEW_X + BAR + GAP * 2;
    private static final int SWATCH = 9, MAX_RECENT = 8;
    private static final int BUTTON_Y = SIZE + GAP, BUTTON_H = 14;
    private static final int PAD = 6, LABEL_H = 14;

    private static final Identifier WHEEL = Identifier.fromNamespaceAndPath(
            LetheClient.MOD_ID, "dynamic/color_wheel");
    private static final int WHEEL_RES = 256;
    private static boolean wheelReady;



    private static final List<Integer> RECENT = new ArrayList<>();

    private final IntConsumer onChange;
    private final int original;
    private int current;
    private float hue, saturation, value;
    private int alpha;
    private int dragging;
    public ColorPickerWidget(Component label, int color, IntConsumer onChange) {
        super(0, 0,
                RECENT_X + SWATCH + PAD * 2,
                LABEL_H + BUTTON_Y + BUTTON_H + PAD * 2,
                label);
        this.onChange = onChange;
        this.original = color;
        load(color);
    }

    private int contentX() { return getX() + PAD; }
    private int contentY() { return getY() + PAD + LABEL_H; }

    private static void createWheel() {
        if (wheelReady) return;

        NativeImage image = new NativeImage(WHEEL_RES, WHEEL_RES, true);
        float r = WHEEL_RES / 2f;

        for (int px = 0; px < WHEEL_RES; px++) {
            for (int py = 0; py < WHEEL_RES; py++) {
                float dx = px + 0.5f - r, dy = py + 0.5f - r;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                if (dist > r) continue;

                float h = (float) (Math.atan2(dy, dx) / (Math.PI * 2));
                image.setPixel(px, py, Color.HSBtoRGB(h, dist / r, 1f));
            }
        }

        TextureResources resources = TextureResources.from2dImage(
                () -> "Lethe color wheel",
                image
        );

        Minecraft.getInstance().getTextureManager()
                .registerProvider(WHEEL, new ExternalTextureProvider(resources));
        wheelReady = true;
    }

    private void load(int color) {
        float[] hsv = Color.RGBtoHSB((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, null);
        hue = hsv[0];
        saturation = hsv[1];
        value = hsv[2];
        alpha = color >>> 24;
        current = color;
    }

    private void apply(int color) {
        load(color);
        onChange.accept(color);
    }

    private static void remember(int color) {
        RECENT.remove(Integer.valueOf(color));
        RECENT.addFirst(color);
        if (RECENT.size() > MAX_RECENT) RECENT.removeLast();
    }

    private int rgb() {
        return Color.HSBtoRGB(hue, saturation, value) & 0xFFFFFF;
    }

    private static void checker(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        for (int px = 0; px < w; px += 5) {
            for (int py = 0; py < h; py += 5) {
                int shade = (px / 5 + py / 5) % 2 == 0 ? 0xFFCCCCCC : 0xFF777777;
                g.fill(x + px, y + py, x + Math.min(px + 5, w), y + Math.min(py + 5, h), shade);
            }
        }
    }

    @Override
    protected void extractWidgetRenderState(@NonNull GuiGraphicsExtractor g) {

        RoundedRectState.draw(g, getX(), getY(), width, height, Theme.RADIUS, Theme.BG);

        g.text(Minecraft.getInstance().font, getMessage(), getX() + PAD, getY() + PAD, 0xFFFFFFFF);

        int x = contentX(), y = contentY();
        float r = SIZE / 2f;


        createWheel();
        int shade = Math.round(value * 255);
        int tint = 0xFF000000 | (shade << 16) | (shade << 8) | shade;
        g.blit(GuiPipeline.TEXTURED, WHEEL, x, y, 0, 0,
                SIZE, SIZE, SIZE, SIZE, tint);


        checker(g, x + ALPHA_X, y, BAR, SIZE);
        for (int row = 0; row < SIZE; row++) {
            float t = 1f - row / (SIZE - 1f);
            g.fill(x + VALUE_X, y + row, x + VALUE_X + BAR, y + row + 1,
                    Color.HSBtoRGB(hue, saturation, t));
            g.fill(x + ALPHA_X, y + row, x + ALPHA_X + BAR, y + row + 1,
                    (Math.round(t * 255) << 24) | rgb());
        }


        checker(g, x + PREVIEW_X, y, BAR, SIZE);
        g.fill(x + PREVIEW_X, y, x + PREVIEW_X + BAR, y + SIZE, current);


        for (int i = 0; i < RECENT.size(); i++) {
            int sy = y + i * (SWATCH + 1);
            checker(g, x + RECENT_X, sy, SWATCH, SWATCH);
            g.fill(x + RECENT_X, sy, x + RECENT_X + SWATCH, sy + SWATCH, RECENT.get(i));
        }


//        boolean hover = mouseX >= x && mouseX < x + SIZE
//                && mouseY >= y + BUTTON_Y && mouseY < y + BUTTON_Y + BUTTON_H;
        boolean hover = isHovered();
        RoundedRectState.draw(g, x,  y+ BUTTON_Y, SIZE, BUTTON_H, Theme.RADIUS, hover ? 0xFF555555 : 0xFF333333);

        g.centeredText(Minecraft.getInstance().font, "Revert", x + SIZE / 2, y + BUTTON_Y + 3, 0xFFFFFFFF);


        double angle = hue * Math.PI * 2;
        int mx = x + (int) (r + Math.cos(angle) * saturation * (r - 1));
        int my = y + (int) (r + Math.sin(angle) * saturation * (r - 1));
        g.fill(mx - 2, my - 2, mx + 2, my + 2, 0xFF000000);
        g.fill(mx - 1, my - 1, mx + 1, my + 1, 0xFFFFFFFF);

        int vy = y + Math.round((1 - value) * (SIZE - 1));
        g.fill(x + VALUE_X - 1, vy, x + VALUE_X + BAR + 1, vy + 1, 0xFFFF0000);

        int ay = y + Math.round((1 - alpha / 255f) * (SIZE - 1));
        g.fill(x + ALPHA_X - 1, ay, x + ALPHA_X + BAR + 1, ay + 1, 0xFFFF0000);
    }

    @Override
    public void onClick(@NonNull MouseButtonEvent event, boolean doubleClick) {
        double x = event.x() - contentX(), y = event.y() - contentY();
        double r = SIZE / 2.0;
        dragging = 0;
        if (y < 0) return;

        if (y >= BUTTON_Y && y < BUTTON_Y + BUTTON_H && x >= 0 && x < SIZE) {
            apply(original);
        } else if (x >= RECENT_X && x < RECENT_X + SWATCH) {
            int index = (int) (y / (SWATCH + 1));
            if (index < RECENT.size()) apply(RECENT.get(index));
        } else if (Math.hypot(x - r, y - r) <= r) {
            dragging = 1;
        } else if (y < SIZE && x >= VALUE_X && x < VALUE_X + BAR) {
            dragging = 2;
        } else if (y < SIZE && x >= ALPHA_X && x < ALPHA_X + BAR) {
            dragging = 3;
        }

        update(x, y);
    }

    @Override
    public void onDrag(@NonNull MouseButtonEvent event, double dragX, double dragY) {
        update(event.x() - contentX(), event.y() - contentY());
    }

    @Override
    public void onRelease(@NonNull MouseButtonEvent event) {
        if (dragging != 0) remember(current);
        dragging = 0;
    }

    private void update(double x, double y) {
        if (dragging == 0) return;
        double r = SIZE / 2.0;
        float t = (float) Math.clamp(1 - y / (SIZE - 1), 0.0, 1.0);

        if (dragging == 1) {
            hue = (float) (Math.atan2(y - r, x - r) / (Math.PI * 2));
            if (hue < 0) hue += 1;
            saturation = (float) Math.min(1.0, Math.hypot(x - r, y - r) / r);
        } else if (dragging == 2) {
            value = t;
        } else {
            alpha = Math.round(t * 255);
        }

        current = (alpha << 24) | rgb();
        onChange.accept(current);
    }

    @Override
    protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}