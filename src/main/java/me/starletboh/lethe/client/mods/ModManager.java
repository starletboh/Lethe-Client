package me.starletboh.lethe.client.mods;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.starletboh.lethe.client.mods.custom.ArmorMod;
import me.starletboh.lethe.client.mods.custom.CoordinatesMod;
import me.starletboh.lethe.client.mods.custom.CpsMod;
import me.starletboh.lethe.client.mods.custom.CrosshairMod;
import me.starletboh.lethe.client.mods.custom.CrystalOptimizer;
import me.starletboh.lethe.client.mods.custom.FPSMod;
import me.starletboh.lethe.client.mods.custom.KeystrokesMod;
import me.starletboh.lethe.client.mods.custom.LocalTimeMod;
import me.starletboh.lethe.client.mods.custom.NametagMod;
import me.starletboh.lethe.client.mods.custom.OverlaysFixMod;
import me.starletboh.lethe.client.mods.custom.PingMod;
import me.starletboh.lethe.client.mods.custom.PotionsMod;
import me.starletboh.lethe.client.mods.custom.ServerMod;
import me.starletboh.lethe.client.mods.custom.ToggleSprintMod;
import me.starletboh.lethe.client.mods.custom.ZoomMod;
import me.starletboh.lethe.client.screen.mod.HudEditorScreen;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static me.starletboh.lethe.client.LetheClient.MOD_ID;

public class ModManager {

    private static final List<Mod> registeredMods = new ArrayList<>();
    private static final Path CONFIG_DIR = Path.of("config/lethe");

    private static final Path PROFILES_DIR = CONFIG_DIR.resolve("profiles");
    private static final Path PROFILE_CONFIG = CONFIG_DIR.resolve("profile.json");
    private static String activeProfile = "default";

    public static List<Mod> getRegisteredMods() {
        return registeredMods;
    }

    public static void registerHuds() {
        MinecraftClient client = MinecraftClient.getInstance();

        for (Mod mod : registeredMods) {
            if (mod instanceof HudMod hud) {
                Identifier id = Identifier.of(MOD_ID, mod.getId());
                HudElementRegistry.addLast(id, (context, tickCounter) -> {
                    if (mod.isActive() && !(client.currentScreen instanceof HudEditorScreen)) {
                        hud.renderHud(context);
                    }
                });
            }
        }

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (context, tickCounter) -> {
            Mod mod = getModById("crosshair");
            if (mod instanceof CrosshairMod crosshair && crosshair.isActive()) {
                crosshair.render(context);
            } else {
                vanilla.render(context, tickCounter);
            }
        });

        HudElementRegistry.replaceElement(VanillaHudElements.STATUS_EFFECTS, vanilla -> (context, tickCounter) -> {
            boolean hide = getModById("potions") instanceof PotionsMod potions && potions.hidesVanilla();
            if (!hide) {
                vanilla.render(context, tickCounter);
            }
        });

