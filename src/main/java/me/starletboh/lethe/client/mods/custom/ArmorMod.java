package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.mods.HudMod;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.mods.SettingInfo;
import me.starletboh.lethe.client.screen.mod.HudEditorScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class ArmorMod extends HudMod {
    private static final Identifier SLOT = Identifier.ofVanilla("hud/hotbar_offhand_left");
    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final int CELL = 20;

    public ArmorMod() {
        super("Armor", "armor", defaultSettings(), Category.UTILITY,
                10, 80,
                CELL * ARMOR.length, CELL,
                false, 0x90000000, 0xFFFFFFFF, false, 1);

        addOption(new SettingInfo.Toggle("showSlots"));
        addOption(new SettingInfo.Toggle("vertical"));
    }

    private static ModSettings defaultSettings() {
        ModSettings modSettings = new ModSettings();
        modSettings.set("showSlots", true);
        modSettings.set("vertical", false);
        return modSettings;
    }

    private boolean vertical() {
        return getSettings().getBoolean("vertical", false);
    }

    @Override
    public int getWidth() {
        return vertical() ? super.getHeight() : super.getWidth();
    }

    @Override
    public int getHeight() {
        return vertical() ? super.getWidth() : super.getHeight();
    }

    @Override
    public int getBaseWidth() {
        return vertical() ? CELL : CELL * ARMOR.length;
    }

    @Override
    public int getBaseHeight() {
        return vertical() ? CELL * ARMOR.length : CELL;
    }

    @Override
    protected void renderContent(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        boolean editing = client.currentScreen instanceof HudEditorScreen;
        boolean slots = getSettings().getBoolean("showSlots", true);

        for (int i = 0; i < ARMOR.length; i++) {
            int x = vertical() ? 0 : i * CELL;
            int y = vertical() ? i * CELL : 0;

            if (slots || editing) {
                context.drawGuiTexture(
                        RenderPipelines.GUI_TEXTURED,
                        SLOT,
                        29, 24,
                        0, 1,
                        x - 1, y - 1,
                        22, 22
                );
            }

            if (client.player == null) continue;
            ItemStack stack = client.player.getEquippedStack(ARMOR[i]);
            if (stack.isEmpty()) continue;

            context.drawItem(stack, x + 2, y + 2);
            context.drawStackOverlay(client.textRenderer, stack, x + 2, y + 2);
        }
    }
}