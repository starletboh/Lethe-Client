package me.starletboh.lethe.client.network;

import io.netty.buffer.ByteBuf;
import me.starletboh.lethe.client.LetheClient;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Set;

public record BlockListPayload(List<String> modIds) implements CustomPayload {
    public static final Id<BlockListPayload> ID = new Id<>(
            Identifier.of(LetheClient.MOD_ID, "server_block_list"));

    public static final PacketCodec<ByteBuf, BlockListPayload> CODEC =
            PacketCodecs.STRING.collect(PacketCodecs.toList(128))
                    .xmap(BlockListPayload::new, BlockListPayload::modIds);

    private static volatile Set<String> blocked = Set.of();

    public static boolean isBlocked(String id) {
        return blocked.contains(id);
    }

    public static void register() {
        PayloadTypeRegistry.playS2C().register(ID, CODEC);
        ClientPlayNetworking.registerGlobalReceiver(ID,
                (payload, context) -> context.client().execute(
                        () -> blocked = Set.copyOf(payload.modIds())));

        ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, client) -> blocked = Set.of());
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}