package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.Mod;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.mods.SettingInfo;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

import static me.starletboh.lethe.client.LetheClient.zoomKey;

public class ZoomMod extends Mod {

    private float currentZoom = 1.0f;
    private float targetZoom = 0.25f;
    private boolean wasZooming = false;
    private boolean originalSmoothCamera = false;

    private static final float MIN_ZOOM = 0.05f;
    private static final float MAX_ZOOM = 0.85f;

    public ZoomMod() {
        super("Zoom", "zoom", defaultSettings(), Category.UTILITY);

        addOption(new SettingInfo.Slider("zoomPercent", 5, 80));
        addOption(new SettingInfo.Slider("smoothness", 1, 100));
        addOption(new SettingInfo.Toggle("smoothCamera"));
        addOption(new SettingInfo.Toggle("scrollZoom"));
    }

    private static ModSettings defaultSettings() {
        ModSettings modSettings = new ModSettings();
        modSettings.set("zoomPercent", 25);
        modSettings.set("smoothness", 15);
        modSettings.set("smoothCamera", true);
        modSettings.set("scrollZoom", true);
        return modSettings;
    }

    public static ZoomMod active() {
        ZoomMod mod = ModManager.getMod(ZoomMod.class);
        return mod != null && mod.isActive() ? mod : null;
    }

    public boolean isZooming() {
        return isActive() && zoomKey.isPressed();
    }

    @Override
    protected void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (wasZooming && client.options != null) {
            client.options.smoothCameraEnabled = originalSmoothCamera;
        }
        wasZooming = false;
        currentZoom = 1.0f;
    }

    public void adjustZoom(double scrollDelta) {
        if (!isZooming() || !isOptionActive("scrollZoom")) return;
        float step = (float) (-scrollDelta * 0.05f);
        targetZoom = MathHelper.clamp(targetZoom + step, MIN_ZOOM, MAX_ZOOM);
    }

    public float getFovMultiplier(float originalFov) {
        MinecraftClient client = MinecraftClient.getInstance();
        boolean zooming = isZooming();

        if (zooming && !wasZooming) {
            targetZoom = getSettings().getInt("zoomPercent", 25) / 100.0f;
            if (isOptionActive("smoothCamera") && client.options != null) {
                originalSmoothCamera = client.options.smoothCameraEnabled;
                client.options.smoothCameraEnabled = true;
            }
        } else if (!zooming && wasZooming) {
            if (isOptionActive("smoothCamera") && client.options != null) {
                client.options.smoothCameraEnabled = originalSmoothCamera;
            }
        }
        wasZooming = zooming;

        float goal = zooming ? targetZoom : 1.0f;
        float speed = Math.max(0.01f, getSettings().getInt("smoothness", 15) / 100.0f);
        currentZoom += (goal - currentZoom) * speed;

        if (!zooming && Math.abs(currentZoom - 1.0f) < 0.005f) {
            currentZoom = 1.0f;
            return originalFov;
        }
        return originalFov * currentZoom;
    }
}