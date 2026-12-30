package me.starletboh.lunartweaks.client.network;

import io.netty.buffer.ByteBuf;
import me.starletboh.lunartweaks.client.LunartweaksClient;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Set;

public record BlockListPayload(List<String> modIds) implements CustomPacketPayload {
    public static final Type<BlockListPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(LunartweaksClient.MOD_ID, "server_block_list"));

    public static final StreamCodec<ByteBuf, BlockListPayload> CODEC =
            ByteBufCodecs.stringUtf8(64)
                    .apply(ByteBufCodecs.list(128))
                    .map(BlockListPayload::new, BlockListPayload::modIds);

    private static Set<String> blocked = Set.of();

    public static boolean isBlocked(String id) {
        return blocked.contains(id);
    }

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);

        ClientPlayNetworking.registerGlobalReceiver(TYPE,
                (payload, context) -> blocked = Set.copyOf(payload.modIds()));

        ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, client) -> blocked = Set.of());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}