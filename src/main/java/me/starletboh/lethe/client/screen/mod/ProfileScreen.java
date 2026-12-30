package me.starletboh.lethe.client.screen.mod;

import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.render.GuiUtils;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import me.starletboh.lethe.client.screen.widgets.ButtonWidget;
import me.starletboh.lethe.client.screen.widgets.IconButton;
import me.starletboh.lethe.client.screen.widgets.ProfileWidget;
import me.starletboh.lethe.client.screen.widgets.TextInput;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.GridWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashMap;
import java.util.Map;

public class ProfileScreen extends Screen {
    private static final int MARGIN = 14, HEADER = 82, GAP = 8;

    private final Screen parent;
    private final Map<ClickableWidget, Integer> cards = new LinkedHashMap<>();

    private TextInput profileName;
    private String typed = "", error = "";
    private double scroll;
    private int maxScroll, panelX, panelW, viewTop, viewBottom;

    public ProfileScreen(Text title, Screen parent) {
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

        addDrawableChild(new IconButton(panelX + 8, MARGIN + 8, "back",
                Text.literal("Back"), this::close, Text.empty(), false));

        profileName = new TextInput(textRenderer, panelX + 10, MARGIN + 36, panelW - 90, 20,
                GuiUtils.styled("profiles"));
        profileName.setHint(Text.literal("New profile name"));
        profileName.setMaxLength(32);
        profileName.setValue(typed);
        profileName.setResponder(text -> {
            typed = text;
            error = "";
        });
        addDrawableChild(profileName);

        addDrawableChild(ButtonWidget.builder(Text.literal("Create"), b -> create())
                .width(64).build()).setPosition(panelX + panelW - 74, MARGIN + 36);

        createCards();
    }

    private void createCards() {
        var profiles = ModManager.getProfiles();

        int cardWidth = 80;
        for (String profile : profiles) {
            cardWidth = Math.max(cardWidth, ProfileWidget.builder(profile).build().getWidth());
        }

        GridWidget grid = new GridWidget();
        grid.getMainPositioner().margin(GAP / 2);
        var adder = grid.createAdder(Math.max(1, (panelW - 16) / (cardWidth + GAP)));

        for (String profile : profiles) {
            adder.add(ProfileWidget.builder(profile)
                    .width(cardWidth)
                    .onDelete(name -> MinecraftClient.getInstance().setScreen(new ConfirmDeleteProfileScreen(name, this)))
                    .build());
        }

        grid.refreshPositions();
        grid.setPosition(panelX + (panelW - grid.getWidth()) / 2, viewTop);
        grid.forEachElement(element -> {
            if (element instanceof ClickableWidget widget) {
                cards.put(widget, widget.getY());
                addSelectableChild(widget);
            }
        });

        maxScroll = Math.max(0, grid.getHeight() - (viewBottom - viewTop));
        applyScroll();
    }

    private void create() {
        if (ModManager.createProfile(typed.trim())) {
            typed = "";
            error = "";
            clearAndInit();
        } else {
            error = "Use a new name: letters, numbers, - or _";
        }
    }

    public void refreshProfiles() {
        clearAndInit();
    }

    private void applyScroll() {
        scroll = Math.clamp(scroll, 0, maxScroll);
        cards.forEach((widget, baseY) -> {
            widget.setY(baseY - (int) scroll);
            widget.visible = widget.getBottom() > viewTop && widget.getY() < viewBottom;
        });
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        int panelH = height - MARGIN * 2;
        RoundedRectState.draw(context, panelX, MARGIN, panelW, panelH, Theme.RADIUS, Theme.BG);
        RoundedRectState.border(context, panelX, MARGIN, panelW, panelH, Theme.RADIUS, Theme.BORDER_THICKNESS, Theme.BORDER);

        context.drawCenteredTextWithShadow(textRenderer, "Profiles", width / 2, MARGIN + 10, Theme.TEXT);
        context.drawCenteredTextWithShadow(textRenderer, "Active: " + ModManager.getActiveProfile(),
                width / 2, MARGIN + 22, Theme.TEXT_MUTED);
        context.drawCenteredTextWithShadow(textRenderer, error, width / 2, MARGIN + 64, Theme.DISABLED);

        super.render(context, mouseX, mouseY, deltaTicks);

        boolean inside = mouseY >= viewTop && mouseY < viewBottom;
        context.enableScissor(panelX, viewTop, panelX + panelW, viewBottom);
        for (ClickableWidget card : cards.keySet()) {
            card.render(context, inside ? mouseX : -1, inside ? mouseY : -1, deltaTicks);
        }
        context.disableScissor();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll -= verticalAmount * 20;
        applyScroll();
        return true;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        boolean inside = click.y() >= viewTop && click.y() < viewBottom;
        if (!inside) cards.keySet().forEach(card -> card.active = false);
        boolean handled = super.mouseClicked(click, doubled);
        if (!inside) cards.keySet().forEach(card -> card.active = true);
        return handled;
    }

    @Override
    public boolean keyPressed(KeyInput keyInput) {
        if (keyInput.key() == GLFW.GLFW_KEY_ENTER && profileName.isFocused()) {
            create();
            return true;
        }
        return super.keyPressed(keyInput);
    }

    @Override
    public void close() {
        ModManager.save();
        MinecraftClient.getInstance().setScreen(parent);
    }
}