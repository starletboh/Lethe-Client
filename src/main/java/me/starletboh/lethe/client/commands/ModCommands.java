package me.starletboh.lethe.client.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.CommandBuildContext;
import org.jspecify.annotations.NonNull;

public class ModCommands implements ClientCommandRegistrationCallback {

    public static void registerAll() {

////        OLD MOD TOGGLING --DISCARDED--
//        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
//                dispatcher.register(
//                        ClientCommands.literal("modt")
//                                .then(ClientCommands.argument("modId", StringArgumentType.string())
//                                        .executes(ModToggle::run))
//                )
//        );
////        TESTING CHANNEL
//        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
//                dispatcher.register(Commands.literal("ltblock")
//                        .then(Commands.argument("id", StringArgumentType.word())
//                                .executes(context -> {
//                                    ServerPlayNetworking.send(
//                                            context.getSource().getPlayerOrException(),
//                                            new BlockListPayload(List.of(context.getArgument("id", String.class))));
//                                    return 1;
//                                }))));
    }

    @Override
    public void register(
            @NonNull CommandDispatcher<FabricClientCommandSource> dispatcher,
            @NonNull CommandBuildContext buildContext
    ) {

    }
}
