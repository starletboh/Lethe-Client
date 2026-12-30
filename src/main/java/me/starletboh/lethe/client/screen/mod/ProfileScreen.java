package me.starletboh.lethe.client.screen.mod;

import com.mojang.blaze3d.platform.InputConstants;
import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.render.GuiUtils;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import me.starletboh.lethe.client.screen.widgets.ButtonWidget;
import me.starletboh.lethe.client.screen.widgets.IconButton;
import me.starletboh.lethe.client.screen.widgets.ProfileWidget;
import me.starletboh.lethe.client.screen.widgets.TextInput;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;


import java.util.LinkedHashMap;
import java.util.Map;

public class ProfileScreen extends Screen {
    private static final int MARGIN = 14, HEADER = 82, GAP = 8;

    private final Screen parent;
    private final Map<AbstractWidget, Integer> cards = new LinkedHashMap<>();

    private TextInput profileName;
    private String typed = "", error = "";
    private double scroll;
    private int maxScroll, panelX, panelW, viewTop, viewBottom;

    public ProfileScreen(Component title, Screen parent) {
        super(title);
        this.parent = parent;
    }

    @Override
    protected void init() {
        cards.clear();
        panelW = Math.min(380, width - MARGIN * 2);
        panelX = (width - panelW) / 2;
        viewTop = MARGIN + HEADER;
        viewBottom = height - MARGIN - 8;

        addRenderableWidget(new IconButton(panelX + 8, MARGIN + 8, "back",
                Component.literal("Back"), this::onClose, Component.empty(), false));

        profileName = new TextInput(font, panelX + 10, MARGIN + 36, panelW - 90, 20,
                GuiUtils.styled("profiles"));
        profileName.setHint(Component.literal("New profile name"));
        profileName.setMaxLength(32);
        profileName.setValue(typed);
        profileName.setResponder(text -> {
            typed = text;
            error = "";
        });
        addRenderableWidget(profileName);

        addRenderableWidget(ButtonWidget.builder(Component.literal("Create"), b -> create())
                .width(64).build()).setPosition(panelX + panelW - 74, MARGIN + 36);

        createCards();
    }

    private void createCards() {
        var profiles = ModManager.getProfiles();

        int cardWidth = 80;
        for (String profile : profiles) {
            cardWidth = Math.max(cardWidth, ProfileWidget.builder(profile).build().getWidth());
        }

        GridLayout grid = new GridLayout();
        grid.defaultCellSetting().padding(GAP / 2);
        var helper = grid.createRowHelper(Math.max(1, (panelW - 16) / (cardWidth + GAP)));

        for (String profile : profiles) {
            helper.addChild(ProfileWidget.builder(profile)
                    .width(cardWidth)
                    .onDelete(name -> LetheClient.setScreen(new ConfirmDeleteProfileScreen(name, this)))
                    .build());
        }

        grid.arrangeElements();
        grid.setPosition(panelX + (panelW - grid.getWidth()) / 2, viewTop);
        grid.visitWidgets(widget -> {
            cards.put(widget, widget.getY());
            addWidget(widget);
        });

        maxScroll = Math.max(0, grid.getHeight() - (viewBottom - viewTop));
        applyScroll();
    }

    private void create() {
        if (ModManager.createProfile(typed.trim())) {
            typed = "";
            error = "";
            rebuildWidgets();
        } else {
            error = "Use a new name: letters, numbers, - or _";
        }
    }

    public void refreshProfiles() {
        rebuildWidgets();
    }

    private void applyScroll() {
        scroll = Math.clamp(scroll, 0, maxScroll);
        cards.forEach((widget, baseY) -> {
            widget.setY(baseY - (int) scroll);
            widget.visible = widget.getBottom() > viewTop && widget.getY() < viewBottom;
        });
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        int panelH = height - MARGIN * 2;
        RoundedRectState.draw(g, panelX, MARGIN, panelW, panelH, 8, Theme.BG);
        RoundedRectState.border(g, panelX, MARGIN, panelW, panelH, 8, 1, Theme.BORDER);

        g.centeredText(font, "Profiles", width / 2, MARGIN + 10, Theme.TEXT);
        g.centeredText(font, "Active: " + ModManager.getActiveProfile(),
                width / 2, MARGIN + 22, Theme.TEXT_MUTED);
        g.centeredText(font, error, width / 2, MARGIN + 64, Theme.DISABLED);

        super.extractRenderState(g, mouseX, mouseY, a);

        boolean inside = mouseY >= viewTop && mouseY < viewBottom;
        g.enableScissor(panelX, viewTop, panelX + panelW, viewBottom);
        RoundedRectState.clip = new ScreenRectangle(panelX, viewTop, panelW, viewBottom - viewTop);
        for (AbstractWidget card : cards.keySet()) {
            card.extractRenderState(g, inside ? mouseX : -1, inside ? mouseY : -1, a);
        }
        RoundedRectState.clip = null;
        g.disableScissor();
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        scroll -= scrollY * 20;
        applyScroll();
        return true;
    }

    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {

        boolean inside = event.y() >= viewTop && event.y() < viewBottom;
        if (!inside) cards.keySet().forEach(card -> card.active = false);
        boolean handled = super.mouseClicked(event, doubleClick);
        if (!inside) cards.keySet().forEach(card -> card.active = true);
        return handled;
    }

    @Override
    public boolean keyPressed(@NonNull KeyEvent event) {
        if (event.key() == InputConstants.KEY_RETURN && profileName.isFocused()) {
            create();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        ModManager.save();
        LetheClient.setScreen(parent);
    }
}