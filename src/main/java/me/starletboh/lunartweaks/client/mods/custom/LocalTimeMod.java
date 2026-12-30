
package me.starletboh.lunartweaks.client.mods.custom;

import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.mods.HudMod;
import me.starletboh.lunartweaks.client.mods.HudRenderable;
import me.starletboh.lunartweaks.client.mods.ModSettings;
import me.starletboh.lunartweaks.client.mods.SettingInfo;
import me.starletboh.lunartweaks.client.render.GuiUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

public class LocalTimeMod extends HudMod implements HudRenderable {

    public enum FORMAT {
        TWELVE_HOUR,
        TWENTY_FOUR_HOUR
    }

    private String cachedTime = "";
    private Component cachedComponent;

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
    protected void onEnable() {
        System.out.println(getName() + " enabled");
    }

    @Override
    protected void onDisable() {
        System.out.println(getName() + " disabled");
        cachedTime = "";
        cachedComponent = null;
    }

    private void updateCache() {
        FORMAT format = getSettings().getEnum(
                "timeFormat",
                FORMAT.TWENTY_FOUR_HOUR
        );

        boolean useFont = getFont();

        DateTimeFormatter formatter = switch (format) {
            case TWELVE_HOUR ->
                    DateTimeFormatter.ofPattern("hh:mm a");

            case TWENTY_FOUR_HOUR ->
                    DateTimeFormatter.ofPattern("HH:mm");
        };

        String time = ZonedDateTime.now().format(formatter);

        if (time.equals(cachedTime)
                && format == cachedFormat
                && useFont == cachedFont
                && cachedComponent != null) {
            return;
        }

        cachedTime = time;
        cachedFormat = format;
        cachedFont = useFont;

        cachedComponent = useFont
                ? GuiUtils.styled(time)
                : Component.literal(time);
    }

    @Override
    protected void renderContent(GuiGraphicsExtractor graphics) {
        updateCache();

        var font = LunartweaksClient.MC.font;

        int textWidth = GuiUtils.getWidth(cachedComponent);
        int x = (getBaseWidth() - textWidth) / 2;
        int y = (getBaseHeight() - font.lineHeight) / 2;

        graphics.text(
                font,
                cachedComponent,
                x,
                y,
                getTextColor()
        );
    }
}
