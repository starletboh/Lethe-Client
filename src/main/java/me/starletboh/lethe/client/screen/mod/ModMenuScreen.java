
package me.starletboh.lethe.client.screen.mod;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.Mod;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.Theme;
import me.starletboh.lethe.client.screen.widgets.CategoryButton;
import me.starletboh.lethe.client.screen.widgets.IconButton;
import me.starletboh.lethe.client.screen.widgets.ModWidget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.jspecify.annotations.NonNull;

import static me.starletboh.lethe.client.render.GuiUtils.styled;

public class ModMenuScreen extends Screen {

    private int gridWidth;
    private int gridHeight;
    private int gridX;
    private int gridY;

    private Mod.Category category = Mod.Category.ALL;

    private final Screen parent;

    public ModMenuScreen(Component title, Screen parent) {
        super(title);
        this.parent = parent;
    }

    @Override
    protected void init() {
        createCategories();
        createMods();
//        addRenderableWidget(CategoryButton.builder(Component.literal("EDIT HUD"),
//                        () -> LetheClient.setScreen(new HudEditorScreen(this)))
//                .pos(10, 10).build());
    }

    private void createCategories() {
        GridLayout gridLayout = new GridLayout();
        gridLayout.defaultCellSetting().padding(10, 15);

        GridLayout.RowHelper helper = gridLayout.createRowHelper(5);

        helper.addChild(createCategoryButton("ALL", Mod.Category.ALL));
        helper.addChild(createCategoryButton("COMBAT", Mod.Category.COMBAT));
        helper.addChild(createCategoryButton("UTILITY", Mod.Category.UTILITY));
        helper.addChild(new IconButton(0, 0, "profiles", Component.empty(),
                () -> LetheClient.setScreen(
                        new ProfileScreen(styled("Profiles"), this)
                ), styled("Profile Manager"), true));
        helper.addChild(new IconButton(0, 0, "edit", Component.empty(),
                () -> LetheClient.setScreen(new HudEditorScreen(this)
                ), styled("Edit HUD"), true));


        gridLayout.arrangeElements();

        FrameLayout.alignInRectangle(gridLayout, 0, -gridLayout.getHeight() - 20, this.width, this.height, 0.5F, 0.25F);

        gridLayout.visitWidgets(this::addRenderableWidget);
    }

    private CategoryButton createCategoryButton(String name, Mod.Category selectedCategory) {
        return CategoryButton.builder(
                Component.literal(name),
                () -> {
                    if (category != selectedCategory) {
                        category = selectedCategory;
                        rebuildWidgets();
                    }
                }
        ).build();
    }

    private void createMods() {
        GridLayout gridLayout = new GridLayout();
        gridLayout.defaultCellSetting().padding(10, 5);

        GridLayout.RowHelper helper = gridLayout.createRowHelper(5);

        int cardWidth = 0;
        for (Mod mod : ModManager.getRegisteredMods()) {
            cardWidth = Math.max(cardWidth, ModWidget.builder(mod).build().getWidth());
        }

        for (Mod mod : ModManager.getRegisteredMods()) {
            if (category == Mod.Category.ALL || mod.getCategory() == category) {
                helper.addChild(ModWidget.builder(mod).width(cardWidth).build());
            }
        }

        gridLayout.arrangeElements();

        FrameLayout.alignInRectangle(gridLayout, 0, 0, this.width, this.height, 0.5F, 0.25F);

        gridLayout.visitWidgets(this::addRenderableWidget);

        gridWidth = gridLayout.getWidth();
        gridHeight = gridLayout.getHeight();
        gridX = gridLayout.getX();
        gridY = gridLayout.getY();
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        RoundedRectState.draw(graphics, gridX - 5, gridY, gridWidth + 10, gridHeight, Theme.RADIUS, Theme.BG);

        RoundedRectState.border(graphics, gridX - 5, gridY, gridWidth + 10, gridHeight, Theme.RADIUS, Theme.BORDER_THICKNESS, Theme.BORDER);

        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        ModManager.save();
        LetheClient.setScreen(this.parent);
    }
}
