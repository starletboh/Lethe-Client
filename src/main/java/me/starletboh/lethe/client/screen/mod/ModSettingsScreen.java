package me.starletboh.lethe.client.screen.mod;

import me.starletboh.lethe.client.mods.Mod;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.mods.SettingInfo;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.PopupScreen;
import me.starletboh.lethe.client.screen.Theme;
import me.starletboh.lethe.client.screen.widgets.ButtonWidget;
import me.starletboh.lethe.client.screen.widgets.ChoiceWidget;
import me.starletboh.lethe.client.screen.widgets.ColorPickerWidget;
import me.starletboh.lethe.client.screen.widgets.DrawWidget;
import me.starletboh.lethe.client.screen.widgets.IconButton;
import me.starletboh.lethe.client.screen.widgets.PopupButton;
import me.starletboh.lethe.client.screen.widgets.SliderWidget;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.GridWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.text.Text;

import java.util.LinkedHashMap;
import java.util.Map;

import static me.starletboh.lethe.client.render.GuiUtils.styled;

public class ModSettingsScreen extends Screen {
    private static final int PANEL_W = 260, HEADER = 34, FOOTER = 30, MARGIN = 14;

    private final Mod mod;
    private final Screen parent;

    private final Map<ClickableWidget, Integer> scrolled = new LinkedHashMap<>();
    private double scroll;
    private int maxScroll, left, viewTop, viewBottom;

    public ModSettingsScreen(Mod mod, Screen parent) {
        super(Text.empty());
        this.mod = mod;
        this.parent = parent;
    }

    @Override
    protected void init() {
        scrolled.clear();
        left = (width - PANEL_W) / 2;
        viewTop = MARGIN + HEADER;
        viewBottom = height - MARGIN - FOOTER;

        addDrawableChild(new IconButton(left + 8, MARGIN + 7, "back",
                Text.literal("Back"), this::close, Text.empty(), false));

        addDrawableChild(ButtonWidget.builder(styled("Reset to defaults"), btn -> {
            mod.getSettings().resetToDefaults();
            clearAndInit();
        }).width(PANEL_W - 20).build()).setPosition(left + 10, viewBottom + 5);

        GridWidget grid = new GridWidget();
        grid.getMainPositioner().margin(0, 3).alignHorizontalCenter();
        GridWidget.Adder adder = grid.createAdder(1);
        for (SettingInfo option : mod.getOptions()) addOption(adder, option);
        grid.refreshPositions();
        grid.setPosition(left + (PANEL_W - grid.getWidth()) / 2, viewTop);

        grid.forEachElement(element -> {
            if (element instanceof ClickableWidget widget) {
                scrolled.put(widget, widget.getY());
                addSelectableChild(widget);
            }
        });

        maxScroll = Math.max(0, grid.getHeight() - (viewBottom - viewTop));
        applyScroll();
    }

