package me.starletboh.lunartweaks.client.mods.custom;

import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.mods.*;
import me.starletboh.lunartweaks.client.render.GuiUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;

import java.util.Arrays;

public class ToggleSprintMod extends HudMod implements HudRenderable {
    public enum DisplayMode {
        SIMPLE,
        DETAILED,
        BRACKETED
    }
    public ToggleSprintMod() {
        super("Toggle Sprint", "toggle_sprint", defaultSettings(), Category.UTILITY, 40, 40, 50, 15, false, 0x00000000, 0xFFFFFFFF, false, 1);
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
        LunartweaksClient.MC.options.toggleSprint().set(true);

        LunartweaksClient.MC.options.toggleCrouch().set(
                getSettings().getBoolean("toggleSneak", false)
        );
    }

    @Override
    public void tick() {
        LunartweaksClient.MC.options.toggleSprint().set(true);

        LunartweaksClient.MC.options.toggleCrouch().set(
                getSettings().getBoolean("toggleSneak", false)
        );
    }

    @Override
    protected void onDisable() {
        LunartweaksClient.MC.options.toggleSprint().set(false);
        LunartweaksClient.MC.options.toggleCrouch().set(false);
    }

    private String format(String state) {
        return switch (getSettings().getEnum("displayMode", DisplayMode.BRACKETED)) {
            case DisplayMode.SIMPLE -> state.replace("/Toggled", "");
            case DisplayMode.BRACKETED -> "[" + state.replace("/Toggled", " Toggled") + "]";
            case DisplayMode.DETAILED -> (state.equals("Sprint/Toggled")) ? "Sprinting (Toggled)" : state;
        };
    }


    @Override
    protected void renderContent(GuiGraphicsExtractor graphicsExtractor) {
        if (!getSettings().getBoolean("showStatus", false)) return;
        if (LunartweaksClient.MC.player == null) return;

        String state = "";

        if (LunartweaksClient.MC.player.isCrouching()) {
            state = "Crouching";
        } else if (LunartweaksClient.MC.player.hasMovedHorizontallyRecently()
                && LunartweaksClient.MC.player.moveDist > 2) {
            state = "Sprinting";
        } else if (LunartweaksClient.MC.player.isCreative()
                && LunartweaksClient.MC.player.flyDist > 2 && LunartweaksClient.MC.player.getBlockStateOn().is(Blocks.AIR)) {
            state = "Flying";
        }

        if (state.isEmpty()) return;

        String state2 = format(state);

        Component component = getFont()
                ? GuiUtils.styled(state2)
                : Component.literal(state2);

        int textWidth = GuiUtils.getWidth(component);
        int textHeight = LunartweaksClient.MC.font.lineHeight;

        int x = (getBaseWidth() - textWidth) / 2;
        int y = (getBaseHeight() - textHeight) / 2;

        graphicsExtractor.text(
                LunartweaksClient.MC.font,
                component,
                x,
                y,
                getTextColor()
        );
    }
}