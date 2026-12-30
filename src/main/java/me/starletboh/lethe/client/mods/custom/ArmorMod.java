package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.HudMod;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.mods.SettingInfo;
import me.starletboh.lethe.client.screen.mod.HudEditorScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class ArmorMod extends HudMod {
    private static final Identifier SLOT = Identifier.withDefaultNamespace("hud/hotbar_offhand_left");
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
    protected void renderContent(GuiGraphicsExtractor g) {
        var mc = LetheClient.MC;
        boolean editing = LetheClient.getScreen() instanceof HudEditorScreen;
        boolean slots = getSettings().getBoolean("showSlots", true);

        for (int i = 0; i < ARMOR.length; i++) {
            int x = vertical() ? 0 : i * CELL;
            int y = vertical() ? i * CELL : 0;


            if (slots || editing) {
                g.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT,
                        29, 24,
                        0, 1,
                        x - 1, y - 1,
                        22, 22);
            }

            if (mc.player == null) continue;
            ItemStack stack = mc.player.getItemBySlot(ARMOR[i]);
            if (stack.isEmpty()) continue;

            g.item(stack, x + 2, y + 2);
            g.itemDecorations(mc.font, stack, x + 2, y + 2);
        }
    }
}