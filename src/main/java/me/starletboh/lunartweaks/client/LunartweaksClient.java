package me.starletboh.lunartweaks.client;


import me.starletboh.lunartweaks.client.commands.ModCommands;
import me.starletboh.lunartweaks.client.mods.ModManager;
import me.starletboh.lunartweaks.client.network.BlockListPayload;

import net.fabricmc.api.ClientModInitializer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import net.minecraft.client.Minecraft;


public class LunartweaksClient implements ClientModInitializer {
    public static final String MOD_ID = "lunartweaks";

    public static final Minecraft MC = Minecraft.getInstance();


    @Override
    public void onInitializeClient() {
    ModManager.register();
        ModCommands.registerAll();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ModManager.tick();
        });
        BlockListPayload.register();


//        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
//            modManager.load();
//        });
//        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
//            modManager.save();
//        });

    }
}
