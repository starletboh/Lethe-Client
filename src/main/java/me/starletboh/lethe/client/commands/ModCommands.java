package me.starletboh.lethe.client.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import me.starletboh.lethe.client.network.BlockListPayload;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.command.CommandRegistryAccess;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class ModCommands implements ClientCommandRegistrationCallback {

    public static void registerAll() {
        ClientCommandRegistrationCallback.EVENT.register(new ModCommands());
    }

    @Override
    public void register(
            @NonNull CommandDispatcher<FabricClientCommandSource> dispatcher,
            @NonNull CommandRegistryAccess registryAccess
    ) {


//        dispatcher.register(
//                ClientCommandManager.literal("ltblock")
//                        .then(ClientCommandManager.argument("id", StringArgumentType.word())
//                                .executes(context -> {
//                                    String id = StringArgumentType.getString(context, "id");
//                                    ClientPlayNetworking.send(new BlockListPayload(List.of(id)));
//                                    return 1;
//                                }))
//        );
    }
}