    private void addOption(GridWidget.Adder adder, SettingInfo option) {
        ModSettings settings = mod.getSettings();
        String key = option.key();

        switch (option) {
            case SettingInfo.Toggle t -> adder.add(ButtonWidget.builder(
                    toggleLabel(key), btn -> {
                        settings.set(key, !settings.getBoolean(key, false));
                        btn.setMessage(toggleLabel(key));
                    }).width(200).build());

            case SettingInfo.Slider s -> {
                double current = settings.getInt(key, (int) s.min());
                double start = Math.clamp((current - s.min()) / (s.max() - s.min()), 0.0, 1.0);

                adder.add(new SliderWidget(0, 0, 200, 20, Text.empty(), start) {
                    { updateMessage(); }

                    @Override
                    protected void applyValue() {
                        settings.set(key, (int) Math.round(s.min() + value * (s.max() - s.min())));
                    }

                    @Override
                    protected void updateMessage() {
                        setMessage(styled("%s : %d".formatted(key, settings.getInt(key, (int) s.min()))));
                    }
                });
            }

            case SettingInfo.ColorInput c -> adder.add(new PopupButton(
                    styled(key + ":"),
                    () -> MinecraftClient.getInstance().setScreen(new PopupScreen(styled(""), this,
                            new ColorPickerWidget(styled(key + ":"),
                                    settings.getInt(key, 0xFFFFFFFF), color -> settings.set(key, color)))),
                    15, 15, (context, x, y) -> {
            }));

            case SettingInfo.TextInput t -> {
                adder.add(new TextWidget(styled(key), textRenderer));
                TextFieldWidget box = new TextFieldWidget(textRenderer, 200, 20, styled(key));
                box.setMaxLength(200);
                box.setText(settings.getString(key, ""));
                box.setChangedListener(text -> settings.set(key, text));
                adder.add(box);
            }

            case SettingInfo.NumberInput n -> {
                adder.add(new TextWidget(styled(key), textRenderer));
                TextFieldWidget box = new TextFieldWidget(textRenderer, 200, 20, styled(key));
                box.setText(String.valueOf(settings.getInt(key, 0)));
                box.setChangedListener(text -> {
                    try {
                        settings.set(key, Integer.parseInt(text));
                    } catch (NumberFormatException ignored) {
                    }
                });
                adder.add(box);
            }

            case SettingInfo.Choice c -> adder.add(new ChoiceWidget(styled(key), c.choices(),
                    settings.getString(key, c.choices().getFirst()),
                    value -> settings.set(key, value)));

            case SettingInfo.DrawInput d -> adder.add(new PopupButton(
                    styled(key + ":"),
                    () -> MinecraftClient.getInstance().setScreen(new PopupScreen(styled(key + ":"), this,
                            new DrawWidget(styled(key),
                                    settings.getColorGrid(key, new int[15][15]),
                                    cells -> settings.set(key, cells)))),
                    15, 15,
                    (context, x, y) -> {
                        int[][] cells = settings.getColorGrid(key, new int[15][15]);
                        for (int row = 0; row < cells.length; row++) {
                            for (int col = 0; col < cells[row].length; col++) {
                                if (cells[row][col] != 0) {
                                    RoundedRectState.draw(context, x + col, y + row, 1, 1, 0, cells[row][col]);
                                }
                            }
                        }
                    }));

            default -> {}
        }
    }

    private Text toggleLabel(String key) {
        return styled("%s : %s".formatted(key, mod.getSettings().getBoolean(key, false) ? "ON" : "OFF"));
    }

    private void applyScroll() {
        scroll = Math.clamp(scroll, 0, maxScroll);
        scrolled.forEach((widget, baseY) -> {
            widget.setY(baseY - (int) scroll);
            widget.visible = widget.getBottom() > viewTop && widget.getY() < viewBottom;
        });
    }

    private boolean inView(double x, double y) {
        return x >= left && x < left + PANEL_W && y >= viewTop && y < viewBottom;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        int panelH = height - MARGIN * 2;
        RoundedRectState.draw(context, left, MARGIN, PANEL_W, panelH, Theme.RADIUS, 0xF0101010);
        RoundedRectState.border(context, left, MARGIN, PANEL_W, panelH, Theme.RADIUS, Theme.BORDER_THICKNESS, Theme.BORDER);
        context.drawCenteredTextWithShadow(textRenderer, styled(mod.getName()), width / 2, MARGIN + 13, Theme.TEXT);

        super.render(context, mouseX, mouseY, deltaTicks);

        boolean inside = inView(mouseX, mouseY);
        context.enableScissor(left, viewTop, left + PANEL_W, viewBottom);
        for (ClickableWidget widget : scrolled.keySet()) {
            widget.render(context, inside ? mouseX : -1, inside ? mouseY : -1, deltaTicks);
        }
        context.disableScissor();

        if (maxScroll > 0) {
            int view = viewBottom - viewTop;
            int bar = Math.max(20, view * view / (view + maxScroll));
            int barY = viewTop + (int) ((view - bar) * scroll / maxScroll);
            RoundedRectState.draw(context, left + PANEL_W - 6, barY, 3, bar, Theme.RADIUS, Theme.BORDER_HOVER);
        }
        if (scrolled.isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer, styled("No settings"), width / 2, height / 2, Theme.TEXT_MUTED);
        }

        for (ClickableWidget widget : scrolled.keySet()) {
            if (widget instanceof ChoiceWidget choice && choice.visible) {
                choice.renderList(context, mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll -= verticalAmount * 20;
        applyScroll();
        return true;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (ClickableWidget widget : scrolled.keySet()) {
            if (widget instanceof ChoiceWidget choice && choice.listClicked(click)) return true;
        }

        if (!inView(click.x(), click.y())) {
            for (var child : children()) {
                if (child instanceof ClickableWidget w && !scrolled.containsKey(w)
                        && w.mouseClicked(click, doubled)) return true;
            }
            return false;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public void close() {
        ModManager.save();
        MinecraftClient.getInstance().setScreen(parent);
    }
}