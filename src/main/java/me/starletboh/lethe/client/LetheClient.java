package me.starletboh.lethe.client;

import me.starletboh.lethe.client.commands.ModCommands;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.network.BlockListPayload;
import me.starletboh.lethe.client.render.GuiUtils;
import me.starletboh.lethe.client.screen.mod.ModMenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import static net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding;

public class LetheClient implements ClientModInitializer {
    public static final String MOD_ID = "lethe";

    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));

    private static KeyBinding openMenu;
    public static KeyBinding zoomKey;
    public static MinecraftClient MC = MinecraftClient.getInstance();
    @Override
    public void onInitializeClient() {
        openMenu = registerKeyBinding(new KeyBinding(
                "key." + MOD_ID + ".openMenu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                CATEGORY
        ));
        zoomKey = registerKeyBinding(new KeyBinding(
                "key." + MOD_ID + ".zoom",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                CATEGORY
        ));

        ModManager.register();
        ModCommands.registerAll();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ModManager.tick();
            if (client.player == null) return;

            while (openMenu.wasPressed()) {
                setScreen(new ModMenuScreen(GuiUtils.styled("Lethe Menu"), getScreen()));
            }
        });

        BlockListPayload.register();
    }

    public static Screen getScreen() {
        return MinecraftClient.getInstance().currentScreen;
    }

    public static void setScreen(Screen screen) {
        MinecraftClient.getInstance().setScreen(screen);
    }
}