package me.starletboh.lunartweaks.client.mods.custom;

import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.mods.HudMod;
import me.starletboh.lunartweaks.client.mods.ModSettings;
import me.starletboh.lunartweaks.client.mods.SettingInfo;
import me.starletboh.lunartweaks.client.render.GuiUtils;
import me.starletboh.lunartweaks.client.screen.mod.HudEditorScreen;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;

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
    protected void renderContent(GuiGraphicsExtractor g) {
        var mc = LunartweaksClient.MC;
        List<MobEffectInstance> effects = new ArrayList<>();
        if (mc.player != null) effects.addAll(mc.player.getActiveEffects());


        if (effects.isEmpty() && mc.screen instanceof HudEditorScreen) {
            effects.add(new MobEffectInstance(MobEffects.SPEED, 1800, 1));
        }

        effects.sort(null);
        float tickRate = mc.level != null ? mc.level.tickRateManager().tickrate() : 20f;

        for (int i = 0; i < Math.min(effects.size(), MAX_ROWS); i++) {
            MobEffectInstance effect = effects.get(i);
            int y = i * ROW;

            g.blitSprite(RenderPipelines.GUI_TEXTURED,
                    Gui.getMobEffectSprite(effect.getEffect()), 2, y + 2, 18, 18);

            int level = effect.getAmplifier();
            String levelText = level >= 0 && level < ROMAN.length
                    ? ROMAN[level] : String.valueOf(level + 1);
            Component name = effect.getEffect().value().getDisplayName()
                    .copy().append(" " + levelText);

            draw(g, name, 24, y + 2);
            draw(g, MobEffectUtil.formatDuration(effect, 1f, tickRate), 24, y + 12);
        }
    }



    private void draw(GuiGraphicsExtractor g, Component text, int x, int y) {
        Component shown = getFont()
                ? text.copy().withStyle(style -> style.withFont(GuiUtils.FONT))
                : text;
        g.text(LunartweaksClient.MC.font, shown, x, y, getTextColor());
    }
}