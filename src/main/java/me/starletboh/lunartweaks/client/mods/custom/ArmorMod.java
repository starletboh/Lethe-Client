package me.starletboh.lunartweaks.client.mods.custom;

import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.mods.HudMod;
import me.starletboh.lunartweaks.client.mods.ModSettings;
import me.starletboh.lunartweaks.client.mods.SettingInfo;
import me.starletboh.lunartweaks.client.screen.mod.HudEditorScreen;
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
        super("Armor", "armor", new ModSettings(), Category.UTILITY,
                10, 80,
                CELL * ARMOR.length, CELL,
                false, 0x90000000, 0xFFFFFFFF, false, 1);

        getSettings().set("showSlots", true);
        getSettings().set("vertical", false);
        addOption(new SettingInfo.Toggle("showSlots"));
        addOption(new SettingInfo.Toggle("vertical"));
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
        var mc = LunartweaksClient.MC;
        boolean editing = mc.screen instanceof HudEditorScreen;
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