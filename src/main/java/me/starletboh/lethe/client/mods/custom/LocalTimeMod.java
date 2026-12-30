package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.mods.HudMod;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.mods.SettingInfo;
import me.starletboh.lethe.client.render.GuiUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

public class LocalTimeMod extends HudMod {

    public enum FORMAT {
        TWELVE_HOUR,
        TWENTY_FOUR_HOUR
    }

    private String cachedTime = "";
    private Text cachedText;

    private FORMAT cachedFormat;
    private boolean cachedFont;

    public LocalTimeMod() {
        super(
                "Local Time",
                "local_time",
                defaultSettings(),
                Category.UTILITY,
                20, 20, 70, 20,
                true,
                0xFF000000,
                0xFFFFFFFF,
                false,
                1
        );

        addOption(new SettingInfo.Choice(
                "timeFormat",
                Arrays.stream(FORMAT.values()).map(Enum::name).toList()
        ));
    }

    private static ModSettings defaultSettings() {
        ModSettings settings = new ModSettings();
        settings.set("timeFormat", FORMAT.TWENTY_FOUR_HOUR);
        return settings;
    }

    @Override
    protected void onDisable() {
        cachedTime = "";
        cachedText = null;
    }

    private void updateCache() {
        FORMAT format = getSettings().getEnum(
                "timeFormat",
                FORMAT.TWENTY_FOUR_HOUR
        );

        boolean useFont = getFont();

        DateTimeFormatter formatter = switch (format) {
            case TWELVE_HOUR -> DateTimeFormatter.ofPattern("hh:mm a");
            case TWENTY_FOUR_HOUR -> DateTimeFormatter.ofPattern("HH:mm");
        };

        String time = ZonedDateTime.now().format(formatter);

        if (time.equals(cachedTime)
                && format == cachedFormat
                && useFont == cachedFont
                && cachedText != null) {
            return;
        }

        cachedTime = time;
        cachedFormat = format;
        cachedFont = useFont;

        cachedText = useFont
                ? GuiUtils.styled(time)
                : Text.literal(time);
    }

    @Override
    protected void renderContent(DrawContext context) {
        updateCache();

        MinecraftClient client = MinecraftClient.getInstance();
        var textRenderer = client.textRenderer;

        int textWidth = GuiUtils.getWidth(cachedText);
        int x = (getBaseWidth() - textWidth) / 2;
        int y = (getBaseHeight() - textRenderer.fontHeight) / 2;

        context.drawText(
                textRenderer,
                cachedText,
                x,
                y,
                getTextColor(),
                false
        );
    }
}