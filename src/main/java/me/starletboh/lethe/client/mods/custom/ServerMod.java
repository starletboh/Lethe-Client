package me.starletboh.lethe.client.mods.custom;

import me.starletboh.lethe.client.mods.HudMod;
import me.starletboh.lethe.client.mods.ModSettings;
import me.starletboh.lethe.client.render.GuiUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;

import static me.starletboh.lethe.client.LetheClient.MOD_ID;

public class ServerMod extends HudMod {

    private String cachedIp;
    private boolean cachedFont;
    private Text cachedText;
    private int iconWidth;
    private int iconHeight;
    private byte[] cachedIconBytes;
    private Identifier iconIdentifier;
    private NativeImageBackedTexture iconTexture;

    private static final Identifier SERVER_ICON =
            Identifier.of(MOD_ID, "server_icon");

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
                && cachedText != null) {
            return;
        }

        cachedIp = ip;
        cachedFont = useFont;

        cachedText = useFont
                ? GuiUtils.styled(ip)
                : Text.literal(ip);
    }

    private void updateIconCache(byte[] icon) {
        if (Arrays.equals(cachedIconBytes, icon)) return;

        releaseIcon();

        if (icon == null || icon.length == 0) {
            cachedIconBytes = null;
            return;
        }

        cachedIconBytes = icon.clone();

        try (ByteArrayInputStream in = new ByteArrayInputStream(icon)) {
            NativeImage image = NativeImage.read(in);

            iconWidth = image.getWidth();
            iconHeight = image.getHeight();

            iconTexture = new NativeImageBackedTexture(image::toString,image);

            MinecraftClient.getInstance().getTextureManager().registerTexture(SERVER_ICON, iconTexture);
            iconIdentifier = SERVER_ICON;

            System.out.println("Server icon loaded: " + iconWidth + "x" + iconHeight);
        } catch (IOException e) {
            System.err.println("Failed to decode server icon:");
            e.printStackTrace();
        }
    }

    private void releaseIcon() {
        if (iconIdentifier != null) {
            MinecraftClient.getInstance().getTextureManager().destroyTexture(iconIdentifier);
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
        cachedText = null;
    }

    @Override
    protected void renderContent(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        ServerInfo server = client.getCurrentServerEntry();

        if (server == null) {
            releaseIcon();
            return;
        }

        String ip = server.address;
        updateTextCache(ip);

        byte[] icon = server.getFavicon();
        updateIconCache(icon);

        int textWidth = GuiUtils.getWidth(cachedText);
        int textHeight = client.textRenderer.fontHeight;

        int iconSize = 16;
        int spacing = 4;

        boolean hasIcon = iconIdentifier != null;

        int totalWidth = textWidth + (hasIcon ? iconSize + spacing : 0);
        int totalHeight = Math.max(textHeight, hasIcon ? iconSize : 0);

        int x = (getBaseWidth() - totalWidth) / 2;
        int y = (getBaseHeight() - totalHeight) / 2;

        if (hasIcon) {
            int iconY = (getBaseHeight() - iconSize) / 2;
            context.drawTexture(RenderPipelines.GUI_TEXTURED,iconIdentifier, x, iconY, 0.0F, 0.0F, iconSize, iconSize, iconSize, iconSize);
        }

        int textX = x + (hasIcon ? iconSize + spacing : 0);
        int textY = (getBaseHeight() - textHeight) / 2;

        context.drawText(
                client.textRenderer,
                cachedText,
                textX,
                textY,
                getTextColor(),
                false
        );
    }
}