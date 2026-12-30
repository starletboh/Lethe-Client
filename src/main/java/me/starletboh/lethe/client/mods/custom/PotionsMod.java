package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.mods.HudMod;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.mods.SettingInfo;
import me.starletboh.lethe.client.render.GuiUtils;
import me.starletboh.lethe.client.screen.mod.HudEditorScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;

import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public class PotionsMod extends HudMod {
    private static final int ROW = 22, MAX_ROWS = 4;
    private static final String[] ROMAN = {"I", "II", "III", "IV", "V"};

    public PotionsMod() {
        super("Potion Effects", "potions", getDefaultSettings(), Category.UTILITY,
                10, 120,
                130, ROW * MAX_ROWS,
                false, 0x90000000, 0xFFFFFFFF, false, 1);
        addOption(new SettingInfo.Toggle("hideVanillaHUD"));
    }

    public boolean hidesVanilla() {
        return isEnabled() && getSettings().getBoolean("hideVanillaHUD", true);
    }

    private static ModSettings getDefaultSettings() {
        ModSettings modSettings = new ModSettings();
        modSettings.set("hideVanillaHUD", true);
        return modSettings;
    }

    @Override
    protected void renderContent(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        List<StatusEffectInstance> effects = new ArrayList<>();
        if (client.player != null) {
            effects.addAll(client.player.getStatusEffects());
        }

        if (effects.isEmpty() && client.currentScreen instanceof HudEditorScreen) {
            effects.add(new StatusEffectInstance(StatusEffects.SPEED, 1800, 1));
        }

        effects.sort(null);
        float tickRate = client.world != null ? client.world.getTickManager().getTickRate() : 20.0F;

        for (int i = 0; i < Math.min(effects.size(), MAX_ROWS); i++) {
            StatusEffectInstance effect = effects.get(i);
            int y = i * ROW;

            Identifier sprite = InGameHud.getEffectTexture(effect.getEffectType());
            context.drawGuiTexture(RenderPipelines.GUI_TEXTURED,sprite, 2, y + 2, 18, 18);

            int level = effect.getAmplifier();
            String levelText = level >= 0 && level < ROMAN.length
                    ? ROMAN[level] : String.valueOf(level + 1);
            MutableText name = effect.getEffectType().value().getName()
                    .copy().append(" " + levelText);

            draw(context, client, name, 24, y + 2);
            draw(context, client, StatusEffectUtil.getDurationText(effect, 1.0F, tickRate), 24, y + 12);
        }
    }

    private void draw(DrawContext context, MinecraftClient client, Text text, int x, int y) {
        Text shown = getFont()
                ? text.copy().styled(style -> style.withFont(GuiUtils.FONT))
                : text;
        context.drawText(client.textRenderer, shown, x, y, getTextColor(), false);
    }
}