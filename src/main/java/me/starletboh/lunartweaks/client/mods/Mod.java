package me.starletboh.lunartweaks.client.mods;

import me.starletboh.lunartweaks.client.LunartweaksClient;
import me.starletboh.lunartweaks.client.network.BlockListPayload;
import me.starletboh.lunartweaks.client.screen.mod.ModMenuScreen;
import me.starletboh.lunartweaks.client.screen.mod.ModSettingsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public abstract class Mod {

    private final String name;
    private final String id;

    private boolean enabled;
    private ModSettings settings;
    private Category category;
    private final List<SettingInfo> options = new ArrayList<>();

    public  enum Category {
        ALL,
        COMBAT,
        UTILITY,
        MISC,

    }

    protected Mod(String name, String id, ModSettings settings, Category category) {
        this.name = name;
        this.id = id;
        this.settings = settings;
        this.category = category;

    }



    protected final void addOption(SettingInfo option) {
        options.add(option);
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public final List<SettingInfo> getOptions() {
        return options;
    }
    public ModSettings getSettings() {
        return settings;
    }

    public void setSettings(ModSettings settings) {
        this.settings = settings;
    }

    public final void enable() {
        if (enabled) return;

        try {
            onEnable();
        } catch (RuntimeException e) {
            return;
        }
        enabled = true;
    }

    public final void disable() {
        if (!enabled) return;

        try {
            onDisable();
        } catch (RuntimeException e) {
            return;
        }
        enabled = false;
    }

    public final void toggle() {
        if(enabled) {disable();}
        else {enable();}
    }
    public final boolean isActive() {
        return enabled && !BlockListPayload.isBlocked(id);
    }
    public final boolean isOptionActive(String key) {
        return isActive()
                && !BlockListPayload.isBlocked(id + "." + key)
                && settings.getBoolean(key, false);
    }
    public void tick() {

    }

    public void createSettingsScreen(Screen parent) {
        LunartweaksClient.MC.setScreen(new ModSettingsScreen(this, parent));
    }
    protected void onEnable() {}

    protected void onDisable() {}

    public final String getName() {
        return name;
    }

    public final String getId() {
        return id;
    }

    public final boolean isEnabled() {
        return enabled;
    }
}