package me.starletboh.lethe.client.commands.custom;



import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;


import me.starletboh.lethe.client.LetheClient;
import me.starletboh.lethe.client.mods.ModManager;
import me.starletboh.lethe.client.screen.mod.ModMenuScreen;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;



public class ModToggle {



    public static int run(CommandContext<FabricClientCommandSource> context) {
        String value = StringArgumentType.getString(context, "modId");
        System.out.println("ModToggle ran; value=" + value);

        if ("save".equals(value)) {
            ModManager.save();
        } else {

            System.out.println("Before: " + LetheClient.getScreen());

            LetheClient.setScreen(new ModMenuScreen(
                    Component.literal("Mod Menu"),
                    LetheClient.getScreen()
            ));

            System.out.println("After: " + LetheClient.getScreen());
        }

        return 1;
    }



}
