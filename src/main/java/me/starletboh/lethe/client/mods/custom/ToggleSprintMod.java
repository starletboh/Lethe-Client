package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.mods.HudMod;
import me.starletboh.lethe.client.mods.HudRenderable;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.mods.SettingInfo;
import me.starletboh.lethe.client.render.GuiUtils;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;

import java.util.Arrays;

public class ToggleSprintMod extends HudMod implements HudRenderable {
    public enum DisplayMode {
        SIMPLE,
        DETAILED,
        BRACKETED
    }

    public ToggleSprintMod() {
        super("Toggle Sprint", "toggle_sprint", defaultSettings(), Category.UTILITY,
                40, 40, 50, 15, false, 0x00000000, 0xFFFFFFFF, false, 1);
        addOption(new SettingInfo.Toggle("showStatus"));
        addOption(new SettingInfo.Toggle("toggleSneak"));
        addOption(new SettingInfo.Choice("displayMode",
                Arrays.stream(DisplayMode.values()).map(Enum::name).toList()));
    }

    private static ModSettings defaultSettings() {
        ModSettings settings = new ModSettings();
        settings.set("showStatus", true);
        settings.set("displayMode", DisplayMode.BRACKETED);
        settings.set("toggleSneak", false);
        return settings;
    }

    @Override
    protected void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null) return;

        client.options.getSprintToggled().setValue(true);
        client.options.getSneakToggled().setValue(
                getSettings().getBoolean("toggleSneak", false)
        );
    }

    @Override
    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null) return;

        client.options.getSprintToggled().setValue(true);
        client.options.getSneakToggled().setValue(
                getSettings().getBoolean("toggleSneak", false)
        );
    }

    @Override
    protected void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options == null) return;

        client.options.getSprintToggled().setValue(false);
        client.options.getSneakToggled().setValue(false);
    }

    private String format(String state) {
        return switch (getSettings().getEnum("displayMode", DisplayMode.BRACKETED)) {
            case SIMPLE -> state.replace("/Toggled", "");
            case BRACKETED -> "[" + state.replace("/Toggled", " Toggled") + "]";
            case DETAILED -> state.equals("Sprint/Toggled") ? "Sprinting (Toggled)" : state;
        };
    }

    @Override
    protected void renderContent(DrawContext context) {
        if (!getSettings().getBoolean("showStatus", false)) return;

        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) return;

        String state = "";
        double horizontalSpeedSq = player.getVelocity().horizontalLengthSquared();

        if (player.isSneaking()) {
            state = "Crouching";
        } else if (player.isSprinting() || horizontalSpeedSq > 0.0025) {
            state = "Sprinting";
        } else if (player.getAbilities().creativeMode
                && player.getAbilities().flying
                && player.getEntityWorld().getBlockState(player.getBlockPos().down()).isOf(Blocks.AIR)) {
            state = "Flying";
        }

        if (state.isEmpty()) return;

        String formatted = format(state);
        Text text = getFont()
                ? GuiUtils.styled(formatted)
                : Text.literal(formatted);

        int textWidth = GuiUtils.getWidth(text);
        int textHeight = client.textRenderer.fontHeight;

        int x = (getBaseWidth() - textWidth) / 2;
        int y = (getBaseHeight() - textHeight) / 2;

        context.drawText(client.textRenderer, text, x, y, getTextColor(), false);
    }
}