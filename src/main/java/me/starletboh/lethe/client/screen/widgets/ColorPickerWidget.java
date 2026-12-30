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
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

public class ColorPickerWidget extends ClickableWidget {
    private static final int SIZE = 80, BAR = 10, GAP = 4;
    private static final int VALUE_X = SIZE + GAP;
    private static final int ALPHA_X = VALUE_X + BAR + GAP;
    private static final int PREVIEW_X = ALPHA_X + BAR + GAP;
    private static final int RECENT_X = PREVIEW_X + BAR + GAP * 2;
    private static final int SWATCH = 9, MAX_RECENT = 8;
    private static final int BUTTON_Y = SIZE + GAP, BUTTON_H = 14;
    private static final int PAD = 6, LABEL_H = 14;

    private static final Identifier WHEEL = Identifier.of(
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

    public ColorPickerWidget(Text label, int color, IntConsumer onChange) {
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
                int argb = Color.HSBtoRGB(h, dist / r, 1f);

                image.setColor(px, py, toAbgr(argb));
            }
        }

        MinecraftClient.getInstance().getTextureManager()
                .registerTexture(WHEEL, new NativeImageBackedTexture(image::toString, image));
        wheelReady = true;
    }

    private static int toAbgr(int argb) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        return (a << 24) | (b << 16) | (g << 8) | r;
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

    private static void checker(DrawContext context, int x, int y, int w, int h) {
        for (int px = 0; px < w; px += 5) {
            for (int py = 0; py < h; py += 5) {
                int shade = (px / 5 + py / 5) % 2 == 0 ? 0xFFCCCCCC : 0xFF777777;
                RoundedRectState.draw(context, x + px, y + py,
                        Math.min(5, w - px), Math.min(5, h - py), 0, shade);
            }
        }
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        MinecraftClient client = MinecraftClient.getInstance();

        RoundedRectState.draw(context, getX(), getY(), width, height, Theme.RADIUS, Theme.BG);
        context.drawText(client.textRenderer, getMessage(), getX() + PAD, getY() + PAD, 0xFFFFFFFF, false);

        int x = contentX(), y = contentY();
        float r = SIZE / 2f;

        createWheel();
        context.drawTexture(RenderPipelines.GUI_TEXTURED, WHEEL, x, y, 0.0F, 0.0F, SIZE, SIZE, SIZE, SIZE);

        int shade = Math.round((1.0F - value) * 255);
        if (shade > 0) {
            RoundedRectState.draw(context, x, y, SIZE, SIZE, 0, (shade << 24));
        }

        checker(context, x + ALPHA_X, y, BAR, SIZE);
        for (int row = 0; row < SIZE; row++) {
            float t = 1f - row / (SIZE - 1f);
            RoundedRectState.draw(context, x + VALUE_X, y + row, BAR, 1, 0,
                    Color.HSBtoRGB(hue, saturation, t));
            RoundedRectState.draw(context, x + ALPHA_X, y + row, BAR, 1, 0,
                    (Math.round(t * 255) << 24) | rgb());
        }

        checker(context, x + PREVIEW_X, y, BAR, SIZE);
        RoundedRectState.draw(context, x + PREVIEW_X, y, BAR, SIZE, 0, current);

        for (int i = 0; i < RECENT.size(); i++) {
            int sy = y + i * (SWATCH + 1);
            checker(context, x + RECENT_X, sy, SWATCH, SWATCH);
            RoundedRectState.draw(context, x + RECENT_X, sy, SWATCH, SWATCH, 0, RECENT.get(i));
        }

        boolean hover = mouseX >= x && mouseX < x + SIZE
                && mouseY >= y + BUTTON_Y && mouseY < y + BUTTON_Y + BUTTON_H;
        RoundedRectState.draw(context, x, y + BUTTON_Y, SIZE, BUTTON_H, Theme.RADIUS, hover ? 0xFF555555 : 0xFF333333);
        context.drawCenteredTextWithShadow(client.textRenderer, "Revert", x + SIZE / 2, y + BUTTON_Y + 3, 0xFFFFFFFF);

        double angle = hue * Math.PI * 2;
        int mx = x + (int) (r + Math.cos(angle) * saturation * (r - 1));
        int my = y + (int) (r + Math.sin(angle) * saturation * (r - 1));
        RoundedRectState.draw(context, mx - 2, my - 2, 4, 4, 0, 0xFF000000);
        RoundedRectState.draw(context, mx - 1, my - 1, 2, 2, 0, 0xFFFFFFFF);

        int vy = y + Math.round((1 - value) * (SIZE - 1));
        RoundedRectState.draw(context, x + VALUE_X - 1, vy, BAR + 2, 1, 0, 0xFFFF0000);

        int ay = y + Math.round((1 - alpha / 255f) * (SIZE - 1));
        RoundedRectState.draw(context, x + ALPHA_X - 1, ay, BAR + 2, 1, 0, 0xFFFF0000);
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        double x = click.x() - contentX(), y = click.y() - contentY();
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
    protected void onDrag(Click click, double dragX, double dragY) {
        update(click.x() - contentX(), click.y() - contentY());
    }

    @Override
    public void onRelease(Click click) {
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
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}