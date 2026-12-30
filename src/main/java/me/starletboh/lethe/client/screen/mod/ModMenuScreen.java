package me.starletboh.lethe.client.screen.mod;

import me.starletboh.lethe.client.mods.Mod;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import me.starletboh.lethe.client.screen.widgets.CategoryButton;
import me.starletboh.lethe.client.screen.widgets.IconButton;
import me.starletboh.lethe.client.screen.widgets.ModWidget;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.GridWidget;
import net.minecraft.client.gui.widget.SimplePositioningWidget;
import net.minecraft.text.Text;

import static me.starletboh.lethe.client.render.GuiUtils.styled;

public class ModMenuScreen extends Screen {

    private int gridWidth;
    private int gridHeight;
    private int gridX;
    private int gridY;

    private Mod.Category category = Mod.Category.ALL;

    private final Screen parent;

    public ModMenuScreen(Text title, Screen parent) {
        super(title);
        this.parent = parent;
    }

    @Override
    protected void init() {
        createCategories();
        createMods();
    }

    private void createCategories() {
        GridWidget gridLayout = new GridWidget();
        gridLayout.getMainPositioner().margin(10, 15);

        GridWidget.Adder adder = gridLayout.createAdder(5);

        adder.add(createCategoryButton("ALL", Mod.Category.ALL));
        adder.add(createCategoryButton("COMBAT", Mod.Category.COMBAT));
        adder.add(createCategoryButton("UTILITY", Mod.Category.UTILITY));
        adder.add(new IconButton(0, 0, "profiles", Text.empty(),
                () -> MinecraftClient.getInstance().setScreen(
                        new ProfileScreen(styled("Profiles"), this)
                ), styled("Profile Manager"), true));
        adder.add(new IconButton(0, 0, "edit", Text.empty(),
                () -> MinecraftClient.getInstance().setScreen(
                        new HudEditorScreen(this)
                ), styled("Edit HUD"), true));

        gridLayout.refreshPositions();

        SimplePositioningWidget.setPos(
                gridLayout, 0, -gridLayout.getHeight() - 20, this.width, this.height, 0.5F, 0.25F
        );

        gridLayout.forEachElement(element -> {
            if (element instanceof ClickableWidget widget) {
                addDrawableChild(widget);
            }
        });
    }

    private CategoryButton createCategoryButton(String name, Mod.Category selectedCategory) {
        return CategoryButton.builder(
                Text.literal(name),
                () -> {
                    if (category != selectedCategory) {
                        category = selectedCategory;
                        clearAndInit();
                    }
                }
        ).build();
    }

    private void createMods() {
        GridWidget gridLayout = new GridWidget();
        gridLayout.getMainPositioner().margin(10, 5);

        GridWidget.Adder adder = gridLayout.createAdder(5);

        int cardWidth = 0;
        for (Mod mod : ModManager.getRegisteredMods()) {
            cardWidth = Math.max(cardWidth, ModWidget.builder(mod).build().getWidth());
        }

        for (Mod mod : ModManager.getRegisteredMods()) {
            if (category == Mod.Category.ALL || mod.getCategory() == category) {
                adder.add(ModWidget.builder(mod).width(cardWidth).build());
            }
        }

        gridLayout.refreshPositions();

        SimplePositioningWidget.setPos(
                gridLayout, 0, 0, this.width, this.height, 0.5F, 0.25F
        );

        gridLayout.forEachElement(element -> {
            if (element instanceof ClickableWidget widget) {
                addDrawableChild(widget);
            }
        });

        gridWidth = gridLayout.getWidth();
        gridHeight = gridLayout.getHeight();
        gridX = gridLayout.getX();
        gridY = gridLayout.getY();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        int x = gridX - 5;
        int w = gridWidth + 10;

        RoundedRectState.draw(context, x, gridY, w, gridHeight, Theme.RADIUS, Theme.BG);
        RoundedRectState.border(context, x, gridY, w, gridHeight, Theme.RADIUS, Theme.BORDER_THICKNESS, Theme.BORDER);

        super.render(context, mouseX, mouseY, deltaTicks);
    }

    @Override
    public void close() {
        ModManager.save();
        MinecraftClient.getInstance().setScreen(this.parent);
    }
}