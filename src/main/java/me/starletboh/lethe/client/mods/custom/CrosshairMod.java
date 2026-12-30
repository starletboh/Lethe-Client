package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.mods.Mod;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.mods.SettingInfo;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.Arrays;

public class CrosshairMod extends Mod {
    public enum Shape { CROSS, DOT, CUSTOM }

    public CrosshairMod() {
        super("Better Crosshair", "crosshair", defaultSettings(), Category.UTILITY);

        addOption(new SettingInfo.Choice("shape",
                Arrays.stream(Shape.values()).map(Enum::name).toList()));

        addOption(new SettingInfo.Toggle("showOnF5"));
        addOption(new SettingInfo.Toggle("attackCooldown"));
        addOption(new SettingInfo.ColorInput("attackCooldownColor"));
        addOption(new SettingInfo.DrawInput("cells"));
    }

    private static ModSettings defaultSettings() {
        ModSettings s = new ModSettings();
        s.set("shape", Shape.CROSS.name());
        s.set("showOnF5", true);
        s.set("attackCooldown", true);
        s.set("attackCooldownColor", 0xFFFF5555);
        s.set("cells", new int[15][15]);
        return s;
    }

    public void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        ModSettings s = getSettings();
        if (client.player == null || client.options == null) return;
        if (!client.options.getPerspective().isFirstPerson() && !s.getBoolean("showOnF5", true)) return;

        int cx = context.getScaledWindowWidth() / 2;
        int cy = context.getScaledWindowHeight() / 2;
        int color = s.getInt("color", 0xFFFFFFFF);

        switch (s.getEnum("shape", Shape.CROSS)) {
            case CROSS -> {
                context.fill(cx - 5, cy, cx + 6, cy + 1, color);
                context.fill(cx, cy - 5, cx + 1, cy, color);
                context.fill(cx, cy + 1, cx + 1, cy + 6, color);
            }
            case DOT -> context.fill(cx - 1, cy - 1, cx + 1, cy + 1, color);
            case CUSTOM -> {
                int[][] cells = s.getColorGrid("cells", new int[15][15]);
                for (int row = 0; row < cells.length; row++) {
                    for (int col = 0; col < cells[row].length; col++) {
                        if (cells[row][col] == 0) continue;
                        int x = cx - cells[row].length / 2 + col;
                        int y = cy - cells.length / 2 + row;
                        context.fill(x, y, x + 1, y + 1, cells[row][col]);
                    }
                }
            }
        }

        float charge = client.player.getAttackCooldownProgress(0.0F);
        if (s.getBoolean("attackCooldown", true) && charge < 1.0F) {
            context.fill(cx - 8, cy + 10, cx + 8, cy + 12, 0x80000000);
            context.fill(cx - 8, cy + 10, cx - 8 + Math.round(16 * charge), cy + 12,
                    s.getInt("attackCooldownColor", 0xFFFF5555));
        }
    }
}