        HudElementRegistry.replaceElement(VanillaHudElements.MISC_OVERLAYS, vanilla -> (context, tickCounter) -> {
            OverlaysFixMod view = OverlaysFixMod.active();
            boolean clear = view != null && view.isOptionActive("clearScreen")
                    && !(client.player != null && client.player.isUsingSpyglass());
            if (!clear) {
                vanilla.render(context, tickCounter);
            }
        });
    }

    public static void register() {
        registerDefaults();
        for (Mod mod : registeredMods) mod.getSettings().saveDefaults();
        load();
        registerHuds();
    }

    private static void registerDefaults() {
        registeredMods.addAll(List.of(
                new ToggleSprintMod(), new CrosshairMod(), new CoordinatesMod(),
                new PingMod(), new FPSMod(), new CrystalOptimizer(), new CpsMod(),
                new ServerMod(), new LocalTimeMod(), new KeystrokesMod(),
                new PotionsMod(), new ArmorMod(), new NametagMod(), new OverlaysFixMod(),
                new ZoomMod()
        ));
    }

    public static <T extends Mod> @Nullable T getMod(Class<T> modClass) {
        for (Mod mod : registeredMods) {
            if (modClass.isInstance(mod)) {
                return modClass.cast(mod);
            }
        }
        return null;
    }

    public static void tick() {
        for (Mod mod : registeredMods) {
            if (mod.isActive()) {
                try {
                    mod.tick();
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private static @Nullable Mod getModById(String id) {
        Mod temp = null;
        for (Mod mod : registeredMods) {
            if (mod.getId().equalsIgnoreCase(id)) temp = mod;
        }
        return temp;
    }

    private static void createConfigPath() {
        try {
            Files.createDirectories(PROFILES_DIR);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static Path getActiveProfilePath() {
        return PROFILES_DIR.resolve(activeProfile + ".json");
    }

    private static void loadActiveProfile() {
        Gson gson = new Gson();

        if (!Files.exists(PROFILE_CONFIG)) {
            activeProfile = "default";
            saveActiveProfile();
            return;
        }

        try (FileReader reader = new FileReader(PROFILE_CONFIG.toFile())) {
            JsonObject config = JsonParser.parseReader(reader).getAsJsonObject();

            activeProfile = config.has("activeProfile")
                    ? config.get("activeProfile").getAsString()
                    : "default";
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            activeProfile = "default";
        }
    }

    private static void saveActiveProfile() {
        createConfigPath();

        JsonObject config = new JsonObject();
        config.addProperty("activeProfile", activeProfile);

        try (FileWriter writer = new FileWriter(PROFILE_CONFIG.toFile())) {
            new GsonBuilder().setPrettyPrinting().create().toJson(config, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String getActiveProfile() {
        return activeProfile;
    }

    public static List<String> getProfiles() {
        createConfigPath();

        try (var files = Files.list(PROFILES_DIR)) {
            return files
                    .filter(path -> path.toString().endsWith(".json"))
                    .map(path -> path.getFileName().toString()
                            .replaceFirst("\\.json$", ""))
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .toList();
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static boolean createProfile(String name) {
        if (name == null || !name.matches("[a-zA-Z0-9_-]+")) {
            return false;
        }

        createConfigPath();

        Path path = PROFILES_DIR.resolve(name + ".json");

        if (Files.exists(path)) {
            return false;
        }

        String previousProfile = activeProfile;

        save();

        activeProfile = name;
        save();

        activeProfile = previousProfile;
        saveActiveProfile();

        load();

        return true;
    }

    public static void setActiveProfile(String profile) {
        if (profile == null || !profile.matches("[a-zA-Z0-9_-]+")) {
            throw new IllegalArgumentException("Invalid profile name");
        }

        save();

        activeProfile = profile;
        saveActiveProfile();

        load();
    }

    public static boolean deleteProfile(String name) {
        if (name == null || !name.matches("[a-zA-Z0-9_-]+")) {
            return false;
        }

        if (name.equalsIgnoreCase("default")) return false;
        if (name.equalsIgnoreCase(activeProfile)) {
            return false;
        }

        Path path = PROFILES_DIR.resolve(name + ".json");

        try {
            return Files.deleteIfExists(path);
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void load() {
        createConfigPath();
        loadActiveProfile();

        Path profilePath = getActiveProfilePath();

        if (!Files.exists(profilePath)) {
            save();
            return;
        }

        Gson gson = new Gson();

        try (FileReader reader = new FileReader(profilePath.toFile())) {
            JsonObject mods = JsonParser.parseReader(reader)
                    .getAsJsonObject()
                    .getAsJsonObject("mods");

            if (mods == null) return;

            for (Map.Entry<String, JsonElement> entry : mods.entrySet()) {
                Mod mod = getModById(entry.getKey());
                if (mod == null) continue;

                JsonObject data = entry.getValue().getAsJsonObject();

                if (data.has("settings")) {
                    for (Map.Entry<String, JsonElement> setting :
                            data.getAsJsonObject("settings").entrySet()) {
                        mod.getSettings().set(
                                setting.getKey(),
                                gson.fromJson(setting.getValue(), Object.class)
                        );
                    }
                }

                if (data.has("enabled") && data.get("enabled").getAsBoolean()) {
                    try {
                        mod.enable();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    mod.disable();
                }
            }
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        createConfigPath();

        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        JsonObject root = new JsonObject();
        JsonObject modsObject = new JsonObject();

        for (Mod mod : registeredMods) {
            JsonObject entry = new JsonObject();

            entry.addProperty("enabled", mod.isEnabled());
            entry.add("settings", gson.toJsonTree(
                    mod.getSettings().getSettings()
            ));

            modsObject.add(mod.getId(), entry);
        }

        root.add("mods", modsObject);

        try (FileWriter writer = new FileWriter(getActiveProfilePath().toFile())) {
            gson.toJson(root, writer);
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
        }
    }
}