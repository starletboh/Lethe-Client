package me.starletboh.lunartweaks.client.commands.custom;



import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;


import me.starletboh.lunartweaks.client.mods.ModManager;
import me.starletboh.lunartweaks.client.screen.mod.ModMenuScreen;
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
            Minecraft mc = Minecraft.getInstance();
            System.out.println("Before: " + mc.screen);

            mc.setScreen(new ModMenuScreen(
                    Component.literal("Mod Menu"),
                    mc.screen
            ));

            System.out.println("After: " + mc.screen);
        }

        return 1;
    }



}
