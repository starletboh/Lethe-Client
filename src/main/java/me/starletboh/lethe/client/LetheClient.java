package me.starletboh.lethe.client;


import me.starletboh.lethe.client.commands.ModCommands;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.network.BlockListPayload;

import net.fabricmc.api.ClientModInitializer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import net.minecraft.client.Minecraft;


public class LetheClient implements ClientModInitializer {
    public static final String MOD_ID = "lethe";

    public static final Minecraft MC = Minecraft.getInstance();


    @Override
    public void onInitializeClient() {
    ModManager.register();
        ModCommands.registerAll();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ModManager.tick();
        });
        BlockListPayload.register();

    }
}
