package me.starletboh.lethe.client.screen.mod;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.Mod;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.mods.SettingInfo;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.PopupScreen;
import me.starletboh.lethe.client.screen.Theme;
import me.starletboh.lethe.client.screen.widgets.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.LinkedHashMap;
import java.util.Map;

import static me.starletboh.lethe.client.render.GuiUtils.styled;

public class ModSettingsScreen extends Screen {
    private static final int PANEL_W = 260, HEADER = 34, FOOTER = 30, MARGIN = 14;

    private final Mod mod;
    private final Screen parent;


    private final Map<AbstractWidget, Integer> scrolled = new LinkedHashMap<>();
    private double scroll;
    private int maxScroll, left, viewTop, viewBottom;

    public ModSettingsScreen(Mod mod, Screen parent) {
        super(Component.empty());
        this.mod = mod;
        this.parent = parent;
    }

    @Override
    protected void init() {
        scrolled.clear();
        left = (width - PANEL_W) / 2;
        viewTop = MARGIN + HEADER;
        viewBottom = height - MARGIN - FOOTER;

        addRenderableWidget(new IconButton(left + 8, MARGIN + 7, "back",
                Component.literal("Back"), this::onClose, Component.empty(), false));

        addRenderableWidget(ButtonWidget.builder(styled("Reset to defaults"), btn -> {
            mod.getSettings().resetToDefaults();
            rebuildWidgets();
        }).width(PANEL_W - 20).build()).setPosition(left + 10, viewBottom + 5);

        GridLayout grid = new GridLayout();
        grid.defaultCellSetting().padding(0, 3).alignHorizontallyCenter();
        GridLayout.RowHelper helper = grid.createRowHelper(1);
        for (SettingInfo option : mod.getOptions()) addOption(helper, option);
        grid.arrangeElements();
        grid.setPosition(left + (PANEL_W - grid.getWidth()) / 2, viewTop);

        grid.visitWidgets(widget -> {
            scrolled.put(widget, widget.getY());
            addWidget(widget);
        });

        maxScroll = Math.max(0, grid.getHeight() - (viewBottom - viewTop));
        applyScroll();
    }

    private void addOption(GridLayout.RowHelper helper, SettingInfo option) {
        ModSettings settings = mod.getSettings();
        String key = option.key();

        switch (option) {
            case SettingInfo.Toggle t -> helper.addChild(ButtonWidget.builder(
                    toggleLabel(key), btn -> {
                        settings.set(key, !settings.getBoolean(key, false));
                        btn.setMessage(toggleLabel(key));
                    }).width(200).build());

            case SettingInfo.Slider s -> {
                double current = settings.getInt(key, (int) s.min());
                double start = Math.clamp((current - s.min()) / (s.max() - s.min()), 0.0, 1.0);

                helper.addChild(new SliderWidget(0, 0, 200, 20, Component.empty(), start) {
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

            case SettingInfo.ColorInput c -> helper.addChild(new PopupButton(
                    styled(key + ":"),
                    () -> LetheClient.setScreen(new PopupScreen(styled(""), this,
                            new ColorPickerWidget(styled(key + ":"),
                                    settings.getInt(key, 0xFFFFFFFF), color -> settings.set(key, color)))), 15, 15, (graphics, ok,k ) -> {


            }));





            case SettingInfo.TextInput t -> {
                helper.addChild(new StringWidget(styled(key), font));
                EditBox box = new EditBox(font, 200, 20, styled(key));
                box.setMaxLength(200);
                box.setValue(settings.getString(key, ""));
                box.setResponder(text -> settings.set(key, text));
                helper.addChild(box);
            }

            case SettingInfo.NumberInput n -> {
                helper.addChild(new StringWidget(styled(key), font));
                EditBox box = new EditBox(font, 200, 20, styled(key));
                box.setValue(String.valueOf(settings.getInt(key, 0)));
                box.setResponder(text -> {
                    try {
                        settings.set(key, Integer.parseInt(text));
                    } catch (NumberFormatException ignored) {

                    }
                });
                helper.addChild(box);
            }

            case SettingInfo.Choice c -> {

                helper.addChild(new ChoiceWidget(styled(key), c.choices(),
                        settings.getString(key, c.choices().getFirst()),
                        value -> settings.set(key, value)));
            }

            case SettingInfo.DrawInput d -> helper.addChild(new PopupButton(
                    styled(key + ":"),
                    () -> LetheClient.setScreen(new PopupScreen(styled(key + ":"), this,
                            new DrawWidget(styled(key),
                                    settings.getColorGrid(key, new int[15][15]),
                                    cells -> settings.set(key, cells)))),
                    15, 15,
                    (g, x, y) -> {
                        int[][] cells = settings.getColorGrid(key, new int[15][15]);
                        for (int row = 0; row < cells.length; row++) {
                            for (int col = 0; col < cells[row].length; col++) {
                                if (cells[row][col] != 0) g.fill(x + col, y + row, x + col + 1, y + row + 1, cells[row][col]);
                            }
                        }
                    }));

            default -> {}
        }
    }

    private Component toggleLabel(String key) {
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
    public void extractRenderState(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        int panelH = height - MARGIN * 2;
        RoundedRectState.draw(g, left, MARGIN, PANEL_W, panelH, 8, 0xF0101010);
        RoundedRectState.border(g, left, MARGIN, PANEL_W, panelH, 8, 1, Theme.BORDER);
        g.centeredText(font, styled(mod.getName()), width / 2, MARGIN + 13, Theme.TEXT);

        super.extractRenderState(g, mouseX, mouseY, a);

        boolean inside = inView(mouseX, mouseY);
        g.enableScissor(left, viewTop, left + PANEL_W, viewBottom);
        RoundedRectState.clip = new ScreenRectangle(left, viewTop, PANEL_W, viewBottom - viewTop);
        for (AbstractWidget widget : scrolled.keySet()) {
            widget.extractRenderState(g, inside ? mouseX : -1, inside ? mouseY : -1, a);
        }
        RoundedRectState.clip = null;
        g.disableScissor();

        if (maxScroll > 0) {
            int view = viewBottom - viewTop;
            int bar = Math.max(20, view * view / (view + maxScroll));
            int barY = viewTop + (int) ((view - bar) * scroll / maxScroll);
            RoundedRectState.draw(g, left + PANEL_W - 6, barY, 3, bar, 1, Theme.BORDER_HOVER);
        }
        if (scrolled.isEmpty()) {
            g.centeredText(font, styled("No settings"), width / 2, height / 2, Theme.TEXT_MUTED);
        }

        for (AbstractWidget widget : scrolled.keySet()) {
            if (widget instanceof ChoiceWidget choice && choice.visible) {
                choice.extractList(g, mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        scroll -= scrollY * 20;
        applyScroll();
        return true;
    }

    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
        for (AbstractWidget widget : scrolled.keySet()) {
            if (widget instanceof ChoiceWidget choice && choice.listClicked(event)) return true;
        }

        if (!inView(event.x(), event.y())) {
            for (var child : children()) {
                if (child instanceof AbstractWidget w && !scrolled.containsKey(w)
                        && w.mouseClicked(event, doubleClick)) return true;
            }
            return false;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        ModManager.save();
        LetheClient.setScreen(parent);
    }
}