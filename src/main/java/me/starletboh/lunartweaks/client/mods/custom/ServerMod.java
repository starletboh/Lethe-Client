package me.starletboh.lunartweaks.client.mods.custom;

import com.mojang.blaze3d.platform.NativeImage;
import me.starletboh.lunartweaks.client.mods.HudMod;
import me.starletboh.lunartweaks.client.mods.HudRenderable;
import me.starletboh.lunartweaks.client.mods.ModSettings;
import me.starletboh.lunartweaks.client.render.GuiUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.util.Arrays;

import static me.starletboh.lunartweaks.client.LunartweaksClient.MC;
import static me.starletboh.lunartweaks.client.LunartweaksClient.MOD_ID;

public class ServerMod extends HudMod implements HudRenderable {

    private String cachedIp;
    private boolean cachedFont;
    private Component cachedComponent;
    private int iconWidth;
    private int iconHeight;
    private byte[] cachedIconBytes;
    private Identifier iconIdentifier;
    private DynamicTexture iconTexture;
    private static final Identifier SERVER_ICON =
            Identifier.fromNamespaceAndPath(MOD_ID, "server_icon");
    public ServerMod() {
        super(
                "Server Showoff",
                "server_mod",
                defaultSettings(),
                Category.UTILITY,
                30, 40,
                150, 20,
                false,
                0x00000000,
                0xFFFFFFFF,
                false,
                1
        );
    }

    private static ModSettings defaultSettings() {
        return new ModSettings();
    }

    private void updateTextCache(String ip) {
        boolean useFont = getFont();

        if (ip.equals(cachedIp)
                && cachedFont == useFont
                && cachedComponent != null) {
            return;
        }

        cachedIp = ip;
        cachedFont = useFont;

        cachedComponent = useFont
                ? GuiUtils.styled(ip)
                : Component.literal(ip);
    }





    private void updateIconCache(byte[] icon) {
        if (Arrays.equals(cachedIconBytes, icon)) return;

        releaseIcon();

        if (icon == null || icon.length == 0) {
            cachedIconBytes = null;
            return;
        }

        // Cache even failed data to avoid decoding it every frame.
        cachedIconBytes = icon.clone();

        try {
            NativeImage image = NativeImage.read(icon);

            iconWidth = image.getWidth();
            iconHeight = image.getHeight();

            iconTexture = new DynamicTexture(
                    () -> "lunartweaks_server_icon",
                    image
            );

            MC.getTextureManager().register(SERVER_ICON, iconTexture);
            iconIdentifier = SERVER_ICON;

            System.out.println("Server icon loaded: " + iconWidth + "x" + iconHeight);

        } catch (IOException e) {
            System.err.println("Failed to decode server icon:");
            e.printStackTrace();
        }
    }

    private void releaseIcon() {
        if (iconIdentifier != null) {
            MC.getTextureManager().release(iconIdentifier);
        }

        iconIdentifier = null;
        iconTexture = null;
        cachedIconBytes = null;
        iconWidth = 0;
        iconHeight = 0;
    }

    @Override
    protected void onEnable() {
        System.out.println(getName() + " enabled");
    }

    @Override
    protected void onDisable() {
        System.out.println(getName() + " disabled");
        releaseIcon();
        cachedIp = null;
        cachedComponent = null;
    }

    @Override
    protected void renderContent(GuiGraphicsExtractor graphicsExtractor) {
        if (MC.player == null) return;

        var server = MC.getCurrentServer();

        if (server == null) {
            releaseIcon();
            return;
        }

        String ip = server.ip;

        updateTextCache(ip);

        byte[] icon = server.getIconBytes();

        System.out.println(
                icon == null
                        ? "Server icon is NULL"
                        : "Server icon bytes: " + icon.length
        );
        updateIconCache(icon);

        int textWidth = GuiUtils.getWidth(cachedComponent);
        int textHeight = MC.font.lineHeight;

        int iconSize = 16;
        int spacing = 4;

        boolean hasIcon = iconIdentifier != null;

        int totalWidth = textWidth + (hasIcon ? iconSize + spacing : 0);
        int totalHeight = Math.max(textHeight, hasIcon ? iconSize : 0);

        int x = (getBaseWidth() - totalWidth) / 2;
        int y = (getBaseHeight() - totalHeight) / 2;

        if (hasIcon) {
            int iconY = (getBaseHeight() - iconSize) / 2;

            graphicsExtractor.blit(
                    RenderPipelines.GUI_TEXTURED,
                    iconIdentifier,
                    x,
                    iconY,
                    0,
                    0,
                       16, 16, 16, 16 ,
                    0xFFFFFFFF
            );
        }

        int textX = x + (hasIcon ? iconSize + spacing : 0);
        int textY = (getBaseHeight() - textHeight) / 2;

        graphicsExtractor.text(
                MC.font,
                cachedComponent,
                textX,
                textY,
                getTextColor()
        );
    }
}