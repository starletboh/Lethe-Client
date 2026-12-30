package me.starletboh.lethe.client;


import com.mojang.blaze3d.platform.InputConstants;
import me.starletboh.lethe.client.commands.ModCommands;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.network.BlockListPayload;

import me.starletboh.lethe.client.render.GuiUtils;
import me.starletboh.lethe.client.render.RoundedRectState;
import me.starletboh.lethe.client.screen.mod.ModMenuScreen;
import net.fabricmc.api.ClientModInitializer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;


public class LetheClient implements ClientModInitializer {
    public static final String MOD_ID = "lethe";

    public static final Minecraft MC = Minecraft.getInstance();

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "main")
    );
    private static final KeyMapping openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping("key."+MOD_ID+".openMenu", InputConstants.Type.KEYSYM, InputConstants.KEY_RSHIFT, CATEGORY));
    public static final KeyMapping zoomKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key."+MOD_ID+".zoom", InputConstants.Type.KEYSYM, InputConstants.KEY_C, CATEGORY));

    @Override
    public void onInitializeClient() {
    ModManager.register();
        ModCommands.registerAll();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ModManager.tick();
            if(client.player == null) return;
            while(openMenu.consumeClick()) {
               setScreen(new ModMenuScreen(GuiUtils.styled("Lethe Menu"), LetheClient.MC.gui.screen()));
            }
        });
        BlockListPayload.register();

    }

    public static Screen getScreen() {
       return MC.gui.screen();
    }
    public static void setScreen(Screen screen) {
        MC.gui.setScreen(screen);
    }
}
