# Fabric Server Implementation (`lethe:server_block_list`)

Back to [Server Protocol Overview](./Server.md).

## Example (Mojang Mappings)

```java
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public record BlockListPayload(List<String> modIds) implements CustomPacketPayload {
    public static final Type<BlockListPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("lethe", "server_block_list"));

    public static final StreamCodec<ByteBuf, BlockListPayload> CODEC =
            ByteBufCodecs.stringUtf8(64)
                    .apply(ByteBufCodecs.list(128))
                    .map(BlockListPayload::new, BlockListPayload::modIds);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void init(List<String> blockedIds) {
        PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            if (ServerPlayNetworking.canSend(player, TYPE)) {
                ServerPlayNetworking.send(player, new BlockListPayload(blockedIds));
            }
        });
    }
}
```

## Notes

- Guard sends with `ServerPlayNetworking.canSend(player, TYPE)` so vanilla and non-Lethe clients are unaffected.
- Keep lists within `128` entries and IDs within `64` UTF-8 bytes to match the client codec.